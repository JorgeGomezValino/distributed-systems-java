package usc.etse;

import usc.etse.analizador.AnalizadorTexto;
import usc.etse.calculadora.Calculadora;
import javax.xml.namespace.QName;
import javax.xml.ws.Service;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Scanner;

public class Cliente {

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) throws MalformedURLException {

        System.out.println("\nCliente iniciado \n");
        System.out.print("IP para el servidor de la calculadora: ");
        String ipCalculadora = scanner.nextLine();
        System.out.print("Puerto de la calculadora: ");
        String puertoCalculadora = scanner.nextLine();
        System.out.print("IP para el servidor del analizador: ");
        String IP_analizador = scanner.nextLine();
        System.out.print("Introduce el puerto del analizador: ");
        String puertoAnalizador = scanner.nextLine();

        URL urlCalculadora = new URL("http://" + ipCalculadora + ":" + puertoCalculadora + "/calculadora?wsdl");
        QName qnameCalculadora = new QName("http://calculadora.etse.usc/", "Calculadora");
        Service servicioCalculadora = Service.create(urlCalculadora, qnameCalculadora);
        Calculadora clienteCalculadora = servicioCalculadora.getPort(Calculadora.class);

        URL urlAnalizadorTexto = new URL("http://" + IP_analizador + ":" + puertoAnalizador + "/analizador?wsdl");
        QName qnameAnalizador = new QName("http://analizador.etse.usc/", "AnalizadorTexto");
        Service servicioAnalizador = Service.create(urlAnalizadorTexto, qnameAnalizador);
        AnalizadorTexto clienteAnalizador = servicioAnalizador.getPort(AnalizadorTexto.class);

        boolean salir = false;
        double[] lista = null;

        while (!salir) {
            System.out.println("\ta) Calculadora");
            System.out.println("\tb) Analizador de textos");
            System.out.println("\tc) Salir");
            System.out.print("\n\tIntroduce la letra: ");
            String opcion = scanner.nextLine();
            if ((opcion.equals("a")) || (opcion.equals("A")))  {
                boolean salirMenuCalculadora = false;
                while (!salirMenuCalculadora) {
                    System.out.println("\t1) Suma de dos números\n\t2) Resta de dos números\n\t3) Multiplicación de dos números\n\t4) División de dos números\n\t5) Potencia de un número\n\t6) Raíz cuadrada de un número\n\t7) Logaritmo neperiano de un número\n\t8) Máximo de una lista de números\n\t9) Mínimo de una lista de números\n\t10) Media de una lista de números\n\t11) Mediana de una lista de números\n\t12) Moda de una lista de número\n\t13) Desviación típica de una lista de números\n\t0) Volver\n");
                    System.out.print("\tIntroduce una opción: ");
                    int num1, num2;
                    try {
                        int opc = scanner.nextInt();
                        switch (opc) {
                            case 1:
                                System.out.println("\nIntroduce el primer número: ");
                                num1 = scanner.nextInt();
                                System.out.println("Introduce el segundo número: ");
                                num2 = scanner.nextInt();
                                System.out.println("El resultado de " + num1 + "+" + num2 + " es = " + clienteCalculadora.suma(num1, num2));
                                break;

                            case 2:
                                System.out.println("\nIntroduce el primer número:");
                                num1 = scanner.nextInt();
                                System.out.println("Introduce el segundo número: ");
                                num2 = scanner.nextInt();
                                System.out.println("El resultado de " + num1 + "-" + num2 + " es = " + clienteCalculadora.resta(num1, num2));
                                break;

                            case 3:
                                System.out.println("\nIntroduce el primer número: ");
                                num1 = scanner.nextInt();
                                System.out.println("Introduce el segundo número: ");
                                num2 = scanner.nextInt();
                                System.out.println("El resultado de " + num1 + "x" + num2 + " es = " + clienteCalculadora.multiplicacion(num1, num2));
                                break;
                            case 4:
                                System.out.println("\nIntroduce el dividendo: ");
                                num1 = scanner.nextInt();
                                System.out.println("\nIntroduce el divisor: ");
                                num2 = scanner.nextInt();
                                System.out.println("El resultado de " + num1 + "/" + num2 + " es = " + clienteCalculadora.division(num1, num2));
                                break;
                            case 5:
                                System.out.println("\nIntroduce el primer número: ");
                                num1 = scanner.nextInt();
                                System.out.println("Introduce a cuánto lo quieres elevar: ");
                                num2 = scanner.nextInt();
                                System.out.println("El resultado de elevar " + num1 + " a " + num2 + " es = " + clienteCalculadora.potencia(num1, num2));
                                break;
                            case 6:
                                System.out.println("\nIntroduce el número al que le quieres calcular la raíz cuadrada: ");
                                num1= scanner.nextInt();
                                System.out.println("La raíz cuadrada de " + num1 + " es: " + clienteCalculadora.raiz(num1));
                                break;
                            case 7:
                                System.out.println("\nIntroduce el número del que quieres calcular el logaritmo neperiano: ");
                                num1 = scanner.nextInt();
                                System.out.println("El logaritmo neperiano de " + num1 + " es: " + clienteCalculadora.logNep(num1));
                                break;
                            case 8:
                                System.out.println("\nCalcular el máximo de una lista de números: ");
                                lista = obtenerLista();
                                System.out.println("El máximo de la lista es: " + clienteCalculadora.max(lista));
                                break;
                            case 9:
                                System.out.println("\nCalcular el mínimo de una lista de números: ");
                                lista = obtenerLista();
                                System.out.println("El mínimo de la lista es: " + clienteCalculadora.min(lista));
                                break;
                            case 10:
                                System.out.println("\nCalcular la media de una lista de números: ");
                                lista = obtenerLista();
                                System.out.println("La media de la lista es: " + clienteCalculadora.media(lista));
                                break;

                            case 11:
                                System.out.println("\nCaluclar la mediana de una lista de números: ");
                                lista = obtenerLista();
                                System.out.println("La mediana de la lista es: " + clienteCalculadora.mediana(lista));
                                break;

                            case 12:
                                System.out.println("\nCalcular la moda de una lista de números: ");
                                lista = obtenerLista();
                                System.out.println("La moda de la lista es: " + clienteCalculadora.moda(lista));
                                break;

                            case 13:
                                System.out.println("\nOpción de calcular la desviación típica de una lista de números: ");
                                lista = obtenerLista();
                                System.out.println("La desviación típica de la lista es: " + clienteCalculadora.desvTip(lista));
                                break;

                            case 0:
                                salirMenuCalculadora = true;
                                scanner.nextLine();
                                break;
                            default:
                                System.out.println("\nIntroduce una opción válida de las mostradas anteriormente");
                                break;
                        }
                    } catch (Exception e) {
                        System.out.println("\nHa ocurrido un error de entrada: " + e.getMessage());
                        scanner.nextLine();
                    }
                }
            } else if ((opcion.equals("b")) || opcion.equals("B")) {
                boolean salirMenuAnalizador = false;
                System.out.print("\nIntroduce el texto sobre el que se realizarán las operaciones: ");
                String texto = scanner.nextLine();
                while (!salirMenuAnalizador) {
                    System.out.println("\nAnalizador de texto");
                    System.out.println("\t1) Contar palabras\n\t2) Contar caracteres (incluyendo espacios, signos de puntuación, etc.)\n\t3) Contar frases\n\t4) Número de veces que aparece una palabra\n\t5) Palabra más usada\n\t6) Palabra menos usada\n\t7) Reemplazar palabra");
                    System.out.println("\t8) Cambiar texto de entrada");
                    System.out.println("\t0) Volver al menú principal");
                    System.out.print("\n\tIntroduce una opción: ");
                    try {
                        int opc = scanner.nextInt();
                        scanner.nextLine();
                        switch (opc){
                            case 1:
                                System.out.println("\nEl texto introducido tiene " + clienteAnalizador.contarPalabras(texto) + " palabras");
                                break;
                            case 2:
                                System.out.println("\nEl texto introducido tiene " + clienteAnalizador.contarCaracteres(texto) + " caracteres");
                                break;
                            case 3:
                                System.out.println("\nEl texto introducido tiene " + clienteAnalizador.contarFrases(texto) + " frases");
                                break;
                            case 4:
                                System.out.println("\nIntroduce la palabra que quieres contar: ");
                                String palabra = scanner.nextLine();
                                System.out.println("La palabra \"" + palabra + "\" aparece " + clienteAnalizador.contarVecesPalabra(texto, palabra.toLowerCase()) + " veces");
                                break;
                            case 5:
                                System.out.println("\nPalabra/s que aparecen más veces: ");
                                for (String s: clienteAnalizador.masUsadas(texto)){
                                    System.out.println(s);
                                }
                                break;
                            case 6:
                                System.out.println("\nPalabra/s que aparecen menos veces: ");
                                for (String s: clienteAnalizador.menosUsadas(texto)){
                                    System.out.println(s);
                                }
                                break;
                            case 7:
                                System.out.println("\nIntroduce la palabra que quieres reemplazar del texto: ");
                                String antigua = scanner.nextLine();
                                System.out.println("Introduce la palabra por la que la quieres reemplazar: ");
                                String nueva = scanner.nextLine();
                                texto = clienteAnalizador.reemplazarPalabra(texto, antigua, nueva);
                                System.out.println(texto);
                                break;
                            case 8:
                                System.out.println("\nIntroduce el nuevo texto: ");
                                texto = scanner.nextLine();
                                break;
                            case 0:
                                salirMenuAnalizador = true;
                                break;
                            default:
                                System.out.println("\nOpción inválida");
                                break;
                        }
                    } catch (Exception e) {
                        System.out.println("\nError de entrada: " + e.getMessage());
                        scanner.nextLine();
                    }
                }
            } else if ((opcion.equals("c") || (opcion.equals("C")))) {
                salir = true;
                System.out.println("\nPrograma finalizado\n");
            } else {
                System.out.println("\nOpcion invalida\n");
            }
        }
        scanner.close();
    }

    public static double[] obtenerLista() {
        System.out.print("Introduce el número de elementos que quieres añadir a la lista: ");
        int n = scanner.nextInt();
        if (n == 0) {
            System.out.println("La longitud de la lista es 0");
            return new double[0];
        }
        double[] lista = new double[n];
        for (int i = 0; i < n; i++) {
            System.out.println("Introduce el " + (i + 1) + "º elemento: ");
            lista[i] = scanner.nextDouble();
        }
        return lista;
    }
}
