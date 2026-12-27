package models;

/** Resultado completo de la simulación inicial. */
public final class ResultadoSimulacion {
    private final DatosUniforme uniforme;
    private final DatosExponencial exponencial;
    private final java.util.List<ExperimentoLambda> experimentos;
    private final Long semilla;

    public ResultadoSimulacion(DatosUniforme uniforme, DatosExponencial exponencial,
                               java.util.List<ExperimentoLambda> experimentos, Long semilla) {
        this.uniforme = uniforme;
        this.exponencial = exponencial;
        this.experimentos = experimentos;
        this.semilla = semilla;
    }

    public DatosUniforme getUniforme() {
        return uniforme;
    }

    public DatosExponencial getExponencial() {
        return exponencial;
    }

    public java.util.List<ExperimentoLambda> getExperimentos() {
        return experimentos;
    }

    public Long getSemilla() {
        return semilla;
    }
}
