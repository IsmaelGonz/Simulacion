package controller;

import graficas.SimulacionView;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import models.DatosExponencial;
import models.DatosUniforme;
import models.ExperimentoLambda;
import models.ResultadosRepository;
import models.ResultadoSimulacion;
import models.SimulacionModel;

public final class SimulacionController {
    private final SimulacionModel modelo;
    private final SimulacionView vista;
    private final ResultadosRepository repositorio;
    private final Path rutaGraficas;
    private DatosUniforme datosUniforme;
    private DatosExponencial datosExponencial;
    private List<ExperimentoLambda> experimentos;
    private Map<String, Boolean> chequeos = Map.of();

    public SimulacionController(SimulacionModel modelo, SimulacionView vista,
                                ResultadosRepository repositorio, Path rutaGraficas) {
        this.modelo = modelo;
        this.vista = vista;
        this.repositorio = repositorio;
        this.rutaGraficas = rutaGraficas;
        this.vista.setControlador(this);
    }

    public void iniciar() {
        proteger(() -> {
            ResultadoSimulacion resultado = modelo.simulacionCompleta(
                    SimulacionModel.SEMILLA_POR_DEFECTO, SimulacionModel.LAMBDA_INICIAL);
            asignarResultado(resultado);
            vista.fijarLambda(SimulacionModel.LAMBDA_INICIAL);
            publicar("Simulación inicial completada: 10 000 uniformes y λ = 0.5.");
        });
    }

    public void generarUniformes() {
        proteger(() -> {
            double lambda = lambdaDesdeInterfaz();
            modelo.generarUniformes(null);
            modelo.transformadaInversa(lambda, null);
            datosUniforme = modelo.prepararDatosUniforme();
            experimentos = compararConMuestraActual(lambda);
            modelo.transformadaInversa(lambda, null);
            datosExponencial = modelo.prepararDatosExponencial(lambda);
            vista.fijarLambda(lambda);
            publicar("Nueva muestra de 10 000 uniformes generada y procesada.");
        });
    }

    public void transformar() {
        proteger(() -> transformarInterno(null));
    }

    public void calcularEstadisticas() {
        proteger(() -> transformarInterno("Estadísticas recalculadas correctamente."));
    }

    public void mostrarGraficas() {
        proteger(() -> {
            if (datosUniforme == null || datosExponencial == null || experimentos == null) {
                iniciar();
                return;
            }
            refrescarVista();
            vista.seleccionarPestana(2);
            vista.mostrarMensaje("Gráficas actualizadas correctamente.", "exito");
        });
    }

    public void compararLambdas() {
        proteger(() -> {
            double lambda = lambdaDesdeInterfaz();
            if (datosUniforme == null) {
                modelo.generarUniformes(SimulacionModel.SEMILLA_POR_DEFECTO);
                datosUniforme = modelo.prepararDatosUniforme();
            }
            experimentos = compararConMuestraActual(lambda);
            datosExponencial = modelo.prepararDatosExponencial(lambda);
            vista.fijarLambda(lambda);
            refrescarVista();
            guardarResultados();
            guardarGraficas();
            vista.seleccionarPestana(3);
            vista.mostrarMensaje(
                    "Comparación completada con λ = 0.5, 1.0 y 2.0.", "exito");
        });
    }

    public void nuevaSimulacion() {
        proteger(() -> {
            double lambda = lambdaDesdeInterfaz();
            ResultadoSimulacion resultado = modelo.simulacionCompleta(null, lambda);
            asignarResultado(resultado);
            vista.fijarLambda(lambda);
            publicar("Nueva simulación generada con una muestra aleatoria.");
        });
    }

    public Map<String, Boolean> getChequeos() {
        return chequeos;
    }

    private void transformarInterno(String mensaje) throws IOException {
        double lambda = lambdaDesdeInterfaz();
        modelo.transformadaInversa(lambda, null);
        if (experimentos == null) {
            experimentos = compararConMuestraActual(lambda);
        }
        datosExponencial = modelo.prepararDatosExponencial(lambda);
        vista.fijarLambda(lambda);
        refrescarVista();
        guardarResultados();
        guardarGraficas();
        String texto = mensaje == null
                ? String.format(Locale.US, "Transformada inversa aplicada con λ = %g.", lambda)
                : mensaje;
        vista.mostrarMensaje(texto, "exito");
    }

    private List<ExperimentoLambda> compararConMuestraActual(double lambda) {
        List<ExperimentoLambda> resultados = List.copyOf(modelo.ejecutarComparacion());
        modelo.transformadaInversa(lambda, null);
        return resultados;
    }

