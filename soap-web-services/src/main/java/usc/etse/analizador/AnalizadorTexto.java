package usc.etse.analizador;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebResult;
import javax.jws.WebService;
import java.util.ArrayList;

@WebService
public interface AnalizadorTexto {
    @WebMethod(operationName = "ContarPalabras")
    @WebResult(name = "NumPalabras")
    int contarPalabras(@WebParam(name = "Texto") String texto);

    @WebMethod(operationName = "ContarCaracteres")
    @WebResult(name = "NumCaracteres")
    int contarCaracteres(@WebParam(name = "Texto") String texto);

    @WebMethod(operationName = "ContarFrases")
    @WebResult(name = "NumFrases")
    int contarFrases(@WebParam(name = "Texto") String texto);

    @WebMethod(operationName = "FrecuenciaPalabra")
    @WebResult(name = "ConteoPalabra")
    int contarVecesPalabra(@WebParam(name = "Texto") String texto, @WebParam(name = "palabra") String palabra);


    @WebMethod(operationName = "PalabraMasUsada")
    @WebResult(name = "MasUsada")
    ArrayList<String> masUsadas(@WebParam(name = "Texto") String texto);

    @WebMethod(operationName = "PalabraMenosUsada")
    @WebResult(name = "MenosUsada")
    ArrayList<String> menosUsadas(@WebParam(name = "Texto") String texto);

    @WebMethod(operationName = "ReemplazarPalabra")
    @WebResult(name = "Reemplazo")
    String reemplazarPalabra(@WebParam(name = "Texto") String texto, @WebParam(name = "Antigua") String antigua, @WebParam(name = "Nueva") String Nueva);

}