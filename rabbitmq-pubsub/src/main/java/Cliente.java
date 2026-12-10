import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class Cliente {

    private static final String EXCHANGE_NAME = "bolsa_final_direct";
    private static final String REQUEST_QUEUE = "subscription_requests";
    private static final String ALERT_QUEUE = "alert_requests";

    private volatile int tiempoSuscripcion;
    private final Queue<Float> datosGrafica = new LinkedList<>();
    private String accionGraficada = "";
    private final Set<String> empresasDisponibles = new HashSet<>();

    private DefaultTableModel modeloTablaAlertas;

    private String clienteId;
    private Channel channel;
    private String queueName;
    private JPanel graficoPanel;
    private JLabel tiempoLabel;

    // Lista de alertas (necesaria para validación visual aunque la lógica esté en servidor)
    private final List<Alerta> misAlertas = new ArrayList<>();

    private static class Alerta {
        String empresa;
        float precioObjetivo;
        boolean esMayorQue;

        public Alerta(String empresa, float precio, boolean mayor) {
            this.empresa = empresa;
            this.precioObjetivo = precio;
            this.esMayorQue = mayor;
        }

        @Override
        public String toString() {
            return empresa + (esMayorQue ? " > " : " < ") + precioObjetivo;
        }
    }

    public Cliente() {
        mostrarVentanaLogin();
    }

    private void mostrarVentanaLogin() {
        JFrame frame = new JFrame("Configuración Cliente");
        frame.setSize(300, 150);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(3, 1));
        JTextField txtTiempo = new JTextField("600");
        JButton btnConectar = new JButton("Conectar a Bolsa");

        panel.add(new JLabel("Tiempo suscripción (segundos):"));
        panel.add(txtTiempo);
        panel.add(btnConectar);
        frame.add(panel);
        frame.setVisible(true);

        btnConectar.addActionListener(e -> {
            try {
                tiempoSuscripcion = Integer.parseInt(txtTiempo.getText());
                clienteId = "Cli_" + System.currentTimeMillis();
                frame.dispose();
                iniciarInterfazPrincipal();
                conectarRabbitMQ();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }
        });
    }

    private void iniciarInterfazPrincipal() {
        JFrame frame = new JFrame("Monitor IBEX 35 - " + clienteId);
        frame.setSize(1100, 700);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        tiempoLabel = new JLabel("Conectando...");
        tiempoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        tiempoLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        frame.add(tiempoLabel, BorderLayout.NORTH);

        graficoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawGraph(g);
            }
        };
        graficoPanel.setBackground(Color.WHITE);
        frame.add(graficoPanel, BorderLayout.CENTER);

        // Panel de Alertas
        JPanel panelAlertas = new JPanel(new BorderLayout());
        panelAlertas.setPreferredSize(new Dimension(320, 0));
        panelAlertas.setBorder(BorderFactory.createTitledBorder("Gestión de Alertas (En Servidor)"));

        JPanel formAlertas = new JPanel(new GridLayout(5, 2, 5, 5));
        JTextField txtEmpresa = new JTextField();
        JTextField txtPrecio = new JTextField();
        String[] ops = {"Mayor que (>)", "Menor que (<)"};
        JComboBox<String> comboCondicion = new JComboBox<>(ops);
        JButton btnAddAlerta = new JButton("Enviar Alerta");

        formAlertas.add(new JLabel("Empresa:")); formAlertas.add(txtEmpresa);
        formAlertas.add(new JLabel("Precio Objetivo:")); formAlertas.add(txtPrecio);
        formAlertas.add(new JLabel("Condición:")); formAlertas.add(comboCondicion);
        formAlertas.add(new JLabel("")); formAlertas.add(btnAddAlerta);
        formAlertas.add(new JLabel("<html><small>Nota: Nombres exactos.</small></html>"));

        panelAlertas.add(formAlertas, BorderLayout.NORTH);

        String[] cols = {"Empresa", "Condición", "Objetivo"};
        modeloTablaAlertas = new DefaultTableModel(cols, 0);
        JTable tablaAlertas = new JTable(modeloTablaAlertas);
        panelAlertas.add(new JScrollPane(tablaAlertas), BorderLayout.CENTER);

        frame.add(panelAlertas, BorderLayout.EAST);

        // BOTÓN: ENVÍA LA ALERTA AL SERVIDOR
        btnAddAlerta.addActionListener(e -> {
            try {
                if (tiempoSuscripcion <= 0) {
                    JOptionPane.showMessageDialog(frame, "Suscripción caducada.");
                    return;
                }
                String emp = txtEmpresa.getText().toUpperCase().trim();
                if (empresasDisponibles.isEmpty() || !empresasDisponibles.contains(emp)) {
                    JOptionPane.showMessageDialog(frame, "Empresa no válida o datos no recibidos aún.");
                    return;
                }

                float pr = Float.parseFloat(txtPrecio.getText().replace(",", "."));
                String simbolo = (comboCondicion.getSelectedIndex() == 0) ? ">" : "<";

                // Enviamos definición al servidor
                String msgAlert = clienteId + ":" + emp + ":" + pr + ":" + simbolo;
                channel.basicPublish("", ALERT_QUEUE, null, msgAlert.getBytes(StandardCharsets.UTF_8));

                // Añadimos visualmente a la tabla local para referencia
                // Nota: La lógica real se ejecuta en el servidor
                Alerta nuevaLocal = new Alerta(emp, pr, simbolo.equals(">"));
                misAlertas.add(nuevaLocal);
                modeloTablaAlertas.addRow(new Object[]{emp, simbolo, pr});

                // Actualizamos gráfica
                if (!accionGraficada.equals(emp)) {
                    accionGraficada = emp;
                    synchronized (datosGrafica) { datosGrafica.clear(); }
                    graficoPanel.repaint();
                }
                JOptionPane.showMessageDialog(frame, "Alerta enviada al servidor.");

                txtEmpresa.setText("");
                txtPrecio.setText("");

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        frame.setVisible(true);

        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                    if (tiempoSuscripcion > 0) {
                        tiempoSuscripcion--;
                        SwingUtilities.invokeLater(() -> tiempoLabel.setText("Tiempo: " + tiempoSuscripcion + "s"));
                    } else {
                        SwingUtilities.invokeLater(() -> tiempoLabel.setText("SUSCRIPCIÓN CADUCADA"));
                    }
                } catch (Exception ex) {}
            }
        }).start();
    }

    private void conectarRabbitMQ() {
        new Thread(() -> {
            try {
                ConnectionFactory factory = new ConnectionFactory();
                factory.setHost("localhost");
                Connection connection = factory.newConnection();
                channel = connection.createChannel();

                queueName = channel.queueDeclare().getQueue();
                channel.queueBind(queueName, EXCHANGE_NAME, clienteId);

                // Suscripción de tiempo
                String msg = clienteId + ":" + tiempoSuscripcion;
                channel.basicPublish("", REQUEST_QUEUE, null, msg.getBytes(StandardCharsets.UTF_8));

                DeliverCallback callback = (consumerTag, delivery) -> {
                    String recibido = new String(delivery.getBody(), StandardCharsets.UTF_8);
                    procesarMensajeDelServidor(recibido);
                };

                channel.basicConsume(queueName, true, callback, consumerTag -> {});

            } catch (Exception e) { e.printStackTrace(); }
        }).start();
    }
