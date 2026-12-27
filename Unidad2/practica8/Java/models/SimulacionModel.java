package models;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Lógica matemática y estadística de la práctica APE 008. */
public final class SimulacionModel {
    public static final int TAMANO_MUESTRA = 10_000;
    public static final double LAMBDA_INICIAL = 0.5;
    public static final double[] LAMBDAS_COMPARACION = {0.5, 1.0, 2.0};
    public static final long SEMILLA_POR_DEFECTO = 20261127L;
    private static final double SUPERIOR = 1.0 - Math.ulp(1.0);
    private static final Color[] COLORES = {
        new Color(46, 134, 171),
        new Color(244, 162, 97),
        new Color(42, 157, 143)
    };

    private double[] uniformes;
    private double[] exponenciales;
    private double lambdaActual = LAMBDA_INICIAL;
    private Long semilla;
    private List<ExperimentoLambda> experimentos;

    public static double validarLambda(double lambda) {
        if (!Double.isFinite(lambda) || lambda <= 0.0) {
            throw new IllegalArgumentException("λ debe ser mayor que cero y finito.");
        }
        return lambda;
    }

    public double[] getUniformes() {
        if (uniformes == null) {
            throw new IllegalStateException("Primero debe generar los números uniformes.");
        }
        return uniformes.clone();
    }

    public double[] getExponenciales() {
        if (exponenciales == null) {
            throw new IllegalStateException("Primero debe aplicar la transformada inversa.");
        }
        return exponenciales.clone();
    }

    public double getLambdaActual() {
        return lambdaActual;
    }

    public Long getSemilla() {
        return semilla;
    }

    public List<ExperimentoLambda> getExperimentos() {
        if (experimentos == null) {
            throw new IllegalStateException("Primero debe ejecutar la comparación de λ.");
        }
        return Collections.unmodifiableList(experimentos);
    }

    public double[] generarUniformes(Long semillaDeseada) {
        Random generador = semillaDeseada == null
                ? new Random()
                : new Random(semillaDeseada);
        double[] valores = new double[TAMANO_MUESTRA];
        for (int indice = 0; indice < valores.length; indice++) {
            double valor = generador.nextDouble();
            valores[indice] = Math.max(Double.MIN_VALUE, Math.min(SUPERIOR, valor));
        }
        uniformes = valores;
        semilla = semillaDeseada;
        exponenciales = null;
        experimentos = null;
        lambdaActual = LAMBDA_INICIAL;
        return valores.clone();
    }

    public double[] transformadaInversa(Double lambda, double[] uniformesExternos) {
        double valorLambda = lambda == null ? lambdaActual : validarLambda(lambda);
        if (uniformes == null && uniformesExternos == null) {
            generarUniformes(SEMILLA_POR_DEFECTO);
        }
        double[] origen = uniformesExternos == null ? uniformes : uniformesExternos;
        if (origen == null || origen.length != TAMANO_MUESTRA) {
            throw new IllegalArgumentException("La muestra uniforme debe tener 10 000 valores.");
        }
        double[] resultado = new double[TAMANO_MUESTRA];
        for (int indice = 0; indice < origen.length; indice++) {
            double u = Math.max(Double.MIN_VALUE, Math.min(SUPERIOR, origen[indice]));
            if (!Double.isFinite(u) || u <= 0.0 || u >= 1.0) {
                throw new IllegalArgumentException("Todos los uniformes deben estar en (0, 1).");
            }
            double x = -Math.log1p(-u) / valorLambda;
            if (!Double.isFinite(x) || x < 0.0) {
                throw new IllegalStateException("La transformada produjo valores inválidos.");
            }
            resultado[indice] = x;
        }
        exponenciales = resultado;
        lambdaActual = valorLambda;
        return resultado.clone();
    }

    public ResumenMuestra resumir(double[] datos) {
        return new ResumenMuestra(datos);
    }

    public ResumenMuestra resumenUniformes() {
        return resumir(getUniformes());
    }

    public ResumenMuestra resumenExponenciales() {
        return resumir(getExponenciales());
    }

    public Estadisticas calcularEstadisticas(Double lambda, double[] datos) {
        double valorLambda = lambda == null ? lambdaActual : validarLambda(lambda);
        return new Estadisticas(valorLambda, datos);
    }

    public HistogramaData prepararHistograma(double[] datos, int clases,
                                             Double minimo, Double maximo) {
        if (clases <= 0) {
            throw new IllegalArgumentException("El número de clases debe ser positivo.");
        }
        double limiteInferior = minimo == null ? Arrays.stream(datos).min().orElseThrow() : minimo;
        double limiteSuperior = maximo == null ? Arrays.stream(datos).max().orElseThrow() : maximo;
        if (limiteSuperior <= limiteInferior) {
            throw new IllegalArgumentException("El rango del histograma no es válido.");
        }
        double anchoClase = (limiteSuperior - limiteInferior) / clases;
        double[] conteos = new double[clases];
        for (double valor : datos) {
            int indice = (int) Math.floor((valor - limiteInferior) / anchoClase);
            if (indice < 0) {
                indice = 0;
            }
            if (indice >= clases) {
                indice = clases - 1;
            }
            conteos[indice]++;
        }
        double[] centros = new double[clases];
        double[] anchos = new double[clases];
        double[] densidades = new double[clases];
        for (int indice = 0; indice < clases; indice++) {
            centros[indice] = limiteInferior + (indice + 0.5) * anchoClase;
            anchos[indice] = anchoClase;
            densidades[indice] = conteos[indice] / (datos.length * anchoClase);
        }
        return new HistogramaData(centros, anchos, densidades, limiteInferior, limiteSuperior);
    }

