    package GUI;

    import javax.swing.*;
    import java.awt.event.*;

    public class VIniciarSesion extends JFrame {
        private JPanel contentPane;
        private JButton buttonIniciarSesion;
        private JButton buttonRegistrarse;
        private JTextField nombreField;
        private JLabel nombreLabel;
        private JLabel passwordLabel;
        private JPasswordField passwordField;
        private fachadaGUI fgui;
        private clienteController cc;

        public VIniciarSesion(fachadaGUI fgui, clienteController cc) {
            this.fgui = fgui;
            this.cc = cc;
            if (contentPane == null) {
                System.out.println("WARNING: GUI Form not loaded, using empty panel");
                setContentPane(new JPanel());
            } else {
                setContentPane(contentPane);
            }

            getRootPane().setDefaultButton(buttonIniciarSesion);

            buttonIniciarSesion.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    inicioDeSesion();
                }
            });

            buttonRegistrarse.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    registro();
                }
            });

            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        }

        private void inicioDeSesion() {
            try {
                String nombre = nombreField.getText();
                String password = new String(passwordField.getPassword());
                fgui.initVPrincipal();
                cc.iniciarSesion(nombre, password);
                fgui.startVPrincipal();

                dispose();
            } catch (Exception e) {
                fgui.notificacion(e.getMessage(), false);
            }
        }

        private void registro() {
            fgui.startVRegister();
            dispose();
        }

        private void createUIComponents() {
        }
    }