//Recibe el String. Si empieza por GRAPH, actualiza la cola de dibujo. Si empieza por ALERT, lanza el aviso.
    private void procesarMensajeDelServidor(String mensaje) {
        String[] partes = mensaje.split(":");
        String tipo = partes[0]; // GRAPH o ALERT

        if (tipo.equals("GRAPH")) {
            String empresa = partes[1];
            float precio = Float.parseFloat(partes[2]);
            empresasDisponibles.add(empresa);

            if (empresa.equals(accionGraficada)) {
                synchronized (datosGrafica) {
                    if (datosGrafica.size() >= 60) datosGrafica.poll();
                    datosGrafica.add(precio);
                }
                SwingUtilities.invokeLater(() -> graficoPanel.repaint());
            }

        } else if (tipo.equals("ALERT")) {
            String empresa = partes[1];
            String precio = partes[2];
            String condicion = partes[3];

            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null, "¡ALERTA RECIBIDA DEL SERVIDOR!\n" + empresa + " a " + precio + "€\n(" + condicion + ")");

                // Borrar de la tabla visual local
                List<Alerta> paraBorrar = new ArrayList<>();
                for(Alerta a : misAlertas) {
                    if(a.empresa.equals(empresa)) paraBorrar.add(a); // Simplificación: borra alertas de esa empresa
                }
                misAlertas.removeAll(paraBorrar);

                // Refrescar tabla visual
                modeloTablaAlertas.setRowCount(0);
                for(Alerta a : misAlertas) {
                    modeloTablaAlertas.addRow(new Object[]{a.empresa, a.esMayorQue ? ">" : "<", a.precioObjetivo});
                }
            });
        }
    }

    private void drawGraph(Graphics g) {
        if (accionGraficada.isEmpty()) {
            g.drawString("Añade alerta para ver gráfica", 50, 50); return;
        }
        int w = graficoPanel.getWidth(); int h = graficoPanel.getHeight(); int p = 50;
        g.setColor(Color.BLACK); g.drawLine(p, h-p, w-p, h-p); g.drawLine(p, p, p, h-p);
        g.drawString(accionGraficada, w/2, 20);

        // --- MODIFICACIÓN: Cálculo con margen dinámico ---
        float max = -Float.MAX_VALUE;
        float min = Float.MAX_VALUE;
        synchronized (datosGrafica) {
            for (float v : datosGrafica) {
                if (v > max) max = v;
                if (v < min) min = v;
            }
        }

        // Valores por defecto
        if (min == Float.MAX_VALUE) { min = 0; max = 100; }

        // Calcular rango
        float rango = max - min;
        if (rango == 0) rango = 1.0f;

        // AÑADIMOS MARGEN (PADDING) del 10% arriba y abajo
        float margen = rango * 0.1f;
        // Si el margen es muy pequeño (céntimos), forzamos un mínimo para que se vea bien
        if (margen < 0.5f) margen = 0.5f;

        max += margen;
        min -= margen;
        // -------------------------------------------------

        g.setColor(Color.BLUE);
        int step = (w - 2 * p) / 60; int x = p; Integer prevY = null;

        // Dibujado de línea
        synchronized (datosGrafica) {
            for (float val : datosGrafica) {
                int y = h - p - (int) (((val - min) / (max - min)) * (h - 2 * p));
                if (prevY != null) g.drawLine(x - step, prevY, x, y);
                g.fillOval(x-2, y-2, 4, 4);
                prevY = y; x += step;
            }
        }

        // Etiquetas Eje Y con el nuevo rango
        g.setFont(new Font("Arial", Font.PLAIN, 10));
        for(int i=0; i<=5; i++) {
            int y = h - p - (i * (h - 2*p) / 5);
            float valEtiqueta = min + (max-min)*i/5;
            g.setColor(Color.LIGHT_GRAY); g.drawLine(p, y, w - p, y); // Cuadrícula
            g.setColor(Color.BLACK);
            g.drawString(String.format("%.2f", valEtiqueta), 5, y + 5);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Cliente::new);
    }
}