    public CurvaData prepararCurvaExponencial(double lambda, double xMax, int puntos) {
        double valorLambda = validarLambda(lambda);
        if (xMax <= 0.0 || puntos < 2) {
            throw new IllegalArgumentException("La curva requiere xMax positivo y al menos 2 puntos.");
        }
        double[] x = new double[puntos];
        double[] y = new double[puntos];
        for (int indice = 0; indice < puntos; indice++) {
            x[indice] = xMax * indice / (puntos - 1.0);
            y[indice] = valorLambda * Math.exp(-valorLambda * x[indice]);
        }
        return new CurvaData(x, y);
    }

    public double limiteGraficoExponencial(double[] datos, double lambda) {
        double valorLambda = validarLambda(lambda);
        double[] ordenados = datos.clone();
        Arrays.sort(ordenados);
        int indice = (int) Math.floor(0.995 * (ordenados.length - 1));
        double cuantil = ordenados[indice];
        return Math.min(Math.max(cuantil, 3.0 / valorLambda), 6.0 / valorLambda);
    }

    public DatosUniforme prepararDatosUniforme() {
        double[] valores = getUniformes();
        HistogramaData histograma = prepararHistograma(valores, 50, 0.0, 1.0);
        CurvaData teoria = new CurvaData(new double[] {0.0, 1.0}, new double[] {1.0, 1.0});
        return new DatosUniforme(resumir(valores), histograma, teoria);
    }

    public DatosExponencial prepararDatosExponencial(Double lambda) {
        double valorLambda = lambda == null ? lambdaActual : validarLambda(lambda);
        if (lambda != null && lambda != lambdaActual) {
            transformadaInversa(valorLambda, null);
        }
        if (exponenciales == null) {
            transformadaInversa(valorLambda, null);
        }
        double[] datos = getExponenciales();
        double xMax = limiteGraficoExponencial(datos, valorLambda);
        return new DatosExponencial(
                valorLambda,
                resumir(datos),
                calcularEstadisticas(valorLambda, datos),
                prepararHistograma(datos, 60, 0.0, xMax),
                prepararCurvaExponencial(valorLambda, xMax, 300),
                xMax
        );
    }

    public List<ExperimentoLambda> ejecutarComparacion() {
        if (uniformes == null) {
            generarUniformes(SEMILLA_POR_DEFECTO);
        }
        double[] uniformesComunes = uniformes.clone();
        List<double[]> transformaciones = new ArrayList<>();
        List<Double> limites = new ArrayList<>();
        for (double lambda : LAMBDAS_COMPARACION) {
            double[] datos = transformadaInversa(lambda, uniformesComunes);
            transformaciones.add(datos);
            limites.add(limiteGraficoExponencial(datos, lambda));
        }
        double xMax = Collections.max(limites);
        List<ExperimentoLambda> resultados = new ArrayList<>();
        for (int indice = 0; indice < LAMBDAS_COMPARACION.length; indice++) {
            double lambda = LAMBDAS_COMPARACION[indice];
            double[] datos = transformaciones.get(indice);
            resultados.add(new ExperimentoLambda(
                    lambda,
                    datos,
                    calcularEstadisticas(lambda, datos),
                    prepararHistograma(datos, 60, 0.0, xMax),
                    prepararCurvaExponencial(lambda, xMax, 300),
                    xMax
            ));
        }
        experimentos = resultados;
        return resultados;
    }

    public ResultadoSimulacion simulacionCompleta(Long semillaDeseada, double lambda) {
        double valorLambda = validarLambda(lambda);
        generarUniformes(semillaDeseada);
        transformadaInversa(valorLambda, null);
        DatosUniforme uniforme = prepararDatosUniforme();
        List<ExperimentoLambda> comparacion = ejecutarComparacion();
        transformadaInversa(valorLambda, null);
        DatosExponencial exponencial = prepararDatosExponencial(valorLambda);
        return new ResultadoSimulacion(uniforme, exponencial, comparacion, semillaDeseada);
    }

    public DatosGrafica prepararGraficaUniforme(DatosUniforme datos) {
        double yMax = maximo(datos.getHistograma().getDensidades()) * 1.12;
        SerieGrafica serie = new SerieGrafica(
                "Histograma experimental",
                COLORES[0],
                datos.getHistograma(),
                datos.getDensidadTeorica()
        );
        return new DatosGrafica(
                "Distribución uniforme U(0,1) — 10 000 valores",
                "Valores aleatorios",
                "Densidad",
                1.0,
                yMax,
                List.of(serie)
        );
    }

