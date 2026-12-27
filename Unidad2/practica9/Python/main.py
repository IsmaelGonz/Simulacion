"""Punto de entrada de la aplicación de la Práctica 9."""

import matplotlib

matplotlib.use("TkAgg")

from controller.controlador_simulacion import ControladorSimulacion
from graficas.vista_principal import VistaPrincipal
from models.modelo_aceptacion_rechazo import ModeloAceptacionRechazo


def main() -> None:
    modelo = ModeloAceptacionRechazo()
    vista = VistaPrincipal()
    controlador = ControladorSimulacion(modelo, vista)
    vista.asignar_controlador(controlador)
    vista.mainloop()


if __name__ == "__main__":
    main()
