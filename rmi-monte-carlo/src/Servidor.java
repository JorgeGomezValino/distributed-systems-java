import java.net.*; 
import java.rmi.*; 
import java.rmi.registry.*; 
import java.util.Scanner; 

// Clase principal que actúa como servidor en el sistema RMI.
// Extiende Thread para poder ejecutarse de forma independiente si se desea en paralelo con otros procesos.
public class Servidor extends Thread {

    // Dirección IP y puerto predeterminados del servidor
    public static String direccionLocal = "localhost";
    public static int puertoRMI = 6789;

    // Constructor que invoca al de Thread (opcional en este caso, pero mantenido por claridad)
    public Servidor() {
        super(); // Llama al constructor de la clase base Thread
    }

    // Método principal que inicia el servidor
    public static void main(String[] args) {
        Servidor servidor = new Servidor(); // Se crea una instancia del hilo servidor
        servidor.start(); // Se inicia su ejecución
    }

    @Override
    public void run() {

        System.out.println("\nServidor RMI en ejecución...");

        Scanner entrada = new Scanner(System.in);

        // Mensaje de presentación
        System.out.println("\nConfiguración del servidor:\n");

        // Se solicitan los datos de conexión: IP y puerto
        System.out.print("Ingresa la dirección IP del servidor (use 'localhost' si es en esta máquina): ");
        String ipServidor = entrada.nextLine();

        System.out.print("Ingresa el puerto donde se ejecutará el servicio RMI: ");
        int puertoServidor = entrada.nextInt();

        entrada.close();

        // Se construye la URL de registro RMI a partir de los datos introducidos
        String rutaRegistro = "rmi://" + ipServidor + ":" + puertoServidor + "/interfaz";

        try {
            // Inicia el registro RMI en el puerto especificado, si no existe ya
            iniciarRegistroRMI(puertoServidor);

            // Crea una instancia del objeto remoto (ImplementacionRemoto)
            CalculoPiRemoto objetoRemoto = new CalculoPiRemoto();

            // Publica el objeto remoto en el registro para que los clientes puedan acceder
            Naming.rebind(rutaRegistro, objetoRemoto);
            ///////
            /// 
            /// 
            /// 
            /// 
            //System.setProperty("java.rmi.server.hostname", "192.168.56.1"); // IP del servidor

            System.out.println("\nServidor disponible en: " + rutaRegistro);
            System.out.println("Esperando peticiones de clientes...\n");

        } catch (RemoteException | MalformedURLException e) {
            System.out.println("Error al iniciar el servidor: " + e.getMessage());
            System.exit(1);
        }
    }

    // Método sincronizado que inicia el registro RMI si no se encuentra activo en el puerto especificado
    private synchronized static void iniciarRegistroRMI(int puerto) throws RemoteException {

        try {
            // Intenta conectarse al registro existente en ese puerto
            Registry registro = LocateRegistry.getRegistry(puerto);
            registro.list(); // Si no lanza excepción, el registro ya existe

        } catch (RemoteException e) {
            // Si no existe un registro, se crea uno nuevo en el puerto indicado
            System.out.println("\nNo se encontró un registro activo en el puerto " + puerto);
            LocateRegistry.createRegistry(puerto);
            System.out.println("Registro RMI creado correctamente en el puerto " + puerto + ".\n");
        }
    }
}