    private void asignarResultado(ResultadoSimulacion resultado) {
        datosUniforme = resultado.getUniforme();
        datosExponencial = resultado.getExponencial();
        experimentos = List.copyOf(resultado.getExperimentos());
    }

    private double lambdaDesdeInterfaz() {
        String texto = vista.lambdaTexto().replace(",", ".");
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar un valor de λ.");
        }
        try {
            return SimulacionModel.validarLambda(Double.parseDouble(texto));
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("El valor de λ debe ser numérico.", error);
        }
    }

    private void publicar(String mensaje) throws IOException {
        refrescarVista();
        guardarResultados();
        guardarGraficas();
        vista.mostrarMensaje(mensaje, "exito");
    }

    private void refrescarVista() {
        if (datosUniforme == null || datosExponencial == null || experimentos == null) {
            return;
        }
        vista.actualizarSemilla(modelo.getSemilla());
        vista.actualizarUniforme(datosUniforme, modelo.prepararGraficaUniforme(datosUniforme));
        vista.actualizarTransformada(datosExponencial);
        vista.actualizarTablaPrimeros(
                datosUniforme.getResumen().getPrimeros(),
                datosExponencial.getResumen().getPrimeros());
        vista.actualizarExponencial(
                datosExponencial, modelo.prepararGraficaExponencial(datosExponencial));
        vista.actualizarComparacion(
                experimentos, modelo.prepararGraficaComparacion(experimentos));
    }

    private void guardarResultados() throws IOException {
        if (datosUniforme == null || datosExponencial == null || experimentos == null) {
            return;
        }
        repositorio.guardarTablaComparativa(experimentos);
        repositorio.guardarResumen(datosUniforme, datosExponencial);
        repositorio.guardarPrimerosValores(datosUniforme, datosExponencial);
        chequeos = modelo.verificar(datosExponencial.getEstadisticas());
        String lambdas = String.join(", ", experimentos.stream()
                .map(experimento -> String.format(Locale.US, "%g", experimento.getLambda()))
                .toList());
        String contexto = String.format(Locale.US,
                "fecha=%s%ntamaño_muestra=%d%nsemilla=%s%nlambda_actual=%g%nlambdas_comparados=%s",
                LocalDateTime.now().withNano(0),
                SimulacionModel.TAMANO_MUESTRA,
                modelo.getSemilla() == null ? "aleatoria" : modelo.getSemilla(),
                datosExponencial.getLambda(),
                lambdas);
        repositorio.guardarVerificacion(chequeos, contexto);
        if (!chequeos.values().stream().allMatch(Boolean::booleanValue)) {
            vista.mostrarMensaje(
                    "Algunas validaciones fallaron; revise resultados/resultados/verificacion.txt",
                    "advertencia");
        }
    }

    private void guardarGraficas() throws IOException {
        if (datosUniforme == null || datosExponencial == null || experimentos == null) {
            return;
        }
        Files.createDirectories(rutaGraficas);
        Map<String, ? extends java.awt.Component> paneles = vista.getGraficas();
        guardarPanel(paneles.get("uniforme"), "histograma_uniforme.png");
        String sufijo = String.format(Locale.US, "%g", datosExponencial.getLambda());
        guardarPanel(paneles.get("exponencial"),
                "histograma_exponencial_lambda_" + sufijo + ".png");
        guardarPanel(paneles.get("comparacion"), "comparacion_distribuciones.png");
        for (ExperimentoLambda experimento : experimentos) {
            graficas.SimulacionGraficaExportador.guardar(
                    modelo.prepararGraficaExponencial(experimento),
                    rutaGraficas.resolve("histograma_exponencial_lambda_"
                            + String.format(Locale.US, "%g", experimento.getLambda()) + ".png"));
        }
    }

    private void guardarPanel(java.awt.Component componente, String nombre) throws IOException {
        if (!(componente instanceof graficas.ChartPanel panel)) {
            throw new IOException("No se encontró el panel de gráficas " + nombre);
        }
        panel.guardar(rutaGraficas.resolve(nombre));
    }

    private void proteger(Accion accion) {
        try {
            accion.ejecutar();
        } catch (Exception error) {
            String mensaje = error.getMessage() == null ? error.toString() : error.getMessage();
            vista.mostrarMensaje("Error: " + mensaje, "error");
        }
    }

    @FunctionalInterface
    private interface Accion {
        void ejecutar() throws Exception;
    }
}
