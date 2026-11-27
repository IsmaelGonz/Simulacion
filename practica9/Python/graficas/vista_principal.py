"""Interfaz gráfica Tkinter con gráficas Matplotlib embebidas."""

from __future__ import annotations

import os
import sys
import traceback
import tkinter as tk
from tkinter import messagebox, ttk
from typing import TYPE_CHECKING

import matplotlib

if sys.argv[0].endswith("main.py") or "pytest" in sys.argv[0]:
    try:
        matplotlib.use("TkAgg")
    except Exception as ex:
        print(f"No se pudo seleccionar el backend TkAgg: {ex}", file=sys.stderr)

import matplotlib.pyplot as plt
from matplotlib.backends.backend_tkagg import FigureCanvasTkAgg
from matplotlib.figure import Figure
import numpy as np

from graficas.figuras_comparativas import FigurasComparativas
from models.modelo_aceptacion_rechazo import (
    Distribucion,
    ModeloAceptacionRechazo,
    ResultadoSimulacion,
)

if TYPE_CHECKING:
    from controller.controlador_simulacion import ControladorSimulacion

DIRECTORIO_PROYECTO = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RUTA_RESULTADOS = os.path.join(DIRECTORIO_PROYECTO, "results")
RUTA_GRAFICAS = os.path.join(RUTA_RESULTADOS, "graficas")
RUTA_TABLA = os.path.join(RUTA_RESULTADOS, "resultados", "tabla_resultados.csv")
RUTA_FIGURAS_COMPARATIVAS = os.path.join(DIRECTORIO_PROYECTO, "resultados")

COLORES = {
    "azul": "#1e4078",
    "azul_claro": "#3478be",
    "naranja": "#e27e22",
    "verde": "#22966e",
    "rojo": "#cc4848",
    "gris": "#5c697d",
}


