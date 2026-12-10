package usc.etse.calculadora;

import javax.jws.WebService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Collections;
import java.util.stream.Collectors;

@WebService(
        endpointInterface = "usc.etse.calculadora.Calculadora",
        serviceName = "Calculadora"
)

public class ImplementacionCalculadora implements Calculadora {

    @Override
    public int suma(int num1, int num2) {
        return num1 + num2;
    }

    @Override
    public int resta(int num1, int num2) {
        return num1 - num2;
    }

    @Override
    public float multiplicacion(float num1, float num2) {
        return num1 * num2;
    }

    @Override
    public float division(float num1, float num2) {
        return num1 / num2;
    }

    @Override
    public double potencia(float num1, float num2) {
        return Math.pow(num1,num2);
    }

    @Override
    public double raiz(float num1) {
        return (Math.pow(num1, 0.5));
    }

    @Override
    public double logNep(int num1) {
        return Math.log(num1);
    }

    @Override
    public double max(double[] nums) {
        return Arrays.stream(nums).max().getAsDouble();
    }

    @Override
    public double min(double[] nums) {
        return Arrays.stream(nums).min().getAsDouble();
    }

    @Override
    public double mediana(double[] lista) {
        if (lista == null || lista.length == 0) {
            throw new IllegalArgumentException("El array no puede ser nulo");
        }
        List<Double> list = Arrays.stream(lista).boxed().collect(Collectors.toList());
        Collections.sort(list);
        int n = list.size();
        if (n % 2 == 0) {
            return (list.get(n / 2 - 1) + list.get(n / 2)) / 2.0;
        } else {
            return list.get(n / 2);
        }
    }

    @Override
    public double media(double[] numeros){
        if (numeros == null || numeros.length == 0) {
            return 0.0;
        }
        return Arrays.stream(numeros).average().orElse(0.0);
    }

    @Override
    public ArrayList<Double> moda(double[] array) {
        Map<Double, Integer> frecuencia = new HashMap<>();
        Arrays.stream(array).forEach(num -> frecuencia.put(num, frecuencia.getOrDefault(num, 0) + 1));
        int maxFrecuencia = Collections.max(frecuencia.values());
        return frecuencia.entrySet().stream()
                .filter(entry -> entry.getValue() == maxFrecuencia)
                .map(Map.Entry::getKey)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @Override
    public double desvTip(double[] lista){
        if (lista == null || lista.length == 0) {
            throw new IllegalArgumentException("El array no puede ser nulo");
        }
        double media = media(lista);
        double varianza = Arrays.stream(lista)
                .map(num -> Math.pow(num - media, 2))
                .average()
                .orElse(0.0);
        return Math.sqrt(varianza);
    }
}