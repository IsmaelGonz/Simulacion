"""Construcción de las figuras comparativas de seis paneles por distribución."""

from __future__ import annotations

import os
from typing import Iterable

from matplotlib.figure import Figure

from models.modelo_aceptacion_rechazo import (
    Distribucion,
    ModeloAceptacionRechazo,
    ResultadoSimulacion,
)

AZUL = "#1e4078"
AZUL_LIMITE = "#3478be"
VERDE = "#22966e"
ROJO = "#cc4848"
GRIS = "#5c697d"


class FigurasComparativas:
    """Presenta datos ya generados por el modelo; no calcula el algoritmo."""

    BINS = 30
    PUNTOS_CURVA = 201

    def __init__(self, modelo: ModeloAceptacionRechazo) -> None:
        self.modelo = modelo

    def crear_figuras(self) -> dict[Distribucion, Figure]:
        figuras: dict[Distribucion, Figure] = {}
        for distribucion in Distribucion:
            figura = Figure(figsize=(15, 8), dpi=110, facecolor="white")
            figura.subplots(2, 3)
            figura.suptitle(
                f"Método de aceptación-rechazo — {distribucion.etiqueta}",
                fontsize=16,
                fontweight="bold",
                color=AZUL,
            )
            self._preparar_figura_vacia(figura, distribucion)
            figuras[distribucion] = figura
        return figuras

    def actualizar(
        self,
        figuras: dict[Distribucion, Figure],
        resultados: Iterable[ResultadoSimulacion],
    ) -> None:
        lista = list(resultados)
        for distribucion, figura in figuras.items():
            if not lista:
                self._preparar_figura_vacia(figura, distribucion)
                continue

            ejes = list(figura.axes)
            for indice, candidatos in enumerate(ModeloAceptacionRechazo.CANTIDADES_OBLIGATORIAS):
                resultado = self._resultado_para(lista, distribucion, candidatos)
                ax_histograma = ejes[indice]
                ax_dispersion = ejes[indice + 3]
                self._preparar_eje(ax_histograma)
                self._preparar_eje(ax_dispersion)

                if resultado is None:
                    mensaje = f"Sin datos para N = {candidatos:,}"
                    self._mensaje(ax_histograma, mensaje)
                    self._mensaje(ax_dispersion, mensaje)
                    continue

                titulo = f"N = {candidatos:,} | Efic: {resultado.eficiencia_experimental:.2f}%"
                self._dibujar_histograma(ax_histograma, resultado, distribucion, titulo)
                self._dibujar_dispersion(ax_dispersion, resultado, distribucion, titulo)

            figura.tight_layout(rect=(0.0, 0.0, 1.0, 0.95))

    def guardar(self, figuras: dict[Distribucion, Figure], directorio: str) -> None:
        os.makedirs(directorio, exist_ok=True)
        nombres = {
            Distribucion.F_2X: "grafica_distribucion_2x.png",
            Distribucion.F_3X2: "grafica_distribucion_3x2.png",
        }
        for distribucion, figura in figuras.items():
            figura.savefig(
                os.path.join(directorio, nombres[distribucion]),
                dpi=150,
                bbox_inches="tight",
                facecolor="white",
            )

    @staticmethod
    def _resultado_para(
        resultados: list[ResultadoSimulacion],
        distribucion: Distribucion,
        candidatos: int,
    ) -> ResultadoSimulacion | None:
        return next(
            (
                r
                for r in resultados
                if r.distribucion == distribucion and r.candidatos_generados == candidatos
            ),
            None,
        )

    @staticmethod
    def _preparar_eje(ax) -> None:
        ax.clear()
        ax.grid(alpha=0.25)
        ax.set_axisbelow(True)

    @staticmethod
    def _mensaje(ax, mensaje: str) -> None:
        ax.set_xticks([])
        ax.set_yticks([])
        ax.text(
            0.5,
            0.5,
            mensaje,
            ha="center",
            va="center",
            color=GRIS,
            style="italic",
            transform=ax.transAxes,
        )

    def _preparar_figura_vacia(self, figura: Figure, distribucion: Distribucion) -> None:
        for fila in range(2):
            for columna, candidatos in enumerate(ModeloAceptacionRechazo.CANTIDADES_OBLIGATORIAS):
                ax = figura.axes[fila * 3 + columna]
                self._preparar_eje(ax)
                self._mensaje(
                    ax,
                    f"Ejecute todos los experimentos\nN = {candidatos:,} — {distribucion.formula}",
                )
        figura.tight_layout(rect=(0.0, 0.0, 1.0, 0.95))

    def _dibujar_histograma(
        self,
        ax,
        resultado: ResultadoSimulacion,
        distribucion: Distribucion,
        titulo: str,
    ) -> None:
        centros, densidades = self.modelo.preparar_histograma(resultado, self.BINS)
        x, y = self.modelo.curva_teorica(distribucion, self.PUNTOS_CURVA)
        ancho = 1.0 / self.BINS

        ax.bar(
            centros,
            densidades,
            width=ancho * 0.92,
            color=VERDE,
            alpha=0.55,
            label="Muestras aceptadas",
        )
        ax.plot(x, y, color="black", linewidth=2.0, label=f"Teórica {distribucion.formula}")
        ax.set_xlim(0.0, 1.0)
        ax.set_ylim(
            0.0,
            max(3.2, float(max(densidades.max(), 0.0)) * 1.1, float(y.max()) * 1.1),
        )
        ax.set_title(titulo, fontsize=10, fontweight="bold")
        ax.set_xlabel("x", fontsize=9)
        ax.set_ylabel("Densidad f(x)", fontsize=9)
        ax.legend(loc="upper left", fontsize=7, framealpha=0.9)

    def _dibujar_dispersion(
        self,
        ax,
        resultado: ResultadoSimulacion,
        distribucion: Distribucion,
        titulo: str,
    ) -> None:
        x = resultado.candidatos_x
        mu = resultado.candidatos_mu
        aceptados = resultado.aceptados_mask
        rechazados = ~aceptados

        ax.scatter(
            x[rechazados],
            mu[rechazados],
            s=5,
            color=ROJO,
            alpha=0.45,
            linewidths=0,
            label=f"Rechazados ({resultado.rechazados:,})",
        )
        ax.scatter(
            x[aceptados],
            mu[aceptados],
            s=5,
            color=VERDE,
            alpha=0.60,
            linewidths=0,
            label=f"Aceptados ({resultado.aceptados:,})",
        )

        curva_x, curva_y = self.modelo.curva_teorica(distribucion, self.PUNTOS_CURVA)
        ax.plot(curva_x, curva_y, color="black", linewidth=2.0, label=f"f(x) = {distribucion.formula}")
        ax.axhline(
            distribucion.constante_m,
            color=AZUL_LIMITE,
            linestyle="--",
            linewidth=1.5,
            label=f"M · g(x) = {distribucion.constante_m}",
        )

        ax.set_xlim(0.0, 1.0)
        ax.set_ylim(0.0, distribucion.constante_m * 1.05)
        ax.set_title(titulo, fontsize=10, fontweight="bold")
        ax.set_xlabel("X", fontsize=9)
        ax.set_ylabel("M · U", fontsize=9)
        ax.legend(loc="upper left", fontsize=7, framealpha=0.9)
