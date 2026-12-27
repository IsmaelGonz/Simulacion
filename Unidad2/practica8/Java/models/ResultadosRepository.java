package models;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ResultadosRepository {
    private final Path directorio;

    public ResultadosRepository(Path directorio) {
        this.directorio = directorio;
    }

    public Path guardarTablaComparativa(List<ExperimentoLambda> experimentos) throws IOException {
        Files.createDirectories(directorio);
        StringBuilder contenido = new StringBuilder();
        contenido.append("lambda,media_teorica,media_experimental,varianza_teorica,"
                + "varianza_experimental,error_media_pct,error_varianza_pct\n");
        for (ExperimentoLambda experimento : experimentos) {
            Estadisticas estadisticas = experimento.getEstadisticas();
            contenido.append(String.format(Locale.US,
                    "%.10f,%.10f,%.10f,%.10f,%.10f,%.10f,%.10f%n",
                    estadisticas.getLambda(),
                    estadisticas.getMediaTeorica(),
                    estadisticas.getMediaExperimental(),
                    estadisticas.getVarianzaTeorica(),
                    estadisticas.getVarianzaExperimental(),
                    estadisticas.getErrorMediaPct(),
                    estadisticas.getErrorVarianzaPct()));
        }
        Path ruta = directorio.resolve("tabla_comparativa.csv");
        Files.writeString(ruta, contenido.toString(), StandardCharsets.UTF_8);
        return ruta;
    }

    public Path guardarResumen(DatosUniforme uniforme, DatosExponencial exponencial)
            throws IOException {
        Files.createDirectories(directorio);
        ResumenMuestra u = uniforme.getResumen();
        ResumenMuestra x = exponencial.getResumen();
        StringBuilder contenido = new StringBuilder();
        contenido.append("distribucion,lambda,cantidad,media_experimental,"
                + "varianza_experimental,minimo,maximo\n");
        contenido.append(String.format(Locale.US,
                "uniforme U(0,1),, %d,%.10f,%.10f,%.10f,%.10f%n",
                u.getCantidad(), u.getMedia(), u.getVarianza(), u.getMinimo(), u.getMaximo()));
        contenido.append(String.format(Locale.US,
                "exponencial Exp(lambda),%.10f,%d,%.10f,%.10f,%.10f,%.10f%n",
                exponencial.getLambda(), x.getCantidad(), x.getMedia(), x.getVarianza(),
                x.getMinimo(), x.getMaximo()));
        Path ruta = directorio.resolve("resumen_estadistico.csv");
        Files.writeString(ruta, contenido.toString(), StandardCharsets.UTF_8);
        return ruta;
    }

    public Path guardarPrimerosValores(DatosUniforme uniforme, DatosExponencial exponencial)
            throws IOException {
        Files.createDirectories(directorio);
        double[] valoresU = uniforme.getResumen().getPrimeros();
        double[] valoresX = exponencial.getResumen().getPrimeros();
        StringBuilder contenido = new StringBuilder("indice,uniforme,exponencial,lambda\n");
        for (int indice = 0; indice < valoresU.length; indice++) {
            contenido.append(String.format(Locale.US, "%d,%.10f,%.10f,%.10f%n",
                    indice + 1, valoresU[indice], valoresX[indice], exponencial.getLambda()));
        }
        Path ruta = directorio.resolve("primeros_10_valores.csv");
        Files.writeString(ruta, contenido.toString(), StandardCharsets.UTF_8);
        return ruta;
    }

    public Path guardarVerificacion(Map<String, Boolean> chequeos, String contexto)
            throws IOException {
        Files.createDirectories(directorio);
        StringBuilder contenido = new StringBuilder();
        contenido.append("VERIFICACIÓN DE LA PRÁCTICA APE 008 — JAVA\n");
        contenido.append("==========================================\n\n");
        contenido.append(contexto).append("\n\n");
        int aprobadas = 0;
        for (Map.Entry<String, Boolean> entry : chequeos.entrySet()) {
            boolean estado = Boolean.TRUE.equals(entry.getValue());
            if (estado) {
                aprobadas++;
            }
            contenido.append(entry.getKey()).append(": ").append(estado ? "OK" : "FALLO").append('\n');
        }
        contenido.append(String.format(Locale.US, "%nPRUEBAS APROBADAS: %d/%d%n",
                aprobadas, chequeos.size()));
        Path ruta = directorio.resolve("verificacion.txt");
        Files.writeString(ruta, contenido.toString(), StandardCharsets.UTF_8);
        return ruta;
    }
}
