package Comprador;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;

public class InterfazComprador extends JFrame {

    private final AgenteComprador comprador;
    private DefaultTableModel modeloTablaLibros;
    private DefaultTableModel modeloTablaSubastas;
    private JTable tablaLibros;
    private JTable tablaSubastas;
    private JTextField campoTitulo;
    private JTextField campoPrecio;

    public InterfazComprador(AgenteComprador comprador) {
        this.comprador = comprador;

        // Configuración básica de la ventana.
        setTitle("Interfaz del Comprador");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel superior para añadir libros deseados.
        JPanel panelSuperior = new JPanel();
        panelSuperior.setLayout(new BoxLayout(panelSuperior, BoxLayout.Y_AXIS));
        panelSuperior.setBorder(BorderFactory.createTitledBorder("Añadir Libro Deseado"));

        // Subpanel para el campo de título.
        JPanel panelTitulo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTitulo.add(new JLabel("Título:"));
        campoTitulo = new JTextField(20);
        panelTitulo.add(campoTitulo);

        // Subpanel para el campo de precio.
        JPanel panelPrecio = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelPrecio.add(new JLabel("Precio Máximo:"));
        campoPrecio = new JTextField(10);
        panelPrecio.add(campoPrecio);

        // Botón para añadir el libro.
        JButton botonAñadir = new JButton("Añadir");

        // Añadir los subpaneles y el botón al panel superior.
        panelSuperior.add(panelTitulo);
        panelSuperior.add(panelPrecio);
        panelSuperior.add(botonAñadir);

        // Panel central para las tablas.
        JPanel panelCentral = new JPanel(new GridLayout(2, 1, 5, 5));

        // Modelo y tabla para los libros deseados.
        modeloTablaLibros = new DefaultTableModel(new String[]{"Título", "Precio Máximo"}, 0);
        tablaLibros = new JTable(modeloTablaLibros);
        panelCentral.add(new JScrollPane(tablaLibros), BorderLayout.NORTH);

        // Modelo y tabla para el estado de las subastas.
        modeloTablaSubastas = new DefaultTableModel(new String[]{"ID Subasta", "Título", "Precio Actual", "Ganador"}, 0);
        tablaSubastas = new JTable(modeloTablaSubastas);
        panelCentral.add(new JScrollPane(tablaSubastas), BorderLayout.SOUTH);

        // Añadir componentes a la ventana principal.
        add(panelSuperior, BorderLayout.NORTH);
        add(panelCentral, BorderLayout.CENTER);

        // Acción del botón "Añadir".
        botonAñadir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String titulo = campoTitulo.getText();
                String precioStr = campoPrecio.getText();

                if (titulo.isEmpty() || precioStr.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Debe ingresar título y precio.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    float precio = Float.parseFloat(precioStr);
                    boolean exito = comprador.anadirLibroDeseado(titulo, precio);
                    if (exito) {
                        actualizarLista();
                        campoTitulo.setText("");
                        campoPrecio.setText("");
                    } else {
                        JOptionPane.showMessageDialog(null, "El libro ya está en la lista.", "Error", JOptionPane.WARNING_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "El precio debe ser un número válido.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        setVisible(true); // Hacer visible la ventana.
    }

    // actualiza la lista de libros deseados en la tabla
    public void actualizarLista() {
        modeloTablaLibros.setRowCount(0); // Limpia la tabla.
        HashMap<String, Float> libros = comprador.getLibrosDeseados();
        for (String titulo : libros.keySet()) {
            modeloTablaLibros.addRow(new Object[]{titulo, libros.get(titulo)});
        }
    }

    // actualiza el estado de una subasta en la tabla
    public void actualizarEstadoSubasta(int idSubasta, String tituloLibro, float precioLibro, String ganador) {

        // Buscar la subasta en la tabla y actualizarla.
        boolean encontrada = false;
        for (int i = 0; i < modeloTablaSubastas.getRowCount(); i++) {
            if ((int) modeloTablaSubastas.getValueAt(i, 0) == idSubasta) {
                modeloTablaSubastas.setValueAt(tituloLibro, i, 1);
                modeloTablaSubastas.setValueAt(precioLibro, i, 2);
                modeloTablaSubastas.setValueAt(ganador, i, 3);
                encontrada = true;
                break;
            }
        }
        // Si no está en la tabla, se añade como nueva.
        if (!encontrada) {
            modeloTablaSubastas.addRow(new Object[]{idSubasta, tituloLibro, precioLibro, ganador});
        }
    }

    // actualiza el estado de la tabla tras ganar una subasta
    public void actualizarEstadoEnTabla(int idSubasta, String tituloLibro, float precioGanado, String ganador) {
        actualizarEstadoSubasta(idSubasta, tituloLibro, precioGanado, ganador);

        // Mostrar notificación si el comprador es el ganador
        if (ganador.equals(comprador.getLocalName())) {
            JOptionPane.showMessageDialog(
                    this,
                    "¡Felicidades! Has ganado la subasta del libro: " + tituloLibro + " por " + precioGanado + " euros",
                    "Subasta Ganada",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
}
