"""Interfaz gráfica Tkinter de la práctica APE 008."""

from __future__ import annotations

import tkinter as tk
from collections.abc import Sequence
from tkinter import ttk
from typing import Any

from graficas.graficas_view import GraficasView


class SimulacionView:
    """Presenta datos, controles y gráficas sin ejecutar cálculos."""

    PESTANAS = {
        "uniforme": 0,
        "transformada": 1,
        "exponencial": 2,
        "comparacion": 3,
    }

    def __init__(self, root: tk.Tk) -> None:
        self.root = root
        self.controlador: Any | None = None
        self.graficas = GraficasView()
        self.vars: dict[str, tk.StringVar] = {}
        self._configurar_estilo()
        self._construir_interfaz()

    def _configurar_estilo(self) -> None:
        self.root.configure(bg="#F3F6FA")
        estilo = ttk.Style()
        try:
            estilo.theme_use("clam")
        except tk.TclError:
            pass
        estilo.configure("Fondo.TFrame", background="#F3F6FA")
        estilo.configure(
            "Header.TFrame",
            background="#123C69",
            relief="flat",
        )
        estilo.configure(
            "Card.TFrame",
            background="#FFFFFF",
            relief="solid",
            borderwidth=1,
        )
        estilo.configure(
            "Titulo.TLabel",
            background="#123C69",
            foreground="#FFFFFF",
            font=("Segoe UI", 17, "bold"),
        )
        estilo.configure(
            "Subtitulo.TLabel",
            background="#123C69",
            foreground="#D9E7F5",
            font=("Segoe UI", 10),
        )
        estilo.configure(
            "Seccion.TLabel",
            background="#FFFFFF",
            foreground="#123C69",
            font=("Segoe UI", 12, "bold"),
        )
        estilo.configure(
            "Texto.TLabel",
            background="#FFFFFF",
            foreground="#3B4A5A",
            font=("Segoe UI", 10),
            wraplength=430,
            justify="left",
        )
        estilo.configure(
            "Etiqueta.TLabel",
            background="#FFFFFF",
            foreground="#52667A",
            font=("Segoe UI", 10),
        )
        estilo.configure(
            "Valor.TLabel",
            background="#FFFFFF",
            foreground="#123C69",
            font=("Segoe UI", 10, "bold"),
        )
        estilo.configure("Estado.TLabel", font=("Segoe UI", 9))
        estilo.configure("TNotebook", background="#F3F6FA", borderwidth=0)
        estilo.configure(
            "TNotebook.Tab",
            background="#DCE6F1",
            foreground="#123C69",
            padding=(14, 8),
            font=("Segoe UI", 10, "bold"),
        )
        estilo.configure("TButton", font=("Segoe UI", 9, "bold"), padding=(8, 5))

    def _variable(self, nombre: str, valor: str = "—") -> tk.StringVar:
        variable = tk.StringVar(value=valor)
        self.vars[nombre] = variable
        return variable

    def _construir_interfaz(self) -> None:
        self.root.title("APE 008 — Transformada Inversa | Simulación")
        self.root.geometry("1280x820")
        self.root.minsize(1080, 700)

        cabecera = ttk.Frame(self.root, style="Header.TFrame", padding=(20, 12))
        cabecera.pack(side=tk.TOP, fill=tk.X)
        ttk.Label(
            cabecera,
            text="APE 008 — Generación de variables aleatorias",
            style="Titulo.TLabel",
        ).pack(anchor=tk.W)
        ttk.Label(
            cabecera,
            text="Asignatura: Simulación  |  Tema: método de Transformada Inversa",
            style="Subtitulo.TLabel",
        ).pack(anchor=tk.W, pady=(3, 0))

        barra = ttk.Frame(self.root, style="Header.TFrame", padding=(12, 7))
        barra.pack(side=tk.BOTTOM, fill=tk.X)
        acciones = [
            ("Generar uniformes", "generar_uniformes"),
            ("Transformar", "transformar"),
            ("Calcular estadísticas", "calcular_estadisticas"),
            ("Mostrar gráficas", "mostrar_graficas"),
            ("Comparar λ", "comparar_lambdas"),
            ("Nueva simulación", "nueva_simulacion"),
        ]
        for texto, accion in acciones:
            ttk.Button(
                barra,
                text=texto,
                command=lambda nombre=accion: self._invocar(nombre),
            ).pack(side=tk.LEFT, padx=3)
        self.vars["estado"] = tk.StringVar(
            value="Listo. La simulación inicial se ejecuta al iniciar la aplicación."
        )
        self.etiqueta_estado = ttk.Label(
            barra,
            textvariable=self.vars["estado"],
            style="Estado.TLabel",
            foreground="#D9E7F5",
            background="#123C69",
        )
        self.etiqueta_estado.pack(side=tk.RIGHT, padx=8)

        self.notebook = ttk.Notebook(self.root)
        self.notebook.pack(fill=tk.BOTH, expand=True, padx=12, pady=10)
        self.pestanas: dict[str, ttk.Frame] = {}
        for nombre, texto in [
            ("uniforme", "Distribución uniforme"),
            ("transformada", "Transformada inversa"),
            ("exponencial", "Distribución exponencial"),
            ("comparacion", "Comparación de λ"),
        ]:
            pestana = ttk.Frame(self.notebook, style="Fondo.TFrame", padding=12)
            self.notebook.add(pestana, text=texto)
            self.pestanas[nombre] = pestana

        self._construir_uniforme()
        self._construir_transformada()
        self._construir_exponencial()
        self._construir_comparacion()

    def _tarjeta(self, padre: tk.Widget) -> ttk.Frame:
        marco = ttk.Frame(padre, style="Card.TFrame", padding=14)
        marco.columnconfigure(1, weight=1)
        return marco

    def _titulo(self, padre: tk.Widget, texto: str) -> None:
        ttk.Label(padre, text=texto, style="Seccion.TLabel").pack(
            anchor=tk.W, pady=(0, 10)
        )

    @staticmethod
    def _subcuadricula(padre: tk.Widget) -> ttk.Frame:
        marco = ttk.Frame(padre, style="Card.TFrame")
        marco.pack(fill=tk.X)
        marco.columnconfigure(1, weight=1)
        return marco

    def _fila_metrica(
        self,
        padre: tk.Widget,
        fila: int,
        etiqueta: str,
        nombre_variable: str,
    ) -> None:
        ttk.Label(padre, text=etiqueta, style="Etiqueta.TLabel").grid(
            row=fila, column=0, sticky=tk.W, pady=3
        )
        ttk.Label(
            padre,
            textvariable=self._variable(nombre_variable),
            style="Valor.TLabel",
        ).grid(row=fila, column=1, sticky=tk.E, pady=3)

    def _crear_tabla(
        self,
        padre: tk.Widget,
        columnas: Sequence[tuple[str, int]],
        altura: int,
    ) -> ttk.Treeview:
        marco = ttk.Frame(padre)
        marco.pack(fill=tk.BOTH, expand=True, pady=(8, 0))
        tabla = ttk.Treeview(
            marco,
            columns=[clave for clave, _ in columnas],
            show="headings",
            height=altura,
        )
        for clave, ancho in columnas:
            tabla.heading(clave, text=clave)
            tabla.column(clave, width=ancho, anchor=tk.CENTER)
        desplazamiento = ttk.Scrollbar(
            marco, orient=tk.VERTICAL, command=tabla.yview
        )
        tabla.configure(yscrollcommand=desplazamiento.set)
        tabla.pack(side=tk.LEFT, fill=tk.BOTH, expand=True)
        desplazamiento.pack(side=tk.RIGHT, fill=tk.Y)
        return tabla

    def _construir_uniforme(self) -> None:
        pestana = self.pestanas["uniforme"]
        principal = ttk.Frame(pestana, style="Fondo.TFrame")
        principal.pack(fill=tk.BOTH, expand=True)
        principal.columnconfigure(0, weight=0, minsize=300)
        principal.columnconfigure(1, weight=1)
        principal.rowconfigure(0, weight=1)

        izquierda = self._tarjeta(principal)
        izquierda.grid(row=0, column=0, sticky=tk.NSEW, padx=(0, 10))
        self._titulo(izquierda, "Resultados de la muestra")
        datos = self._subcuadricula(izquierda)
        for fila, (etiqueta, variable) in enumerate(
            [
                ("Cantidad generada", "uniform_cantidad"),
                ("Media experimental", "uniform_media"),
                ("Varianza experimental", "uniform_varianza"),
                ("Valor mínimo", "uniform_minimo"),
                ("Valor máximo", "uniform_maximo"),
                ("Semilla utilizada", "uniform_semilla"),
            ],
            start=1,
        ):
            self._fila_metrica(datos, fila, etiqueta, variable)
        ttk.Label(
            izquierda,
            text="Primeros 10 números generados:",
            style="Etiqueta.TLabel",
        ).pack(anchor=tk.W, pady=(14, 0))
        self.tabla_uniformes = self._crear_tabla(
            izquierda,
            [("#", 45), ("Valor U", 175), ("Valor X (λ actual)", 130)],
            altura=10,
        )

        derecha = self._tarjeta(principal)
        derecha.grid(row=0, column=1, sticky=tk.NSEW)
        self._titulo(derecha, "Histograma de la distribución uniforme")
        self.fig_uniforme, self.canvas_uniforme = self.graficas.crear_canvas(derecha)

    def _construir_transformada(self) -> None:
        pestana = self.pestanas["transformada"]
        principal = ttk.Frame(pestana, style="Fondo.TFrame")
        principal.pack(fill=tk.BOTH, expand=True)
        principal.columnconfigure(0, weight=1)
        principal.columnconfigure(1, weight=1)
        principal.rowconfigure(0, weight=1)

        izquierda = self._tarjeta(principal)
        izquierda.grid(row=0, column=0, sticky=tk.NSEW, padx=(0, 10))
        self._titulo(izquierda, "Aplicación de la Transformada Inversa")
        tk.Label(
            izquierda,
            text="X = -ln(1 - U) / λ",
            font=("Cambria Math", 16, "bold"),
            foreground="#123C69",
            background="#FFFFFF",
        ).pack(anchor=tk.W, pady=(0, 12))
        ttk.Label(
            izquierda,
            text="Ingrese λ (debe ser mayor que cero):",
            style="Etiqueta.TLabel",
        ).pack(anchor=tk.W)
        self.entrada_lambda = ttk.Entry(izquierda, width=14, font=("Segoe UI", 11))
        self.entrada_lambda.insert(0, "0.5")
        self.entrada_lambda.pack(anchor=tk.W, pady=5)
        ttk.Button(
            izquierda,
            text="Ejecutar Transformada Inversa",
            command=lambda: self._invocar("transformar"),
        ).pack(anchor=tk.W, pady=10)
        datos = self._subcuadricula(izquierda)
        for fila, (etiqueta, variable) in enumerate(
            [
                ("λ utilizado", "transformada_lambda"),
                ("Variables generadas", "transformada_cantidad"),
                ("Valor mínimo", "transformada_minimo"),
                ("Valor máximo", "transformada_maximo"),
            ],
            start=1,
        ):
            self._fila_metrica(datos, fila + 1, etiqueta, variable)
        ttk.Label(
            izquierda,
            text=(
                "Se emplea log1p(-U) para evitar pérdida de precisión cuando U es "
                "cercano a cero y se acota 1-U para impedir logaritmos inválidos."
            ),
            style="Texto.TLabel",
        ).pack(anchor=tk.W, pady=(16, 0))

        derecha = self._tarjeta(principal)
        derecha.grid(row=0, column=1, sticky=tk.NSEW)
        self._titulo(derecha, "Primeros 10 valores exponenciales")
        self.tabla_transformada = self._crear_tabla(
            derecha,
            [("#", 50), ("Valor X", 170)],
            altura=10,
        )

    def _construir_exponencial(self) -> None:
        pestana = self.pestanas["exponencial"]
        principal = ttk.Frame(pestana, style="Fondo.TFrame")
        principal.pack(fill=tk.BOTH, expand=True)
        principal.columnconfigure(0, weight=0, minsize=330)
        principal.columnconfigure(1, weight=1)
        principal.rowconfigure(0, weight=1)

        izquierda = self._tarjeta(principal)
        izquierda.grid(row=0, column=0, sticky=tk.NSEW, padx=(0, 10))
        self._titulo(izquierda, "Comparación de medidas estadísticas")
        datos = self._subcuadricula(izquierda)
        for fila, (etiqueta, variable) in enumerate(
            [
                ("λ utilizado", "exponencial_lambda"),
                ("Media experimental", "exponencial_media_exp"),
                ("Media teórica (1/λ)", "exponencial_media_teo"),
                ("Varianza experimental", "exponencial_varianza_exp"),
                ("Varianza teórica (1/λ²)", "exponencial_varianza_teo"),
                ("Error de la media", "exponencial_error_media"),
                ("Error de la varianza", "exponencial_error_varianza"),
            ],
            start=1,
        ):
            self._fila_metrica(datos, fila, etiqueta, variable)
        ttk.Button(
            izquierda,
            text="Calcular estadísticas",
            command=lambda: self._invocar("calcular_estadisticas"),
        ).pack(anchor=tk.W, pady=(16, 4))
        ttk.Button(
            izquierda,
            text="Mostrar gráficas",
            command=lambda: self._invocar("mostrar_graficas"),
        ).pack(anchor=tk.W, pady=4)
        ttk.Label(
            izquierda,
            text=(
                "La varianza experimental usa la definición poblacional (ddof=0) "
                "para que sea comparable con σ² = 1/λ²."
            ),
            style="Texto.TLabel",
        ).pack(anchor=tk.W, pady=(14, 0))

        derecha = self._tarjeta(principal)
        derecha.grid(row=0, column=1, sticky=tk.NSEW)
        self._titulo(derecha, "Histograma experimental y densidad teórica")
        self.fig_exponencial, self.canvas_exponencial = self.graficas.crear_canvas(
            derecha
        )

    def _construir_comparacion(self) -> None:
        pestana = self.pestanas["comparacion"]
        principal = ttk.Frame(pestana, style="Fondo.TFrame")
        principal.pack(fill=tk.BOTH, expand=True)
        principal.columnconfigure(0, weight=0, minsize=620)
        principal.columnconfigure(1, weight=1)
        principal.rowconfigure(0, weight=1)

        izquierda = self._tarjeta(principal)
        izquierda.grid(row=0, column=0, sticky=tk.NSEW, padx=(0, 10))
        self._titulo(izquierda, "Tabla estadística comparativa")
        self.tabla_comparativa = self._crear_tabla(
            izquierda,
            [
                ("λ", 45),
                ("μ teórica", 80),
                ("μ experimental", 105),
                ("σ² teórica", 80),
                ("σ² experimental", 105),
                ("Error μ (%)", 85),
                ("Error σ² (%)", 85),
            ],
            altura=7,
        )
        self.vars["comparacion_resumen"] = tk.StringVar(
            value="Las tres distribuciones usan la misma muestra de 10 000 uniformes."
        )
        ttk.Label(
            izquierda,
            textvariable=self.vars["comparacion_resumen"],
            style="Texto.TLabel",
        ).pack(anchor=tk.W, pady=(10, 0))
        ttk.Label(
            izquierda,
            text=(
                "Al aumentar λ, la media 1/λ y la varianza 1/λ² disminuyen: la "
                "densidad es más alta cerca de cero y la cola derecha se acorta."
            ),
            style="Texto.TLabel",
        ).pack(anchor=tk.W, pady=(6, 0))
        ttk.Button(
            izquierda,
            text="Comparar valores de λ",
            command=lambda: self._invocar("comparar_lambdas"),
        ).pack(anchor=tk.W, pady=(10, 3))
        ttk.Button(
            izquierda,
            text="Nueva simulación",
            command=lambda: self._invocar("nueva_simulacion"),
        ).pack(anchor=tk.W, pady=3)

        derecha = self._tarjeta(principal)
        derecha.grid(row=0, column=1, sticky=tk.NSEW)
        self._titulo(derecha, "Distribuciones exponenciales: λ = 0.5, 1.0 y 2.0")
        self.fig_comparacion, self.canvas_comparacion = self.graficas.crear_canvas(
            derecha
        )

    def set_controlador(self, controlador: Any) -> None:
        """Asocia el controlador que atenderá las acciones de la interfaz."""
        self.controlador = controlador

    def _invocar(self, nombre_accion: str) -> None:
        if self.controlador is None:
            return
        metodo = getattr(self.controlador, nombre_accion, None)
        if callable(metodo):
            metodo()

    def seleccionar_pestana(self, nombre: str) -> None:
        """Muestra una sección de la interfaz por su nombre."""
        self.notebook.select(self.PESTANAS[nombre])

    def lambda_texto(self) -> str:
        """Devuelve el valor escrito por el usuario sin validarlo."""
        return self.entrada_lambda.get().strip()

    def fijar_lambda(self, lam: float) -> None:
        """Muestra en el campo de texto el λ usado por el modelo."""
        self.entrada_lambda.delete(0, tk.END)
        self.entrada_lambda.insert(0, f"{lam:g}")

    def mostrar_mensaje(self, texto: str, tipo: str = "info") -> None:
        """Muestra mensajes de estado, advertencia o error en la barra inferior."""
        self.vars["estado"].set(texto)
        colores = {
            "info": "#D9E7F5",
            "advertencia": "#FFE08A",
            "error": "#FFB3B3",
            "exito": "#B7E4C7",
        }
        self.etiqueta_estado.configure(foreground=colores.get(tipo, "#D9E7F5"))

    @staticmethod
    def _formato(valor: float, decimales: int = 6) -> str:
        return f"{valor:,.{decimales}f}"

    @staticmethod
    def _llenar_tabla(tabla: ttk.Treeview, filas: Sequence[Sequence[object]]) -> None:
        tabla.delete(*tabla.get_children())
        for fila in filas:
            tabla.insert("", tk.END, values=tuple(fila))

    def actualizar_semilla(self, semilla: int | None) -> None:
        """Muestra la semilla usada en la muestra uniforme actual."""
        texto = "Aleatoria" if semilla is None else str(semilla)
        self.vars["uniform_semilla"].set(texto)

    def actualizar_uniforme(self, datos: dict[str, Any]) -> None:
        """Actualiza métricas, tabla e histograma de la muestra uniforme."""
        resumen = datos["resumen"]
        self.vars["uniform_cantidad"].set(f"{resumen.cantidad:,}")
        self.vars["uniform_media"].set(self._formato(resumen.media))
        self.vars["uniform_varianza"].set(self._formato(resumen.varianza))
        self.vars["uniform_minimo"].set(self._formato(resumen.minimo, 10))
        self.vars["uniform_maximo"].set(self._formato(resumen.maximo, 10))
        filas = [
            (indice, self._formato(valor, 10), "")
            for indice, valor in enumerate(resumen.primeros, start=1)
        ]
        self._llenar_tabla(self.tabla_uniformes, filas)
        self.graficas.dibujar_uniforme(
            self.fig_uniforme, datos, self.canvas_uniforme
        )

    def actualizar_transformada(self, datos: dict[str, Any]) -> None:
        """Actualiza el campo λ, los resultados y los primeros valores exponenciales."""
        resumen = datos["resumen"]
        lam = datos["lambda"]
        self.fijar_lambda(lam)
        self.vars["transformada_lambda"].set(f"{lam:g}")
        self.vars["transformada_cantidad"].set(f"{resumen.cantidad:,}")
        self.vars["transformada_minimo"].set(self._formato(resumen.minimo, 10))
        self.vars["transformada_maximo"].set(self._formato(resumen.maximo, 10))
        filas = [
            (indice, self._formato(valor, 10))
            for indice, valor in enumerate(resumen.primeros, start=1)
        ]
        self._llenar_tabla(self.tabla_transformada, filas)

    def actualizar_exponencial(self, datos: dict[str, Any]) -> None:
        """Actualiza medidas experimentales, teóricas, errores y gráfica."""
        estadisticas = datos["estadisticas"]
        self.vars["exponencial_lambda"].set(f"{estadisticas.lam:g}")
        self.vars["exponencial_media_exp"].set(
            self._formato(estadisticas.media_experimental)
        )
        self.vars["exponencial_media_teo"].set(
            self._formato(estadisticas.media_teorica)
        )
        self.vars["exponencial_varianza_exp"].set(
            self._formato(estadisticas.varianza_experimental)
        )
        self.vars["exponencial_varianza_teo"].set(
            self._formato(estadisticas.varianza_teorica)
        )
        self.vars["exponencial_error_media"].set(
            f"{estadisticas.error_media_pct:.4f} %"
        )
        self.vars["exponencial_error_varianza"].set(
            f"{estadisticas.error_varianza_pct:.4f} %"
        )
        self.graficas.dibujar_exponencial(
            self.fig_exponencial, datos, self.canvas_exponencial
        )

    def actualizar_comparacion(self, experimentos: Sequence[Any]) -> None:
        """Actualiza la tabla comparativa y la gráfica de los tres valores de λ."""
        filas = [
            (
                f"{experimento.lam:g}",
                self._formato(experimento.estadisticas.media_teorica, 4),
                self._formato(experimento.estadisticas.media_experimental, 4),
                self._formato(experimento.estadisticas.varianza_teorica, 4),
                self._formato(experimento.estadisticas.varianza_experimental, 4),
                f"{experimento.estadisticas.error_media_pct:.2f}",
                f"{experimento.estadisticas.error_varianza_pct:.2f}",
            )
            for experimento in experimentos
        ]
        self._llenar_tabla(self.tabla_comparativa, filas)
        series = [
            {
                "lambda": experimento.lam,
                "histograma": experimento.grafica["histograma"],
                "curva": experimento.grafica["curva"],
                "x_max": experimento.grafica["x_max"],
            }
            for experimento in experimentos
        ]
        self.graficas.dibujar_comparacion(
            self.fig_comparacion, series, self.canvas_comparacion
        )
        self.vars["comparacion_resumen"].set(
            f"Se evaluaron {len(experimentos)} valores de λ con la misma muestra "
            "uniforme de 10 000 datos."
        )

    def actualizar_tabla_uniformes(
        self,
        primeros_uniformes: Sequence[float],
        primeros_exponenciales: Sequence[float],
    ) -> None:
        """Completa la columna exponencial de la tabla de primeros valores."""
        filas = [
            (indice, self._formato(valor_u, 10), self._formato(valor_x, 10))
            for indice, (valor_u, valor_x) in enumerate(
                zip(primeros_uniformes, primeros_exponenciales), start=1
            )
        ]
        self._llenar_tabla(self.tabla_uniformes, filas)

    def figuras(self) -> dict[str, Any]:
        """Devuelve las figuras listas para exportar a PNG."""
        return {
            "uniforme": self.fig_uniforme,
            "exponencial": self.fig_exponencial,
            "comparacion": self.fig_comparacion,
        }

    def principal(self) -> tk.Tk:
        """Devuelve la ventana principal."""
        return self.root
