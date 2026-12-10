package usc.etse.analizador;

import javax.jws.WebService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Collections;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@WebService (
        endpointInterface = "usc.etse.analizador.AnalizadorTexto",
        serviceName = "AnalizadorTexto"
)

public class ImplementacionAnalizadorTexto implements AnalizadorTexto {

    @Override
    public int contarPalabras(String texto) {
        if (texto == null || texto.isEmpty()) {
            return 0;
        }
        return texto.split("\\s+").length;
    }

    @Override
    public int contarCaracteres(String texto){
        return (texto == null || texto.isEmpty()) ? 0 : texto.length();
    }

    @Override
    public int contarFrases(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return 0;
        }
        return texto.split("[.!?]+").length;
    }

    @Override
    public int contarVecesPalabra(String texto, String palabra) {
        if (texto == null || texto.isEmpty() || palabra == null || palabra.isEmpty()) {
            return 0;
        }
        Matcher coincidencia = Pattern.compile("\\b" + Pattern.quote(palabra.toLowerCase()) + "\\b", Pattern.CASE_INSENSITIVE).matcher(texto.toLowerCase());
        int cuenta = 0;
        while (coincidencia.find()) {
            cuenta++;
        }
        return cuenta;
    }

    @Override
    public ArrayList<String> menosUsadas(String texto) {
        if (texto == null || texto.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, Integer> frecuencia = obtenerFrecuenciaPalabras(texto);
        int minFrecuencia = Collections.min(frecuencia.values());
        ArrayList<String> menosUsadas = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : frecuencia.entrySet()) {
            if (entry.getValue() == minFrecuencia) {
                menosUsadas.add(entry.getKey());
            }
        }
        return menosUsadas;
    }

    @Override
    public ArrayList<String> masUsadas(String texto) {
        if (texto == null || texto.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, Integer> frecuencia = obtenerFrecuenciaPalabras(texto);
        int maxFrecuencia = Collections.max(frecuencia.values());
        ArrayList<String> masUsadas = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : frecuencia.entrySet()) {
            if (entry.getValue() == maxFrecuencia) {
                masUsadas.add(entry.getKey());
            }
        }
        return masUsadas;
    }


    @Override
    public String reemplazarPalabra(String texto, String antigua, String nueva) {
        if (texto == null || texto.isEmpty() || antigua == null || nueva.isEmpty()) {
            return texto;
        }
        return texto.replaceAll("(?i)\\b" + Pattern.quote(antigua) + "\\b", Matcher.quoteReplacement(nueva));
    }


    private Map<String, Integer> obtenerFrecuenciaPalabras(String texto) {
        Map<String, Integer> frec = new HashMap<>();
        Matcher matcher = Pattern.compile("\\b\\w+\\b").matcher(texto.toLowerCase());
        while (matcher.find()) {
            String palabra = matcher.group();
            frec.put(palabra, frec.getOrDefault(palabra, 0) + 1);
        }
        return frec;
    }
}
