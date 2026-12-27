package models;

/** Datos de un histograma normalizado como densidad. */
public final class HistogramaData {
    private final double[] centros;
    private final double[] anchos;
    private final double[] densidades;
    private final double minimo;
    private final double maximo;

    public HistogramaData(double[] centros, double[] anchos, double[] densidades,
                          double minimo, double maximo) {
        this.centros = centros;
        this.anchos = anchos;
        this.densidades = densidades;
        this.minimo = minimo;
        this.maximo = maximo;
    }

    public double[] getCentros() {
        return centros;
    }

    public double[] getAnchos() {
        return anchos;
    }

    public double[] getDensidades() {
        return densidades;
    }

    public double getMinimo() {
        return minimo;
    }

    public double getMaximo() {
        return maximo;
    }
}
