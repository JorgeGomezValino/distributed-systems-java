package usc.etse;

import usc.etse.analizador.ImplementacionAnalizadorTexto;
import usc.etse.calculadora.ImplementacionCalculadora;
import javax.xml.ws.Endpoint;
import java.util.Scanner;

public class Servidor {

    public static void main(String[] args) {
        System.out.println("\nServidor iniciado\n");
        //ip y puerto se pide manualmente
        String IP_calculadora = obtenerEntrada("IP para el servidor de la calculadora: ");
        String puertoCalculadora = obtenerEntrada("Puerto de la calculadora: ");
        String IP_analizador = obtenerEntrada("IP para el servidor del analizador de texto: ");
        String puertoAnalizador = obtenerEntrada("Puerto del analizador de texto: ");
        System.out.println("\n");
        publicarServicio(new ImplementacionCalculadora(), IP_calculadora, puertoCalculadora, "calculadora");
        publicarServicio(new ImplementacionAnalizadorTexto(), IP_analizador, puertoAnalizador, "analizador");
    }

    private static String obtenerEntrada(String respuesta) {
        Scanner scanner = new Scanner(System.in);
        System.out.print(respuesta);
        return scanner.nextLine();
    }

    private static void publicarServicio(Object implementacion, String IP, String puerto, String servicio) {
        String direccion = "http://" + IP + ":" + puerto + "/" + servicio;
        Endpoint.publish(direccion, implementacion);
        System.out.println("Servicio " + servicio + " publicado");
    }
}