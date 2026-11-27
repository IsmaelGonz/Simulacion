"""Lógica matemática del método de aceptación-rechazo de Von Neumann."""

from __future__ import annotations

from dataclasses import dataclass
from enum import Enum
from typing import Any

import numpy as np


class Distribucion(Enum):
    F_2X = ("f(x) = 2x", 2, "2x", lambda x: 2.0 * x)
    F_3X2 = ("f(x) = 3x²", 3, "3x²", lambda x: 3.0 * x**2)

    def __init__(self, etiqueta: str, constante_m: int, formula: str, funcion: Any) -> None:
        self.etiqueta = etiqueta
        self.constante_m = constante_m
        self.formula = formula
        self._funcion = funcion

    def densidad(self, x: np.ndarray | float) -> np.ndarray | float:
        return self._funcion(x)

    def probabilidad_aceptacion(self, x: np.ndarray | float) -> np.ndarray | float:
        return np.asarray(self.densidad(x)) / self.constante_m

    def eficiencia_teorica(self) -> float:
        return 100.0 / self.constante_m

    @classmethod
    def desde_texto(cls, texto: str) -> "Distribucion":
        normalizado = (texto or "").lower().replace("²", "2")
        return cls.F_3X2 if "3x" in normalizado else cls.F_2X


@dataclass(frozen=True)
class ResultadoSimulacion:
    distribucion: Distribucion
    candidatos_generados: int
    aceptados: int
    rechazados: int
    eficiencia_experimental: float
    eficiencia_teorica: float
    valores_aceptados: np.ndarray
    media: float
    desviacion: float
    semilla: int | None
    candidatos_x: np.ndarray
    candidatos_u: np.ndarray
    candidatos_mu: np.ndarray
    aceptados_mask: np.ndarray

    @property
    def diferencia_eficiencia(self) -> float:
        return self.eficiencia_experimental - self.eficiencia_teorica

    @property
    def es_consistente(self) -> bool:
        return self.aceptados + self.rechazados == self.candidatos_generados

    def __str__(self) -> str:
        return (
            f"{self.distribucion.etiqueta} | N={self.candidatos_generados} | "
            f"A={self.aceptados} | R={self.rechazados} | "
            f"E={self.eficiencia_experimental:.2f}% | ET={self.eficiencia_teorica:.2f}%"
        )


class ModeloAceptacionRechazo:
    """Genera muestras, aplica el criterio de Von Neumann y prepara datos de gráficas."""

    CANTIDADES_OBLIGATORIAS = (1000, 5000, 10000)

    def __init__(self) -> None:
        self._generador = np.random.default_rng()

    def simular(
        self, distribucion: Distribucion, candidatos: int, semilla: int | None = None
    ) -> ResultadoSimulacion:
        if not isinstance(distribucion, Distribucion):
            raise ValueError("Debe seleccionar una distribución válida.")
        if candidatos <= 0:
            raise ValueError("El número de candidatos debe ser mayor que cero.")

        generador = np.random.default_rng(semilla) if semilla is not None else self._generador
        x = generador.random(candidatos)
        u = generador.random(candidatos)
        mu = distribucion.constante_m * u
        aceptados_mask = mu <= np.asarray(distribucion.densidad(x), dtype=float)
        valores_aceptados = x[aceptados_mask]

        aceptados = int(valores_aceptados.size)
        rechazados = candidatos - aceptados
        eficiencia = 100.0 * aceptados / candidatos

        return ResultadoSimulacion(
            distribucion=distribucion,
            candidatos_generados=candidatos,
            aceptados=aceptados,
            rechazados=rechazados,
            eficiencia_experimental=eficiencia,
            eficiencia_teorica=distribucion.eficiencia_teorica(),
            valores_aceptados=valores_aceptados,
            media=float(np.mean(valores_aceptados)) if aceptados else 0.0,
            desviacion=float(np.std(valores_aceptados)) if aceptados else 0.0,
            semilla=semilla,
            candidatos_x=x,
            candidatos_u=u,
            candidatos_mu=mu,
            aceptados_mask=aceptados_mask,
        )

    def ejecutar_experimentos_obligatorios(
        self,
        semilla: int | None = None,
        resultado_a_reutilizar: ResultadoSimulacion | None = None,
    ) -> list[ResultadoSimulacion]:
        resultados: list[ResultadoSimulacion] = []
        for distribucion in Distribucion:
            for candidatos in self.CANTIDADES_OBLIGATORIAS:
                reutilizable = (
                    resultado_a_reutilizar is not None
                    and resultado_a_reutilizar.distribucion == distribucion
                    and resultado_a_reutilizar.candidatos_generados == candidatos
                    and resultado_a_reutilizar.semilla == semilla
                )
                resultados.append(
                    resultado_a_reutilizar
                    if reutilizable
                    else self.simular(distribucion, candidatos, semilla)
                )
        return resultados

    @staticmethod
    def preparar_histograma(resultado: ResultadoSimulacion, bins: int = 30) -> tuple[np.ndarray, np.ndarray]:
        conteos, bordes = np.histogram(
            resultado.valores_aceptados, bins=max(1, bins), range=(0.0, 1.0), density=True
        )
        centros = (bordes[:-1] + bordes[1:]) / 2.0
        return centros, conteos

    @staticmethod
    def curva_teorica(distribucion: Distribucion, puntos: int = 201) -> tuple[np.ndarray, np.ndarray]:
        x = np.linspace(0.0, 1.0, max(2, puntos))
        return x, np.asarray(distribucion.densidad(x), dtype=float)

    @staticmethod
    def primeros_valores(resultado: ResultadoSimulacion, cantidad: int = 10) -> list[float]:
        return [float(v) for v in resultado.valores_aceptados[:cantidad]]
