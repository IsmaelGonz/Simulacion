# TASKS — Tareas, dependencias y verificación final

Requerimientos: [SPEC.md](SPEC.md) · Diseño: [PLAN.md](PLAN.md) · Equipo, ramas y PR: [TEAM.md](TEAM.md).
Responsables: **I1…I5** = integrantes 1…5 (nombres y cuentas en TEAM §1).

## 1. Convenciones

- **SP** = story points relativos (1 SP ≈ un cambio pequeño y completo con sus pruebas; 5 SP ≈ un módulo con matemática y pruebas no triviales).
- **Prioridad:** **OBL-G** obligatoria (exigida por la guía) · **OBL-E** obligatoria para el proyecto (encargo del equipo o habilitante) · **OPT** mejora opcional, omitible.
- **Rama:** `<tipo>/<id-tarea>-<slug>`, p. ej. `feat/t1-04-beta` (TEAM §5). Una tarea = una o más PR pequeñas del mismo responsable.
- **Origen** de cada tarea: la prioridad ya lo indica (OBL-G = [G]; OBL-E = [E]).
- **Definición de terminado (DoD)** común a toda tarea: (1) PR mergeada en `main` con CI verde (`ruff` + `pytest`, Linux y Windows); (2) ≥ 1 aprobación del revisor asignado (TEAM §7); (3) pruebas del módulo incluidas; (4) docstrings en español; (5) no modifica archivos de otros dueños; (6) criterios de aceptación de la PR marcados. La preparación local de T0.0/T0.1 se registra por separado de la publicación y de CI remota.
- **DoD-D (tarea de distribución, T1.1, T1.2, T1.4, T1.5, T1.7, T1.8, T1.10, T1.11, T1.13):** el módulo expone `DISTRIBUTION` cumpliendo el contrato completo (PLAN §4): parámetros con `ParamSpec` y defaults de PLAN §5.3, `validate`, `sample` (exactamente n), `theoretical_stats` (SciPy), `pdf`, `logpdf`, `support`, `acceptance_envelope` con la envolvente de PLAN §6.2 (o `None` donde corresponda), `info` completo (descripción, LaTeX, significado de parámetros, justificación de defaults, ≥ 1 aplicación en Computación). Pruebas: validación (válidos/inválidos), cantidad, reproducibilidad, soporte, exactitud teórica 1e-12 (fórmulas de PLAN §5.2), aproximación estadística (CA-07), envolvente (f ≤ M·g y tasa, CA-10) y suite de conformidad verde para su `id`.

## 2. Resumen de esfuerzo

| Integrante | OBL (SP) | OPT (SP) | Total (SP) | % del total (OBL) |
|---|---|---|---|---|
| I1 | 24 | 1 | 25 | 20.0 % |
| I2 | 25 | 1 | 26 | 20.8 % |
| I3 | 24 | 1 | 25 | 20.0 % |
| I4 | 24 | 1 | 25 | 20.0 % |
| I5 | 23 | 1 | 24 | 19.2 % |
| **Total** | **120** | **5** | **125** | 100 % |

Por fase (OBL): F0 = 13 · F1 = 58 · F2 = 34 · F3 = 15 · total 120.

## 3. Fase 0 — Preparación del esqueleto y contratos (13 SP)

Objetivo: dejar `main` con estructura, contratos, registro, semillas, estilo y CI para que las cinco líneas de trabajo avancen en paralelo. Ningún integrante concentra más de 3 SP.

