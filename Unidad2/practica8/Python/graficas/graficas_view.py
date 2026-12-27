"""Componentes de presentación de gráficas de la práctica APE 008."""

from __future__ import annotations

from collections.abc import Mapping, Sequence
from pathlib import Path
from typing import Any

import matplotlib
import tkinter as tk
from matplotlib.axes import Axes
from matplotlib.backends.backend_tkagg import FigureCanvasTkAgg, NavigationToolbar2Tk
from matplotlib.figure import Figure
from tkinter import ttk


class GraficasView:
    """Dibuja y guarda figuras sin realizar cálculos estadísticos."""

    COLOR_UNIFORME = "#2E86AB"
    COLOR_TEORICA = "#E63946"
    COLOR_COMPARACION = ("#2E86AB", "#F4A261", "#2A9D8F")

    def __init__(self) -> None:
        matplotlib.rcParams.update(
            {
                "font.family": "DejaVu Sans",
                "font.size": 9,
                "axes.titlesize": 11,
                "axes.labelsize": 9,
                "axes.grid": True,
                "grid.alpha": 0.3,
                "figure.facecolor": "#FFFFFF",
                "axes.facecolor": "#FAFAFA",
                "legend.fontsize": 8,
            }
        )
        self._barras: list[NavigationToolbar2Tk] = []
        self._canvas: list[FigureCanvasTkAgg] = []

    def crear_figura(self) -> Figure:
        """Crea una figura independiente para exportar gráficas a PNG."""
        return Figure(figsize=(7.2, 4.6), dpi=160)

    def crear_canvas(self, contenedor: ttk.Frame) -> tuple[Figure, FigureCanvasTkAgg]:
        """Crea una figura de Matplotlib incrustada en un contenedor Tkinter."""
        figura = Figure(figsize=(6.4, 4.1), dpi=100)
        marco = ttk.Frame(contenedor)
        marco.pack(fill=tk.BOTH, expand=True)
        canvas = FigureCanvasTkAgg(figura, master=marco)
        canvas.get_tk_widget().pack(side=tk.TOP, fill=tk.BOTH, expand=True)
        barra = NavigationToolbar2Tk(canvas, marco)
        barra.update()
        barra.pack(side=tk.BOTTOM, fill=tk.X)
        self._barras.append(barra)
        self._canvas.append(canvas)
        return figura, canvas

    def cerrar(self) -> None:
        for barra in self._barras:
            try:
                barra.destroy()
            except tk.TclError:
                pass
        self._barras.clear()
        for canvas in self._canvas:
            try:
                canvas.get_tk_widget().destroy()
            except tk.TclError:
                pass
        self._canvas.clear()

    @staticmethod
    def _ejes(figura: Figure) -> Axes:
        figura.clear()
        return figura.add_subplot(111)

    @staticmethod
    def _refrescar(canvas: FigureCanvasTkAgg | None) -> None:
        if canvas is not None:
            canvas.draw_idle()

    def dibujar_uniforme(
        self,
        figura: Figure,
        datos: Mapping[str, Any],
        canvas: FigureCanvasTkAgg | None = None,
    ) -> None:
        """Dibuja el histograma uniforme y la densidad teórica constante."""
        ejes = self._ejes(figura)
        histograma = datos["histograma"]
        ejes.bar(
            histograma["centros"],
            histograma["densidades"],
            width=histograma["anchos"],
            color=self.COLOR_UNIFORME,
            edgecolor="#FFFFFF",
            linewidth=0.4,
            alpha=0.85,
            label="Histograma experimental",
        )
        curva = datos["densidad_teorica"]
        ejes.plot(
            curva["x"],
            curva["y"],
            color=self.COLOR_TEORICA,
            linewidth=2.2,
            label="Densidad teórica U(0,1)",
        )
        ejes.set_title("Distribución uniforme U(0,1) — 10 000 valores")
        ejes.set_xlabel("Valores aleatorios")
        ejes.set_ylabel("Densidad")
        ejes.set_xlim(0.0, 1.0)
        ejes.set_ylim(0.0, 1.35)
        ejes.legend(loc="upper right")
        figura.tight_layout()
        self._refrescar(canvas)

    def dibujar_exponencial(
        self,
        figura: Figure,
        datos: Mapping[str, Any],
        canvas: FigureCanvasTkAgg | None = None,
    ) -> None:
        """Dibuja la muestra exponencial junto con su densidad teórica."""
        ejes = self._ejes(figura)
        histograma = datos["histograma"]
        curva = datos["curva"]
        lam = datos["lambda"]
        ejes.bar(
            histograma["centros"],
            histograma["densidades"],
            width=histograma["anchos"],
            color=self.COLOR_UNIFORME,
            edgecolor="#FFFFFF",
            linewidth=0.4,
            alpha=0.85,
            label=f"Histograma experimental (λ={lam:g})",
        )
        ejes.plot(
            curva["x"],
            curva["y"],
            color=self.COLOR_TEORICA,
            linewidth=2.2,
            label=r"Densidad teórica $f(x)=\lambda e^{-\lambda x}$",
        )
        ejes.set_title(
            f"Distribución exponencial con λ={lam:g} — 10 000 variables"
        )
        ejes.set_xlabel("Valor de la variable aleatoria X")
        ejes.set_ylabel("Densidad")
        ejes.set_xlim(0.0, datos["x_max"])
        y_max = max(
            float(histograma["densidades"].max()),
            float(curva["y"].max()),
        )
        ejes.set_ylim(0.0, y_max * 1.12)
        ejes.legend(loc="upper right")
        figura.tight_layout()
        self._refrescar(canvas)

    def dibujar_comparacion(
        self,
        figura: Figure,
        series: Sequence[Mapping[str, Any]],
        canvas: FigureCanvasTkAgg | None = None,
    ) -> None:
        """Dibuja en un mismo eje las tres distribuciones exponenciales."""
        ejes = self._ejes(figura)
        y_max = 0.0
        x_max = 1.0
        for indice, serie in enumerate(series):
            color = self.COLOR_COMPARACION[indice % len(self.COLOR_COMPARACION)]
            lam = serie["lambda"]
            histograma = serie["histograma"]
            curva = serie["curva"]
            x_max = max(x_max, float(serie["x_max"]))
            ejes.bar(
                histograma["centros"],
                histograma["densidades"],
                width=histograma["anchos"],
                color=color,
                edgecolor="#FFFFFF",
                linewidth=0.2,
                alpha=0.30,
                label=f"Histograma λ={lam:g}",
            )
            ejes.plot(
                curva["x"],
                curva["y"],
                color=color,
                linewidth=2.2,
                label=f"Densidad teórica λ={lam:g}",
            )
            y_max = max(
                y_max,
                float(histograma["densidades"].max()),
                float(curva["y"].max()),
            )
        ejes.set_title("Comparación de distribuciones exponenciales por λ")
        ejes.set_xlabel("Valor de la variable aleatoria X")
        ejes.set_ylabel("Densidad")
        ejes.set_xlim(0.0, x_max)
        ejes.set_ylim(0.0, y_max * 1.12)
        ejes.legend(loc="upper right", ncol=2)
        figura.tight_layout()
        self._refrescar(canvas)

    @staticmethod
    def guardar_figura(figura: Figure, ruta: str | Path) -> Path:
        """Guarda una figura en formato PNG dentro de la carpeta indicada."""
        destino = Path(ruta)
        destino.parent.mkdir(parents=True, exist_ok=True)
        figura.savefig(destino, dpi=160, bbox_inches="tight")
        return destino
