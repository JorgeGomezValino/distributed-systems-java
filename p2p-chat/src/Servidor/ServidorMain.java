package Servidor;

import Cliente.InterfazServidor;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;
//Inicia el registro RMI en el puerto 1044 y publica el objeto del servidor con el nombre "ChatServer" para que los clientes puedan encontrarlo.
public class ServidorMain {
    public static void main(String[] args) {
        try {
            InterfazServidor servidor = new ImplementacionServidor();
            Scanner scanner = new Scanner(System.in);
            int p = 1044;
            Registry registry = LocateRegistry.createRegistry(p);
            registry.rebind("ChatServer", servidor);
            System.out.println("Servidor iniciado correctamente, esperando conexiones...");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
