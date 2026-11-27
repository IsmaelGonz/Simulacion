package graficas;

import java.io.IOException;
import java.nio.file.Path;
import models.DatosGrafica;

public final class SimulacionGraficaExportador {
    private SimulacionGraficaExportador() {
    }

    public static void guardar(DatosGrafica datos, Path ruta) throws IOException {
        ChartPanel panel = new ChartPanel();
        panel.setSize(720, 440);
        panel.setDatos(datos);
        panel.guardar(ruta);
    }
}