class VistaPrincipal(tk.Tk):
    """Ventana principal: únicamente presenta datos, nunca calcula el algoritmo."""

    def __init__(self, controlador: "ControladorSimulacion | None" = None) -> None:
        super().__init__()
        self.controlador = controlador
        self.resultados: list[ResultadoSimulacion] = []
        self.modelo_graficas = ModeloAceptacionRechazo()
        self.figuras_comparativas = FigurasComparativas(self.modelo_graficas)
        self.figuras_comp: dict[Distribucion, Figure] = {}
        self.canvas_comp: dict[Distribucion, FigureCanvasTkAgg] = {}

        self.title("Práctica 9 — Método de aceptación-rechazo de Von Neumann")
        self.geometry("1280x920")
        self.minsize(1060, 760)
        self.configure(bg="#f4f7fc")

        self.distribucion_var = tk.StringVar(value=Distribucion.F_2X.etiqueta + "  (M = 2, R = x)")
        self.candidatos_var = tk.StringVar(value="1000")
        self.semilla_var = tk.StringVar(value="")
        self.estado_var = tk.StringVar(value="Listo. Introduzca los parámetros y ejecute una simulación.")
        self.detalle_var = tk.StringVar(value=" ")
        self.tarjetas_vars: list[tk.StringVar] = [tk.StringVar(value="—") for _ in range(5)]

        self._construir_interfaz()

    def asignar_controlador(self, controlador: "ControladorSimulacion") -> None:
        self.controlador = controlador

    def _construir_interfaz(self) -> None:
        contenedor = ttk.Frame(self, padding=(18, 16))
        contenedor.pack(fill=tk.BOTH, expand=True)
        contenedor.columnconfigure(0, weight=1)
        contenedor.rowconfigure(3, weight=1)

        self._crear_cabecera(contenedor)
        self._crear_controles(contenedor)
        self._crear_tarjetas(contenedor)
        self._crear_graficas(contenedor)
        self._crear_tabla(contenedor)
        self._crear_estado()

    def _crear_cabecera(self, padre: ttk.Frame) -> None:
        cabecera = ttk.Frame(padre)
        cabecera.grid(row=0, column=0, sticky="ew", pady=(0, 10))
        titulo = tk.Label(
            cabecera,
            text="PRÁCTICA 9 — MÉTODO DE ACEPTACIÓN-RECHAZO DE VON NEUMANN",
            font=("Segoe UI", 18, "bold"),
            fg=COLORES["azul"],
            bg="#f4f7fc",
        )
        titulo.pack(anchor="w")
        descripcion = tk.Label(
            cabecera,
            text=(
                "Se generan candidatos X y U uniformes en (0,1). Se calcula R = f(X)/(M·g(X)) y se acepta X "
                "si U ≤ R. La eficiencia experimental es E = (NA/NG)·100."
            ),
            font=("Segoe UI", 10),
            fg=COLORES["gris"],
            bg="#f4f7fc",
            wraplength=1200,
            justify="left",
        )
        descripcion.pack(anchor="w")

    def _crear_controles(self, padre: ttk.Frame) -> None:
        marco = ttk.LabelFrame(padre, text=" Configuración de la simulación ", padding=12)
        marco.grid(row=1, column=0, sticky="ew", pady=(0, 10))
        for columna in range(5):
            marco.columnconfigure(columna, weight=1)

        ttk.Label(marco, text="Distribución objetivo", font=("Segoe UI", 9, "bold")).grid(
            row=0, column=0, sticky="w"
        )
        opciones = [
            Distribucion.F_2X.etiqueta + "  (M = 2, R = x)",
            Distribucion.F_3X2.etiqueta + "  (M = 3, R = x²)",
        ]
        ttk.Combobox(
            marco, textvariable=self.distribucion_var, values=opciones, state="readonly"
        ).grid(row=1, column=0, sticky="ew", padx=(0, 12))

        ttk.Label(marco, text="Número de candidatos (N)", font=("Segoe UI", 9, "bold")).grid(
            row=0, column=1, sticky="w"
        )
        ttk.Entry(marco, textvariable=self.candidatos_var).grid(row=1, column=1, sticky="ew", padx=(0, 12))

        ttk.Label(marco, text="Semilla aleatoria (opcional)", font=("Segoe UI", 9, "bold")).grid(
            row=0, column=2, sticky="w"
        )
        ttk.Entry(marco, textvariable=self.semilla_var).grid(row=1, column=2, sticky="ew", padx=(0, 12))

        ttk.Label(marco, text="Criterio de aceptación", font=("Segoe UI", 9, "bold")).grid(
            row=0, column=3, sticky="w"
        )
        ttk.Label(marco, text="U ≤ f(X) / M").grid(row=1, column=3, sticky="w")

        botones = ttk.Frame(marco)
        botones.grid(row=0, column=4, rowspan=2, sticky="ew")
        ttk.Button(
            botones, text="Ejecutar simulación", command=self._al_ejecutar
        ).pack(fill=tk.X, pady=2)
        ttk.Button(
            botones, text="Ejecutar todos los experimentos", command=self._al_ejecutar_todos
        ).pack(fill=tk.X, pady=2)
        ttk.Button(botones, text="Limpiar resultados", command=self._al_limpiar).pack(fill=tk.X, pady=2)

        self.distribucion_var.trace_add("write", lambda *_: self._al_cambiar_distribucion())

    def _crear_tarjetas(self, padre: ttk.Frame) -> None:
        marco = ttk.Frame(padre)
        marco.grid(row=2, column=0, sticky="ew", pady=(0, 10))
        marco.columnconfigure(list(range(5)), weight=1)
        titulos = [
            ("Total de candidatos", COLORES["azul"]),
            ("Candidatos aceptados", COLORES["verde"]),
            ("Candidatos rechazados", COLORES["rojo"]),
            ("Eficiencia experimental", COLORES["naranja"]),
            ("Eficiencia teórica", COLORES["azul_claro"]),
        ]
        for i, (titulo, color) in enumerate(titulos):
            tarjeta = tk.Frame(marco, bg="white", highlightbackground="#d7e0ee", highlightthickness=1)
            tarjeta.grid(row=0, column=i, sticky="ew", padx=5, ipadx=10, ipady=10)
            tk.Label(tarjeta, text=titulo, font=("Segoe UI", 9, "bold"), fg=COLORES["gris"], bg="white").pack(
                anchor="w"
            )
            tk.Label(
                tarjeta, textvariable=self.tarjetas_vars[i], font=("Segoe UI", 17, "bold"), fg=color, bg="white"
            ).pack(anchor="w")

    def _crear_graficas(self, padre: ttk.Frame) -> None:
        marco = ttk.LabelFrame(padre, text=" Gráficas estadísticas ", padding=10)
        marco.grid(row=3, column=0, sticky="nsew", pady=(0, 10))
        marco.columnconfigure(0, weight=1)
        marco.rowconfigure(1, weight=1)

        cabecera = ttk.Frame(marco)
        cabecera.grid(row=0, column=0, sticky="ew")
        ttk.Label(cabecera, textvariable=self.detalle_var, font=("Segoe UI", 9), foreground=COLORES["gris"]).pack(
            side=tk.RIGHT
        )

        self.notebook = ttk.Notebook(marco)
        self.notebook.grid(row=1, column=0, sticky="nsew")

        self.figuras: dict[str, Figure] = {}
        self.canvas: dict[str, FigureCanvasTkAgg] = {}
        for nombre in ("Densidad e histograma", "Aceptados y rechazados", "Comparación de eficiencia"):
            pestana = ttk.Frame(self.notebook)
            self.notebook.add(pestana, text=nombre)
            pestana.columnconfigure(0, weight=1)
            pestana.rowconfigure(0, weight=1)
            figura = Figure(figsize=(11, 3.4), dpi=100, facecolor="white")
            lienzo = FigureCanvasTkAgg(figura, master=pestana)
            lienzo.get_tk_widget().grid(row=0, column=0, sticky="nsew")
            self.figuras[nombre] = figura
            self.canvas[nombre] = lienzo
            self._dibujar_vacio(figura, "Ejecute una simulación para generar esta gráfica.", nombre)
            lienzo.draw()

        self.figuras_comp = self.figuras_comparativas.crear_figuras()
        for distribucion in Distribucion:
            pestana = ttk.Frame(self.notebook)
            self.notebook.add(pestana, text=f"Figura f(x) = {distribucion.formula} — 6 paneles")
            pestana.columnconfigure(0, weight=1)
            pestana.rowconfigure(0, weight=1)
            lienzo = FigureCanvasTkAgg(self.figuras_comp[distribucion], master=pestana)
            lienzo.get_tk_widget().grid(row=0, column=0, sticky="nsew")
            self.canvas_comp[distribucion] = lienzo
            lienzo.draw()

    def _crear_tabla(self, padre: ttk.Frame) -> None:
        marco = ttk.LabelFrame(padre, text=" Tabla comparativa de experimentos ", padding=8)
        marco.grid(row=4, column=0, sticky="ew")
        columnas = (
            "Distribución", "N", "Aceptados", "Rechazados",
            "Eficiencia exp. (%)", "Eficiencia teórica (%)", "Diferencia (%)",
        )
        self.tabla = ttk.Treeview(marco, columns=columnas, show="headings", height=6)
        for columna in columnas:
            self.tabla.heading(columna, text=columna)
            self.tabla.column(columna, anchor=tk.CENTER, width=155 if columna == "Distribución" else 130)
        barras = ttk.Scrollbar(marco, orient=tk.VERTICAL, command=self.tabla.yview)
        self.tabla.configure(yscrollcommand=barras.set)
        self.tabla.pack(side=tk.LEFT, fill=tk.BOTH, expand=True)
        barras.pack(side=tk.RIGHT, fill=tk.Y)

    def _crear_estado(self) -> None:
        barra = tk.Frame(self, bg="#e8eef7")
        barra.pack(side=tk.BOTTOM, fill=tk.X)
        tk.Label(
            barra, textvariable=self.estado_var, font=("Segoe UI", 10), fg=COLORES["azul"], bg="#e8eef7"
        ).pack(anchor="w", padx=12, pady=7)

    def _controlador_activo(self) -> "ControladorSimulacion | None":
        if self.controlador is None:
            self.mostrar_error("El controlador no está conectado con la vista.")
            return None
        return self.controlador

    def _al_ejecutar(self) -> None:
        controlador = self._controlador_activo()
        if controlador is not None:
            controlador.ejecutar_simulacion(
                self.distribucion_var.get(), self.candidatos_var.get(), self.semilla_var.get()
            )

    def _al_ejecutar_todos(self) -> None:
        controlador = self._controlador_activo()
        if controlador is not None:
            controlador.ejecutar_todos_los_experimentos(self.semilla_var.get())

    def _al_limpiar(self) -> None:
        controlador = self._controlador_activo()
        if controlador is not None:
            controlador.limpiar_resultados()

    def _al_cambiar_distribucion(self) -> None:
        controlador = self._controlador_activo()
        if controlador is not None:
            controlador.cambiar_distribucion(self.distribucion_var.get())

    def establecer_estado(self, mensaje: str) -> None:
        self.estado_var.set(mensaje)

    def mostrar_error(self, mensaje: str) -> None:
        messagebox.showerror("Validación", mensaje, parent=self)
        self.estado_var.set("Error: " + mensaje)

    def _informar_error_interno(self, contexto: str, ex: Exception) -> None:
        detalle = f"{type(ex).__name__}: {ex}"
        print(f"{contexto}: {detalle}\n{traceback.format_exc()}", file=sys.stderr)
        self.mostrar_error(f"{contexto}.\nDetalle: {detalle}")

    def establecer_distribucion(self, texto: str) -> None:
        self.distribucion_var.set(texto)

    def mostrar_resultados(self, resultados: list[ResultadoSimulacion]) -> None:
        try:
            self.resultados = list(resultados)
            for fila in self.tabla.get_children():
                self.tabla.delete(fila)
            for r in resultados:
                self.tabla.insert("", tk.END, values=(
                    r.distribucion.etiqueta,
                    f"{r.candidatos_generados:,}",
                    f"{r.aceptados:,}",
                    f"{r.rechazados:,}",
                    f"{r.eficiencia_experimental:.2f}",
                    f"{r.eficiencia_teorica:.2f}",
                    f"{r.diferencia_eficiencia:+.2f}",
                ))
            self._exportar_tabla(resultados)
            self.mostrar_detalle(resultados[-1] if resultados else None)
            self._dibujar_eficiencia(resultados)
        except Exception as ex:
            self._informar_error_interno("No se pudieron actualizar los resultados y las gráficas", ex)

    def mostrar_figuras(self, resultados: list[ResultadoSimulacion]) -> None:
        try:
            self.figuras_comparativas.actualizar(self.figuras_comp, resultados)
            self.figuras_comparativas.guardar(self.figuras_comp, RUTA_FIGURAS_COMPARATIVAS)
            for lienzo in self.canvas_comp.values():
                lienzo.draw_idle()
        except Exception as ex:
            self._informar_error_interno("No se pudieron generar las figuras comparativas", ex)

    def mostrar_detalle(self, resultado: ResultadoSimulacion | None) -> None:
        if resultado is None:
            for variable in self.tarjetas_vars:
                variable.set("—")
            self.detalle_var.set(" ")
            self._dibujar_vacio(self.figuras["Densidad e histograma"], "Sin datos de histograma.",
                                "Densidad e histograma")
            self._dibujar_vacio(self.figuras["Aceptados y rechazados"], "Sin datos de aceptación.",
                                "Aceptados y rechazados")
        else:
            self.tarjetas_vars[0].set(f"{resultado.candidatos_generados:,}")
            self.tarjetas_vars[1].set(f"{resultado.aceptados:,}")
            self.tarjetas_vars[2].set(f"{resultado.rechazados:,}")
            self.tarjetas_vars[3].set(f"{resultado.eficiencia_experimental:.2f} %")
            self.tarjetas_vars[4].set(f"{resultado.eficiencia_teorica:.2f} %")
            self.detalle_var.set(
                f"{resultado.distribucion.etiqueta} | N = {resultado.candidatos_generados:,} | "
                f"media = {resultado.media:.4f} | desv. = {resultado.desviacion:.4f} | "
                f"semilla = {resultado.semilla if resultado.semilla is not None else 'aleatoria'}"
            )
            self._dibujar_densidad(resultado)
            self._dibujar_aceptacion(resultado)

    def limpiar(self) -> None:
        try:
            self.resultados.clear()
            for fila in self.tabla.get_children():
                self.tabla.delete(fila)
            if os.path.exists(RUTA_TABLA):
                os.remove(RUTA_TABLA)
            self.mostrar_detalle(None)
            self._dibujar_vacio(self.figuras["Comparación de eficiencia"], "Sin datos de eficiencia.",
                                "Comparación de eficiencia")
            self.figuras_comparativas.actualizar(self.figuras_comp, [])
            for lienzo in self.canvas_comp.values():
                lienzo.draw_idle()
        except Exception as ex:
            self._informar_error_interno("No se pudo limpiar los resultados", ex)

    @staticmethod
    def _preparar(figura: Figure) -> plt.Axes:
        figura.clear()
        ejes = figura.add_subplot(111)
        ejes.grid(alpha=0.25)
        ejes.spines["top"].set_visible(False)
        ejes.spines["right"].set_visible(False)
        return ejes

    def _dibujar_vacio(self, figura: Figure, mensaje: str, nombre: str) -> None:
        ejes = self._preparar(figura)
        ejes.text(0.5, 0.5, mensaje, ha="center", va="center", color=COLORES["gris"], style="italic")
        ejes.set_xticks([])
        ejes.set_yticks([])
        self.canvas[nombre].draw_idle()

    def _dibujar_densidad(self, resultado: ResultadoSimulacion) -> None:
        nombre = "Densidad e histograma"
        figura = self.figuras[nombre]
        ejes = self._preparar(figura)
        centros, densidades = self.modelo_graficas.preparar_histograma(resultado, 30)
        x, y = self.modelo_graficas.curva_teorica(resultado.distribucion)
        ancho = 1.0 / 30
        ejes.bar(centros, densidades, width=ancho * 0.92, alpha=0.7, color=COLORES["azul_claro"],
                 label="Histograma normalizado")
        ejes.plot(x, y, color=COLORES["naranja"], linewidth=2.5,
                  label=f"Densidad teórica {resultado.distribucion.formula}")
        ejes.set_xlim(0, 1)
        ejes.set_ylim(0, max(3.2, float(np.max(densidades)) * 1.1,
                             float(np.max(np.asarray(y, dtype=float))) * 1.1))
        ejes.set_xlabel("Valor de X")
        ejes.set_ylabel("Densidad de probabilidad")
        ejes.legend(loc="upper left", fontsize=9)
        figura.tight_layout()
        self.canvas[nombre].draw_idle()
        self._guardar(figura, "distribucion_e_histograma.png")

    def _dibujar_aceptacion(self, resultado: ResultadoSimulacion) -> None:
        nombre = "Aceptados y rechazados"
        figura = self.figuras[nombre]
        ejes = self._preparar(figura)
        valores = [resultado.aceptados, resultado.rechazados]
        porcentajes = [
            100.0 * resultado.aceptados / resultado.candidatos_generados,
            100.0 * resultado.rechazados / resultado.candidatos_generados,
        ]
        barras = ejes.bar(["Aceptados", "Rechazados"], valores,
                          color=[COLORES["verde"], COLORES["rojo"]], width=0.5)
        ejes.bar_label(barras, labels=[f"{v:,} ({p:.1f} %)" for v, p in zip(valores, porcentajes)],
                       padding=4, fontsize=9)
        ejes.set_ylim(0, max(valores) * 1.15)
        ejes.set_ylabel("Número de candidatos")
        ejes.set_xlabel("Estado del candidato")
        figura.tight_layout()
        self.canvas[nombre].draw_idle()
        self._guardar(figura, "aceptados_y_rechazados.png")

    def _dibujar_eficiencia(self, resultados: list[ResultadoSimulacion]) -> None:
        nombre = "Comparación de eficiencia"
        figura = self.figuras[nombre]
        if not resultados:
            self._dibujar_vacio(figura, "Ejecute los experimentos para comparar eficiencias.", nombre)
            return
        ejes = self._preparar(figura)
        etiquetas = [f"{r.distribucion.formula}\nN={r.candidatos_generados:,}" for r in resultados]
        experimentales = [r.eficiencia_experimental for r in resultados]
        teoricas = [r.eficiencia_teorica for r in resultados]
        posiciones = np.arange(len(resultados))
        ancho = 0.36
        ejes.bar(posiciones - ancho / 2, experimentales, ancho, label="Experimental",
                 color=COLORES["azul_claro"])
        ejes.bar(posiciones + ancho / 2, teoricas, ancho, label="Teórica", color=COLORES["naranja"])
        ejes.set_xticks(posiciones, etiquetas, fontsize=8)
        ejes.set_ylim(0, 60)
        ejes.set_ylabel("Eficiencia (%)")
        ejes.set_xlabel("Número de candidatos (N)")
        ejes.legend(loc="upper right", fontsize=9)
        figura.tight_layout()
        self.canvas[nombre].draw_idle()
        self._guardar(figura, "comparacion_eficiencia.png")

    @staticmethod
    def _guardar(figura: Figure, nombre: str) -> None:
        os.makedirs(RUTA_GRAFICAS, exist_ok=True)
        figura.savefig(os.path.join(RUTA_GRAFICAS, nombre), dpi=120, bbox_inches="tight")

    @staticmethod
    def _exportar_tabla(resultados: list[ResultadoSimulacion]) -> None:
        os.makedirs(os.path.dirname(RUTA_TABLA), exist_ok=True)
        with open(RUTA_TABLA, "w", encoding="utf-8") as archivo:
            archivo.write("Distribucion;N;Aceptados;Rechazados;Eficiencia experimental (%);"
                          "Eficiencia teorica (%);Diferencia (%)\n")
            for r in resultados:
                archivo.write(
                    f"{r.distribucion.etiqueta};{r.candidatos_generados};{r.aceptados};{r.rechazados};"
                    f"{r.eficiencia_experimental:.4f};{r.eficiencia_teorica:.4f};"
                    f"{r.diferencia_eficiencia:+.4f}\n"
                )
