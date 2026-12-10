package Servidor;

import Cliente.InterfazCliente;
import Cliente.InterfazPrivadaCliente;
import Cliente.InterfazServidor;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
//Objeto Remoto principal.
//contiene la logica de registrar usuarios, iniciar sesión, gestionar solicitudes de amistad
// guardar las referencias (callbacks) de los clientes conectados para poder avisarles cuando ocurren eventos.
public class ImplementacionServidor extends UnicastRemoteObject implements InterfazServidor {
    private final Vector<InterfazCliente> clientes = new Vector<InterfazCliente>();
    private final Map clientesPrivado = Collections.synchronizedMap(new HashMap<String, InterfazPrivadaCliente>());
    private final Vector<Solicitud> solicitudesPendientes = new Vector<Solicitud>();
    private final Vector<String> nombres = new Vector<>();
    private final fachadaBD fbd = new fachadaBD();

    public ImplementacionServidor() throws RemoteException {
    }

    @Override
    public synchronized Boolean registrarUsuario(InterfazCliente cliente, InterfazPrivadaCliente clientepriv, String nombre, String password) throws RemoteException, Excepcion {
        try {
            if (fbd.getUsuario(nombre) != null) {
                throw new Excepcion("Usuario existente");
            }

            clientes.add(cliente);
            nombres.add(nombre);
            synchronized (clientesPrivado) {
                clientesPrivado.put(nombre, clientepriv);
            }

            fbd.nuevoUsuario(nombre, password);

            synchronized (clientesPrivado){
                for(Object cpriv: clientesPrivado.values()){
                    actualizarAmigo((InterfazPrivadaCliente) cpriv);
                }
            }

            System.out.println(nombre + " se ha conectado.");

            return true;

        } catch (FileNotFoundException e) {
            throw new Excepcion("Error accediendo a la base de datos");
        } catch (IOException e) {
            throw new Excepcion(e.getMessage());
        }
    }

    @Override
    public synchronized Boolean iniciarSesionUsuario(InterfazCliente cliente, InterfazPrivadaCliente clientepriv, String nombre, String password) throws RemoteException, Excepcion {
        if (nombres.contains(nombre)) {
            throw new Excepcion("El usuario " + nombre + " ya tiene una sesión abierta");
        }

        try {
            String realpassw = fbd.getUsuario(nombre).get(1);
            if (realpassw == null) {
                throw new Excepcion("El usuario no existe");
            }

            if (!realpassw.equals(password)) {
                throw new Excepcion("Contraseña incorrecta");
            }

            clientes.add(cliente);
            nombres.add(nombre);
            synchronized (clientesPrivado) {
                clientesPrivado.put(nombre, clientepriv);
            }

            // Notificar a los amigos del cliente
            for (int i = 0; i < clientes.size(); i++) {
                InterfazCliente c = clientes.get(i);
                Vector<String> amigos = fbd.getAmigos(nombre);
                if (!c.equals(cliente) && amigos.contains(c.getNombre())) {
                    c.notificarConexion(nombre);
                }
            }

            Vector<String> amigos = fbd.getAmigos(nombre);
            Vector<InterfazPrivadaCliente> amigosC = new Vector<InterfazPrivadaCliente>();
            synchronized (clientesPrivado){
                for(Object cpriv : clientesPrivado.keySet()){
                    if(amigos.contains(cpriv)){
                        amigosC.add((InterfazPrivadaCliente) clientesPrivado.get(cpriv));//
                    }
                }
            }
            for (int i = 0; i < amigosC.size(); i++) {
                actualizarAmigo((InterfazPrivadaCliente) amigosC.get(i));
            }


            for (int i = 0; i < nombres.size(); i++) {

            }

            System.out.println(nombre + " se ha conectado.");
            return true;

        } catch (FileNotFoundException e) {
            throw new Excepcion("Error al acceder a la base de datos");
        }

    }

    @Override
    public Vector<String> getUsuariosConectados() throws RemoteException {
        return new Vector<>(nombres);
    }