| ID | Tarea | Resp. | Prior. | SP | Dep. | Archivos | Criterio de finalización | Pruebas |
|---|---|---|---|---|---|---|---|---|
| T0.0 | Verificar el repositorio independiente y publicar la planificación cuando se autorice (TEAM §2) | I1 | OBL-E | 0 | — | repo GitHub, planificación | Repositorio local ya inicializado. Pendientes remoto, cuatro accesos Write y publicación inicial | — |
| T0.1 | Esqueleto, entorno local `.venv`, dependencias, Ruff, Pytest, cinco páginas provisionales, CI y `.gitignore` | I1 | OBL-E | 3 | T0.0 (solo repositorio local) | `pyproject.toml`, `requirements.txt`, `app.py`, `simulador/` (paquetes y módulos provisionales), `.github/workflows/ci.yml`, `.gitignore` | Instalación editable y arranque local. CI configurada para Linux y Windows en 3.11, 3.12 y 3.13, con ejecución remota diferida | `tests/test_smoke.py` comprueba paquete, arranque y acceso a las cinco páginas desde `app.py` |
| T0.2 | Contratos de PLAN §4, `SamplingMethod`, `CANONICAL_IDS` y `ParamValidationError` | I2 | OBL-E | 3 | T0.1 local | `simulador/core/contracts.py`, `tests/core/test_contracts.py` | Firmas compartidas, procedencia y log-densidad, dataclasses congeladas y docstrings en español. Contrato revisado antes de G0 | Inmutabilidad y reconocimiento de un doble válido por el protocolo |
| T0.3 | Registro parcial, `FakeDistribution`, fixtures y conformidad genérica | I3 | OBL-E | 3 | T0.2 | `simulador/core/registry.py`, `tests/fakes.py`, `tests/conftest.py`, `tests/contract/test_conformance.py`, `tests/core/test_registry.py` | Descubre módulos válidos, ignora provisionales y señala objetos inválidos e ids duplicados o desconocidos. Permite exigir el registro completo | Registro parcial, conformidad con el doble y con los módulos presentes, error con ids faltantes en modo completo |
| T0.4 | Semillas (`make_rng`, PLAN §7) y estilo gráfico (Agg, PLAN §8) | I4 | OBL-E | 2 | T0.1 para estilo, T0.2 para semillas | `simulador/core/seeds.py`, `simulador/plots/style.py`, `tests/core/test_seeds.py`, `tests/plots/test_style.py` | Flujos reproducibles y diferenciados por distribución y propósito. Estilo aplicable sin pantalla | Reproducibilidad, separación de flujos y estilo |
| T0.5 | `README.md` (instalación Linux/Windows, ejecución, estructura), `CONTRIBUTING.md`, plantilla de PR (criterios de aceptación), plantillas de issue, `CODEOWNERS` (TEAM §3), carpetas `docs/matematica/` y `docs/informe/` con índice, lista de verificación de protección de `main` | I5 | OBL-E | 2 | T0.1 | `README.md`, `CONTRIBUTING.md`, `.github/pull_request_template.md`, `.github/ISSUE_TEMPLATE/*`, `.github/CODEOWNERS`, `docs/matematica/README.md`, `docs/informe/README.md` | Un compañero sigue el README y levanta la app; CODEOWNERS refleja TEAM §3 | — |

**Cierre de F0 (G0):** al integrar T0.1–T0.5 con CI remota verde, se congelan los contratos y archivos compartidos de PLAN §11. I1 registra el hito con `v0.1-contratos` cuando se autorice. La integración de F1 comienza después de G0.

**Estado local:** T0.0 tiene el repositorio inicializado y la publicación pendiente. T0.1–T0.4 están implementadas y verificadas. T0.5 tiene sus documentos, plantillas, índices y lista de protección preparados. Se comprobó el README en Linux con un entorno nuevo, instalación desde caché y arranque de la interfaz original. El mapa de CODEOWNERS refleja las asignaciones, con todas las reglas comentadas hasta confirmar las cuentas. En Linux pasaron las 90 pruebas, Ruff y `pip check` con Python 3.11, 3.12 y 3.13.

**G0 técnico local:** verificación satisfactoria, con 90 pruebas, Ruff y `pip check` en Python 3.11, 3.12 y 3.13. Se confirmó manualmente el arranque y la navegación por las cinco páginas. Queda habilitada la implementación local de F1.

**Pendiente para G0 formal:** verificación en Windows y GitHub Actions, publicación y accesos, identificación de los propietarios de CODEOWNERS y revisiones cruzadas. G0 se registra cuando T0.1–T0.5 se integren en `main` con CI remota verde y se autorice la etiqueta del hito.

## 4. Fase 1 — Dominio en paralelo (58 SP)

