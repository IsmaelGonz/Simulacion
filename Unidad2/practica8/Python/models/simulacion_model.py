"""Lógica matemática y estadística de la simulación APE 008."""

from __future__ import annotations

import math
import numbers
from dataclasses import dataclass
from typing import Any, Sequence

import numpy as np


@dataclass(frozen=True)
class ResumenMuestra:
    """Medidas descriptivas de una muestra generada."""

    cantidad: int
    media: float
    varianza: float
    minimo: float
    maximo: float
    primeros: tuple[float, ...]


@dataclass(frozen=True)
class Estadisticas:
    """Comparación entre medidas experimentales y teóricas."""

    lam: float
    media_teorica: float
    media_experimental: float
    varianza_teorica: float
    varianza_experimental: float
    error_media_pct: float
    error_varianza_pct: float

    def como_fila(self) -> dict[str, float]:
        """Devuelve la estadística como fila para tablas y CSV."""
        return {
            "lambda": self.lam,
            "media_teorica": self.media_teorica,
            "media_experimental": self.media_experimental,
            "varianza_teorica": self.varianza_teorica,
            "varianza_experimental": self.varianza_experimental,
            "error_media_pct": self.error_media_pct,
            "error_varianza_pct": self.error_varianza_pct,
        }


@dataclass(frozen=True)
class ExperimentoLambda:
    """Resultado completo de la simulación para un valor de lambda."""

    lam: float
    datos: np.ndarray
    estadisticas: Estadisticas
    grafica: dict[str, Any]


