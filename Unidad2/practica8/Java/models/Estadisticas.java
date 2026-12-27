package models;

import java.util.Arrays;
import java.util.Locale;

/** Comparación entre estadísticas experimentales y teóricas. */
public final class Estadisticas {
    private final double lambda;
    private final double mediaTeorica;
    private final double mediaExperimental;
    private final double varianzaTeorica;
    private final double varianzaExperimental;
    private final double errorMediaPct;
    private final double errorVarianzaPct;

    public Estadisticas(double lambda, double[] datos) {
        this.lambda = SimulacionModel.validarLambda(lambda);
        if (datos == null || datos.length == 0) {
            throw new IllegalArgumentException("La muestra no puede estar vacía.");
        }
        double suma = 0.0;
        for (double valor : datos) {
            suma += valor;
        }
        double media = suma / datos.length;
        double sumaCuadrados = 0.0;
        for (double valor : datos) {
            double diferencia = valor - media;
            sumaCuadrados += diferencia * diferencia;
        }
        this.mediaExperimental = media;
        this.varianzaExperimental = sumaCuadrados / datos.length;
        this.mediaTeorica = 1.0 / this.lambda;
        this.varianzaTeorica = 1.0 / (this.lambda * this.lambda);
        this.errorMediaPct = Math.abs(media - this.mediaTeorica) / this.mediaTeorica * 100.0;
        this.errorVarianzaPct = Math.abs(this.varianzaExperimental - this.varianzaTeorica)
                / this.varianzaTeorica * 100.0;
    }

    public double getLambda() {
        return lambda;
    }

    public double getMediaTeorica() {
        return mediaTeorica;
    }

    public double getMediaExperimental() {
        return mediaExperimental;
    }

    public double getVarianzaTeorica() {
        return varianzaTeorica;
    }

    public double getVarianzaExperimental() {
        return varianzaExperimental;
    }

    public double getErrorMediaPct() {
        return errorMediaPct;
    }

    public double getErrorVarianzaPct() {
        return errorVarianzaPct;
    }

    public Object[] filaTabla() {
        return new Object[] {
            String.format(Locale.US, "%g", lambda),
            String.format(Locale.US, "%.4f", mediaTeorica),
            String.format(Locale.US, "%.4f", mediaExperimental),
            String.format(Locale.US, "%.4f", varianzaTeorica),
            String.format(Locale.US, "%.4f", varianzaExperimental),
            String.format(Locale.US, "%.2f", errorMediaPct),
            String.format(Locale.US, "%.2f", errorVarianzaPct)
        };
    }

    @Override
    public String toString() {
        return Arrays.toString(filaTabla());
    }
}
