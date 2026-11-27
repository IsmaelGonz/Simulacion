"""Controlador: valida entradas, coordina modelo y vista y ejecuta en segundo plano."""

from __future__ import annotations

import queue
import sys
import threading
import traceback
from typing import TYPE_CHECKING, Any

from models.modelo_aceptacion_rechazo import (
    Distribucion,
    ModeloAceptacionRechazo,
    ResultadoSimulacion,
)

if TYPE_CHECKING:
    from graficas.vista_principal import VistaPrincipal


class ControladorSimulacion:
    def __init__(self, modelo: ModeloAceptacionRechazo, vista: "VistaPrincipal") -> None:
        self.modelo = modelo
        self.vista = vista
        self._cola_resultados: queue.Queue[tuple[str, Any]] = queue.Queue()
        self.ultimo_error: str | None = None
        self.vista.after(50, self._procesar_cola)

    def cambiar_distribucion(self, texto_distribucion: str) -> None:
        try:
            distribucion = Distribucion.desde_texto(texto_distribucion)
            r = distribucion.probabilidad_aceptacion(0.5)
            self.vista.establecer_estado(
                f"Distribución seleccionada: {distribucion.etiqueta} | M = {distribucion.constante_m} | "
                f"R(0.5) = {float(r):.3f} | eficiencia teórica = {distribucion.eficiencia_teorica():.2f}%"
            )
        except Exception as ex:
            self._informar_error("No se pudo cambiar la distribución", ex)

    def ejecutar_simulacion(self, texto_distribucion: str, texto_candidatos: str, textoSemilla: str) -> None:
        try:
            distribucion = Distribucion.desde_texto(texto_distribucion)
            candidatos = self._validar_candidatos(texto_candidatos)
            semilla = self._validar_semilla(textoSemilla)
        except Exception as ex:
            self._informar_error("No se pudo preparar la simulación", ex)
            return

        def tarea() -> tuple[list[ResultadoSimulacion], list[ResultadoSimulacion]]:
            resultado = self.modelo.simular(distribucion, candidatos, semilla)
            figuras = self.modelo.ejecutar_experimentos_obligatorios(semilla, resultado)
            return [resultado], figuras

        self._en_segundo_plano(
            tarea,
            f"Simulación completada: {distribucion.etiqueta}",
        )

    def ejecutar_todos_los_experimentos(self, textoSemilla: str) -> None:
        try:
            semilla = self._validar_semilla(textoSemilla)
        except Exception as ex:
            self._informar_error("No se pudieron preparar los experimentos", ex)
            return

        def tarea() -> tuple[list[ResultadoSimulacion], list[ResultadoSimulacion]]:
            resultados = self.modelo.ejecutar_experimentos_obligatorios(semilla)
            return resultados, resultados

        self._en_segundo_plano(
            tarea,
            "Se ejecutaron los 6 experimentos obligatorios.",
        )

    def limpiar_resultados(self) -> None:
        self.vista.limpiar()
        self.vista.establecer_estado("Resultados y gráficas limpiados.")

    @staticmethod
    def _validar_candidatos(texto: str) -> int:
        if not texto or not texto.strip():
            raise ValueError("El número de candidatos no puede estar vacío.")
        try:
            candidatos = int(texto.strip())
        except ValueError as ex:
            raise ValueError("El número de candidatos debe ser un entero válido.") from ex
        if candidatos <= 0:
            raise ValueError("El número de candidatos debe ser mayor que cero.")
        return candidatos

    @staticmethod
    def _validar_semilla(texto: str) -> int | None:
        if not texto or not texto.strip():
            return None
        try:
            return int(texto.strip())
        except ValueError as ex:
            raise ValueError("La semilla debe ser un número entero.") from ex

    def _en_segundo_plano(self, tarea, mensaje_final: str) -> None:
        self.vista.establecer_estado("Ejecutando simulación... por favor espere.")

        def procesar() -> None:
            try:
                resultados, resultados_graficas = tarea()
                todos = resultados + resultados_graficas
                inconsistente = next((r for r in todos if not r.es_consistente), None)
                if inconsistente is not None:
                    raise ValueError("Inconsistencia detectada: aceptados + rechazados ≠ N.")
                self._cola_resultados.put(
                    ("ok", (resultados, resultados_graficas, mensaje_final))
                )
            except Exception as ex:
                self.ultimo_error = f"{type(ex).__name__}: {ex}"
                print(f"Error en el hilo de simulación:\n{traceback.format_exc()}", file=sys.stderr)
                self._cola_resultados.put(
                    ("error", f"No se pudo completar la simulación.\nDetalle: {self.ultimo_error}")
                )

        threading.Thread(target=procesar, daemon=True).start()

    def _procesar_cola(self) -> None:
        try:
            while True:
                try:
                    tipo, datos = self._cola_resultados.get_nowait()
                except queue.Empty:
                    break
                if tipo == "ok":
                    resultados, resultados_graficas, mensaje = datos
                    self.vista.mostrar_resultados(resultados)
                    self.vista.mostrar_figuras(resultados_graficas)
                    self.vista.establecer_estado(mensaje)
                else:
                    self.vista.mostrar_error(datos)
        except Exception as ex:
            self._informar_error("No se pudo actualizar la interfaz con los resultados", ex)
        finally:
            try:
                if self.vista.winfo_exists():
                    self.vista.after(50, self._procesar_cola)
            except Exception as ex:
                print(f"Sondeo de resultados detenido: {type(ex).__name__}: {ex}", file=sys.stderr)

    def _informar_error(self, contexto: str, ex: Exception) -> None:
        self.ultimo_error = f"{type(ex).__name__}: {ex}"
        print(f"{contexto}: {self.ultimo_error}\n{traceback.format_exc()}", file=sys.stderr)
        self.vista.mostrar_error(f"{contexto}.\nDetalle: {self.ultimo_error}")
