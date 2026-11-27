package controller;

import graficas.VistaPrincipal;
import models.ModeloAceptacionRechazo;
import models.ModeloAceptacionRechazo.Distribucion;
import models.ModeloAceptacionRechazo.Resultado;

import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.util.List;

public class ControladorSimulacion {

    private final ModeloAceptacionRechazo modelo;
    private VistaPrincipal vista;

    public ControladorSimulacion(ModeloAceptacionRechazo modelo) {
        this.modelo = modelo;
    }

    public void setVista(VistaPrincipal vista) {
        this.vista = vista;
    }

    public void cambiarDistribucion(String textoDistribucion) {
        Distribucion distribucion = Distribucion.fromTexto(textoDistribucion);
        vista.establecerEstado(String.format(
                "Distribución seleccionada: %s | M = %d | R(x) = %s | eficiencia teórica = %.2f%%",
                distribucion.getEtiqueta(), distribucion.getConstanteM(),
                distribucion == Distribucion.F_2X ? "x" : "x²",
                distribucion.eficienciaTeorica()));
    }

    public void ejecutarSimulacion(String textoDistribucion, String textoCandidatos, String textoSemilla) {
        try {
            Distribucion distribucion = Distribucion.fromTexto(textoDistribucion);
            int candidatos = validarCandidatos(textoCandidatos);
            Long semilla = validarSemilla(textoSemilla);
            ejecutarEnSegundoPlano(() -> {
                Resultado resultado = modelo.simular(distribucion, candidatos, semilla);
                return List.of(resultado);
            }, "Simulación completada: " + distribucion.getEtiqueta());
        } catch (IllegalArgumentException ex) {
            vista.mostrarError(ex.getMessage());
        }
    }

    public void ejecutarTodosLosExperimentos(String textoSemilla) {
        try {
            Long semilla = validarSemilla(textoSemilla);
            ejecutarEnSegundoPlano(() -> modelo.ejecutarExperimentosObligatorios(semilla),
                    "Se ejecutaron los 6 experimentos obligatorios.");
        } catch (IllegalArgumentException ex) {
            vista.mostrarError(ex.getMessage());
        }
    }

    public void limpiarResultados() {
        vista.limpiar();
        vista.establecerEstado("Resultados y gráficas limpiados.");
    }

    private int validarCandidatos(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El número de candidatos no puede estar vacío.");
        }
        final int candidatos;
        try {
            candidatos = Integer.parseInt(texto.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El número de candidatos debe ser un entero válido.");
        }
        if (candidatos <= 0) {
            throw new IllegalArgumentException("El número de candidatos debe ser mayor que cero.");
        }
        return candidatos;
    }

    private Long validarSemilla(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(texto.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("La semilla debe ser un número entero.");
        }
    }

    private void ejecutarEnSegundoPlano(java.util.concurrent.Callable<List<Resultado>> tarea,
                                        String mensajeFinal) {
        vista.establecerEstado("Ejecutando simulación... por favor espere.");
        SwingWorker<List<Resultado>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Resultado> doInBackground() {
                try {
                    return tarea.call();
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }

            @Override
            protected void done() {
                try {
                    List<Resultado> resultados = get();
                    vista.mostrarResultados(resultados);
                    vista.establecerEstado(mensajeFinal);
                    verificarConsistencia(resultados);
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() == null ? ex : ex.getCause();
                    vista.mostrarError("No se pudo completar la simulación: " + causa.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void verificarConsistencia(List<Resultado> resultados) {
        for (Resultado resultado : resultados) {
            if (!resultado.esConsistente()) {
                vista.mostrarError("Inconsistencia detectada: aceptados + rechazados ≠ N.");
                return;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ControladorSimulacion controlador = new ControladorSimulacion(new ModeloAceptacionRechazo());
            VistaPrincipal vista = new VistaPrincipal(controlador);
            controlador.setVista(vista);
            vista.setVisible(true);
        });
    }
}
