package GUI;

public class fachadaGUI {
    private clienteController clientecontr;
    private VPrincipal vprincipal;

    public static void main(String args[]) {
        clienteController clienteController = new clienteController();
        fachadaGUI fgui = new fachadaGUI(clienteController);
        VIniciarSesion vl = new VIniciarSesion(fgui, clienteController);
        vl.pack();
        vl.setVisible(true);
        vl.setLocationRelativeTo(null);
    }

    public void startVPrincipal(){
        vprincipal.setName(clientecontr.getNombre());
        vprincipal.setTitle(clientecontr.getNombre());
        vprincipal.setVisible(true);
    }


    public void initVPrincipal(){
        vprincipal = new VPrincipal(this, clientecontr);
        vprincipal.pack();
        vprincipal.setLocationRelativeTo(null);
        vprincipal.setSize(600, 500);
    }


    public void startVRegister(){
        VRegistrarse vregistr = new VRegistrarse(this, clientecontr);
        vregistr.pack();
        vregistr.setLocationRelativeTo(null);
        vregistr.setVisible(true);
    }

    public void notificacion(String notif, boolean priority){
        VNotificar vnotif = new VNotificar(notif, priority);
        vnotif.pack();
        vnotif.setLocationRelativeTo(null);
        vnotif.setVisible(true);
    }

    public fachadaGUI(clienteController clientecontr) {
        this.clientecontr = clientecontr;
    }



}
