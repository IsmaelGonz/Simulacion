package ape006;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Estimacion de pi por Monte Carlo usando el LCG del proyecto.
 *
 * Se generan N puntos (x, y) a partir de 2N estados del LCG. Para evitar
 * diferencias de precision entre lenguajes, la pertenencia al cuarto de
 * circulo se evalua con enteros:
 *
 *     X^2 + Y^2 <= M^2
 *
 * donde X, Y son estados del LCG y M el modulo. Se usa aritmetica sin signo
 * de 64 bits para la comparacion (los estados son < 2^32).
 */
public final class MonteCarloPi {
    public static final double PI_REAL = Math.PI;
    public static final int[] SAMPLE_SIZES = {1_000, 10_000, 100_000, 1_000_000};
    public static final int WARMUP_REPETITIONS = 1;
    public static final int MEASURED_REPETITIONS = 5;

    private MonteCarloPi() {
    }

    public static final class Estimation {
        public final int points;
        public final long pointsInside;
        public final double piEstimate;
        public final double absoluteError;

        public Estimation(int points, long pointsInside, double piEstimate, double absoluteError) {
            this.points = points;
            this.pointsInside = pointsInside;
            this.piEstimate = piEstimate;
            this.absoluteError = absoluteError;
        }
    }

    public static final class BenchmarkRow {
        public final int n;
        public final long pointsInside;
        public final int totalPoints;
        public final double piEstimate;
        public final double absoluteError;
        public final double[] timesSeconds;
        public final double medianSeconds;

        public BenchmarkRow(int n, long pointsInside, int totalPoints,
                            double piEstimate, double absoluteError,
                            double[] timesSeconds, double medianSeconds) {
            this.n = n;
            this.pointsInside = pointsInside;
            this.totalPoints = totalPoints;
            this.piEstimate = piEstimate;
            this.absoluteError = absoluteError;
            this.timesSeconds = timesSeconds;
            this.medianSeconds = medianSeconds;
        }
    }

    /**
     * Cuenta puntos dentro del cuarto de circulo usando estados enteros del LCG.
     * Condicion: X^2 + Y^2 <= M^2, con M=2^32.
     * Se usa BigInteger para exactitud y para evitar desbordamiento en Java.
     */
    public static long countPointsInsideCircle(Lcg generator, int points) {
        if (points < 0) {
            throw new IllegalArgumentException("La cantidad de puntos debe ser no negativa.");
        }
        final java.math.BigInteger m = java.math.BigInteger.valueOf(generator.getModulus());
        final java.math.BigInteger mSquared = m.multiply(m);
        long inside = 0;
        for (int i = 0; i < points; i++) {
            long x = generator.nextState();
            long y = generator.nextState();
            java.math.BigInteger bx = java.math.BigInteger.valueOf(x);
            java.math.BigInteger by = java.math.BigInteger.valueOf(y);
            java.math.BigInteger sum = bx.multiply(bx).add(by.multiply(by));
            if (sum.compareTo(mSquared) <= 0) {
                inside++;
            }
        }
        return inside;
    }

    public static Estimation estimatePi(int points) {
        Lcg generator = new Lcg();
        long inside = countPointsInsideCircle(generator, points);
        double piEstimate = points > 0 ? 4.0 * inside / (double) points : 0.0;
        double error = Math.abs(PI_REAL - piEstimate);
        return new Estimation(points, inside, piEstimate, error);
    }

    public static double measureTimeSeconds(int points) {
        Lcg generator = new Lcg();
        long start = System.nanoTime();
        countPointsInsideCircle(generator, points);
        long end = System.nanoTime();
        return (end - start) / 1_000_000_000.0;
    }

