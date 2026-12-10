package Vendedor;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class InterfazVendedor extends JFrame {

    private AgenteVendedor myAgent;

    private JTextField textoTitulo, textoPrecio, textoIncremento;
    private JTable tablaSubastas;
    private JButton addButton;


    public InterfazVendedor(AgenteVendedor a) {
        super("Gestión de Subastas - Vendedor");
        this.myAgent = a;

        // Configuración de la ventana principal
        this.setSize(700, 400);
        this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        this.setLocationRelativeTo(null); // Centrar ventana en pantalla
        this.setResizable(false);

        // se añade un listener para realizar la limpieza del agente al cerrar la ventana
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                myAgent.doDelete();
            }
        });

        // Inicializa los componentes gráficos
        initComponents();

        // Hace visible la ventana
        this.setVisible(true);
    }

    private void initComponents() {
        // Panel principal con un BorderLayout
        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(new Color(240, 248, 255));

        // Panel para la entrada de datos
        JPanel panelFormulario = new JPanel();
        panelFormulario.setBackground(new Color(255, 255, 255));
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Añadir Libro"));
        panelFormulario.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));

        // Componentes del formulario
        JLabel etiquetaTitulo = new JLabel("Título:");
        etiquetaTitulo.setFont(new Font("Arial", Font.BOLD, 12));
        textoTitulo = new JTextField(10);

        JLabel etiquetaPrecio = new JLabel("Precio Inicial:");
        etiquetaPrecio.setFont(new Font("Arial", Font.BOLD, 12));
        textoPrecio = new JTextField(10);

        JLabel etiquetaIncremento = new JLabel("Incremento:");
        etiquetaIncremento.setFont(new Font("Arial", Font.BOLD, 12));
        textoIncremento = new JTextField(10);

        addButton = new JButton("Añadir");
        addButton.setBackground(new Color(0, 123, 255)); // Azul moderno
        addButton.setForeground(Color.WHITE); // Texto blanco
        addButton.setFont(new Font("Arial", Font.BOLD, 12));
        addButton.addActionListener(evt -> agregarLibro());

        // Agregar componentes al formulario
        panelFormulario.add(etiquetaTitulo);
        panelFormulario.add(textoTitulo);
        panelFormulario.add(etiquetaPrecio);
        panelFormulario.add(textoPrecio);
        panelFormulario.add(etiquetaIncremento);
        panelFormulario.add(textoIncremento);
        panelFormulario.add(addButton);

        // Panel para la tabla
        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBackground(new Color(255, 255, 255));
        panelTabla.setBorder(BorderFactory.createTitledBorder("Subastas Actuales"));

        // Tabla para mostrar las subastas
        tablaSubastas = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Nº", "Título", "Precio (Último)", "Ganador", "Estado"}
        ));
        tablaSubastas.setFont(new Font("Arial", Font.PLAIN, 12));
        tablaSubastas.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tablaSubastas.setRowHeight(25);

        JScrollPane scrollTabla = new JScrollPane(tablaSubastas);
        panelTabla.add(scrollTabla, BorderLayout.CENTER);

        // Agregar los paneles al panel principal
        panelPrincipal.add(panelFormulario, BorderLayout.NORTH);
        panelPrincipal.add(panelTabla, BorderLayout.CENTER);

        // Agregar el panel principal a la ventana
        this.add(panelPrincipal);
    }

    //Lee lo que escribiste en los campos de texto, valida que sean números y llama al agente para crear la subasta.
    // También limpia los campos
    private void agregarLibro() {
        if (!textoTitulo.getText().isBlank() && !textoPrecio.getText().isBlank() && !textoIncremento.getText().isBlank()) {
            try {
                String titulo = textoTitulo.getText().trim();
                float precio = Float.parseFloat(textoPrecio.getText().trim());
                int incremento = Integer.parseInt(textoIncremento.getText().trim());

                // Comunicar los datos al agente
                myAgent.agregarSubasta(titulo, precio, incremento);

                // Limpiar los campos después de añadir
                textoTitulo.setText("");
                textoPrecio.setText("");
                textoIncremento.setText("");
            } catch (NumberFormatException e) {
                // Mensaje de error si los datos no son válidos
                JOptionPane.showMessageDialog(this, "Por favor, ingrese valores válidos.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            // Mensaje si algún campo está vacío
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.", "Error", JOptionPane.WARNING_MESSAGE);
        }
    }


    public void insertarSubasta(Subasta subasta) {
        String numeroSubasta = Integer.toString(subasta.getIdSubasta());
        Object[] row = {numeroSubasta, subasta.getNombreLibro(), subasta.getPrecioBase(), subasta.getGanadorSubasta(), "Sin compradores"};
        ((DefaultTableModel) this.tablaSubastas.getModel()).addRow(row);
    }

    public void actualizarPrecio(int idSubasta, float precio) {
        String numeroSubasta = Integer.toString(idSubasta);
        for (int i = 0; i < this.tablaSubastas.getRowCount(); i++) {
            if (this.tablaSubastas.getModel().getValueAt(i, 0).equals(numeroSubasta)) {
                this.tablaSubastas.getModel().setValueAt(precio, i, 2);
            }
        }
    }

    public void actualizarGanador(int idSubasta, String nombreAgente) {
        String numeroSubasta = Integer.toString(idSubasta);
        for (int i = 0; i < this.tablaSubastas.getRowCount(); i++) {
            if (this.tablaSubastas.getModel().getValueAt(i, 0).equals(numeroSubasta)) {
                this.tablaSubastas.getModel().setValueAt(nombreAgente, i, 3);
            }
        }
    }

    public void actualizarEstado(int idSubasta, int estado) {
        String numeroSubasta = Integer.toString(idSubasta);
        for (int i = 0; i < this.tablaSubastas.getRowCount(); i++) {
            if (this.tablaSubastas.getModel().getValueAt(i, 0).equals(numeroSubasta)) {
                if (estado == 2) {
                    this.tablaSubastas.getModel().setValueAt("En Curso", i, 4);
                } else if (estado == 3) {
                    this.tablaSubastas.getModel().setValueAt("Finalizada", i, 4);
                }
            }
        }
    }

}
