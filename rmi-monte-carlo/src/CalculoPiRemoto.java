import java.rmi.*; 
import java.rmi.server.UnicastRemoteObject; 
import java.util.Random; 

// Esta clase implementa la interfaz remota y hereda de UnicastRemoteObject
// para que pueda ser exportada y accedida desde el cliente a través de RMI.
public class CalculoPiRemoto extends UnicastRemoteObject implements InterfazCalculoPi  {

    // Generador aleatorio con semilla basada en la hora actual del sistema
    private Random generador;  

    // Constructor: inicializa el objeto remoto y el generador aleatorio
    public CalculoPiRemoto() throws RemoteException {
        super();  // Llama al constructor de la clase base UnicastRemoteObject
        generador = new Random(System.currentTimeMillis()); // Semilla = tiempo actual (en milisegundos)
    }

    // Método remoto que simula el experimento de Monte Carlo para estimar pi
    // Recibe un número de intentos (puntos generados) y devuelve cuántos caen dentro del círculo
    public int calcular(int cantidadPuntos) throws RemoteException {

        float coordX, coordY; // Coordenadas aleatorias (x,y)
        int puntosDentro = 0; // Contador de puntos que caen dentro del círculo

        for (int i = 0; i < cantidadPuntos; i++) {

            // Se generan coordenadas aleatorias entre 0 y 1 usando el objeto Random
            coordX = generador.nextFloat();  
            coordY = generador.nextFloat();  

            // Se aplica la condición del círculo de radio 1: x² + y² ≤ 1
            if ((coordX * coordX + coordY * coordY) <= 1) {
                puntosDentro++; // Si cumple incrementamos el contador
            }
        }
        System.out.println("Cliente conectado al servidor."); //mensaje de control para saber que el cliente se conecto

        // Devuelve el número de puntos que cayeron dentro del círculo
        return puntosDentro;
    }
}