    public DatosGrafica prepararGraficaExponencial(DatosExponencial datos) {
        double yMax = Math.max(
                maximo(datos.getHistograma().getDensidades()),
                maximo(datos.getCurva().getY())
        ) * 1.12;
        SerieGrafica serie = new SerieGrafica(
                String.format(java.util.Locale.US, "λ=%g", datos.getLambda()),
                COLORES[0],
                datos.getHistograma(),
                datos.getCurva()
        );
        return new DatosGrafica(
                String.format(java.util.Locale.US,
                        "Distribución exponencial λ=%g — 10 000 variables", datos.getLambda()),
                "Valor de la variable aleatoria X",
                "Densidad",
                datos.getxMax(),
                yMax,
                List.of(serie)
        );
    }

    public DatosGrafica prepararGraficaExponencial(ExperimentoLambda experimento) {
        double yMax = Math.max(
                maximo(experimento.getHistograma().getDensidades()),
                maximo(experimento.getCurva().getY())
        ) * 1.12;
        SerieGrafica serie = new SerieGrafica(
                String.format(java.util.Locale.US, "λ=%g", experimento.getLambda()),
                COLORES[0],
                experimento.getHistograma(),
                experimento.getCurva()
        );
        return new DatosGrafica(
                String.format(java.util.Locale.US,
                        "Distribución exponencial λ=%g", experimento.getLambda()),
                "Valor de la variable aleatoria X",
                "Densidad",
                experimento.getxMax(),
                yMax,
                List.of(serie)
        );
    }

    public DatosGrafica prepararGraficaComparacion(List<ExperimentoLambda> experimentosLocales) {
        double yMax = 0.0;
        double xMax = 0.0;
        List<SerieGrafica> series = new ArrayList<>();
        for (int indice = 0; indice < experimentosLocales.size(); indice++) {
            ExperimentoLambda experimento = experimentosLocales.get(indice);
            yMax = Math.max(yMax, maximo(experimento.getHistograma().getDensidades()));
            yMax = Math.max(yMax, maximo(experimento.getCurva().getY()));
            xMax = Math.max(xMax, experimento.getxMax());
            series.add(new SerieGrafica(
                    String.format(java.util.Locale.US, "λ=%g", experimento.getLambda()),
                    COLORES[indice % COLORES.length],
                    experimento.getHistograma(),
                    experimento.getCurva()
            ));
        }
        return new DatosGrafica(
                "Comparación de distribuciones exponenciales por λ",
                "Valor de la variable aleatoria X",
                "Densidad",
                xMax,
                yMax * 1.12,
                series
        );
    }

    private static double maximo(double[] datos) {
        double resultado = 0.0;
        for (double valor : datos) {
            resultado = Math.max(resultado, valor);
        }
        return resultado == 0.0 ? 1.0 : resultado;
    }

    public Map<String, Boolean> verificar(Estadisticas estadisticas) {
        Map<String, Boolean> chequeos = new LinkedHashMap<>();
        double[] u = getUniformes();
        double[] x = getExponenciales();
        boolean uniformesValidos = true;
        boolean exponencialesValidos = true;
        for (double valor : u) {
            uniformesValidos &= valor > 0.0 && valor < 1.0;
        }
        for (double valor : x) {
            exponencialesValidos &= valor >= 0.0 && Double.isFinite(valor);
        }
        boolean muestraComun = experimentos != null && experimentos.stream().allMatch(experimento ->
                Arrays.equals(experimento.getDatos(), transformarSinModificar(u, experimento.getLambda()))
        );
        chequeos.put("uniformes_10000", u.length == TAMANO_MUESTRA);
        chequeos.put("uniformes_en_intervalo", uniformesValidos);
        chequeos.put("lambda_valido", validarLambda(estadisticas.getLambda()) > 0.0);
        chequeos.put("exponenciales_no_negativos", exponencialesValidos);
        chequeos.put("exponenciales_10000", x.length == TAMANO_MUESTRA);
        chequeos.put("media_teorica_correcta",
                Double.compare(estadisticas.getMediaTeorica(), 1.0 / estadisticas.getLambda()) == 0);
        chequeos.put("varianza_teorica_correcta",
                Double.compare(estadisticas.getVarianzaTeorica(),
                        1.0 / Math.pow(estadisticas.getLambda(), 2)) == 0);
        chequeos.put("errores_no_negativos",
                estadisticas.getErrorMediaPct() >= 0.0 && estadisticas.getErrorVarianzaPct() >= 0.0);
        chequeos.put("comparacion_tres_lambdas", experimentos != null && experimentos.size() == 3);
        chequeos.put("muestra_uniforme_comun", muestraComun);
        return chequeos;
    }

    private static double[] transformarSinModificar(double[] uniformesLocales, double lambda) {
        double[] resultado = new double[uniformesLocales.length];
        for (int indice = 0; indice < resultado.length; indice++) {
            resultado[indice] = -Math.log1p(-uniformesLocales[indice]) / lambda;
        }
        return resultado;
    }
}
