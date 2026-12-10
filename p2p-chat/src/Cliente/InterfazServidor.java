package Cliente;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Vector;
//Define qué métodos puede invocar un cliente en el servidor
public interface InterfazServidor extends Remote {
    //Crea un nuevo usuario en la bd. Si el usuario ya existe, lanza una excepción.
    // Recibe las referencias remotas (cliente y clientepriv) para poder contactar al usuario después.
    Boolean registrarUsuario(InterfazCliente cliente, InterfazPrivadaCliente clientepriv, String nombre, String password) throws RemoteException, Excepcion;

    //Autentica al usuario verificando su contraseña.
    //Si es correcto, guarda las referencias del cliente en la memoria del servidor y notifica a sus amigos conectados.
    Boolean iniciarSesionUsuario(InterfazCliente cliente, InterfazPrivadaCliente clientepriv, String nombre, String password) throws RemoteException, Excepcion;

    //Cierra la sesión del usuario,lo elimina de la lista de conectados y avisa a sus amigos de que se ha ido.
    void desconectar(InterfazCliente cliente) throws RemoteException;
    Vector<String> getUsuariosConectados() throws RemoteException;
    Vector<InterfazCliente> getClientes() throws RemoteException;

    //Procesa una petición de amistad. Si el destino está conectado,
    // el servidor le avisa inmediatamente mediante un callback. Si no, guarda la petición en disco.
    Boolean solicitud(String usuarioOrigen, String usuarioDestino) throws RemoteException, Excepcion;

    //fuerza al servidor a recopilar toda la información actual del usuario (lista de amigos, solicitudes pendientes, amigos online)
    //y enviársela de vuelta invocando el metodo actualizar del cliente.
    Boolean actualizarAmigo(InterfazPrivadaCliente cliente) throws RemoteException, Excepcion;
    Boolean eliminarAmigo(String usuarioOrigen, String usuarioDestino) throws RemoteException, Excepcion;
    Boolean aceptarSolicitud(String usuarioOrigen, String usuarioDestino) throws RemoteException, Excepcion;
    Boolean rechazarSolicitud(String usuarioOrigen, String usuarioDestino) throws RemoteException, Excepcion;
    Boolean cambiarPassword(InterfazPrivadaCliente clientepriv, String oldPassw, String newPassw) throws RemoteException, Excepcion;
}
