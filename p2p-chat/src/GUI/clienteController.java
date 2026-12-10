package GUI;
import Cliente.*;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import static java.rmi.server.UnicastRemoteObject.unexportObject;


public class clienteController {
    private ImplementacionCliente cliente;
    private ImplementacionPrivadaCliente clientePrivado;
    private String nombre;
    private String password;
    private InterfazServidor servidor;
    private final String puerto = "1044";
    private final String direccion = "localhost";
    private VPrincipal vprincipal;

    //devuelve nombre del usuario local
    public String getNombre(){
        return nombre;
    }

    //conecta cliente con servidor rmi
    private void setServidor() throws Excepcion {
        try{
            Registry registry = LocateRegistry.getRegistry(direccion, Integer.parseInt(puerto));
            servidor = (InterfazServidor) registry.lookup("ChatServer");
        }catch (Exception e){
            throw new Excepcion(e.getMessage());
        }
    }

    //registrar es similar a iniciar sesion pero llama a registrarUsuario para crear la cuenta
    public void registrarse(String nombre, String password) throws Excepcion {
        try {
            this.nombre = nombre;
            setServidor();
            //Creamos otra vez cliente y cliente privado
            cliente = new ImplementacionCliente(nombre, this);
            clientePrivado = new ImplementacionPrivadaCliente(nombre, this);

            //Asignamos referencia a servidor remoto
            cliente.getServidor(servidor);
            clientePrivado.setServidor(servidor);

            servidor.registrarUsuario(cliente, clientePrivado, nombre, password);

            //Sincronización
            servidor.actualizarAmigo(clientePrivado);

        } catch (Exception e) {
            throw new Excepcion(e.getMessage());
        }

    }

    public void iniciarSesion(String nombre, String password) throws Excepcion {
        try {
            this.nombre = nombre;
            setServidor();
            //Creamos de cliente visible y cliente privado para mensajes internos
            cliente = new ImplementacionCliente(nombre, this);
            clientePrivado = new ImplementacionPrivadaCliente(nombre, this);

            //Asignación de referencia a servidor remoto
            cliente.getServidor(servidor);
            clientePrivado.setServidor(servidor);

            //Se inicia sesión en servidor
            boolean res = servidor.iniciarSesionUsuario(cliente, clientePrivado, nombre, password);
            if(!res) return;

            //Sincronización
            servidor.actualizarAmigo(clientePrivado);
        }catch (Exception e){
            throw new Excepcion(e.getMessage());
        }
    }


    // Envía un mensaje directamente al cliente remoto (usuario) usando el cliente privado.
    public void envMensaje(String usuario, String mensaje) throws Excepcion {
        try {
            clientePrivado.enviarMensaje(usuario, mensaje);
        } catch (Exception e) {
            throw new Excepcion(e.getMessage());
        }

    }

    public void serAmigo(String usuario) throws Excepcion {
        try {
            clientePrivado.serAmigo(usuario);
        } catch (Exception e) {
            throw new Excepcion(e.getMessage());
        }
    }

    public void eliminarAmigo(String usuario) throws Excepcion {
        try {
            clientePrivado.eliminarAmigo(usuario);
        } catch (Exception e) {
            throw new Excepcion(e.getMessage());
        }
    }

    public void aceptarSolicitud(String usuario) throws Excepcion {
        try {
            clientePrivado.aceptarSolicitud(usuario);
        } catch (Exception e) {
            throw new Excepcion(e.getMessage());
        }
    }

    public void rechazar(String usuario) throws Excepcion {
        try {
            clientePrivado.rechazarSolicitud(usuario);
        } catch (Exception e) {
            throw new Excepcion(e.getMessage());
        }
    }

    public void cambiarPassw(String oldpassw, String newpassw) throws Excepcion {
        try {
            clientePrivado.cambiarPassw(oldpassw, newpassw);
        } catch (Exception e) {
            throw new Excepcion(e.getMessage());
        }
    }

    public void exit() throws Excepcion {
        try {
            servidor.desconectar(cliente);  // Desconxion del servidor
            unexportObject(cliente, true);
            unexportObject(clientePrivado, true);
        } catch (Exception e) {
            throw new Excepcion(e.getMessage());
        }
    }
    public void updateGUI(){
        vprincipal.actualizar(clientePrivado.getAmigos(), clientePrivado.getSolicitudes(), clientePrivado.getAmigosOnline());}

    public void setVPrincipal(VPrincipal vp){
        this.vprincipal = vp;
    }

    public void actualizarMensajes(String emisor, String mensaje){
        vprincipal.recibirMensaje(emisor, mensaje);
    }
}
