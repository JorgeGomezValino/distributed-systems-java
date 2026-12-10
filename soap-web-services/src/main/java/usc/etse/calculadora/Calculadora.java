package usc.etse.calculadora;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebResult;
import javax.jws.WebService;
import java.util.ArrayList;

@WebService
public interface Calculadora {
    @WebMethod(operationName = "suma")
    @WebResult(name = "resultado")
    int suma(@WebParam(name = "sumando1") int a, @WebParam(name = "sumando2") int b);

    @WebMethod(operationName = "resta")
    @WebResult(name = "resultado")
    int resta(@WebParam(name = "numero1") int a, @WebParam(name = "numero2") int b);

    @WebMethod(operationName = "multiplicacion")
    @WebResult(name = "resultado")
    float multiplicacion(@WebParam(name = "numero1") float a, @WebParam(name = "Numero2") float b);

    @WebMethod(operationName = "division")
    @WebResult(name = "resultado")
    float division(@WebParam(name = "numero1") float a, @WebParam(name = "numero2") float b);


    @WebMethod(operationName = "potencia")
    @WebResult(name = "resultado")
    double potencia(@WebParam(name = "numero1") float a, @WebParam(name = "numero2") float b);

    @WebMethod(operationName = "RaizCuadrada")
    @WebResult(name = "resultado")
    double raiz(@WebParam(name = "lista") float a);

    @WebMethod(operationName = "LogaritmoNeperiano")
    @WebResult(name = "resultado")
    double logNep(@WebParam(name = "lista") int a);

    @WebMethod(operationName = "maximo")
    @WebResult(name = "resultado")
    double max(@WebParam(name = "lista") double[] a);

    @WebMethod(operationName = "minimo")
    @WebResult(name = "resultado")
    double min(@WebParam(name = "lista") double[] a);

    @WebMethod(operationName = "mediana")
    @WebResult(name = "resultado")
    double mediana(@WebParam(name = "lista") double[] a);

    @WebMethod(operationName = "media")
    @WebResult(name = "resultado")
    double media(@WebParam(name = "lista") double[] a);

    @WebMethod(operationName = "moda")
    @WebResult(name = "resultado")
    ArrayList<Double> moda(@WebParam(name = "lista") double[] a);

    @WebMethod(operationName = "desviaciontipica")
    @WebResult(name = "resultado")
    double desvTip(@WebParam(name = "lista") double[] a);


}