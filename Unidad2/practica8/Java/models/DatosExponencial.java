package models;

/** Resultado exponencial para un valor de lambda. */
public final class DatosExponencial {
    private final double lambda;
    private final ResumenMuestra resumen;
    private final Estadisticas estadisticas;
    private final HistogramaData histograma;
    private final CurvaData curva;
    private final double xMax;

    public DatosExponencial(double lambda, ResumenMuestra resumen, Estadisticas estadisticas,
                            HistogramaData histograma, CurvaData curva, double xMax) {
        this.lambda = lambda;
        this.resumen = resumen;
        this.estadisticas = estadisticas;
        this.histograma = histograma;
        this.curva = curva;
        this.xMax = xMax;
    }

    public double getLambda() {
        return lambda;
    }

    public ResumenMuestra getResumen() {
        return resumen;
    }

    public Estadisticas getEstadisticas() {
        return estadisticas;
    }

    public HistogramaData getHistograma() {
        return histograma;
    }

    public CurvaData getCurva() {
        return curva;
    }

    public double getxMax() {
        return xMax;
    }
}
