package models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Especificación de una gráfica lista para ser dibujada por la vista. */
public final class DatosGrafica {
    private final String titulo;
    private final String etiquetaX;
    private final String etiquetaY;
    private final double xMax;
    private final double yMax;
    private final List<SerieGrafica> series;

    public DatosGrafica(String titulo, String etiquetaX, String etiquetaY,
                        double xMax, double yMax, List<SerieGrafica> series) {
        this.titulo = titulo;
        this.etiquetaX = etiquetaX;
        this.etiquetaY = etiquetaY;
        this.xMax = xMax;
        this.yMax = yMax;
        this.series = new ArrayList<>(series);
    }

    public String getTitulo() {
        return titulo;
    }

    public String getEtiquetaX() {
        return etiquetaX;
    }

    public String getEtiquetaY() {
        return etiquetaY;
    }

    public double getxMax() {
        return xMax;
    }

    public double getyMax() {
        return yMax;
    }

    public List<SerieGrafica> getSeries() {
        return Collections.unmodifiableList(series);
    }
}
