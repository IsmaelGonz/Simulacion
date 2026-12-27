"""Persistencia de tablas y reportes generados por la simulación."""

from __future__ import annotations

from collections.abc import Mapping, Sequence
from pathlib import Path

import pandas as pd

from models.simulacion_model import Estadisticas, ResumenMuestra


class ResultadosRepository:
    """Escribe los resultados reales de la ejecución en archivos CSV y TXT."""

    def __init__(self, directorio: str | Path) -> None:
        self.directorio = Path(directorio)
        self.directorio.mkdir(parents=True, exist_ok=True)

    def guardar_tabla_comparativa(
        self,
        estadisticas: Sequence[Estadisticas],
    ) -> Path:
        """Guarda la tabla estadística comparativa de los valores de λ."""
        filas = [item.como_fila() for item in estadisticas]
        ruta = self.directorio / "tabla_comparativa.csv"
        pd.DataFrame(filas).to_csv(
            ruta,
            index=False,
            float_format="%.10f",
            encoding="utf-8-sig",
        )
        return ruta

    def guardar_resumen(
        self,
        uniforme: ResumenMuestra,
        exponencial: ResumenMuestra,
        lam: float,
    ) -> Path:
        """Guarda el resumen de ambas muestras y el parámetro utilizado."""
        filas = [
            {
                "distribucion": "uniforme U(0,1)",
                "lambda": "",
                "cantidad": uniforme.cantidad,
                "media_experimental": uniforme.media,
                "varianza_experimental": uniforme.varianza,
                "minimo": uniforme.minimo,
                "maximo": uniforme.maximo,
            },
            {
                "distribucion": "exponencial Exp(λ)",
                "lambda": lam,
                "cantidad": exponencial.cantidad,
                "media_experimental": exponencial.media,
                "varianza_experimental": exponencial.varianza,
                "minimo": exponencial.minimo,
                "maximo": exponencial.maximo,
            },
        ]
        ruta = self.directorio / "resumen_estadistico.csv"
        pd.DataFrame(filas).to_csv(
            ruta,
            index=False,
            float_format="%.10f",
            encoding="utf-8-sig",
        )
        return ruta

    def guardar_primeros_valores(
        self,
        uniforme: ResumenMuestra,
        exponencial: ResumenMuestra,
        lam: float,
    ) -> Path:
        """Guarda los primeros 10 valores de ambas distribuciones."""
        filas = [
            {
                "indice": indice,
                "uniforme": valor_u,
                "exponencial": valor_x,
                "lambda": lam,
            }
            for indice, (valor_u, valor_x) in enumerate(
                zip(uniforme.primeros, exponencial.primeros), start=1
            )
        ]
        ruta = self.directorio / "primeros_10_valores.csv"
        pd.DataFrame(filas).to_csv(
            ruta,
            index=False,
            float_format="%.10f",
            encoding="utf-8-sig",
        )
        return ruta

    def guardar_verificacion(
        self,
        chequeos: Mapping[str, object],
        contexto: Mapping[str, object] | None = None,
    ) -> Path:
        """Guarda el informe de validaciones con los resultados obtenidos."""
        lineas = ["VERIFICACIÓN DE LA PRÁCTICA APE 008", "=" * 38, ""]
        if contexto:
            lineas.extend(f"{clave}: {valor}" for clave, valor in contexto.items())
            lineas.append("")
        for clave, valor in chequeos.items():
            estado = "OK" if valor else "FALLO"
            lineas.append(f"{clave}: {estado}")
        aprobadas = sum(1 for valor in chequeos.values() if valor)
        lineas.extend(
            [
                "",
                f"PRUEBAS APROBADAS: {aprobadas}/{len(chequeos)}",
            ]
        )
        ruta = self.directorio / "verificacion.txt"
        ruta.write_text("\n".join(lineas) + "\n", encoding="utf-8")
        return ruta