    @Override
    public Vector<InterfazCliente> getClientes() throws RemoteException {
        return new Vector<InterfazCliente>(clientes);
    }

    @Override
    public synchronized void desconectar(InterfazCliente cliente) throws RemoteException {
        int index = clientes.indexOf(cliente);
        if (index != -1) {
            String nombre = nombres.get(index);
            clientes.remove(index);
            nombres.remove(index);
            clientesPrivado.remove(cliente.getNombre());

            // Notificar a los demás clientes
            for (InterfazCliente c : clientes) {
                c.notificarDesconexion(nombre);
            }
            synchronized (clientesPrivado){
                for(Object cpriv: clientesPrivado.values()){
                    actualizarAmigo((InterfazPrivadaCliente) cpriv);
                }
            }
            System.out.println(nombre + " se ha desconectado.");
        }
    }



    @Override
    public Boolean solicitud(String usuarioOrigen, String usuarioDestino) throws RemoteException, Excepcion {
        boolean exists = false;

        try {
            if (nombres.contains(usuarioDestino)) {
                synchronized (clientesPrivado) {
                    ((InterfazPrivadaCliente) clientesPrivado.get(usuarioDestino)).recibirSolicitud(usuarioOrigen);
                }
                System.out.println("Solicitud de amistad de " + usuarioOrigen + " a " + usuarioDestino + " enviada");
                solicitudesPendientes.add(new Solicitud(usuarioOrigen, usuarioDestino));
                fbd.nuevaSolicitud(usuarioOrigen, usuarioDestino);
                InterfazPrivadaCliente clientePriv;
                synchronized (clientesPrivado){
                    clientePriv = (InterfazPrivadaCliente) clientesPrivado.get(usuarioDestino);
                }
                actualizarAmigo(clientePriv);
                return true;
            }

            exists = fbd.getUsuario(usuarioDestino) != null;

            if (!exists) {
                throw new Excepcion("El usuario de la solicitud no existe");
            }

            fbd.nuevaSolicitud(usuarioOrigen, usuarioDestino);
            System.out.println("Solicitud de amistad de " + usuarioOrigen + " a " + usuarioDestino + " enviada correctamente");
            return true;
        } catch (FileNotFoundException e) {
            throw new Excepcion("Error accediendo a la base de datos");
        } catch (IOException e) {
            throw new Excepcion("Error almacenando la solicitud en base de datos");
        }

    }

    //Solo envía los stubs (InterfazCliente) de usuarios que están en su lista de amigos y están online.
    @Override
    public Boolean actualizarAmigo(InterfazPrivadaCliente cliente) throws RemoteException, Excepcion {
        try {
            String realpassw = fbd.getUsuario(cliente.getNombre()).get(1);
            if (realpassw == null) {
                throw new Excepcion("Usuario no registrado");
            }

            Vector<String> amigos = fbd.getAmigos(cliente.getNombre());
            Vector<String> solicitudes = fbd.getSolicitudes(cliente.getNombre());
            Vector<InterfazCliente> amigosOnline = new Vector<InterfazCliente>();
            for (int i = 0; i < clientes.size(); i++) {
                if(amigos.contains(clientes.get(i).getNombre()))
                    amigosOnline.add(clientes.get(i));
            }
            cliente.actualizar(amigos,amigosOnline, solicitudes);

            return true;

        } catch (FileNotFoundException e) {
            throw new Excepcion("Error al acceder a la base de datos");
        } catch (RemoteException r) {
            throw new Excepcion("Error al acceder al cliente privado");
        }
    }

