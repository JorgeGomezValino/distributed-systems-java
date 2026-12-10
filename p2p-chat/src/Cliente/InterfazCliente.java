package Cliente;

import java.rmi.Remote;
import java.rmi.RemoteException;
//métodos que otros (el servidor u otros clientes) pueden invocar en el
public interface InterfazCliente extends Remote {
    String getNombre() throws RemoteException;
    void notificarConexion(String nombre) throws RemoteException;
    void notificarDesconexion(String nombre) throws RemoteException;

    //Cuando un amigo te escribe, su programa invoca directamente este metodo en tu ordenador.
    //se recibe el texto para mostrarlo en la GUI sin pasar por el servidor.
    void recibirMensaje(String usuario, String mensaje) throws RemoteException;
}
