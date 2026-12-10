package GUI;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.Arrays;

public class VRegistrarse extends JFrame {
    private JTextField nombreField;
    private JButton buttonRegistrarse;
    private JPanel contentPane;
    private JPasswordField passwField;
    private JPasswordField repetirField;
    private JLabel nombreLabel;
    private JLabel passwLabel;
    private JLabel repetirLabel;
    private fachadaGUI fgui;
    private clienteController cc;

    public VRegistrarse(fachadaGUI fgui, clienteController cc) {
        this.fgui = fgui;
        this.cc = cc;
        setContentPane(contentPane);
        getRootPane().setDefaultButton(buttonRegistrarse);

        buttonRegistrarse.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                registro();
            }
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        contentPane.registerKeyboardAction(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                onExit();
            }
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
    }

    private void registro() {
        try{
            String nombre = nombreField.getText();
            String passw;

            if(!Arrays.equals(passwField.getPassword(), repetirField.getPassword())){
                fgui.notificacion("Las contraseñas son diferentes",true);
                return;
            }
            passw = new String(passwField.getPassword());

            fgui.initVPrincipal();

            cc.registrarse(nombre, passw);

            fgui.startVPrincipal();
            dispose();
        }catch (Exception e){
            fgui.notificacion(e.getMessage(), false);
        }
    }

    private void onExit(){
        dispose();
    }

}