| ID | Tarea | Resp. | Prior. | SP | Dep. | Archivos | Criterio de finalización | Pruebas |
|---|---|---|---|---|---|---|---|---|
| T1.3 | **(Puerta G1)** Validación común: `validate_params(param_specs, params)`, validación de n (100–1 000 000) y semilla (entero ≥ 0), mensajes en español | I1 | OBL-E | 5 | T0.2 | `simulador/core/params.py`, `tests/core/test_params.py` | Valida tipo, finitud, rango, exclusivos y enteros según `ParamSpec`; mensajes claros; API estable | Tabla de casos válidos/inválidos por tipo de restricción |
| T1.9 | Motor estadístico: `summarize` (`DDOF=1`), `compare`→`ErrorSummary` (error absoluto, relativo, z) | I3 | OBL-G | 5 | T0.2 | `simulador/stats/engine.py`, `tests/stats/test_engine.py` | Resultados idénticos a NumPy con ddof=1; devuelve campos ausentes para varianza con n=1 y divisiones por cero según PLAN §5.6 | Valores conocidos, ddof, bordes |
| T1.1 | Distribución Uniforme | I1 | OBL-G | 3 | T0.3, T1.3 y T1.6 para cerrar las pruebas de tasa | `simulador/distributions/uniform.py`, `tests/distributions/test_uniform.py` | DoD-D; A-R con U(a,b), M=1 | DoD-D |
| T1.2 | Distribución Triangular | I1 | OBL-G | 4 | T0.3, T1.3 y T1.6 para cerrar las pruebas de tasa | `.../triangular.py`, `tests/distributions/test_triangular.py` | DoD-D; validación a ≤ c ≤ b; A-R con U(a,b), M=2 (50 % exacto) | DoD-D; tasa ≈ 50 % para tres tríos (a,c,b) |
| T1.4 | Distribución Beta | I2 | OBL-G | 4 | T0.3, T1.3 y T1.6 para cerrar las pruebas de tasa | `.../beta.py`, `tests/distributions/test_beta.py` | DoD-D; A-R U(0,1) con M=f(moda); envolvente `None` si α≤1 ó β≤1 | DoD-D; casos sin envolvente |
| T1.5 | Distribución Johnson SU (muestreo por transformación, momentos cerrados, `M_SU` de PLAN §6.3) | I2 | OBL-G | 6 | T0.3, T1.3 y T1.6 para cerrar las pruebas de tasa | `.../johnson.py`, `tests/distributions/test_johnson.py` | DoD-D; `M_SU` como cota cerrada; `None` si M>100 | DoD-D; r(z) ≤ M_SU en malla de (γ,δ) y sup numérico ≤ M_SU |
| T1.6 | Motor de aceptación-rechazo (log-densidad o log-masa, lotes de hasta 65 536 propuestas, conteo hasta la n-ésima aceptación y `ARResult`) | I2 | OBL-G | 5 | T0.2 | `simulador/sampling/acceptance_rejection.py`, `tests/sampling/test_acceptance_rejection.py` | Entrega n muestras con la distribución objetivo; cuentas coherentes (aceptadas=n, rechazadas=propuestas−n); reproducible | Con `FakeDistribution`: tasa ≈ 1/M, colas, cotas inválidas, tope por lote, excedente del último lote y momentos de la muestra aceptada |
| T1.7 | Distribución Erlang | I3 | OBL-G | 4 | T0.3, T1.3 y T1.6 para cerrar las pruebas de tasa | `.../erlang.py`, `tests/distributions/test_erlang.py` | DoD-D; k entero ≥1; A-R con Exp (media kθ) | DoD-D; equivalencia estadística con suma de k exponenciales |
| T1.8 | Distribución Gamma | I3 | OBL-G | 4 | T0.3, T1.3 y T1.6 para cerrar las pruebas de tasa | `.../gamma.py`, `tests/distributions/test_gamma.py` | DoD-D; `None` si k<1 | DoD-D; Gamma(k∈ℕ) ≡ Erlang |
| T1.10 | Distribución Exponencial | I4 | OBL-G | 3 | T0.3, T1.3 y T1.6 para cerrar las pruebas de tasa | `.../exponential.py`, `tests/distributions/test_exponential.py` | DoD-D; A-R con Exp(λ/2), M=2 (50 %) | DoD-D |
| T1.11 | Distribución Poisson (PMF, enteros, envolvente Geométrica con M exacto por `lgamma`) | I4 | OBL-G | 5 | T0.3, T1.3 y T1.6 para cerrar las pruebas de tasa | `.../poisson.py`, `tests/distributions/test_poisson.py` | DoD-D; `pdf` devuelve PMF; `support`=(0,∞) | DoD-D; suma de PMF≈1; M = máx c_k en k*=⌊λ⌋+1 |
| T1.12 | Sistema de gráficos: `plot_distribution` (histograma normalizado o barras de Poisson, PDF/PMF, 2 líneas verticales, título, ejes, leyenda, cuadrícula), `plot_grid` (nueve figuras), `fig_to_png_bytes`; reglas de bins y rango de PLAN §8 | I4 | OBL-G | 7 | T0.4 | `simulador/plots/distribution_plot.py`, `simulador/plots/grid.py`, `tests/plots/test_distribution_plot.py`, `tests/plots/test_grid.py` | CA-08 con `SimulationResult` y dobles; bins unitarios de Poisson; figuras cerradas tras uso | Elementos de la figura, área del histograma ≈ 1, PNG válido |
| T1.13 | Distribución Normal | I5 | OBL-G | 3 | T0.3, T1.3 y T1.6 para cerrar las pruebas de tasa | `.../normal.py`, `tests/distributions/test_normal.py` | DoD-D; A-R con Laplace(μ,σ), M=√(2e/π) | DoD-D |

