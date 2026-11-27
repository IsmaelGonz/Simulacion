package models;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class ModeloAceptacionRechazo {

    public enum Distribucion {
        F_2X("f(x) = 2x", 2, "2x"),
        F_3X2("f(x) = 3x²", 3, "3x²");

        private final String etiqueta;
        private final int constanteM;
        private final String formula;

        Distribucion(String etiqueta, int constanteM, String formula) {
            this.etiqueta = etiqueta;
            this.constanteM = constanteM;
            this.formula = formula;
        }

        public String getEtiqueta() {
            return etiqueta;
        }

        public int getConstanteM() {
            return constanteM;
        }

        public String getFormula() {
            return formula;
        }

        public double densidad(double x) {
            return switch (this) {
                case F_2X -> 2.0 * x;
                case F_3X2 -> 3.0 * x * x;
            };
        }

        public double probabilidadAceptacion(double x) {
            return densidad(x) / constanteM;
        }

        public double eficienciaTeorica() {
            return 100.0 / constanteM;
        }

        public static Distribucion fromTexto(String texto) {
            if (texto == null) {
                return F_2X;
            }
            String normalizado = texto.toLowerCase().replace("²", "2");
            if (normalizado.contains("3x")) {
                return F_3X2;
            }
            return F_2X;
        }
    }

    public static final int[] CANTIDADES_OBLIGATORIAS = {1000, 5000, 10000};

    public static final class Resultado {
        private final Distribucion distribucion;
        private final int candidatosGenerados;
        private final int aceptados;
        private final int rechazados;
        private final double eficienciaExperimental;
        private final double eficienciaTeorica;
        private final double[] valoresAceptados;
        private final double media;
        private final double desviacion;
        private final long semilla;

        private Resultado(Distribucion distribucion, int candidatosGenerados, int aceptados,
                          double[] valoresAceptados, long semilla) {
            this.distribucion = distribucion;
            this.candidatosGenerados = candidatosGenerados;
            this.aceptados = aceptados;
            this.rechazados = candidatosGenerados - aceptados;
            this.eficienciaExperimental = candidatosGenerados == 0
                    ? 0.0 : 100.0 * aceptados / candidatosGenerados;
            this.eficienciaTeorica = distribucion.eficienciaTeorica();
            this.valoresAceptados = Arrays.copyOf(valoresAceptados, aceptados);
            this.media = calcularMedia(this.valoresAceptados);
            this.desviacion = calcularDesviacion(this.valoresAceptados, this.media);
            this.semilla = semilla;
        }

        public Distribucion getDistribucion() {
            return distribucion;
        }

        public int getCandidatosGenerados() {
            return candidatosGenerados;
        }

        public int getAceptados() {
            return aceptados;
        }

        public int getRechazados() {
            return rechazados;
        }

        public double getEficienciaExperimental() {
            return eficienciaExperimental;
        }

        public double getEficienciaTeorica() {
            return eficienciaTeorica;
        }

        public double getDiferenciaEficiencia() {
            return eficienciaExperimental - eficienciaTeorica;
        }

        public double[] getValoresAceptados() {
            return Arrays.copyOf(valoresAceptados, valoresAceptados.length);
        }

        public double getMedia() {
            return media;
        }

        public double getDesviacion() {
            return desviacion;
        }

        public long getSemilla() {
            return semilla;
        }

        public boolean esConsistente() {
            return aceptados + rechazados == candidatosGenerados;
        }

        @Override
        public String toString() {
            return String.format("%s | N=%d | A=%d | R=%d | E=%.2f%% | ET=%.2f%%",
                    distribucion.getEtiqueta(), candidatosGenerados, aceptados, rechazados,
                    eficienciaExperimental, eficienciaTeorica);
        }
    }

    public Resultado simular(Distribucion distribucion, int candidatos, Long semilla) {
        if (distribucion == null) {
            throw new IllegalArgumentException("Debe seleccionar una distribución.");
        }
        if (candidatos <= 0) {
            throw new IllegalArgumentException("El número de candidatos debe ser mayor que cero.");
        }

        Random random = semilla == null ? new Random() : new Random(semilla);
        double[] aceptados = new double[candidatos];
        int contadorAceptados = 0;

        for (int i = 0; i < candidatos; i++) {
            double x = random.nextDouble();
            double u = random.nextDouble();
            double r = distribucion.probabilidadAceptacion(x);
            if (u <= r) {
                aceptados[contadorAceptados++] = x;
            }
        }

        return new Resultado(distribucion, candidatos, contadorAceptados, aceptados,
                semilla == null ? -1 : semilla);
    }

    public List<Resultado> ejecutarExperimentosObligatorios(Long semilla) {
        List<Resultado> resultados = new ArrayList<>();
        for (Distribucion distribucion : Distribucion.values()) {
            for (int candidatos : CANTIDADES_OBLIGATORIAS) {
                resultados.add(simular(distribucion, candidatos, semilla));
            }
        }
        return resultados;
    }

    public double[][] prepararHistograma(Resultado resultado, int binCount) {
        double[] valores = resultado.getValoresAceptados();
        int bins = Math.max(1, binCount);
        double[] conteos = new double[bins];
        double ancho = 1.0 / bins;

        for (double valor : valores) {
            int indice = Math.min(bins - 1, (int) Math.floor(valor / ancho));
            conteos[indice]++;
        }

        double[][] datos = new double[bins][2];
        for (int i = 0; i < bins; i++) {
            datos[i][0] = (i + 0.5) * ancho;
            datos[i][1] = valores.length == 0 ? 0.0 : conteos[i] / (valores.length * ancho);
        }
        return datos;
    }

    public double[][] curvaTeorica(Distribucion distribucion, int puntos) {
        int n = Math.max(2, puntos);
        double[][] curva = new double[n][2];
        for (int i = 0; i < n; i++) {
            double x = (double) i / (n - 1);
            curva[i][0] = x;
            curva[i][1] = distribucion.densidad(x);
        }
        return curva;
    }

    public List<Double> primerosValores(Resultado resultado, int cantidad) {
        double[] valores = resultado.getValoresAceptados();
        int n = Math.min(Math.max(0, cantidad), valores.length);
        List<Double> primeros = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            primeros.add(valores[i]);
        }
        return Collections.unmodifiableList(primeros);
    }

    private static double calcularMedia(double[] valores) {
        if (valores.length == 0) {
            return 0.0;
        }
        double suma = 0.0;
        for (double valor : valores) {
            suma += valor;
        }
        return suma / valores.length;
    }

    private static double calcularDesviacion(double[] valores, double media) {
        if (valores.length == 0) {
            return 0.0;
        }
        double suma = 0.0;
        for (double valor : valores) {
            suma += (valor - media) * (valor - media);
        }
        return Math.sqrt(suma / valores.length);
    }
}
