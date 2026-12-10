package GUI;

import Cliente.Excepcion;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class VPrincipal extends JFrame {
    private JLabel chatAmigoLabel;
    private JTextField chatField;
    private JList chat;
    private JButton enviarMensajeButton;
    private JScrollPane chatScrollPane;
    private JButton eliminarButton;
    private JLabel TuLabel;
    private JLabel cambiarpasswLabel;
    private JPanel contentPane;
    private JTabbedPane tabbedPane;
    private JPanel Home;
    private JPanel solicitudesAmistad;
    private JPanel Settings;
    private JScrollPane amigosScrollPane;
    private JPasswordField passwField;
    private JPasswordField repetirpasswField;
    private JPasswordField nuevapasswField;
    private JLabel passwLabel;
    private JLabel repetirLabel;
    private JLabel nuevapasswLabel;
    private JButton confirmarButton;
    private JList amigosList;
    private JList solicitudesList;
    private JScrollPane solicitudesScrollPane;
    private JButton rechazarSolicitudButton;
    private JButton aceptarSolicitudButton;
    private JLabel SolicitudesLabel;
    private JLabel añadirAmigoLabel;
    private JTextField añadirAmigoField;
    private JButton añadirAmigoButton;
    private fachadaGUI fgui;
    private clienteController cc;
    private Vector<String> amigos = new Vector<>();
    private Vector<String> solicitudes = new Vector<>();
    private Vector<String> amigosConectados = new Vector<>();
    private Map<String, Chat> chats = Collections.synchronizedMap(new HashMap<>());
    private int numAmigos = 0;
    private int numAmigosConectados = 0;
    private int numSolicitudes = 0;
    private boolean start = false;


    public VPrincipal(fachadaGUI fgui, clienteController cc) {
        this.fgui = fgui;
        this.cc = cc;
        setContentPane(contentPane);
        cc.setVPrincipal(this);
        amigosList.setListData(amigos);

        solicitudesList.setListData(solicitudes);


        chat.setCellRenderer(new ListCellRenderer<Mensaje>() {

            private final JLabel label = new JLabel();

            @Override
            public Component getListCellRendererComponent(
                    JList<? extends Mensaje> list,
                    Mensaje value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
                    ) {

                label.setText(value.getMsg());

                if (value.getMiembro() == 1) {
                    label.setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    label.setHorizontalAlignment(SwingConstants.LEFT);
                }

                if (isSelected) {
                    label.setBackground(list.getSelectionBackground());
                    label.setForeground(list.getSelectionForeground());
                } else {
                    label.setBackground(list.getBackground());
                    label.setForeground(list.getForeground());
                }

                label.setOpaque(true);
                return label;
            }
        });

        amigosList.setCellRenderer(new ListCellRenderer<String>() {

            private final JLabel label = new JLabel();

            @Override
            public Component getListCellRendererComponent(
                    JList<? extends String> list,
                    String value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
            ) {

                label.setText(value);

                if (amigosConectados.contains(value)) {
                    label.setForeground(Color.GREEN);
                } else {
                    label.setForeground(Color.GRAY);
                }

                if (isSelected) {
                    label.setBackground(list.getSelectionBackground());
                } else {
                    label.setBackground(list.getBackground());
                }

                label.setOpaque(true);
                return label;
            }
        });

        aceptarSolicitudButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                AceptarSolicitud();
            }

        });

        rechazarSolicitudButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                RechazarSolicitud();
            }
        });

        añadirAmigoButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                EnviarSolicitud();
            }
        });

        enviarMensajeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                EnviarMensaje();
            }
        });

        eliminarButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                EliminarAmigo();
            }
        });

        confirmarButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                CambiarPassw();
            }
        });

        amigosList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                amigosListClicked();
            }
        });

        solicitudesList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                solicitudesListClicked();
            }
        });


        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                onExit();
            }
        });

        contentPane.registerKeyboardAction(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                onExit();
            }
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        contentPane.addComponentListener(new ComponentAdapter() {
        });
    }


    private void onExit(){
        try {
            cc.exit();
        } catch (Excepcion e) {
            fgui.notificacion(e.getMessage(), true);
        }
        dispose();
    }

    // //////////////////Funciones ventana de Solicitudes///////////////////////////////

    private void AceptarSolicitud(){
        try {
            String usuario = (String) solicitudesList.getSelectedValue();
            cc.aceptarSolicitud(usuario);
            SolicitudesLabel.setText("");
            aceptarSolicitudButton.setEnabled(false);
            rechazarSolicitudButton.setEnabled(false);
        } catch (Excepcion e) {
            fgui.notificacion(e.getMessage(), true);
        }
    }

    private void RechazarSolicitud(){
        try {
            String usuario = (String) solicitudesList.getSelectedValue();
            cc.rechazar(usuario);
            SolicitudesLabel.setText("");
            aceptarSolicitudButton.setEnabled(false);
            rechazarSolicitudButton.setEnabled(false);
        } catch (Excepcion e) {
            fgui.notificacion(e.getMessage(), true);
        }
    }

    private void EnviarSolicitud(){
        try {
            String usuario = añadirAmigoField.getText();
            cc.serAmigo(usuario);
            añadirAmigoField.setText("");
        } catch (Excepcion e) {
            fgui.notificacion(e.getMessage(), true);
        }
    }

    private void solicitudesListClicked(){
        if(( solicitudesList.getSelectedValue()) == null){
            SolicitudesLabel.setText("");
            aceptarSolicitudButton.setEnabled(false);
            rechazarSolicitudButton.setEnabled(false);
        }else{
            String mensajeSolicitud = "Solicitud nueva del usuario "+ solicitudesList.getSelectedValue();
            SolicitudesLabel.setText(mensajeSolicitud);
            aceptarSolicitudButton.setEnabled(true);
            rechazarSolicitudButton.setEnabled(true);
        }
    }

    // ///////////////////Funciones ventana de home///////////////////////////////


    public void EnviarMensaje(){
        try{
            if(!amigosConectados.contains(amigosList.getSelectedValue())) return;

            if(!chatField.getText().isBlank() && amigosList.getSelectedValue() != null){
                String mensaje = chatField.getText();
                Chat convo;
                synchronized (chats){
                    convo = chats.get(amigosList.getSelectedValue());
                }
                convo.addMensaje(cc.getNombre(), mensaje);
                cc.envMensaje((String) amigosList.getSelectedValue(), mensaje);
                chatField.setText("");

                Object[] mensajes;
                mensajes = convo.getMensajes().toArray();
                chat.setListData(mensajes);
            }
        } catch (Exception e) {
            fgui.notificacion(e.getMessage(), true);
        }
    }

    public void recibirMensaje(String emisor, String msg){
        if(amigosConectados.contains(emisor)){
            chats.get(emisor).addMensaje(emisor, msg);
            Object[] mensajes;
            if((amigosList.getSelectedValue() != null) && amigosList.getSelectedValue().equals(emisor)){
                synchronized (chats){
                    mensajes = chats.get(emisor).getMensajes().toArray();
                }
                chat.setListData(mensajes);
            }
        }
    }

    public void EliminarAmigo(){
        try{
            if(amigosList.getSelectedValue() != null){
                cc.eliminarAmigo((String) amigosList.getSelectedValue());
                amigosList.setListData(amigos);
            }
        } catch (Exception e) {
            fgui.notificacion(e.getMessage(), true);
        }
    }


    private void amigosListClicked(){
        Object[] mensajes;
        String selected = (String) amigosList.getSelectedValue();
        if(selected == null){
            eliminarButton.setEnabled(false);
            enviarMensajeButton.setEnabled(false);
            chatAmigoLabel.setText("");
            TuLabel.setText("");
            chat.updateUI();
            return;
        }
        if(!amigosConectados.contains(selected)){
            eliminarButton.setEnabled(true);
            enviarMensajeButton.setEnabled(false);
            chatAmigoLabel.setText(selected+" (offline)");
            TuLabel.setText("Tú");
            chat.setListData(new Mensaje[0]);
            chat.updateUI();
            return;
        }
        eliminarButton.setEnabled(true);
        enviarMensajeButton.setEnabled(true);
        chatAmigoLabel.setText(selected);
        TuLabel.setText("Tú");

        Chat convo;
        synchronized (chats){
            convo = chats.get(amigosList.getSelectedValue());
        }
        mensajes = convo.getMensajes().toArray();
        chat.setListData(mensajes);

        chat.updateUI();
    }

    // ///////////////////Funciones ventana de ajustes///////////////////////////////

    public void CambiarPassw(){
        String newpassw = new String(nuevapasswField.getPassword());
        if(newpassw.isBlank()) return;
        try{
            if(!Arrays.equals(passwField.getPassword(), repetirpasswField.getPassword())){
                fgui.notificacion("Las contraseñas no coinciden", true);
                nuevapasswField.setText("");
                return;
            }

            if(newpassw.contains(" ")){
                fgui.notificacion("La nueva contraseña no puede contener espacios", true);
                nuevapasswField.setText("");
                return;
            }

            String oldpassw = new String(passwField.getPassword());
            cc.cambiarPassw(oldpassw, newpassw);
            fgui.notificacion("Contraseña actualizada con éxito", true);

        } catch (Exception e) {
            fgui.notificacion(e.getMessage(), true);
        }
    }

    public void actualizar(Vector<String> amigos, Vector<String> solicitudes, Vector<String> amigosConectados){
        this.amigos = amigos;
        this.solicitudes = solicitudes;
        this.amigosConectados = amigosConectados;
        solicitudesList.setListData(solicitudes);
        amigosList.setListData(amigos);
        if((amigos.size() > numAmigos) && start){
            fgui.notificacion("Nuevo amigo añadido", false);
        }
        if(amigosConectados.size() > numAmigosConectados){
            fgui.notificacion("Nuevos usuarios en línea", false);
        }

        synchronized (chats){
            for (int i = 0; i < amigosConectados.size(); i++) {
                if(!chats.containsKey( amigosConectados.get(i) )){
                    chats.put(amigosConectados.get(i), new Chat(cc.getNombre(), amigosConectados.get(i)));
                }
            }
            for(Object convo : chats.keySet()){
                if(!amigosConectados.contains((String) convo)){
                    chats.remove(convo);
                }
            }
        }


        if(solicitudes.size() > numSolicitudes){
            fgui.notificacion("Hay nuevas peticiones de amistad pendientes", false);
        }
        numAmigos = amigos.size();
        numAmigosConectados = amigosConectados.size();
        numSolicitudes = solicitudes.size();
        if(!start) start = true;

    }

    private void createUIComponents() {
    }
}
