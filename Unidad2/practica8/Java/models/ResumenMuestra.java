package models;

import java.util.Arrays;

/** Medidas descriptivas de una muestra generada. */
public final class ResumenMuestra {
    private final int cantidad;
    private final double media;
    private final double varianza;
    private final double minimo;
    private final double maximo;
    private final double[] primeros;

    public ResumenMuestra(double[] datos) {
        if (datos == null || datos.length == 0) {
            throw new IllegalArgumentException("La muestra no puede estar vacía.");
        }
        this.cantidad = datos.length;
        double suma = 0.0;
        double minimoLocal = datos[0];
        double maximoLocal = datos[0];
        for (double valor : datos) {
            suma += valor;
            minimoLocal = Math.min(minimoLocal, valor);
            maximoLocal = Math.max(maximoLocal, valor);
        }
        this.media = suma / datos.length;
        double sumaCuadrados = 0.0;
        for (double valor : datos) {
            double diferencia = valor - this.media;
            sumaCuadrados += diferencia * diferencia;
        }
        this.varianza = sumaCuadrados / datos.length;
        this.minimo = minimoLocal;
        this.maximo = maximoLocal;
        int total = Math.min(10, datos.length);
        this.primeros = Arrays.copyOf(datos, total);
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getMedia() {
        return media;
    }

    public double getVarianza() {
        return varianza;
    }

    public double getMinimo() {
        return minimo;
    }

    public double getMaximo() {
        return maximo;
    }

    public double[] getPrimeros() {
        return primeros.clone();
    }
}
