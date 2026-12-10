import java.rmi.Remote;
import java.rmi.RemoteException;

// Interfaz remota que define los métodos que podrán ser invocados desde un cliente RMI.
// Cualquier clase que la implemente deberá extender UnicastRemoteObject.
public interface InterfazCalculoPi extends Remote {

    // Método remoto que ejecuta el cálculo del experimento de Monte Carlo.
    // Recibe la cantidad de puntos a generar y devuelve cuántos caen dentro del círculo.
    int calcular(int cantidadPuntos) throws RemoteException;
} 