**Paralelismo en F1:** una vez cumplida G0, T1.3, T1.9, T1.6 y T1.12 arrancan de inmediato y en paralelo (no dependen de las distribuciones). Las nueve distribuciones arrancan tras T1.3 (G1) y se integran en cualquier orden al contar con T1.6 para sus pruebas de tasa. T1.9 habilita los servicios que consumen estadísticas. En el cierre de F1 se exige `get_all(require_complete=True)` y se ejecuta la conformidad sobre los nueve módulos.

**Estado técnico local de F1:** todas las tareas obligatorias están implementadas y verificadas.

| Tareas | Evidencia local |
|---|---|
| T1.3 (G1) | Validación de tipos, finitud, límites y reglas de los parámetros, cantidad de muestras y semilla. |
| T1.9 | Resumen con `ddof=1`, resultados ausentes para una sola observación y comparación estadística con divisiones por cero controladas. |
| T1.6 | Muestreo en escala logarítmica, lotes acotados, preservación del tipo discreto y conteo hasta la última aceptación. |
| T1.1, T1.2, T1.4, T1.5, T1.7, T1.8, T1.10, T1.11 y T1.13 | Registro completo de nueve distribuciones, conformidad de los módulos y 10 000 muestras por cada método con semilla 42. Se verificaron las tasas bajo las envolventes teóricas y sus casos límite. |
| T1.12 | Histogramas continuos normalizados, barras unitarias y PMF de Poisson, medias y leyendas. Se generaron nueve PNG desde las muestras obtenidas por aceptación-rechazo. |

Se aprobaron 312 pruebas, Ruff y `pip check` en Linux con Python 3.11, 3.12 y 3.13. La comprobación adicional verificó 52 configuraciones marginales y una muestra de aceptación-rechazo de 1 000 000 de valores. La publicación, las revisiones colaborativas, Windows, CI remota y el registro formal de G0 siguen pendientes.

## 5. Fase 2 — Servicios, interfaz y mejoras opcionales

Las tareas de servicio y página pueden **empezar** en F1 con `FakeDistribution`/`SimulationResult` sintéticos; solo se **mergean** al cumplirse sus dependencias y se completan con las pruebas de integración previstas para cada tarea.

### 5.1 Obligatorias (34 SP)

