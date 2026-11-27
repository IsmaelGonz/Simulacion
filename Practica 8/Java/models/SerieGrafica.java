package models;

import java.awt.Color;

/** Serie gráfica con histograma y curva teórica asociada. */
public final class SerieGrafica {
    private final String nombre;
    private final Color color;
    private final HistogramaData histograma;
    private final CurvaData curva;

    public SerieGrafica(String nombre, Color color, HistogramaData histograma, CurvaData curva) {
        this.nombre = nombre;
        this.color = color;
        this.histograma = histograma;
        this.curva = curva;
    }

    public String getNombre() {
        return nombre;
    }

    public Color getColor() {
        return color;
    }

    public HistogramaData getHistograma() {
        return histograma;
    }

    public CurvaData getCurva() {
        return curva;
    }
}