    public static BenchmarkRow benchmarkSampleSize(int points, int warmupRepetitions, int measuredRepetitions) {
        if (warmupRepetitions < 0) {
            throw new IllegalArgumentException("Las repeticiones de calentamiento deben ser no negativas.");
        }
        if (measuredRepetitions <= 0) {
            throw new IllegalArgumentException("Debe haber al menos una repeticion medida.");
        }
        for (int i = 0; i < warmupRepetitions; i++) {
            Lcg generator = new Lcg();
            countPointsInsideCircle(generator, points);
        }
        double[] times = new double[measuredRepetitions];
        long insideMeasured = 0;
        for (int i = 0; i < measuredRepetitions; i++) {
            Lcg generator = new Lcg();
            long start = System.nanoTime();
            insideMeasured = countPointsInsideCircle(generator, points);
            long end = System.nanoTime();
            times[i] = (end - start) / 1_000_000_000.0;
        }
        // Verificacion determinista fuera de la medicion.
        Estimation estimation = estimatePi(points);
        if (insideMeasured != estimation.pointsInside) {
            throw new IllegalStateException("Conteo inconsistente entre medicion y verificacion.");
        }
        double[] sorted = times.clone();
        Arrays.sort(sorted);
        double median;
        int mid = sorted.length / 2;
        if (sorted.length % 2 == 1) {
            median = sorted[mid];
        } else {
            median = (sorted[mid - 1] + sorted[mid]) / 2.0;
        }
        return new BenchmarkRow(points, estimation.pointsInside, points,
                estimation.piEstimate, estimation.absoluteError, times, median);
    }

    public static List<BenchmarkRow> runBenchmark() {
        return runBenchmark(SAMPLE_SIZES);
    }

    public static List<BenchmarkRow> runBenchmark(int[] sampleSizes) {
        List<BenchmarkRow> rows = new ArrayList<>();
        for (int n : sampleSizes) {
            rows.add(benchmarkSampleSize(n, WARMUP_REPETITIONS, MEASURED_REPETITIONS));
        }
        return rows;
    }

    public static void exportCsv(List<BenchmarkRow> rows, Path path) throws IOException {
        Files.createDirectories(path.getParent());
        StringBuilder sb = new StringBuilder();
        sb.append("n,puntos_dentro_circulo,total_puntos,pi_estimado,error_absoluto,mediana_s,repeticiones_calentamiento,repeticiones_medidas\n");
        for (BenchmarkRow row : rows) {
            sb.append(String.format(Locale.US, "%d,%d,%d,%s,%s,%s,%d,%d%n",
                    row.n, row.pointsInside, row.totalPoints,
                    Double.toString(row.piEstimate),
                    Double.toString(row.absoluteError),
                    Double.toString(row.medianSeconds),
                    WARMUP_REPETITIONS, MEASURED_REPETITIONS));
        }
        Files.writeString(path, sb.toString(), StandardCharsets.UTF_8);
    }

    public static void exportJson(List<BenchmarkRow> rows, Path path) throws IOException {
        Files.createDirectories(path.getParent());
        Files.writeString(path, buildJson(rows), StandardCharsets.UTF_8);
    }