class SimulacionModel:
    """Genera uniformes, aplica la transformada inversa y compara resultados."""

    TAMANO_MUESTRA = 10_000
    LAMBDA_INICIAL = 0.5
    LAMBDAS_COMPARACION = (0.5, 1.0, 2.0)
    SEMILLA_POR_DEFECTO = 20261127
    EPSILON = np.finfo(float).eps

    def __init__(self) -> None:
        self._uniformes: np.ndarray | None = None
        self._exponenciales: np.ndarray | None = None
        self._lambda_actual: float | None = None
        self._semilla: int | None = None
        self._experimentos: tuple[ExperimentoLambda, ...] | None = None

    @staticmethod
    def validar_lambda(lam: Any) -> float:
        """Valida que lambda sea un número real, finito y mayor que cero."""
        if isinstance(lam, bool) or not isinstance(lam, numbers.Real):
            raise ValueError("λ debe ser un número real.")
        valor = float(lam)
        if not math.isfinite(valor) or valor <= 0.0:
            raise ValueError("λ debe ser mayor que cero y finito.")
        return valor

    @property
    def uniformes(self) -> np.ndarray:
        """Devuelve una copia de la muestra uniforme actual."""
        if self._uniformes is None:
            raise RuntimeError("Primero debe generar los números uniformes.")
        return self._uniformes.copy()

    @property
    def exponenciales(self) -> np.ndarray:
        """Devuelve una copia de la muestra exponencial actual."""
        if self._exponenciales is None:
            raise RuntimeError("Primero debe aplicar la transformada inversa.")
        return self._exponenciales.copy()

    @property
    def lambda_actual(self) -> float:
        """Devuelve el lambda usado en la última transformación."""
        if self._lambda_actual is None:
            return self.LAMBDA_INICIAL
        return self._lambda_actual

    @property
    def semilla(self) -> int | None:
        """Devuelve la semilla de la muestra uniforme actual."""
        return self._semilla

    def generar_uniformes(self, semilla: int | None = None) -> np.ndarray:
        """Genera exactamente 10 000 uniformes en el intervalo abierto (0, 1)."""
        generador = np.random.default_rng(semilla)
        valores = generador.random(self.TAMANO_MUESTRA)
        valores = np.clip(valores, self.EPSILON, 1.0 - self.EPSILON)
        if not np.all(np.isfinite(valores)) or not np.all(
            (valores > 0.0) & (valores < 1.0)
        ):
            raise RuntimeError("La muestra uniforme contiene valores fuera de (0, 1).")
        self._uniformes = valores
        self._semilla = semilla
        self._exponenciales = None
        self._lambda_actual = None
        self._experimentos = None
        return valores.copy()

    def transformada_inversa(
        self,
        lam: float | None = None,
        uniformes: np.ndarray | None = None,
    ) -> np.ndarray:
        """Aplica X = -ln(1 - U) / λ con log1p para estabilidad numérica."""
        valor_lambda = self.validar_lambda(
            self.lambda_actual if lam is None else lam
        )
        if uniformes is None:
            if self._uniformes is None:
                self.generar_uniformes(self.SEMILLA_POR_DEFECTO)
            datos_u = self._uniformes
        else:
            datos_u = np.asarray(uniformes, dtype=float)

        if datos_u.ndim != 1 or datos_u.size != self.TAMANO_MUESTRA:
            raise ValueError("La muestra uniforme debe tener 10 000 valores.")
        if not np.all(np.isfinite(datos_u)) or not np.all(
            (datos_u > 0.0) & (datos_u < 1.0)
        ):
            raise ValueError("Todos los uniformes deben estar en (0, 1).")

        u = np.clip(datos_u, self.EPSILON, 1.0 - self.EPSILON)
        datos_x = -np.log1p(-u) / valor_lambda
        if not np.all(np.isfinite(datos_x)) or np.any(datos_x < 0.0):
            raise RuntimeError("La transformada produjo valores inválidos.")

        self._exponenciales = datos_x
        self._lambda_actual = valor_lambda
        return datos_x.copy()

    @staticmethod
    def resumir(datos: np.ndarray, cantidad: int = 10) -> ResumenMuestra:
        """Calcula cantidad, media, varianza poblacional y primeros valores."""
        arreglo = np.asarray(datos, dtype=float)
        if arreglo.size == 0:
            raise ValueError("La muestra no puede estar vacía.")
        return ResumenMuestra(
            cantidad=int(arreglo.size),
            media=float(np.mean(arreglo)),
            varianza=float(np.var(arreglo, ddof=0)),
            minimo=float(np.min(arreglo)),
            maximo=float(np.max(arreglo)),
            primeros=tuple(float(valor) for valor in arreglo[:cantidad]),
        )

    def resumen_uniformes(self) -> ResumenMuestra:
        """Resume la muestra uniforme actual."""
        return self.resumir(self.uniformes)

    def resumen_exponenciales(self) -> ResumenMuestra:
        """Resume la muestra exponencial actual."""
        return self.resumir(self.exponenciales)

    def calcular_estadisticas(
        self,
        lam: float | None = None,
        datos: np.ndarray | None = None,
    ) -> Estadisticas:
        """Compara media y varianza experimentales con sus valores teóricos."""
        valor_lambda = self.validar_lambda(
            self.lambda_actual if lam is None else lam
        )
        arreglo = self.exponenciales if datos is None else np.asarray(datos, float)
        if arreglo.size == 0:
            raise ValueError("La muestra exponencial no puede estar vacía.")

        media_teorica = 1.0 / valor_lambda
        varianza_teorica = 1.0 / valor_lambda**2
        media_experimental = float(np.mean(arreglo))
        varianza_experimental = float(np.var(arreglo, ddof=0))
        error_media = (
            abs(media_experimental - media_teorica) / media_teorica * 100.0
        )
        error_varianza = (
            abs(varianza_experimental - varianza_teorica)
            / varianza_teorica
            * 100.0
        )
        return Estadisticas(
            lam=valor_lambda,
            media_teorica=media_teorica,
            media_experimental=media_experimental,
            varianza_teorica=varianza_teorica,
            varianza_experimental=varianza_experimental,
            error_media_pct=error_media,
            error_varianza_pct=error_varianza,
        )

    @staticmethod
    def preparar_histograma(
        datos: np.ndarray,
        bins: int = 50,
        rango: tuple[float, float] | None = None,
    ) -> dict[str, Any]:
        """Prepara densidades, bordes y centros para un histograma."""
        if bins <= 0:
            raise ValueError("El número de clases debe ser positivo.")
        densidades, bordes = np.histogram(datos, bins=bins, range=rango, density=True)
        anchos = np.diff(bordes)
        return {
            "densidades": densidades,
            "bordes": bordes,
            "centros": bordes[:-1] + anchos / 2.0,
            "anchos": anchos,
            "rango": (float(bordes[0]), float(bordes[-1])),
        }

    def preparar_datos_uniforme(self) -> dict[str, Any]:
        """Prepara el histograma uniforme y su densidad teórica."""
        histograma = self.preparar_histograma(
            self.uniformes, bins=50, rango=(0.0, 1.0)
        )
        return {
            "histograma": histograma,
            "densidad_teorica": {
                "x": np.array([0.0, 1.0]),
                "y": np.array([1.0, 1.0]),
            },
            "resumen": self.resumen_uniformes(),
        }

    @staticmethod
    def preparar_curva_exponencial(
        lam: float,
        x_max: float,
        puntos: int = 300,
    ) -> dict[str, np.ndarray]:
        """Prepara la curva de densidad teórica f(x) = λe^(-λx)."""
        valor_lambda = SimulacionModel.validar_lambda(lam)
        if x_max <= 0.0:
            raise ValueError("El límite superior del eje X debe ser positivo.")
        x = np.linspace(0.0, x_max, puntos)
        y = valor_lambda * np.exp(-valor_lambda * x)
        return {"x": x, "y": y}

    @staticmethod
    def limite_grafico_exponencial(
        datos: np.ndarray,
        lam: float,
    ) -> float:
        """Calcula un límite X adecuado para la gráfica exponencial."""
        valor_lambda = SimulacionModel.validar_lambda(lam)
        cuantil = float(np.quantile(datos, 0.995))
        return float(min(max(cuantil, 3.0 / valor_lambda), 6.0 / valor_lambda))

    def preparar_datos_exponencial(self, lam: float | None = None) -> dict[str, Any]:
        """Prepara histograma, curva teórica y estadísticas del lambda actual."""
        valor_lambda = self.validar_lambda(
            self.lambda_actual if lam is None else lam
        )
        if lam is not None and self.lambda_actual != valor_lambda:
            self.transformada_inversa(valor_lambda)
        datos = self.exponenciales
        x_max = self.limite_grafico_exponencial(datos, valor_lambda)
        return {
            "lambda": valor_lambda,
            "histograma": self.preparar_histograma(
                datos, bins=60, rango=(0.0, x_max)
            ),
            "curva": self.preparar_curva_exponencial(valor_lambda, x_max),
            "estadisticas": self.calcular_estadisticas(valor_lambda, datos),
            "resumen": self.resumir(datos),
            "x_max": x_max,
        }

    def ejecutar_comparacion(
        self,
        lambdas: Sequence[float] | None = None,
    ) -> tuple[ExperimentoLambda, ...]:
        """Genera y compara 10 000 exponenciales por lambda con una muestra común."""
        valores = self.LAMBDAS_COMPARACION if lambdas is None else tuple(lambdas)
        if len(valores) == 0:
            raise ValueError("Debe proporcionar al menos un valor de λ.")
        if self._uniformes is None:
            self.generar_uniformes(self.SEMILLA_POR_DEFECTO)
        uniformes_comunes = self.uniformes

        limites: list[float] = []
        transformaciones: list[np.ndarray] = []
        for valor in valores:
            lam = self.validar_lambda(valor)
            datos = self.transformada_inversa(lam, uniformes_comunes)
            transformaciones.append(datos)
            limites.append(
                self.limite_grafico_exponencial(datos, lam)
            )

        x_max = float(max(limites))
        experimentos: list[ExperimentoLambda] = []
        for valor, datos in zip(valores, transformaciones):
            lam = self.validar_lambda(valor)
            estadisticas = self.calcular_estadisticas(lam, datos)
            grafica = {
                "histograma": self.preparar_histograma(
                    datos, bins=60, rango=(0.0, x_max)
                ),
                "curva": self.preparar_curva_exponencial(lam, x_max),
                "x_max": x_max,
            }
            experimentos.append(
                ExperimentoLambda(
                    lam=lam,
                    datos=datos.copy(),
                    estadisticas=estadisticas,
                    grafica=grafica,
                )
            )
        self._experimentos = tuple(experimentos)
        return self.experimentos

    @property
    def experimentos(self) -> tuple[ExperimentoLambda, ...]:
        """Devuelve los experimentos de comparación disponibles."""
        if self._experimentos is None:
            raise RuntimeError("Primero debe ejecutar la comparación de λ.")
        return self._experimentos

    def simulacion_completa(
        self,
        semilla: int | None = None,
        lam: float = LAMBDA_INICIAL,
    ) -> dict[str, Any]:
        """Ejecuta los cinco algoritmos de la práctica en una sola llamada."""
        self.generar_uniformes(semilla)
        self.transformada_inversa(lam)
        uniforme = self.preparar_datos_uniforme()
        experimentos = self.ejecutar_comparacion()
        self.transformada_inversa(lam)
        return {
            "uniforme": uniforme,
            "exponencial": self.preparar_datos_exponencial(lam),
            "experimentos": experimentos,
            "semilla": self.semilla,
        }

    def verificar(self, estadisticas: Estadisticas) -> dict[str, bool]:
        """Comprueba las condiciones numéricas exigidas por la práctica."""
        uniformes = self.uniformes
        exponenciales = self.exponenciales
        u = np.clip(uniformes, self.EPSILON, 1.0 - self.EPSILON)
        muestra_comun = all(
            np.array_equal(
                experimento.datos,
                -np.log1p(-u) / experimento.lam,
            )
            for experimento in self.experimentos
        )
        return {
            "uniformes_10000": uniformes.size == self.TAMANO_MUESTRA,
            "uniformes_en_intervalo": bool(
                np.all((uniformes > 0.0) & (uniformes < 1.0))
            ),
            "lambda_valido": self.validar_lambda(estadisticas.lam) > 0.0,
            "exponenciales_no_negativos": bool(np.all(exponenciales >= 0.0)),
            "exponenciales_10000": exponenciales.size == self.TAMANO_MUESTRA,
            "media_teorica_correcta": math.isclose(
                estadisticas.media_teorica, 1.0 / estadisticas.lam
            ),
            "varianza_teorica_correcta": math.isclose(
                estadisticas.varianza_teorica, 1.0 / estadisticas.lam**2
            ),
            "errores_no_negativos": (
                estadisticas.error_media_pct >= 0.0
                and estadisticas.error_varianza_pct >= 0.0
            ),
            "comparacion_tres_lambdas": len(self.experimentos) == 3,
            "muestra_uniforme_comun": bool(muestra_comun),
        }
