import java.io.IOException;
import java.net.*;
import java.util.*;

public class Servidor {
    private static final String MULTICAST_IP = "225.0.0.100";
    private static final int PORT = 6789;
    private final Set<Integer> bolasLanzadas = new HashSet<>();
    private final MulticastSocket socket;
    private final InetAddress grupo;
    private volatile boolean bingoCantado = false; // flag para detener el juego

    public Servidor() throws IOException {
        socket = new MulticastSocket(PORT);
        grupo = InetAddress.getByName(MULTICAST_IP);
        socket.joinGroup(grupo);
    }

    // Escucha los mensajes de los clientes
    private void escucharGanador() {
        new Thread(() -> {
            try {
                byte[] buffer = new byte[128];
                while (!bingoCantado) {
                    DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
                    socket.receive(paquete);
                    String mensaje = new String(paquete.getData(), 0, paquete.getLength()).trim();

                    if (mensaje.equalsIgnoreCase("bingo")) {
                        System.out.println("\n[Servidor] Un jugador ha cantado BINGO.");
                        bingoCantado = true;
                    }
                }
            } catch (IOException e) {
                if (!bingoCantado) {
                    System.err.println("[Servidor] Error en recepción: " + e.getMessage());
                }
            }
        }).start();
    }

    // Envía bolas hasta que alguien gana
    public void iniciar() throws IOException, InterruptedException {
        escucharGanador();
        Random random = new Random();

        while (!bingoCantado && bolasLanzadas.size() < 90) {
            int numero;
            do {
                numero = random.nextInt(90) + 1;
            } while (bolasLanzadas.contains(numero));

            bolasLanzadas.add(numero);
            String bola = String.format("%02d", numero); // siempre dos dígitos

            DatagramPacket paquete = new DatagramPacket(bola.getBytes(), bola.length(), grupo, PORT);
            socket.send(paquete);

            System.out.println("[Servidor] Bola enviada: " + bola);
            Thread.sleep(1000);
        }

        socket.leaveGroup(grupo);
        socket.close();
        System.out.println("\n[Servidor] Fin de la partida.");
    }

    public static void main(String[] args) {
        try {
            new Servidor().iniciar();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