| ID | Tarea | Resp. | Prior. | SP | Dep. | Archivos | Criterio de finalización | Pruebas |
|---|---|---|---|---|---|---|---|---|
| T2.1 | Servicio de simulación: valida, genera con el método elegido, resume la muestra y registra su procedencia | I2 | OBL-G | 2 | T1.6, T1.9, T1.3, T0.4 | `simulador/services/simulation.py`, `tests/services/test_simulation.py` | `SimulationResult` conserva el arreglo aceptado al seleccionar A-R. En directa, `ar=None` | Reproducibilidad, n inválido, flujos y error en español si A-R carece de envolvente |
| T2.2 | Servicio de comparación: `run_all`, `guide_table` (5 columnas), `extended_table` (método, σ, errores, tasas y diferencias) | I5 | OBL-G | 4 | T2.1, registro completo de F1 | `simulador/services/comparison.py`, `tests/services/test_comparison.py` | CA-09, CA-11, CA-17; orden de filas = `CANONICAL_IDS` | Integración con las nueve reales y ambos métodos, corrida oficial y columnas exactas, envolvente ausente |
| T2.3 | Convergencia: `run_convergence` (tamaños, R, streams de PLAN §7) y `plot_convergence` (log-log, referencia σ√(2/π)/√n) | I5 | OBL-G | 6 | T1.9, T0.4, T1.3, T1.6 | `simulador/services/convergence.py`, `simulador/plots/convergence_plot.py`, `tests/services/test_convergence.py`, `tests/plots/test_convergence_plot.py` | CA-12; resultados reproducibles | Tendencia global de referencia, método elegido y reproducibilidad |
| T2.4 | Exportación: CSV de resultados (UTF-8, columnas en español y procedencia), PNG por distribución, `save_all` a carpeta | I5 | OBL-E | 2 | T0.2, T1.12 | `simulador/services/export.py`, `tests/services/test_export.py` | CA-13 | Lectura de vuelta del CSV; PNG válido |
| T2.5 | Interpretación automática (plantillas Markdown: error vs. umbral por z, efecto de n, tipo discreta/continua, aplicación sugerida) | I3 | OBL-E | 2 | T1.9 | `simulador/services/interpretation.py`, `tests/services/test_interpretation.py` | Texto en español, sin números inventados (solo valores del `SimulationResult`) | Casos con z pequeño y grande |
| T2.6 | Página **Simulación individual** (PLAN §8.1) | I1 | OBL-E | 6 | T2.1, T1.3, T1.12, T2.4, T2.5 | `simulador/ui/pages/individual.py`, `simulador/ui/components.py` (controles compartidos), `tests/ui/test_individual.py` | Selector de método, parámetros dinámicos, validación, métricas, gráfico, interpretación y descargas de la misma corrida | Humo con valores por defecto (CA-14) |
| T2.7 | Página **Aceptación-rechazo** (PLAN §8.5) | I2 | OBL-E | 2 | T2.1, T2.2 | `simulador/ui/pages/acceptance_rejection.py`, `tests/ui/test_acceptance_rejection.py` | Explicación, propuestas/aceptadas/rechazadas, tasa exp. vs. 1/M vs. 50 %, aviso cuando no aplica | Humo; caso sin envolvente |
| T2.8 | Página **Aplicaciones prácticas** (PLAN §8.4) | I3 | OBL-G | 3 | T0.3 (contenido final: F1 completa) | `simulador/ui/pages/applications.py`, `tests/ui/test_applications.py` | Muestra `DistributionInfo` de las nueve (fórmulas, parámetros, defaults, aplicaciones) | Humo; las nueve tienen ≥ 1 aplicación |
| T2.9 | Página **Comparación general** (PLAN §8.2) | I4 | OBL-G | 4 | T2.2, T1.12, T2.4 | `simulador/ui/pages/comparison.py`, `tests/ui/test_comparison.py` | Selector de método, tablas, nueve gráficos y descargas de la misma corrida | Humo (CA-14) |
| T2.10 | Página **Análisis de convergencia** (PLAN §8.3) | I5 | OBL-G | 3 | T2.3 | `simulador/ui/pages/convergence.py`, `tests/ui/test_convergence.py` | Selección de distribución, método, tamaños y R; gráfico, tabla e interpretación | Humo (CA-14) |

