"""Verificación funcional de modelos, controlador, vista y resultados APE 008."""

from __future__ import annotations

import math
from datetime import datetime
from pathlib import Path
from typing import Any

import matplotlib

matplotlib.use("TkAgg")

import numpy as np
import tkinter as tk
from tkinter import ttk

from controller.simulacion_controller import SimulacionController
from models.resultados_repository import ResultadosRepository
from models.simulacion_model import SimulacionModel
from graficas.simulacion_view import SimulacionView


def _botones(widget: tk.Widget) -> list[tk.Widget]:
    encontrados: list[tk.Widget] = []
    for hijo in widget.winfo_children():
        if isinstance(hijo, (tk.Button, ttk.Button)):
            encontrados.append(hijo)
        encontrados.extend(_botones(hijo))
    return encontrados


def _figuras_con_ejes(figuras: dict[str, Any]) -> bool:
    return all(len(figura.axes) > 0 for figura in figuras.values())


def ejecutar_verificacion(raiz_proyecto: Path) -> bool:
    """Ejecuta todas las comprobaciones y guarda el informe correspondiente."""
    raiz_proyecto = Path(raiz_proyecto)
    directorio_resultados = raiz_proyecto / "results" / "resultados"
    directorio_graficas = raiz_proyecto / "results" / "graficas"
    directorio_resultados.mkdir(parents=True, exist_ok=True)
    directorio_graficas.mkdir(parents=True, exist_ok=True)

    modelo = SimulacionModel()
    resultado = modelo.simulacion_completa(
        modelo.SEMILLA_POR_DEFECTO, modelo.LAMBDA_INICIAL
    )
    uniforme = resultado["uniforme"]["resumen"]
    exponencial = resultado["exponencial"]["resumen"]
    estadisticas = resultado["exponencial"]["estadisticas"]
    experimentos = resultado["experimentos"]

    chequeos: dict[str, bool] = dict(
        modelo.verificar(estadisticas)
    )
    chequeos["uniformes_exactamente_10000"] = uniforme.cantidad == 10_000
    chequeos["uniformes_intervalo_abierto"] = bool(
        np.all((modelo.uniformes > 0.0) & (modelo.uniformes < 1.0))
    )
    chequeos["exponenciales_exactamente_10000"] = exponencial.cantidad == 10_000
    chequeos["exponenciales_no_negativos_verificados"] = bool(
        np.all(modelo.exponenciales >= 0.0)
    )
    chequeos["lambdas_obligatorios"] = [
        experimento.lam for experimento in experimentos
    ] == [0.5, 1.0, 2.0]
    chequeos["muestra_uniforme_comun_entre_lambdas"] = chequeos.pop(
        "muestra_uniforme_comun"
    )
    chequeos["medias_teoricas_correctas"] = all(
        math.isclose(item.estadisticas.media_teorica, 1.0 / item.lam)
        for item in experimentos
    )
    chequeos["varianzas_teoricas_correctas"] = all(
        math.isclose(item.estadisticas.varianza_teorica, 1.0 / item.lam**2)
        for item in experimentos
    )
    chequeos["errores_porcentuales_correctos"] = all(
        math.isclose(
            item.estadisticas.error_media_pct,
            abs(item.estadisticas.media_experimental - 1.0 / item.lam)
            / (1.0 / item.lam)
            * 100.0,
        )
        and math.isclose(
            item.estadisticas.error_varianza_pct,
            abs(
                item.estadisticas.varianza_experimental - 1.0 / item.lam**2
            )
            / (1.0 / item.lam**2)
            * 100.0,
        )
        for item in experimentos
    )
    chequeos["datos_grafica_finitos"] = all(
        np.all(np.isfinite(item.grafica["histograma"]["densidades"]))
        and np.all(np.isfinite(item.grafica["curva"]["y"]))
        for item in experimentos
    )

    raiz = tk.Tk()
    raiz.withdraw()
    vista = SimulacionView(raiz)
    repositorio = ResultadosRepository(directorio_resultados)
    controlador = SimulacionController(
        modelo, vista, repositorio, directorio_graficas
    )
    controlador.iniciar()
    chequeos["controlador_inicia_simulacion"] = (
        controlador.datos_uniforme is not None
        and controlador.datos_exponencial is not None
        and controlador.experimentos is not None
    )
    chequeos["estado_sin_error_tras_inicio"] = "Error:" not in vista.vars["estado"].get()
    chequeos["cuatro_secciones"] = len(vista.notebook.tabs()) == 4
    chequeos["figuras_con_ejes"] = _figuras_con_ejes(vista.figuras())
    chequeos["tabla_uniformes_10_filas"] = (
        len(vista.tabla_uniformes.get_children()) == 10
    )
    chequeos["tabla_transformada_10_filas"] = (
        len(vista.tabla_transformada.get_children()) == 10
    )
    chequeos["tabla_comparativa_3_filas"] = (
        len(vista.tabla_comparativa.get_children()) == 3
    )

    botones = _botones(raiz)
    estados: list[str] = []
    for boton in botones:
        try:
            boton.invoke()
        except tk.TclError:
            chequeos["botones_operativos"] = False
            break
        estados.append(vista.vars["estado"].get())
    else:
        chequeos["botones_operativos"] = (
            len(botones) >= 11
            and all("Error:" not in estado for estado in estados)
        )

    vista.entrada_lambda.delete(0, tk.END)
    vista.entrada_lambda.insert(0, "0")
    controlador.transformar()
    chequeos["valida_lambda_cero"] = "Error:" in vista.vars["estado"].get()
    vista.entrada_lambda.delete(0, tk.END)
    vista.entrada_lambda.insert(0, "-1.5")
    controlador.transformar()
    chequeos["valida_lambda_negativo"] = "Error:" in vista.vars["estado"].get()

    controlador._ejecutar_completo(
        modelo.SEMILLA_POR_DEFECTO,
        modelo.LAMBDA_INICIAL,
        "Verificación final completada.",
    )
    chequeos["archivos_csv_generados"] = all(
        (directorio_resultados / nombre).exists()
        for nombre in [
            "tabla_comparativa.csv",
            "resumen_estadistico.csv",
            "primeros_10_valores.csv",
        ]
    )
    nombres_graficas = [
        "histograma_uniforme.png",
        "histograma_exponencial_lambda_0.5.png",
        "histograma_exponencial_lambda_1.png",
        "histograma_exponencial_lambda_2.png",
        "comparacion_distribuciones.png",
    ]
    chequeos["graficas_generadas"] = all(
        (directorio_graficas / nombre).exists() for nombre in nombres_graficas
    )
    chequeos["comunicacion_mvc"] = (
        controlador.vista is vista
        and vista.controlador is controlador
        and controlador.modelo is modelo
    )

    repositorio.guardar_verificacion(
        chequeos,
        {
            "fecha": datetime.now().isoformat(timespec="seconds"),
            "tamano_muestra": modelo.TAMANO_MUESTRA,
            "semilla": modelo.semilla,
            "lambda_actual": vista.lambda_texto(),
            "botones_invocados": len(botones),
        },
    )
    vista.graficas.cerrar()
    raiz.destroy()
    return all(chequeos.values())
