"""Coordinación entre el modelo y la interfaz de la práctica APE 008."""

from __future__ import annotations

from datetime import datetime
from pathlib import Path
from typing import Any

from models.resultados_repository import ResultadosRepository
from models.simulacion_model import SimulacionModel
from graficas.simulacion_view import SimulacionView


class SimulacionController:
    """Recibe acciones de la vista, invoca al modelo y actualiza la presentación."""

    def __init__(
        self,
        modelo: SimulacionModel,
        vista: SimulacionView,
        repositorio: ResultadosRepository,
        ruta_graficas: str | Path,
    ) -> None:
        self.modelo = modelo
        self.vista = vista
        self.repositorio = repositorio
        self.ruta_graficas = Path(ruta_graficas)
        self.ruta_graficas.mkdir(parents=True, exist_ok=True)
        self.datos_uniforme: dict[str, Any] | None = None
        self.datos_exponencial: dict[str, Any] | None = None
        self.experimentos: tuple[Any, ...] | None = None
        self.chequeos: dict[str, bool] = {}
        self.vista.set_controlador(self)

    def iniciar(self) -> None:
        """Ejecuta la simulación inicial con la semilla y el λ por defecto."""
        self._proteger(
            self._ejecutar_completo,
            self.modelo.SEMILLA_POR_DEFECTO,
            self.modelo.LAMBDA_INICIAL,
            "Simulación inicial completada: 10 000 uniformes y λ = 0.5.",
        )

    def generar_uniformes(self) -> None:
        """Genera una nueva muestra uniforme y recalcula todos los resultados."""
        self._proteger(self._generar_uniformes)

    def transformar(self) -> None:
        """Aplica la transformada inversa con el λ introducido en la vista."""
        self._proteger(self._transformar)

    def calcular_estadisticas(self) -> None:
        """Recalcula medidas experimentales, teóricas y errores porcentuales."""
        self._proteger(self._transformar, "Estadísticas recalculadas correctamente.")

    def mostrar_graficas(self) -> None:
        """Vuelve a dibujar las gráficas con los últimos resultados disponibles."""
        self._proteger(self._mostrar_graficas)

    def comparar_lambdas(self) -> None:
        """Compara λ = 0.5, 1.0 y 2.0 usando la muestra uniforme común."""
        self._proteger(self._comparar_lambdas)

    def nueva_simulacion(self) -> None:
        """Reinicia la simulación con una nueva muestra aleatoria."""
        self._proteger(self._nueva_simulacion)

    def _nueva_simulacion(self) -> None:
        lam = self._lambda_desde_interfaz()
        self._ejecutar_completo(
            None,
            lam,
            "Nueva simulación generada con una muestra aleatoria.",
        )

    def _proteger(self, operacion: Any, *args: Any, **kwargs: Any) -> Any:
        try:
            return operacion(*args, **kwargs)
        except (ValueError, RuntimeError, OSError, TypeError) as error:
            self.vista.mostrar_mensaje(f"Error: {error}", "error")
            return None

    def _lambda_desde_interfaz(self) -> float:
        texto = self.vista.lambda_texto()
        if not texto:
            raise ValueError("Debe ingresar un valor de λ.")
        return self.modelo.validar_lambda(float(texto.replace(",", ".")))

    def _ejecutar_completo(
        self,
        semilla: int | None,
        lam: float,
        mensaje: str,
    ) -> None:
        resultado = self.modelo.simulacion_completa(semilla, lam)
        self._asignar_resultado(resultado)
        self._publicar(mensaje)

    def _generar_uniformes(self) -> None:
        lam = self._lambda_desde_interfaz()
        self.modelo.generar_uniformes(None)
        self.modelo.transformada_inversa(lam)
        resultado = {
            "uniforme": self.modelo.preparar_datos_uniforme(),
            "experimentos": self._comparar_con_muestra_actual(lam),
        }
        self.modelo.transformada_inversa(lam)
        resultado["exponencial"] = self.modelo.preparar_datos_exponencial(lam)
        resultado["semilla"] = self.modelo.semilla
        self._asignar_resultado(resultado)
        self._publicar("Nueva muestra de 10 000 uniformes generada y procesada.")

    def _comparar_con_muestra_actual(self, lam: float) -> tuple[Any, ...]:
        experimentos = self.modelo.ejecutar_comparacion()
        self.modelo.transformada_inversa(lam)
        return experimentos

    def _transformar(self, mensaje: str | None = None) -> None:
        lam = self._lambda_desde_interfaz()
        self.modelo.transformada_inversa(lam)
        if self.experimentos is None:
            self.experimentos = self._comparar_con_muestra_actual(lam)
        self.datos_exponencial = self.modelo.preparar_datos_exponencial(lam)
        self._refrescar_vista()
        self._guardar_resultados()
        self._guardar_graficas()
        texto = mensaje or f"Transformada inversa aplicada con λ = {lam:g}."
        self.vista.mostrar_mensaje(texto, "exito")

    def _mostrar_graficas(self) -> None:
        if self.datos_uniforme is None or self.datos_exponencial is None:
            self.iniciar()
            return
        self._refrescar_vista()
        self.vista.seleccionar_pestana("exponencial")
        self.vista.mostrar_mensaje("Gráficas actualizadas correctamente.", "exito")

    def _comparar_lambdas(self) -> None:
        lam = self._lambda_desde_interfaz()
        if self.datos_uniforme is None:
            self.modelo.generar_uniformes(self.modelo.SEMILLA_POR_DEFECTO)
            self.datos_uniforme = self.modelo.preparar_datos_uniforme()
        self.experimentos = self._comparar_con_muestra_actual(lam)
        self.datos_exponencial = self.modelo.preparar_datos_exponencial(lam)
        self._refrescar_vista()
        self._guardar_resultados()
        self._guardar_graficas()
        self.vista.seleccionar_pestana("comparacion")
        self.vista.mostrar_mensaje(
            "Comparación completada con λ = 0.5, 1.0 y 2.0.", "exito"
        )

    def _asignar_resultado(self, resultado: dict[str, Any]) -> None:
        self.datos_uniforme = resultado["uniforme"]
        self.datos_exponencial = resultado["exponencial"]
        self.experimentos = resultado["experimentos"]

    def _publicar(self, mensaje: str) -> None:
        self._refrescar_vista()
        self._guardar_resultados()
        self._guardar_graficas()
        self.vista.mostrar_mensaje(mensaje, "exito")

    def _refrescar_vista(self) -> None:
        if (
            self.datos_uniforme is None
            or self.datos_exponencial is None
            or self.experimentos is None
        ):
            return
        self.vista.actualizar_semilla(self.modelo.semilla)
        self.vista.actualizar_uniforme(self.datos_uniforme)
        self.vista.actualizar_transformada(self.datos_exponencial)
        self.vista.actualizar_tabla_uniformes(
            self.datos_uniforme["resumen"].primeros,
            self.datos_exponencial["resumen"].primeros,
        )
        self.vista.actualizar_exponencial(self.datos_exponencial)
        self.vista.actualizar_comparacion(self.experimentos)

    def _guardar_resultados(self) -> None:
        if (
            self.datos_uniforme is None
            or self.datos_exponencial is None
            or self.experimentos is None
        ):
            return
        estadisticas = [experimento.estadisticas for experimento in self.experimentos]
        self.repositorio.guardar_tabla_comparativa(estadisticas)
        self.repositorio.guardar_resumen(
            self.datos_uniforme["resumen"],
            self.datos_exponencial["resumen"],
            self.datos_exponencial["lambda"],
        )
        self.repositorio.guardar_primeros_valores(
            self.datos_uniforme["resumen"],
            self.datos_exponencial["resumen"],
            self.datos_exponencial["lambda"],
        )
        self.chequeos = self.modelo.verificar(
            self.datos_exponencial["estadisticas"]
        )
        self.repositorio.guardar_verificacion(
            self.chequeos,
            {
                "fecha": datetime.now().isoformat(timespec="seconds"),
                "tamano_muestra": self.modelo.TAMANO_MUESTRA,
                "semilla": self.modelo.semilla,
                "lambda_actual": self.datos_exponencial["lambda"],
                "lambdas_comparados": ", ".join(
                    f"{experimento.lam:g}" for experimento in self.experimentos
                ),
            },
        )
        if not all(self.chequeos.values()):
            self.vista.mostrar_mensaje(
                "Algunas validaciones fallaron; revise resultados/resultados/verificacion.txt",
                "advertencia",
            )

    def _guardar_graficas(self) -> None:
        if (
            self.datos_uniforme is None
            or self.datos_exponencial is None
            or self.experimentos is None
        ):
            return
        figuras = self.vista.figuras()
        self.vista.graficas.guardar_figura(
            figuras["uniforme"], self.ruta_graficas / "histograma_uniforme.png"
        )
        lam = self.datos_exponencial["lambda"]
        self.vista.graficas.guardar_figura(
            figuras["exponencial"],
            self.ruta_graficas / f"histograma_exponencial_lambda_{lam:g}.png",
        )
        self.vista.graficas.guardar_figura(
            figuras["comparacion"],
            self.ruta_graficas / "comparacion_distribuciones.png",
        )
        figura_exportacion = self.vista.graficas.crear_figura()
        for experimento in self.experimentos:
            datos = {
                "lambda": experimento.lam,
                "histograma": experimento.grafica["histograma"],
                "curva": experimento.grafica["curva"],
                "x_max": experimento.grafica["x_max"],
            }
            self.vista.graficas.dibujar_exponencial(figura_exportacion, datos)
            self.vista.graficas.guardar_figura(
                figura_exportacion,
                self.ruta_graficas
                / f"histograma_exponencial_lambda_{experimento.lam:g}.png",
            )