    public static String buildJson(List<BenchmarkRow> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"lenguaje\": \"Java\",\n");
        sb.append("  \"metodo\": \"Monte Carlo\",\n");
        sb.append("  \"parametros_lcg\": {\n");
        sb.append("    \"semilla\": ").append(Lcg.DEFAULT_SEED).append(",\n");
        sb.append("    \"multiplicador\": ").append(Lcg.DEFAULT_A).append(",\n");
        sb.append("    \"incremento\": ").append(Lcg.DEFAULT_C).append(",\n");
        sb.append("    \"modulo\": ").append(Lcg.DEFAULT_M).append("\n");
        sb.append("  },\n");
        sb.append("  \"pi_real\": ").append(ExportUtils.jsonNumber(PI_REAL)).append(",\n");
        sb.append("  \"tamanos_muestra\": ").append(jsonIntArray(SAMPLE_SIZES)).append(",\n");
        sb.append("  \"repeticiones_calentamiento\": ").append(WARMUP_REPETITIONS).append(",\n");
        sb.append("  \"repeticiones_medidas\": ").append(MEASURED_REPETITIONS).append(",\n");
        sb.append("  \"metodologia_tiempo\": ").append(ExportUtils.jsonQuote(
                "Se realizo 1 calentamiento no medido y 5 repeticiones medidas por N. "
                + "En cada repeticion se reinicio la semilla del LCG. Se midio unicamente "
                + "la generacion de estados y el calculo de pertenencia al cuarto de circulo "
                + "con System.nanoTime(); se excluyeron E/S, graficas y construccion de reportes. "
                + "Se reporta la mediana en segundos.")).append(",\n");
        sb.append("  \"resultados\": [\n");
        for (int i = 0; i < rows.size(); i++) {
            BenchmarkRow row = rows.get(i);
            sb.append("    {\n");
            sb.append("      \"n\": ").append(row.n).append(",\n");
            sb.append("      \"puntos_dentro_circulo\": ").append(row.pointsInside).append(",\n");
            sb.append("      \"total_puntos\": ").append(row.totalPoints).append(",\n");
            sb.append("      \"pi_estimado\": ").append(ExportUtils.jsonNumber(row.piEstimate)).append(",\n");
            sb.append("      \"error_absoluto\": ").append(ExportUtils.jsonNumber(row.absoluteError)).append(",\n");
            sb.append("      \"tiempos_individuales_s\": ").append(ExportUtils.jsonArray(row.timesSeconds)).append(",\n");
            sb.append("      \"mediana_s\": ").append(ExportUtils.jsonNumber(row.medianSeconds)).append(",\n");
            sb.append("      \"repeticiones_calentamiento\": ").append(WARMUP_REPETITIONS).append(",\n");
            sb.append("      \"repeticiones_medidas\": ").append(MEASURED_REPETITIONS).append("\n");
            sb.append("    }").append(i < rows.size() - 1 ? "," : "").append("\n");
        }
        sb.append("  ],\n");
        sb.append("  \"entorno\": {\n");
        sb.append("    \"java_version\": ").append(ExportUtils.jsonQuote(System.getProperty("java.version"))).append(",\n");
        sb.append("    \"java_vendor\": ").append(ExportUtils.jsonQuote(System.getProperty("java.vendor"))).append(",\n");
        sb.append("    \"os\": ").append(ExportUtils.jsonQuote(System.getProperty("os.name") + " " + System.getProperty("os.version"))).append(",\n");
        sb.append("    \"os_arch\": ").append(ExportUtils.jsonQuote(System.getProperty("os.arch"))).append("\n");
        sb.append("  },\n");
        sb.append("  \"fecha_utc\": ").append(ExportUtils.jsonQuote(Instant.now().toString())).append("\n");
        sb.append("}\n");
        return sb.toString();
    }

    private static String jsonIntArray(int[] values) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(values[i]);
        }
        sb.append("]");
        return sb.toString();
    }

    public static String formatReport(List<BenchmarkRow> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append("======================================================================\n");
        sb.append("ESTIMACION DE PI POR MONTE CARLO - JAVA\n");
        sb.append("======================================================================\n");
        sb.append(String.format(Locale.US,
                "Parametros LCG: semilla=%d, a=%d, c=%d, m=%d%n",
                Lcg.DEFAULT_SEED, Lcg.DEFAULT_A, Lcg.DEFAULT_C, Lcg.DEFAULT_M));
        sb.append("Repeticiones: 1 calentamiento + 5 medidas (mediana)\n");
        for (BenchmarkRow row : rows) {
            sb.append(String.format(Locale.US,
                    "N=%-9d dentro=%-8d pi=%.10f error=%.10f mediana=%.9fs%n",
                    row.n, row.pointsInside, row.piEstimate, row.absoluteError, row.medianSeconds));
        }
        return sb.toString();
    }
}
