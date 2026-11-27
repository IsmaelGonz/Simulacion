package models;

/** Resultado de la muestra uniforme y su histograma. */
public final class DatosUniforme {
    private final ResumenMuestra resumen;
    private final HistogramaData histograma;
    private final CurvaData densidadTeorica;

    public DatosUniforme(ResumenMuestra resumen, HistogramaData histograma,
                         CurvaData densidadTeorica) {
        this.resumen = resumen;
        this.histograma = histograma;
        this.densidadTeorica = densidadTeorica;
    }

    public ResumenMuestra getResumen() {
        return resumen;
    }

    public HistogramaData getHistograma() {
        return histograma;
    }

    public CurvaData getDensidadTeorica() {
        return densidadTeorica;
    }
}
