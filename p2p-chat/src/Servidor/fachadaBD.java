package Servidor;
//Se encarga de leer y escribir físicamente
import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;
import java.util.Vector;

public class fachadaBD {
    private File usuarios = new File("Usuarios.txt");
    private File amigos = new File("Amigos.txt");
    private File solicitudes = new File("Solicitudes.txt");

    public ArrayList<String> getUsuario(String nombre) throws FileNotFoundException {
        Scanner scan = new Scanner(usuarios);
        while (scan.hasNextLine()) {
            String line = scan.nextLine();
            if(line.split(" ").length == 2 && line.split(" ")[0].equals(nombre)){
                scan.close();
                return new ArrayList<String>(Arrays.stream(line.split(" ")).toList());
            }
        }
        scan.close();
        return null;
    }

    public Vector<String> getAmigos(String usuario) throws FileNotFoundException {
        Scanner scan = new Scanner(amigos);
        Vector<String> amigos = new Vector<String>();
        while (scan.hasNextLine()) {
            String line = scan.nextLine();
            if(line.split(" ").length == 2){
                if(line.split(" ")[0].equals(usuario) && !amigos.contains(line.split(" ")[1])) amigos.add(line.split(" ")[1]);
                if(line.split(" ")[1].equals(usuario) && !amigos.contains(line.split(" ")[0])) amigos.add(line.split(" ")[0]);
            }

        }
        scan.close();
        return amigos;
    }

    public Vector<String> getSolicitudes(String usuario) throws FileNotFoundException {
        Scanner scan = new Scanner(solicitudes);
        Vector<String> solicitudes = new Vector<String>();
        while (scan.hasNextLine()) {
            String linea = scan.nextLine();
            if(linea.split(" ").length == 2){
                String origen = linea.split(" ")[0];
                if(linea.split(" ")[1].equals(usuario) && !solicitudes.contains(origen)) solicitudes.add(origen);
            }

        }
        scan.close();
        return solicitudes;
    }

    public void nuevoUsuario(String usuario, String password) throws IOException {
        FileWriter Writer = new FileWriter(usuarios.getName(), true);
        Writer.write(usuario+" "+password+"\n");
        Writer.close();
    }
    public void nuevaSolicitud(String persona1, String persona2) throws IOException {
        FileWriter writer = new FileWriter(solicitudes.getName(), true);
        writer.write(persona1+" "+persona2+"\n");
        writer.close();
    }

    public void eliminarSolicitud(String persona1, String persona2) throws IOException, Excepcion {
        eliminarDeArchivo(solicitudes.getName(), persona1+" "+persona2);
    }

    public void nuevaAmistad(String persona1, String persona2) throws IOException {
        FileWriter Writer = new FileWriter(amigos.getName(), true);
        Writer.write(persona1+" "+persona2+"\n");
        Writer.close();
    }

    public void eliminarAmistad(String persona1, String persona2) throws IOException, Excepcion {
        eliminarDeArchivo(amigos.getName(), persona1+" "+persona2);
        eliminarDeArchivo(amigos.getName(), persona2+" "+persona1);
    }


    private void eliminarDeArchivo(String archivo, String lineaElim) throws Excepcion {

        try {

            File archivoOriginal = new File(archivo);

            if (!archivoOriginal.isFile()) {
                throw new Excepcion("No existe archivo");
            }

            File tempFile = new File(archivoOriginal.getAbsolutePath() + ".tmp");

            BufferedReader lector = new BufferedReader(new FileReader(archivo));
            PrintWriter escritor = new PrintWriter(new FileWriter(tempFile));

            String linea = null;

            while ((linea = lector.readLine()) != null) {
                if(linea.isBlank()){
                    continue;
                }
                if (!linea.trim().equals(lineaElim)) {

                    escritor.println(linea);
                    escritor.flush();
                }
            }
            escritor.close();
            lector.close();

            if (!archivoOriginal.delete()) {
                throw new Excepcion("error eliminando el archivo");
            }

            if (!tempFile.renameTo(archivoOriginal))
                System.out.println("error renombrando el archivo");

        }
        catch (IOException er) {
            throw new Excepcion(er.getMessage());
        }
    }

    public void cambiarPassw(String usuario, String oldpassw, String newpassw) throws IOException {
        eliminarDeArchivo(usuarios.getName(), usuario+" "+oldpassw);
        FileWriter Writer = new FileWriter(usuarios.getName(), true);
        Writer.write(usuario+" "+newpassw+"\n");
        Writer.close();
    }

}
