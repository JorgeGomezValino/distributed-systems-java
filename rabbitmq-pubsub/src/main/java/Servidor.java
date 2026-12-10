import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class Servidor {

    private static final String EXCHANGE_NAME = "bolsa_final_direct";
    private static final String SUB_QUEUE = "subscription_requests";
    private static final String ALERT_QUEUE = "alert_requests"; // Nueva cola para recibir definiciones de alertas

    private static final String URL_BOLSA = "https://www.bolsasymercados.es/bme-exchange/es/Mercados-y-Cotizaciones/Acciones/Mercado-Continuo/Precios/ibex-35-ES0SI0000005";

    private final ConnectionFactory factory;
    private final Connection connection;
    private final Channel channel;

  //hashmap de suscripciones: idcliente, timeposusc
    private final Map<String, Integer> suscripciones = new HashMap<>();


    // hashmap2: Control de Alertas (idcliente -> Lista de Alertas de ese usuario)
    private final Map<String, List<AlertaServidor>> alertasUsuarios = new HashMap<>();

    // Clase interna para guardar la lógica de la alerta en el servidor
    private static class AlertaServidor {
        String empresa;
        float precioObjetivo;
        boolean esMayorQue; // true: >, false: <

        public AlertaServidor(String empresa, float precio, boolean esMayor) {
            this.empresa = empresa;
            this.precioObjetivo = precio;
            this.esMayorQue = esMayor;
        }
    }

    public Servidor() throws Exception {
        factory = new ConnectionFactory();
        factory.setHost("localhost");
        connection = factory.newConnection();
        channel = connection.createChannel();

        channel.exchangeDeclare(EXCHANGE_NAME, BuiltinExchangeType.DIRECT);
        channel.queueDeclare(SUB_QUEUE, false, false, false, null);
        channel.queueDeclare(ALERT_QUEUE, false, false, false, null); // Declarar cola de alertas
    }

    // Hilo 1: Gestionar altas de tiempo
    public void manejarSuscripciones() throws Exception {
        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            String mensaje = new String(delivery.getBody(), StandardCharsets.UTF_8);
            try {
                String[] partes = mensaje.split(":");
                String clienteId = partes[0];
                int tiempo = Integer.parseInt(partes[1]);

                synchronized (suscripciones) {
                    suscripciones.put(clienteId, suscripciones.getOrDefault(clienteId, 0) + tiempo);
                    // Inicializamos su lista de alertas si es nuevo
                    alertasUsuarios.putIfAbsent(clienteId, new CopyOnWriteArrayList<>());
                }
                System.out.println("SUSCRIPCIÓN: " + clienteId + " (+ " + tiempo + "s)");
            } catch (Exception e) {
                System.err.println("Error suscripción: " + e.getMessage());
            }
        };
        channel.basicConsume(SUB_QUEUE, true, deliverCallback, consumerTag -> {});
    }

    // Hilo 2: Gestionar registro de alertas NUEVO
    public void manejarRegistroAlertas() throws Exception {//Escucha la cola de "alertas". Cuando un cliente define una alerta, la guarda en la memoria del servidor asociada a ese clien
        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            String mensaje = new String(delivery.getBody(), StandardCharsets.UTF_8);
            try {
                // Formato esperado: "CLIENTE_ID:EMPRESA:PRECIO:MAYOR/MENOR"
                // Ejemplo: "Cli_123:BBVA:10.5:>"
                String[] partes = mensaje.split(":");
                String clienteId = partes[0];
                String empresa = partes[1];
                float precio = Float.parseFloat(partes[2]);
                boolean esMayor = partes[3].equals(">");

                AlertaServidor nuevaAlerta = new AlertaServidor(empresa, precio, esMayor);

                synchronized (suscripciones) {
                    if (alertasUsuarios.containsKey(clienteId)) {
                        alertasUsuarios.get(clienteId).add(nuevaAlerta);
                        System.out.println("ALERTA AÑADIDA para " + clienteId + ": " + empresa + " " + partes[3] + " " + precio);
                    }
                }
            } catch (Exception e) {
                System.err.println("Error registrando alerta: " + e.getMessage());
            }
        };
        channel.basicConsume(ALERT_QUEUE, true, deliverCallback, consumerTag -> {});
    }

    // Hilo 3: Bucle principal (Scraping)
    public void iniciarEnvioDatos() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");
        options.addArguments("--remote-allow-origins=*");
        WebDriver driver = new ChromeDriver(options);

        try {
            System.out.println("Iniciando Scraping...");
            while (true) {
                try {
                    driver.get(URL_BOLSA); // carga la URL de BME Exchange definida
                    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
                    wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".shares-table"))); // espera hasta que el elemento CSS exista
                    List<WebElement> tablas = driver.findElements(By.cssSelector(".shares-table")); // Selecciona la tabla.

                    if (!tablas.isEmpty()) {
                        List<WebElement> filas = tablas.get(0).findElements(By.tagName("tr"));
                        System.out.println("\n--- Actualizando y Evaluando Alertas ---");

                        for (int i = 1; i < filas.size(); i++) { //Itera sobre las filas y obtiene las celdas
                            List<WebElement> celdas = filas.get(i).findElements(By.tagName("td"));
                            if (celdas.size() >= 2) {
                                String nombre = celdas.get(0).getText(); 
                                String precioStr = celdas.get(1).getText();
                                String precioLimpio = precioStr.replace(".", "").replace(",", ".");
                                float precioVal = Float.parseFloat(precioLimpio);

                                // 1. Enviar dato para Gráfica (GRAPH:NOMBRE:PRECIO)
                                enviarDatoGrafica(nombre, precioLimpio);

                                // 2. Evaluar Alertas en el Servidor
                                evaluarAlertas(nombre, precioVal);
                            }
                        }
                        descontarTiempo();
                    }
                } catch (Exception e) {
                    System.err.println("Error ciclo: " + e.getMessage());
                }
                System.out.println("Esperando 60s...");
                Thread.sleep(60000);
            }
        } catch (InterruptedException e) { e.printStackTrace(); }
        finally { if(driver!=null) driver.quit(); }
    }

    private void enviarDatoGrafica(String nombre, String precio) throws Exception {
        synchronized (suscripciones) {
            for (String clienteId : suscripciones.keySet()) {
                if (suscripciones.get(clienteId) > 0) {
                    // Prefijo GRAPH para que el cliente sepa que es solo para pintar
                    String msg = "GRAPH:" + nombre + ":" + precio;
                    channel.basicPublish(EXCHANGE_NAME, clienteId, null, msg.getBytes(StandardCharsets.UTF_8));
                }
            }
        }
    }

    // logica SERVIDOR
    private void evaluarAlertas(String empresaActual, float precioActual) throws Exception {//Revisa las condiciones de los usuarios (ej: "¿BBVA > 10?"). Si se cumplen, envía el mensaje ALERT:... al cliente y borra esa regla para no repetirla.
        synchronized (suscripciones) {
            for (Map.Entry<String, List<AlertaServidor>> entry : alertasUsuarios.entrySet()) {
                String clienteId = entry.getKey();
                // Solo procesamos si el cliente tiene tiempo
                if (suscripciones.getOrDefault(clienteId, 0) <= 0) continue;

                List<AlertaServidor> alertas = entry.getValue();
                List<AlertaServidor> cumplidas = new ArrayList<>();

                for (AlertaServidor alerta : alertas) {
                    // Comprobación exacta de nombre
                    if (alerta.empresa.equalsIgnoreCase(empresaActual)) {
                        boolean disparar = false;
                        if (alerta.esMayorQue && precioActual > alerta.precioObjetivo) disparar = true;
                        if (!alerta.esMayorQue && precioActual < alerta.precioObjetivo) disparar = true;

                        if (disparar) {
                            // Enviamos mensaje de ALERTA (distinto al de gráfica)
                            String msg = "ALERT:" + empresaActual + ":" + precioActual + ":" + (alerta.esMayorQue ? ">" : "<") + " " + alerta.precioObjetivo;
                            channel.basicPublish(EXCHANGE_NAME, clienteId, null, msg.getBytes(StandardCharsets.UTF_8));
                            cumplidas.add(alerta);
                            System.out.println("-> Alerta disparada para " + clienteId);
                        }
                    }
                }
                // Borramos las alertas cumplidas de la memoria del servidor
                alertas.removeAll(cumplidas);
            }
        }
    }

    private void descontarTiempo() {
        synchronized (suscripciones) {
            Iterator<Map.Entry<String, Integer>> iterator = suscripciones.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<String, Integer> entry = iterator.next();
                int nuevoTiempo = entry.getValue() - 60;
                entry.setValue(Math.max(nuevoTiempo, 0));

                if (nuevoTiempo <= 0) {
                    System.out.println("Caducado: " + entry.getKey());
                    // Limpiamos también sus alertas para liberar memoria
                    alertasUsuarios.remove(entry.getKey());
                    iterator.remove();
                }
            }
        }
    }

    public static void main(String[] args) {
        try {
            Servidor s = new Servidor();
            new Thread(() -> { try { s.manejarSuscripciones(); } catch (Exception e){} }).start();
            new Thread(() -> { try { s.manejarRegistroAlertas(); } catch (Exception e){} }).start(); // Hilo nuevo
            s.iniciarEnvioDatos();
        } catch (Exception e) { e.printStackTrace(); }
    }
}