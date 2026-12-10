package Cliente;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Vector;
import GUI.clienteController;
//obj que maneja las acciones proactivas
//Esta clase tiene la lista de amigos conectados (stubs).
// al enviar un mensaje esta clase busca al amigo en su lista y contacta directamente con él. También gestiona tus contraseñas y solicitudes.
public class ImplementacionPrivadaCliente extends UnicastRemoteObject implements InterfazPrivadaCliente {
    private final String nombre;
    private InterfazServidor servidor;
    private Vector<String> solicitudes = new Vector<String>();
    private Vector<String> amigos = new Vector<String>();
    private Vector<InterfazCliente> amigosOnline = new Vector<InterfazCliente>();
    private Vector<String> usuariosOnline = new Vector<String>();
    private clienteController clientecontr;

    public ImplementacionPrivadaCliente(String nombre, clienteController clientecontr) throws RemoteException{
        super();
        this.nombre = nombre;
        this.clientecontr = clientecontr;
    }

    public void setServidor(InterfazServidor servidor) {
        this.servidor = servidor;
    }

    @Override
    public String getNombre(){
        return nombre;
    }


    public Vector<String> getAmigosOnline() {
        Vector<String> of = new Vector<>();
        for (int i = 0; i < amigos.size(); i++) {
            if(usuariosOnline.contains(amigos.get(i)))
                of.add(amigos.get(i));
        }
        return of;
    }

    public Vector<String> getAmigos() {
        return amigos;
    }


    public Vector<String> getSolicitudes(){
        return solicitudes;
    }

    @Override
    public Boolean serAmigo(String usuarioDestino) throws RemoteException{
        try{
            servidor.solicitud(nombre, usuarioDestino);
            System.out.println("Solicitud enviada a " + usuarioDestino);
            return true;
        } catch (Excepcion e) {
            System.out.println(e.getMessage());
            return false;
        }

    }

    @Override
    public Boolean eliminarAmigo(String usuarioDestino) throws RemoteException{
        try{
            servidor.eliminarAmigo(nombre, usuarioDestino);
            System.out.println(""+usuarioDestino+" eliminado de amigos");
            return true;
        } catch (Excepcion e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    @Override
    public Boolean aceptarSolicitud(String usuarioDestino) throws RemoteException{
        try{
            servidor.aceptarSolicitud(usuarioDestino, nombre);
            System.out.println(nombre +" y "+usuarioDestino+" sois amigos");
            return true;
        } catch (Excepcion e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    @Override
    public Boolean rechazarSolicitud(String usuarioDestino) throws RemoteException{
        try{
            servidor.rechazarSolicitud(usuarioDestino, nombre);
            return true;
        } catch (Excepcion e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    @Override
    public Boolean recibirSolicitud(String usuarioDestino) throws RemoteException{
        solicitudes.add(usuarioDestino);
        System.out.println("Nueva solicitud de amistad recibida de "+usuarioDestino);
        return true;
    }

    //actualizar llama a amigosOnline --> contiene nombres de objetos InterfazCliente que son referencias remotas directas a la maquina del amigo
    @Override
    public Boolean actualizar(Vector<String> amigos, Vector<InterfazCliente> amigosOnline, Vector<String> solicitudes) throws RemoteException{
        this.amigos.clear();
        this.amigos = amigos;
        this.solicitudes.clear();
        this.solicitudes = solicitudes;
        this.amigosOnline.clear();
        this.amigosOnline = amigosOnline;
        usuariosOnline.clear();
        usuariosOnline = servidor.getUsuariosConectados();
        clientecontr.updateGUI();
        return true;
    }

    //P2P
    public void enviarMensaje(String usuarioDestino, String mensaje) throws Excepcion {
        try {
            // Buscar destinatario por nombre de usuario
            if(!usuariosOnline.contains(usuarioDestino)){
                throw new Excepcion("Usuario " + usuarioDestino + " no está en conectado");
            }
            if(!amigos.contains(usuarioDestino)){
                throw new Excepcion("Usuario " + usuarioDestino + " no es tu amigo");
            }
            for (int i = 0; i < amigosOnline.size(); i++) {
                InterfazCliente c = amigosOnline.get(i);
                if (c.getNombre().equals(usuarioDestino)) {
                    c.recibirMensaje(nombre, mensaje);//llamada directa
                    System.out.println("Mensaje enviado a " + usuarioDestino);
                    return;
                }
            }

        } catch (Exception e) {
            throw new Excepcion("Error enviando mensaje: " + e.getMessage());
        }
    }

    public Boolean cambiarPassw(String oldpassw, String newpassw) throws RemoteException, Excepcion {
        try{
            servidor.cambiarPassword(this, oldpassw, newpassw);
            return true;
        } catch (Excepcion e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

}
