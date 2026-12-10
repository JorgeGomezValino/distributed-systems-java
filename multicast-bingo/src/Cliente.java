import java.io.IOException;
import java.net.*;
import java.util.*;

public class Cliente {
    private static final String MULTICAST_IP = "225.0.0.100";
    private static final int PORT = 6789;
    private final MulticastSocket socket;
    private final InetAddress grupo;
    private final Set<Integer> carton = new TreeSet<>();
    private boolean yaGano = false;

    public Cliente() throws IOException {
        socket = new MulticastSocket(PORT);
        grupo = InetAddress.getByName(MULTICAST_IP);
        socket.joinGroup(grupo);
        generarCarton();
        System.out.println("\nEsperando el inicio del juego...");
    }

    private void generarCarton() {
        Random r = new Random();
        while (carton.size() < 15) {
            carton.add(r.nextInt(90) + 1);
        }
        System.out.println("Cartón generado: " + carton);
    }

    private void enviarBingo() throws IOException {
        String msg = "bingo";
        DatagramPacket paquete = new DatagramPacket(msg.getBytes(), msg.length(), grupo, PORT);
        socket.send(paquete);
    }

    private void revisarNumero(int numero) throws IOException {
        if (carton.remove(numero)) {
            System.out.println("Tachado el número " + numero + ". Números restantes: " + carton);
        }

        if (carton.isEmpty() && !yaGano) {
            yaGano = true;
            System.out.println("\n¡¡¡BINGO!!! Has completado tu cartón.");
            enviarBingo();
        }
    }

    public void escucharPartida() throws IOException {
        byte[] buffer = new byte[128];

        while (true) {
            DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
            socket.receive(paquete);
            String recibido = new String(paquete.getData(), 0, paquete.getLength()).trim();

            if (recibido.equalsIgnoreCase("bingo")) {
                if (!yaGano) {
                    System.out.println("\n[Fin] Otro jugador ha cantado bingo.");
                } else {
                    System.out.println("\n[Fin] Eres el ganador del bingo.");
                }
                break;
            }

            int numero = Integer.parseInt(recibido);
            System.out.println("Número recibido: " + numero);
            revisarNumero(numero);
        }

        socket.leaveGroup(grupo);
        socket.close();
        System.out.println("[Cliente] Conexión finalizada.");
    }

    public static void main(String[] args) {
        try {
            new Cliente().escucharPartida();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
