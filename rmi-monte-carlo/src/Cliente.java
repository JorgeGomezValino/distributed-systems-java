import java.rmi.*; 
import java.util.*; 
import java.net.*;

// La clase Cliente extiende Thread para que cada instancia pueda ejecutarse de forma concurrente.
// Cada hilo cliente se comunica con un servidor remoto mediante RMI.
public class Cliente extends Thread {

    // Lista compartida que contiene los "bloques de trabajo" (cantidad de puntos para cada servidor)
    public static ArrayList<Integer> tareasPendientes = new ArrayList<>();

    // Número total de servidores y contador global de puntos que cayeron dentro del círculo
    public static int cantidadServidores = 1;
    public static int puntosDentroTotal = 0;

    // Dirección IP y puerto del servidor asignado a este cliente
    private String direccionServidor;
    private int puertoServidor;

    // Constructor que recibe la IP y puerto del servidor con el que este hilo trabajará
    public Cliente(String direccionServidor, int puertoServidor) {
        super(); // Llamada al constructor de Thread
        this.direccionServidor = direccionServidor;
        this.puertoServidor = puertoServidor;
    }

    // Método principal: se encarga de configurar la ejecución, pedir datos y coordinar los hilos
    public static void main(String[] args) {

        System.out.println("\nCliente RMI iniciado correctamente...");

        try (Scanner entrada = new Scanner(System.in)) {

            // Se solicita al usuario el número de servidores y la cantidad total de puntos a simular
            System.out.print("\nIngrese la cantidad de servidores disponibles: ");
            cantidadServidores = entrada.nextInt();

            System.out.print("Ingrese la cantidad total de puntos a generar: ");
            int totalPuntos = entrada.nextInt();

            distribuirTareas(totalPuntos); // Divide el trabajo entre los servidores

            // Se crean e inician los hilos, uno por cada servidor remoto
            Cliente[] hilosClientes = crearClientes(entrada);

            // Se espera a que todos los hilos terminen su ejecución
            esperarFinalizacion(hilosClientes);

            // Se calcula y muestra el valor aproximado de PI
            mostrarResultado(totalPuntos);
        }
    }

    // Divide la cantidad total de puntos entre los servidores disponibles
    private static void distribuirTareas(int totalPuntos) {
        int resto = totalPuntos % cantidadServidores; // Si la división no es exacta, algunos tendrán un punto extra

        for (int i = 0; i < cantidadServidores; i++) {
            tareasPendientes.add(totalPuntos / cantidadServidores); // Trabajo base para cada servidor
        }

        // Se reparten los puntos sobrantes entre los primeros servidores
        for (int i = 0; i < resto; i++) {
            tareasPendientes.set(i, tareasPendientes.get(i) + 1);
        }
    }

    // Crea y lanza los hilos correspondientes a cada cliente, pidiendo IP y puerto
    private static Cliente[] crearClientes(Scanner entrada) {
        Cliente[] listaClientes = new Cliente[cantidadServidores];

        for (int i = 0; i < cantidadServidores; i++) {
            System.out.println("\nConfiguración del servidor " + (i + 1) + ":");
            System.out.print("Dirección IP (use 'localhost' si es local): ");
            String ip = entrada.next();

            System.out.print("Puerto del servidor: ");
            int puerto = entrada.nextInt();

            listaClientes[i] = new Cliente(ip, puerto);
            listaClientes[i].start(); // Inicia el hilo que se comunicará con ese servidor
        }
        return listaClientes;
    }

    // Espera a que todos los hilos terminen antes de calcular el resultado final
    private static void esperarFinalizacion(Cliente[] listaClientes) {
        try {
            for (Cliente hilo : listaClientes) {
                hilo.join(); // join() bloquea hasta que el hilo finaliza
            }
        } catch (InterruptedException e) {
            System.out.println("Uno de los hilos fue interrumpido: " + e.getMessage());
        }
    }

    // Muestra el resultado final estimado del número PI
    private static void mostrarResultado(int totalPuntos) {
        double estimacionPi = 4.0 * puntosDentroTotal / totalPuntos; // Fórmula clásica de Monte Carlo
        System.out.println("\nEstimación final del número PI: " + estimacionPi);
        System.out.println("A mayor cantidad de puntos, más precisión en la estimación."); // Posible pregunta teórica
    }

    // Método sincronizado para agregar de forma segura los puntos calculados por cada hilo
    private synchronized void acumularResultado(int puntosServidor) {
        puntosDentroTotal += puntosServidor; // Suma al total global
    }

    // Método sincronizado que asigna una tarea (cantidad de puntos) a un hilo
    private synchronized int obtenerTarea() {
        return tareasPendientes.remove(0); // Extrae la primera tarea disponible
    }

    @Override
    public void run() {
        // Cada hilo configura la dirección del objeto remoto con el que va a comunicarse
        String rutaRemota = "rmi://" + direccionServidor + ":" + puertoServidor + "/interfaz";

        try {
            // Busca el objeto remoto en el registro RMI
            InterfazCalculoPi objetoServidor = (InterfazCalculoPi) Naming.lookup(rutaRemota);

            // Obtiene el trabajo asignado y solicita al servidor que lo procese
            int puntosProcesados = objetoServidor.calcular(obtenerTarea());

            // Acumula los resultados en el total global
            acumularResultado(puntosProcesados);

        } catch (RemoteException | NotBoundException | MalformedURLException e) {
            System.out.println("Error en la comunicación con el servidor RMI: " + e.getMessage());
            System.exit(1); // Se termina el programa si hay error crítico
        }
    }
}
