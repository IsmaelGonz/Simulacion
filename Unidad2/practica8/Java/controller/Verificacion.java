package controller;

import graficas.SimulacionView;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;
import models.ResultadoSimulacion;
import models.ResultadosRepository;
import models.SimulacionModel;

public final class Verificacion {
    public static void main(String[] args) throws Exception {
        Path base = Path.of("resultados").toAbsolutePath();
        Path rutaResultados = base.resolve("resultados");
        Path rutaGraficas = base.resolve("graficas");
        Files.createDirectories(rutaResultados);
        Files.createDirectories(rutaGraficas);

        SimulacionModel modelo = new SimulacionModel();
        ResultadoSimulacion resultado = modelo.simulacionCompleta(
                SimulacionModel.SEMILLA_POR_DEFECTO, SimulacionModel.LAMBDA_INICIAL);
        Map<String, Boolean> chequeos =
                new LinkedHashMap<>(modelo.verificar(resultado.getExponencial().getEstadisticas()));

        SimulacionView vista = new SimulacionView();
        ResultadosRepository repositorio = new ResultadosRepository(rutaResultados);
        SimulacionController controlador =
                new SimulacionController(modelo, vista, repositorio, rutaGraficas);

        controlador.iniciar();
        chequeos.put("inicio_simulacion_inicial", !vista.mensajeEstado().startsWith("Error"));
        controlador.generarUniformes();
        chequeos.put("boton_generar_uniformes", !vista.mensajeEstado().startsWith("Error"));
        controlador.transformar();
        chequeos.put("boton_transformar", !vista.mensajeEstado().startsWith("Error"));
        controlador.calcularEstadisticas();
        chequeos.put("boton_calcular_estadisticas", !vista.mensajeEstado().startsWith("Error"));
        controlador.mostrarGraficas();
        chequeos.put("boton_mostrar_graficas",
                !vista.mensajeEstado().startsWith("Error") && vista.pestanaSeleccionada() == 2);
        controlador.compararLambdas();
        chequeos.put("boton_comparar_lambdas",
                !vista.mensajeEstado().startsWith("Error") && vista.pestanaSeleccionada() == 3);
        controlador.nuevaSimulacion();
        chequeos.put("boton_nueva_simulacion", !vista.mensajeEstado().startsWith("Error"));

        vista.fijarTextoLambda("0");
        controlador.transformar();
        chequeos.put("rechaza_lambda_cero", vista.mensajeEstado().startsWith("Error"));
        vista.fijarTextoLambda("-1.5");
        controlador.transformar();
        chequeos.put("rechaza_lambda_negativo", vista.mensajeEstado().startsWith("Error"));
        vista.fijarTextoLambda("abc");
        controlador.transformar();
        chequeos.put("rechaza_lambda_no_numerico", vista.mensajeEstado().startsWith("Error"));

        chequeos.put("interfaz_cuatro_secciones", vista.cantidadPestanas() == 4);
        chequeos.put("interfaz_once_botones", vista.cantidadBotones() >= 11);
        chequeos.put("graficas_con_datos", vista.getGraficas().values().stream()
                .allMatch(panel -> panel.getDatos() != null));
        chequeos.put("tabla_comparativa_tres_filas", controlador.getChequeos().getOrDefault(
                "comparacion_tres_lambdas", false));

        chequeos.put("archivo_tabla_comparativa",
                Files.exists(rutaResultados.resolve("tabla_comparativa.csv")));
        chequeos.put("archivo_resumen_estadistico",
                Files.exists(rutaResultados.resolve("resumen_estadistico.csv")));
        chequeos.put("archivo_primeros_valores",
                Files.exists(rutaResultados.resolve("primeros_10_valores.csv")));
        long cantidadGraficas;
        try (Stream<Path> archivos = Files.list(rutaGraficas)) {
            cantidadGraficas = archivos
                    .filter(ruta -> ruta.toString().toLowerCase(Locale.ROOT).endsWith(".png"))
                    .count();
        }
        chequeos.put("archivos_graficas_png", cantidadGraficas >= 5);
        chequeos.putAll(controlador.getChequeos());

        String contexto = String.format(Locale.US,
                "fecha=%s%ntamaño_muestra=%d%nsemilla=%s%nlambda_actual=%g%n"
                        + "lambdas_comparados=0.5, 1, 2%ninterfaz=Swing con 4 secciones",
                LocalDateTime.now().withNano(0),
                SimulacionModel.TAMANO_MUESTRA,
                modelo.getSemilla() == null ? "aleatoria" : modelo.getSemilla(),
                List.of(0.5, 1.0, 2.0).get(0));
        repositorio.guardarVerificacion(chequeos, contexto);

        long aprobadas = chequeos.values().stream().filter(Boolean::booleanValue).count();
        System.out.println("PRUEBAS APROBADAS: " + aprobadas + "/" + chequeos.size());
        System.out.println("INFORME: " + rutaResultados.resolve("verificacion.txt"));
        if (aprobadas != chequeos.size()) {
            chequeos.forEach((nombre, estado) -> {
                if (!estado) {
                    System.out.println("FALLO: " + nombre);
                }
            });
            System.exit(1);
        }
        System.exit(0);
    }

    private Verificacion() {
    }
}
