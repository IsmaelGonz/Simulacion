"""Estimacion de pi por el metodo Monte Carlo usando el LCG del proyecto.

Se generan N puntos (x, y) en el cuadrado unitario a partir de 2N estados del
LCG. Para evitar diferencias de precision entre lenguajes, la pertenencia al
cuarto de circulo se evalua con enteros:

    X^2 + Y^2 <= M^2

donde X, Y son los estados enteros del LCG y M es el modulo.
"""

from __future__ import annotations

import csv
import json
import math
import platform
import time
from dataclasses import dataclass
from datetime import datetime, timezone
from pathlib import Path
from typing import Dict, List, Sequence

from lcg import Lcg, LcgParameters

PI_REAL = math.pi
SAMPLE_SIZES = (1_000, 10_000, 100_000, 1_000_000)
WARMUP_REPETITIONS = 1
MEASURED_REPETITIONS = 5


@dataclass(frozen=True)
class PiEstimation:
    points: int
    points_inside: int
    pi_estimate: float
    absolute_error: float

    def as_dict(self) -> Dict:
        return {
            "n": self.points,
            "puntos_dentro_circulo": self.points_inside,
            "total_puntos": self.points,
            "pi_estimado": self.pi_estimate,
            "error_absoluto": self.absolute_error,
        }


def estimate_pi(points: int, parameters: LcgParameters | None = None) -> PiEstimation:
    """Estima pi usando N puntos (2N estados del LCG)."""
    if points < 0:
        raise ValueError("La cantidad de puntos debe ser no negativa.")
    params = parameters or LcgParameters()
    generator = Lcg(params)
    inside = count_points_inside_circle(generator, points)
    pi_estimate = 4.0 * inside / points if points > 0 else 0.0
    error = abs(PI_REAL - pi_estimate)
    return PiEstimation(points, inside, pi_estimate, error)


def count_points_inside_circle(generator: Lcg, points: int) -> int:
    """Cuenta puntos dentro del cuarto de circulo usando estados enteros."""
    if points < 0:
        raise ValueError("La cantidad de puntos debe ser no negativa.")
    m = generator.parameters.m
    m_squared = m * m
    state = generator.state
    a, c, mod = generator.parameters.a, generator.parameters.c, m
    inside = 0
    for _ in range(points):
        state = (a * state + c) % mod
        x = state
        state = (a * state + c) % mod
        y = state
        if x * x + y * y <= m_squared:
            inside += 1
    generator.state = state
    return inside


def measure_time_seconds(points: int, parameters: LcgParameters | None = None) -> float:
    """Mide una ejecucion (generacion + calculo) en segundos."""
    params = parameters or LcgParameters()
    generator = Lcg(params)
    start = time.perf_counter_ns()
    count_points_inside_circle(generator, points)
    end = time.perf_counter_ns()
    return (end - start) / 1_000_000_000.0


def benchmark_sample_size(
    points: int,
    parameters: LcgParameters | None = None,
    warmup_repetitions: int = WARMUP_REPETITIONS,
    measured_repetitions: int = MEASURED_REPETITIONS,
) -> Dict:
    """Ejecuta calentamiento + repeticiones medidas y devuelve la mediana."""
    if warmup_repetitions < 0:
        raise ValueError("Las repeticiones de calentamiento deben ser no negativas.")
    if measured_repetitions <= 0:
        raise ValueError("Debe haber al menos una repeticion medida.")
    params = parameters or LcgParameters()

    for _ in range(warmup_repetitions):
        generator = Lcg(params)
        count_points_inside_circle(generator, points)

    times: List[float] = []
    for _ in range(measured_repetitions):
        generator = Lcg(params)
        start = time.perf_counter_ns()
        inside = count_points_inside_circle(generator, points)
        end = time.perf_counter_ns()
        times.append((end - start) / 1_000_000_000.0)

    # Verificacion determinista con semilla reiniciada (fuera de medicion).
    estimation = estimate_pi(points, params)
    if inside != estimation.points_inside:
        raise RuntimeError("Conteo inconsistente entre medicion y verificacion.")

    sorted_times = sorted(times)
    mid = len(sorted_times) // 2
    if len(sorted_times) % 2 == 1:
        median = sorted_times[mid]
    else:
        median = (sorted_times[mid - 1] + sorted_times[mid]) / 2.0

    return {
        "n": points,
        "puntos_dentro_circulo": estimation.points_inside,
        "total_puntos": points,
        "pi_estimado": estimation.pi_estimate,
        "error_absoluto": estimation.absolute_error,
        "tiempos_individuales_s": times,
        "mediana_s": median,
        "repeticiones_calentamiento": warmup_repetitions,
        "repeticiones_medidas": measured_repetitions,
    }