**Estado técnico local de F2:** T2.1–T2.10 están implementadas y verificadas. Se probaron ambos métodos, la corrida prevista de 10 000 muestras por distribución, las tablas, la referencia de convergencia y la lectura de los archivos CSV y PNG. Las pruebas de interfaz cubrieron las cinco páginas, la navegación, la validación y la conservación de la última corrida. Las revisiones colaborativas, la publicación, Windows, CI remota y la etiqueta de G0 siguen pendientes.

Pasaron 344 pruebas, Ruff y `pip check` en Linux con Python 3.11, 3.12 y 3.13.

### 5.2 Mejoras opcionales (5 SP, omitibles)

| ID | Mejora | Resp. | Prior. | SP | Dep. | Archivos | Criterio de finalización |
|---|---|---|---|---|---|---|---|
| T2.11 | Caché de simulaciones repetidas en la página individual | I1 | OPT | 1 | T2.6 | `individual.py`, `tests/ui/test_individual.py` | Segunda ejecución idéntica sin recomputar |
| T2.12 | Dispersión de puntos aceptados/rechazados (muestra de ≤ 2 000 propuestas) | I2 | OPT | 1 | T2.7 | `simulador/ui/pages/acceptance_rejection.py`, `simulador/sampling/acceptance_rejection.py` (retorno opcional de propuestas) | Gráfico visible; no cambia el resultado numérico |
| T2.13 | Interpretación enriquecida (comparación entre tamaños de muestra, sugerencia de respuestas a preguntas de control) | I3 | OPT | 1 | T2.5 | `interpretation.py` | Texto ampliado con pruebas |
| T2.14 | Figura única 3×3 de las nueve distribuciones exportable como un solo PNG | I4 | OPT | 1 | T1.12 | `plots/grid.py` | PNG único válido |
| T2.15 | Exportación ZIP y `scripts/generar_evidencias.py` (genera 9 PNG y CSV de la corrida académica oficial) | I5 | OPT | 1 | T2.4, T2.2 | `export.py`, `scripts/generar_evidencias.py` | El script produce las evidencias sin abrir la UI |

**Orden de recorte si falta tiempo:** omitir primero T2.14 y T2.12, luego T2.11, T2.13 y T2.15. Ninguna OBL se recorta; si una OBL-E peligra, se acuerda con el equipo antes de la entrega (TEAM §11).

## 6. Fase 3 — Integración, documentación y entrega (15 SP + verificación)

| ID | Tarea | Resp. | Prior. | SP | Dep. | Archivos | Criterio de finalización |
|---|---|---|---|---|---|---|---|
| T3.1 | Documentación matemática y evidencias de I1: `docs/matematica/uniform.md`, `triangular.md` (fórmulas, parametrización SciPy, defaults) y sección de validación común; sección del informe; capturas | I1 | OBL-G | 3 | T1.1, T1.2, T1.3, T2.6 | `docs/matematica/uniform.md`, `triangular.md`, `docs/informe/01-integrante1.md` | Documentos revisados por el compañero asignado |
| T3.2 | Ídem I2: `beta.md`, `johnson.md` (incluye la demostración de M_SU), `acceptance_rejection.md`; sección del informe | I2 | OBL-G | 3 | T1.4, T1.5, T1.6, T2.7 | `docs/matematica/beta.md`, `johnson.md`, `acceptance_rejection.md`, `docs/informe/02-integrante2.md` | Idem |
| T3.3 | Ídem I3: `erlang.md`, `gamma.md` (relación Erlang–Gamma–Exponencial), `estadistica.md` (convención ddof); sección del informe | I3 | OBL-G | 3 | T1.7, T1.8, T1.9, T2.8 | `docs/matematica/erlang.md`, `gamma.md`, `estadistica.md`, `docs/informe/03-integrante3.md` | Idem |
| T3.4 | Ídem I4: `exponential.md`, `poisson.md`; sección del informe (gráficos) | I4 | OBL-G | 3 | T1.10, T1.11, T1.12, T2.9 | `docs/matematica/exponential.md`, `poisson.md`, `docs/informe/04-integrante4.md` | Idem |
| T3.5 | Ídem I5: `normal.md`; sección del informe; **ensamblado del informe final** (portada, tabla comparativa, nueve gráficos, análisis, aplicaciones, conclusiones, preguntas de control) y README final | I5 | OBL-G | 3 | T1.13, T2.2, T2.3, T2.9, T2.10, secciones T3.1–T3.4 para ensamblar | `docs/matematica/normal.md`, `docs/informe/05-integrante5.md`, `docs/informe/informe.md`, `README.md` | Informe con las evidencias de una misma corrida oficial de aceptación-rechazo, configuración reproducible y sección para el enlace al video |
| T3.6 | Verificación final (§7), ensayo de defensa y video de demostración (cada integrante presenta sus módulos, I5 incorpora el enlace al informe) | Todos | OBL-G | 0 (incluido en T3.1–T3.5) | T3.1–T3.5 | `docs/informe/` | Lista de §7 completa y tag `entrega-final` |

