package models;

/** Experimento de comparación asociado a un valor de lambda. */
public final class ExperimentoLambda {
    private final double lambda;
    private final double[] datos;
    private final Estadisticas estadisticas;
    private final HistogramaData histograma;
    private final CurvaData curva;
    private final double xMax;

    public ExperimentoLambda(double lambda, double[] datos, Estadisticas estadisticas,
                             HistogramaData histograma, CurvaData curva, double xMax) {
        this.lambda = lambda;
        this.datos = datos;
        this.estadisticas = estadisticas;
        this.histograma = histograma;
        this.curva = curva;
        this.xMax = xMax;
    }

    public double getLambda() {
        return lambda;
    }

    public double[] getDatos() {
        return datos.clone();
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
