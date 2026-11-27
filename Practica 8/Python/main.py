"""Punto de entrada de la aplicación APE 008 (interfaz MVC con Tkinter)."""

from __future__ import annotations

import os
import sys
from pathlib import Path

RAIZ = Path(__file__).resolve().parent


def main() -> None:
    """Configura el entorno, crea los componentes MVC y abre la interfaz."""
    if "--verificar" in sys.argv:
        from controller.verificar_aplicacion import ejecutar_verificacion

        raise SystemExit(0 if ejecutar_verificacion(RAIZ) else 1)

    import matplotlib

    if not os.environ.get("MPLBACKEND"):
        matplotlib.use("TkAgg")

    import tkinter as tk

    from controller.simulacion_controller import SimulacionController
    from models.resultados_repository import ResultadosRepository
    from models.simulacion_model import SimulacionModel
    from graficas.simulacion_view import SimulacionView

    raiz = tk.Tk()
    modelo = SimulacionModel()
    vista = SimulacionView(raiz)
    repositorio = ResultadosRepository(RAIZ / "results" / "resultados")
    controlador = SimulacionController(
        modelo,
        vista,
        repositorio,
        RAIZ / "results" / "graficas",
    )
    controlador.iniciar()
    raiz.mainloop()


if __name__ == "__main__":
    main()