    public Boolean aceptarSolicitud(String usuarioOrigen, String usuarioDestino) throws RemoteException, Excepcion {
        try {
            Solicitud solicitud = new Solicitud(usuarioOrigen, usuarioDestino);
            boolean exists = false;
            if (solicitudesPendientes.contains(solicitud)) {
                solicitudesPendientes.remove(solicitud);
                exists = true;
            }

            if(fbd.getSolicitudes(usuarioDestino).contains(usuarioOrigen)) {
                fbd.eliminarSolicitud(usuarioOrigen, usuarioDestino);
                exists = true;
            }
            if(exists){
                fbd.nuevaAmistad(usuarioOrigen, usuarioDestino);
                synchronized (clientesPrivado) {
                    if(clientesPrivado.containsKey(usuarioDestino)){
                        actualizarAmigo((InterfazPrivadaCliente) clientesPrivado.get(usuarioDestino));
                    }
                    if(clientesPrivado.containsKey(usuarioOrigen)){
                        actualizarAmigo((InterfazPrivadaCliente) clientesPrivado.get(usuarioOrigen));
                    }
                }
                System.out.println("Amistad establecida entre " + usuarioOrigen + " y " + usuarioDestino);
                return true;
            }else{
                    throw new Excepcion("No existe una petición del usuario " + usuarioOrigen);
            }

        } catch (IOException e) {
            throw new Excepcion(e.getMessage());
        }
    }

    public Boolean rechazarSolicitud(String usuarioOrigen, String usuarioDestino) throws RemoteException, Excepcion {
        try {
            Solicitud solicitud = new Solicitud(usuarioOrigen, usuarioDestino);
            boolean exists = false;
            if (solicitudesPendientes.contains(solicitud)) {
                solicitudesPendientes.remove(solicitud);
                exists = true;
            }
            if(fbd.getSolicitudes(usuarioDestino).contains(usuarioOrigen)) {
                fbd.eliminarSolicitud(usuarioOrigen, usuarioDestino);
                exists = true;
            }
            if(exists){
                synchronized (clientesPrivado) {
                    if(clientesPrivado.containsKey(usuarioDestino)){
                        actualizarAmigo((InterfazPrivadaCliente) clientesPrivado.get(usuarioDestino));
                    }
                }
                System.out.println("Solicitud de " + usuarioOrigen + " a " + usuarioDestino +" rechazada");
                return true;
            }else{
                throw new Excepcion("No existe una petición del usuario " + usuarioOrigen);
            }

        } catch (IOException e) {
            throw new Excepcion(e.getMessage());
        }
    }

    public Boolean cambiarPassword(InterfazPrivadaCliente clientepriv, String oldPassw, String newPassw) throws RemoteException, Excepcion {
        try {
            String pass = fbd.getUsuario(clientepriv.getNombre()).get(1);
            if (pass == null) {
                throw new Excepcion("El usuario no existe");
            }

            if (!pass.equals(oldPassw)) {
                throw new Excepcion("Contraseña incorrecta");
            }

            fbd.cambiarPassw(clientepriv.getNombre(), oldPassw, newPassw);
            return true;

        } catch (FileNotFoundException e) {
            throw new Excepcion("Error accediendo a la base de datos");
        } catch (IOException e) {
            throw new Excepcion("Error accediendo a la base de datos");
        }
    }

    @Override
    public Boolean eliminarAmigo(String usuarioOrigen, String usuarioDestino) throws RemoteException, Excepcion {
        boolean exists = false;

        try {
            exists = fbd.getUsuario(usuarioDestino) != null;

            if (!exists) {
                throw new Excepcion("El usuario al que se manda la solicitud no existe");
            }

            fbd.eliminarAmistad(usuarioOrigen, usuarioDestino);

            InterfazPrivadaCliente destino;
            InterfazPrivadaCliente origen;

            synchronized (clientesPrivado) {
                destino = ((InterfazPrivadaCliente) clientesPrivado.get(usuarioDestino));
                origen = ((InterfazPrivadaCliente) clientesPrivado.get(usuarioOrigen));
            }
            if (nombres.contains(usuarioDestino)) {
                actualizarAmigo(destino);
            }
            actualizarAmigo(origen);

            System.out.println("Amistad entre " + usuarioOrigen + " y " + usuarioDestino + " eliminada");
            return true;
        } catch (FileNotFoundException e) {
            throw new Excepcion("Error al acceder a la base de datos");
        } catch (IOException e) {
            throw new Excepcion("Error al almacenar solicitud en base de datos");
        }
    }


}


