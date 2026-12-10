package Cliente;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Vector;
//Define las operaciones que la propia interfaz gráfica le pide a su lógica interna
public interface InterfazPrivadaCliente extends Remote{
    String getNombre() throws RemoteException;
    Boolean serAmigo(String usuarioDestino) throws RemoteException; // Funcion para solicitar amistad (gui)
    Boolean recibirSolicitud(String usuarioDestino) throws RemoteException; // Recibir petición desde servidor
    Boolean eliminarAmigo(String usuarioDestino) throws RemoteException;  // Funcion para eliminar usuario de amigos (gui)
    Boolean aceptarSolicitud(String usuarioDestino) throws RemoteException; //gui
    Boolean rechazarSolicitud(String usuarioDestino) throws RemoteException; //gui
    // Funcion que se encarga de actualizar el estado de los amigos que estan conectados las solicitudes y el grupo de amigos. la llama el servidor
    Boolean actualizar(Vector<String> amigos, Vector<InterfazCliente> amigosOnline, Vector<String> requests) throws RemoteException;
}