def run_benchmark(
    sample_sizes: Sequence[int] = SAMPLE_SIZES,
    parameters: LcgParameters | None = None,
) -> Dict:
    """Ejecuta el benchmark para todos los tamanos de muestra."""
    params = parameters or LcgParameters()
    params.validate()
    results = [
        benchmark_sample_size(points, params, WARMUP_REPETITIONS, MEASURED_REPETITIONS)
        for points in sample_sizes
    ]
    return {
        "lenguaje": "Python",
        "metodo": "Monte Carlo",
        "parametros_lcg": params.as_dict(),
        "pi_real": PI_REAL,
        "tamanos_muestra": list(sample_sizes),
        "repeticiones_calentamiento": WARMUP_REPETITIONS,
        "repeticiones_medidas": MEASURED_REPETITIONS,
        "metodologia_tiempo": (
            "Se realizo 1 calentamiento no medido y 5 repeticiones medidas por N. "
            "En cada repeticion se reinicio la semilla del LCG. Se midio unicamente "
            "la generacion de estados y el calculo de pertenencia al cuarto de circulo "
            "con time.perf_counter_ns(); se excluyeron E/S, graficas y construccion de reportes. "
            "Se reporta la mediana en segundos."
        ),
        "resultados": results,
        "entorno": {
            "python": platform.python_version(),
            "plataforma": platform.platform(),
            "maquina": platform.machine(),
            "procesador": platform.processor(),
        },
        "fecha_utc": datetime.now(timezone.utc).isoformat(),
    }


def format_result_line(result: Dict) -> str:
    return (
        f"N={result['n']:<9} dentro={result['puntos_dentro_circulo']:<8} "
        f"pi={result['pi_estimado']:.10f} error={result['error_absoluto']:.10f} "
        f"mediana={result['mediana_s']:.9f}s"
    )


def export_csv(results: Dict, path: Path) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", newline="", encoding="utf-8") as file:
        writer = csv.DictWriter(
            file,
            fieldnames=[
                "n",
                "puntos_dentro_circulo",
                "total_puntos",
                "pi_estimado",
                "error_absoluto",
                "mediana_s",
                "repeticiones_calentamiento",
                "repeticiones_medidas",
            ],
        )
        writer.writeheader()
        for row in results["resultados"]:
            writer.writerow(
                {
                    "n": row["n"],
                    "puntos_dentro_circulo": row["puntos_dentro_circulo"],
                    "total_puntos": row["total_puntos"],
                    "pi_estimado": row["pi_estimado"],
                    "error_absoluto": row["error_absoluto"],
                    "mediana_s": row["mediana_s"],
                    "repeticiones_calentamiento": row["repeticiones_calentamiento"],
                    "repeticiones_medidas": row["repeticiones_medidas"],
                }
            )


def export_json(results: Dict, path: Path) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(results, indent=2, ensure_ascii=False), encoding="utf-8")


def run_and_export(data_dir: Path) -> Dict:
    """Ejecuta benchmark y exporta CSV/JSON de Python."""
    results = run_benchmark()
    export_csv(results, data_dir / "python_monte_carlo_pi.csv")
    export_json(results, data_dir / "python_monte_carlo_pi.json")
    return results


def print_report(results: Dict) -> None:
    print("=" * 72)
    print("ESTIMACION DE PI POR MONTE CARLO - PYTHON")
    print("=" * 72)
    print("Parametros LCG:", results["parametros_lcg"])
    print("Repeticiones: 1 calentamiento + 5 medidas (mediana)")
    for row in results["resultados"]:
        print(format_result_line(row))


if __name__ == "__main__":
    base = Path(__file__).resolve().parent / "resultados" / "datos"
    report = run_and_export(base)
    print_report(report)
