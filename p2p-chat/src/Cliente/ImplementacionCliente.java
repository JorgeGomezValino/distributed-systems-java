package Cliente;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Vector;
import GUI.clienteController;
//el objeto que el servidor guarda en su lista para poder avisar.
//obj que se pasa al servidor y a los amigos. Cuando alguien te envía un chat, llama al metodo recibirMensaje de esta clase
public class ImplementacionCliente extends UnicastRemoteObject implements InterfazCliente {
    private final String nombre;
    private InterfazServidor servidor; // Referencia al servidor
    private Vector<InterfazCliente> usuariosOnline;
    private clienteController clienteContr;

    // Constructor
    public ImplementacionCliente(String nombre, clienteController clienteContr) throws RemoteException {
        super();
        this.nombre = nombre;
        this.clienteContr = clienteContr;
        usuariosOnline = new Vector<InterfazCliente>();
    }

    public void getServidor(InterfazServidor servidor) {
        this.servidor = servidor;
    }

    @Override
    public String getNombre() throws RemoteException {
        return nombre;
    }


    @Override
    public void notificarConexion(String nombre) throws RemoteException {
        System.out.println("Cliente nuevo conectado: " + nombre);
    }

    @Override
    public void notificarDesconexion(String nombre) throws RemoteException {
        System.out.println("Cliente desconectado: " + nombre);
    }

    @Override
    public void recibirMensaje(String usuario, String mensaje) throws RemoteException {
        System.out.println("Mensaje de " + usuario + ": " + mensaje);
        clienteContr.actualizarMensajes(usuario, mensaje);
    }


}