**Estado local:** T3.1–T3.4 tienen documentación matemática, secciones del informe y capturas preparadas. T3.5 tiene su sección, el informe ensamblado, las evidencias oficiales y el README actualizado. T3.6 tiene verificación técnica y video local con narración sintética. Pendientes del cierre formal: revisiones cruzadas, ensayo, participación del equipo en la demostración, defensa, Windows, CI remota, publicación y etiqueta. [Informe integrado](informe/informe.md) · [Auditoría técnica](informe/verificacion.md)

Las pruebas de integración entre módulos se escriben en las tareas T2.x (con distribuciones reales); no hay tarea de pruebas separada.

## 7. Verificación final de cumplimiento académico

La lista distingue la evidencia verificada en local de los requisitos de cierre todavía pendientes.

| # | Ítem de la guía | Evidencia | OK |
|---|---|---|---|
| 1 | 10 000 muestras para cada una de las nueve distribuciones | [Manifiesto de la corrida](informe/evidencias/corrida.json) · CA-02, CA-17 | ☑ Local |
| 2 | Parámetros documentados y justificados; semilla fija | [Documentación matemática](matematica/README.md) · [Informe](informe/informe.md) | ☑ Local |
| 3 | Media, varianza y σ experimentales y teóricas | [Tabla ampliada](informe/evidencias/resultados.csv) · CA-06, CA-07 | ☑ Local |
| 4 | Un gráfico por distribución con histograma, PDF/PMF, 2 medias, título, ejes, leyenda, cuadrícula; histograma normalizado | [Nueve gráficos](informe/informe.md#gráficos-de-las-nueve-distribuciones) · CA-08 | ☑ Local |
| 5 | Comparación y efecto del tamaño de muestra | [Análisis de convergencia](informe/informe.md#influencia-del-tamaño-de-muestra) | ☑ Local |
| 6 | Aplicación práctica de cada distribución en Computación | [Aplicaciones](informe/informe.md#aplicaciones-y-preguntas-de-control) · [Captura](informe/evidencias/capturas/05-aplicaciones.png) | ☑ Local |
| 7 | Tabla comparativa de las nueve (media y varianza, teóricas y experimentales) | [Tabla de la guía](informe/evidencias/tabla-guia.csv) · CA-09 | ☑ Local |
| 8 | Tasas de aceptación registradas y comparadas con el 50 % y con 1/M | [Tasas y conteos](informe/evidencias/tasas-de-aceptacion.csv) · CA-10, CA-11, CA-17 | ☑ Local |
| 9 | Nueve gráficos, código documentado, descripción de parámetros, análisis y aplicaciones | [Informe](informe/informe.md) · [Documentación matemática](matematica/README.md) | ☑ Local |
| 10 | Diez preguntas de control respondidas (reparto en TEAM §10) | [Secciones del informe](informe/README.md) | ☑ Local |
| 11 | Documento + video de demostración + defensa | [Informe](informe/informe.md) · [Video técnico](informe/evidencias/demostracion-tecnica.mp4) | ◐ Ensayo, participación del equipo y defensa pendientes |
| 12 | `pytest` y `ruff` verdes en Linux y Windows | [Verificación local](informe/verificacion.md) · [CI](../.github/workflows/ci.yml) | ◐ Linux local verificado; Windows y CI remota pendientes |
| 13 | Cada integrante con commits propios en `main` y sus PR | `git shortlog -sne --no-merges`, GitHub | ☐ Colaboración y publicación pendientes |

## 8. Mapa de paralelismo

| Momento | Pueden trabajar a la vez |
|---|---|
| F0 | T0.0 local → T0.1 → (T0.2 ‖ estilo de T0.4 ‖ T0.5). Tras T0.2 → (T0.3 ‖ semillas de T0.4). Cierre en G0 |
| F1, tras G0 | T1.3 ‖ T1.9 ‖ T1.6 ‖ T1.12 y, mientras tanto, T2.3 y T2.4 con dobles |
| F1, tras G1 (T1.3 en `main`) | las nueve distribuciones en paralelo (I1: T1.1/T1.2 · I2: T1.4/T1.5 · I3: T1.7/T1.8 · I4: T1.10/T1.11 · I5: T1.13) |
| F2 | T2.1 → T2.2 → T2.7 y T2.9 con sus demás dependencias. T2.3–T2.6, T2.8 y T2.10 según sus dependencias |
| F3 | T3.1–T3.5 pueden redactarse en paralelo. I5 ensambla con T3.1–T3.4 listas antes de T3.6 |

## 9. Preparación local de la entrega (Fase 4)

| Actividad | Estado |
|---|---|
| Informe y evidencias | Informe revisado contra la guía original, con las diez respuestas de control y conclusiones ligadas a los objetivos. Se reprodujeron las nueve huellas de muestra, los nueve gráficos y los tres CSV oficiales de una misma corrida. [Informe](informe/informe.md) |
| Demostración técnica | Archivo MP4 de 1 min 36 s con video H.264 y audio AAC, decodificado íntegramente. [Video](informe/evidencias/demostracion-tecnica.mp4) |
| Preparación de la defensa | Guía de exposición y demostración lista con turnos de los cinco integrantes. Ensayo, participación en la demostración y defensa pendientes. [Guía de defensa](DEFENSA.md) |
| Preparación colaborativa | Inventario, dependencias, pasos de publicación y validación y criterios de autoría documentados. Cuentas, CODEOWNERS activo, revisiones reales, publicación, CI remota y etiquetas pendientes. [Procedimiento de publicación](ENTREGA_GIT.md) |
| Verificación local | Siete pruebas de humo y de integración de la interfaz superadas. Rutas de entrega y exclusiones verificadas. La matriz de 351 pruebas por versión corresponde a la Fase 3. [Auditoría técnica](informe/verificacion.md) |
| Confirmación docente | Método de la corrida oficial y tratamiento del 50 % de referencia pendientes de confirmar. El docente debe confirmar el formato final y cómo presentar la demostración y acreditar la asistencia de IA. [Ambigüedades](SPEC.md#7-ambigüedades-de-la-guía-y-propuesta) |

## 10. Migración a PySide6

| Actividad | Estado |
|---|---|
| Arranque de escritorio | `python app.py` abre la ventana Qt con las cinco páginas. Arranque comprobado en Wayland desde `.venv`. [Instalación local](../README.md#instalación-local) |
| Paridad funcional | QtTest valida navegación, parámetros, errores, conservación de resultados, renderizado y exportaciones. La corrida académica desde Qt generó 10 000 muestras por distribución con semilla 42 y aceptación-rechazo. Se verificó también convergencia con siete tamaños y veinte réplicas por tamaño. |
| Dependencias y regresión | PySide6 Essentials 6.12.1 instalado localmente. Pasaron 349 pruebas, Ruff check, Ruff format y pip check en Linux con Python 3.11, 3.12 y 3.13. Los servicios y las pruebas de dominio se conservan. |
| Evidencias y colaboración | La documentación describe la versión Qt. El video de la Fase 3 conserva el registro de la interfaz anterior. La verificación de Windows, CI remota, las revisiones y el ensayo con el equipo siguen pendientes. [CI](../.github/workflows/ci.yml) · [Guía de defensa](DEFENSA.md) |
