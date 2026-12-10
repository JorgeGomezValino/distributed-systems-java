package GUI;

import javax.swing.*;
import java.awt.event.*;

public class VNotificar extends JDialog{
    private JButton okButton;
    private JPanel panel1;
    private JLabel mensajeLabel;
    private String texto;

    public VNotificar(String texto, boolean priority) {
        this.texto = texto;
        createUIComponents();
        setContentPane(panel1);
        setModal(priority);
        getRootPane().setDefaultButton(okButton);
        mensajeLabel.setText(texto);

        okButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                onOK();
            }
        });

        panel1.registerKeyboardAction(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                onOK();
            }
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
    }

    private void onOK(){
        dispose();
    }

    private void createUIComponents() {
    }
}
