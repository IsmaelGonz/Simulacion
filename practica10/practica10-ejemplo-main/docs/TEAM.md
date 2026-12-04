# TEAM — Equipo, Git/GitHub y colaboración

Requerimientos: [SPEC.md](SPEC.md) · Diseño: [PLAN.md](PLAN.md) · Tareas: [TASKS.md](TASKS.md).

## 1. Distribución definitiva del trabajo

Evaluación crítica del reparto inicial (Uniforme+Triangular+config; Beta+Johnson+A-R; Erlang+Gamma+motor estadístico; Exponencial+Poisson+gráficos; Normal+comparación+convergencia+exportación): las distribuciones no pesan lo mismo (Johnson 6 SP y Poisson 5 SP frente a Uniforme 3 SP y Normal 3 SP), I1 e I3 quedaban con ≈ 12–13 SP frente a ≈ 18 de I2 e I5, y las páginas de interfaz, `services/simulation.py`, la interpretación y la Fase 0 no tenían responsable. Se mantienen las distribuciones asignadas por afinidad y se compensa con servicios, páginas y tareas de Fase 0.

| Int. | Nombre | Cuenta GitHub | Distribuciones | Núcleo / servicios | Interfaz | Fase 0 |
|---|---|---|---|---|---|---|
| I1 | *(completar)* | *(completar)* | Uniforme, Triangular | Validación común (`core/params.py`) | Página Simulación individual | T0.0, T0.1 (esqueleto, CI) |
| I2 | *(completar)* | *(completar)* | Beta, Johnson SU | Motor aceptación-rechazo, `services/simulation.py`, contratos | Página Aceptación-rechazo | T0.2 (contratos) |
| I3 | *(completar)* | *(completar)* | Erlang, Gamma | Motor estadístico, `services/interpretation.py` | Página Aplicaciones prácticas | T0.3 (registro, dobles, conformidad) |
| I4 | *(completar)* | *(completar)* | Exponencial, Poisson | Sistema de gráficos (`plots/`) | Página Comparación general | T0.4 (semillas, estilo) |
| I5 | *(completar)* | *(completar)* | Normal | Comparación, convergencia, exportación | Página Convergencia | T0.5 (README, plantillas, CODEOWNERS) |

Cada integrante entrega: código funcional, matemática, validaciones, pruebas, documentación técnica (`docs/matematica/`), integración con la interfaz, evidencias y commits/PR propios. Nadie queda limitado a documentación, configuración o pruebas.

## 2. Repositorio independiente y publicación

`Practica10/` ya tiene un repositorio Git local independiente, con `main` inicializada y pendiente de publicación. Esta parte de T0.0 habilita el esqueleto local.

Cuando se autorice la publicación, I1 completará T0.0 con el repositorio de GitHub, el acceso **Write** para los otros cuatro integrantes y la publicación inicial. Cada integrante usará su propia cuenta y clon para el flujo de §5. La publicación, el historial individual y la comprobación de CI remota se registrarán por separado de la verificación local.

Nota de transparencia: los cuatro documentos de `docs/` se elaboraron con asistencia de Claude y el código lo implementará el equipo con Codex. Ese primer commit de documentación (T0.0) no cuenta como esfuerzo en los SP; declarar el uso de herramientas de IA según la política de la asignatura.

## 3. Archivos y módulos asignados

Cada archivo tiene un dueño y los tests corresponden al dueño del módulo probado. `CODEOWNERS` replica esta tabla (T0.5). En T0.1, I1 crea paquetes, módulos vacíos y páginas provisionales para comprobar la navegación. Cada archivo pasa a su dueño indicado al terminar el esqueleto.

| Dueño | Archivos |
|---|---|
| **I1** | `app.py`, `pyproject.toml`, `requirements.txt`, `.gitignore`, `.github/workflows/ci.yml`, `tests/test_smoke.py` · `simulador/core/params.py` · `simulador/distributions/uniform.py`, `triangular.py` · `simulador/ui/components.py`, `simulador/ui/window.py`, `simulador/ui/style.py`, `simulador/ui/tasks.py`, `simulador/ui/pages/individual.py` · `docs/matematica/uniform.md`, `triangular.md`, `docs/informe/01-integrante1.md` · tests de lo anterior |
| **I2** | `simulador/core/contracts.py` · `simulador/distributions/beta.py`, `johnson.py` · `simulador/sampling/acceptance_rejection.py` · `simulador/services/simulation.py` · `simulador/ui/pages/acceptance_rejection.py` · `docs/matematica/beta.md`, `johnson.md`, `acceptance_rejection.md`, `docs/informe/02-integrante2.md` · tests de lo anterior |
| **I3** | `simulador/core/registry.py` · `simulador/distributions/erlang.py`, `gamma.py` · `simulador/stats/engine.py` · `simulador/services/interpretation.py` · `simulador/ui/pages/applications.py` · `tests/fakes.py`, `tests/conftest.py`, `tests/contract/` · `docs/matematica/erlang.md`, `gamma.md`, `estadistica.md`, `docs/informe/03-integrante3.md` · tests de lo anterior |
| **I4** | `simulador/core/seeds.py` · `simulador/distributions/exponential.py`, `poisson.py` · `simulador/plots/style.py`, `distribution_plot.py`, `grid.py` · `simulador/ui/pages/comparison.py` · `docs/matematica/exponential.md`, `poisson.md`, `docs/informe/04-integrante4.md` · tests de lo anterior |
| **I5** | `README.md`, `CONTRIBUTING.md`, `.github/pull_request_template.md`, `.github/ISSUE_TEMPLATE/`, `.github/CODEOWNERS` · `simulador/distributions/normal.py` · `simulador/services/comparison.py`, `convergence.py`, `export.py` · `simulador/plots/convergence_plot.py` · `simulador/ui/pages/convergence.py` · `scripts/generar_evidencias.py` · `docs/matematica/README.md`, `normal.md`, `docs/informe/README.md`, `05-integrante5.md`, `informe.md` · tests de lo anterior |
| **Equipo (RFC)** | `docs/SPEC.md`, `PLAN.md`, `TASKS.md`, `TEAM.md`: solo mediante PR de tipo RFC (§6) |

Un cambio necesario en un archivo ajeno se pide por *issue* al dueño (o PR del dueño); no se edita directamente.

## 4. Estimación de esfuerzo por integrante

Story points relativos (detalle por tarea en TASKS.md). OBL = obligatorio; OPT = opcional.

| Int. | Tareas OBL (SP) | OBL | OPT | Total | % (OBL de 120) |
|---|---|---|---|---|---|
| I1 | T0.1 (3) · T1.1 (3) · T1.2 (4) · T1.3 (5) · T2.6 (6) · T3.1 (3) | 24 | T2.11 (1) | 25 | 20.0 % |
| I2 | T0.2 (3) · T1.4 (4) · T1.5 (6) · T1.6 (5) · T2.1 (2) · T2.7 (2) · T3.2 (3) | 25 | T2.12 (1) | 26 | 20.8 % |
| I3 | T0.3 (3) · T1.7 (4) · T1.8 (4) · T1.9 (5) · T2.5 (2) · T2.8 (3) · T3.3 (3) | 24 | T2.13 (1) | 25 | 20.0 % |
| I4 | T0.4 (2) · T1.10 (3) · T1.11 (5) · T1.12 (7) · T2.9 (4) · T3.4 (3) | 24 | T2.14 (1) | 25 | 20.0 % |
| I5 | T0.5 (2) · T1.13 (3) · T2.2 (4) · T2.3 (6) · T2.4 (2) · T2.10 (3) · T3.5 (3) | 23 | T2.15 (1) | 24 | 19.2 % |
| **Total** | | **120** | **5** | **125** | 100 % |

Todos quedan en 19–21 % del esfuerzo obligatorio. La complejidad matemática se equilibra: I2 (Johnson SU, cota M_SU, motor A-R) e I4 (Poisson discreta, sistema de gráficos) tienen las piezas más densas; I1, I3 e I5 compensan con validación común, motor estadístico y servicios/páginas.

## 5. Estrategia de ramas

Flujo *trunk-based* con ramas cortas y PR; **sin rama de integración** (el repositorio es pequeño, cada tarea toca archivos propios y el CI valida `main`).

- `main`: siempre desplegable y con CI verde; protegida.
- Ramas: `<tipo>/<id-tarea>-<slug>`; tipos `feat`, `fix`, `test`, `docs`, `chore`, `refactor`. Ejemplos: `feat/t1-04-beta`, `test/t1-11-poisson-pmf`, `docs/t3-02-johnson`.
- Una rama = una tarea (o una parte clara de ella), vida ≤ 2 días; se rebasa o se fusiona `main` en la rama del propio autor antes de abrir/actualizar la PR (nunca se reescribe historia de una rama ajena).
- Tags: `v0.1-contratos` (cierre de F0, lo crea I1), `entrega-final` (T3.6).
- Cuando comience el trabajo en GitHub, cada tarea se integra con el orden de §8. Después de G0, cada integrante crea sus ramas de F1 desde `main` actualizado.

## 6. Convenciones de commits y pull requests

**Conventional Commits** en español: `tipo(scope): descripción` en imperativo, ≤ 72 caracteres. Tipos: `feat`, `fix`, `test`, `docs`, `refactor`, `chore`, `ci`. Scopes: `core`, `dist`, `ar`, `stats`, `plots`, `svc`, `ui`, `export`, `ci`, `docs`, `test`. Ejemplos: `feat(dist): agrega distribución Beta con envolvente uniforme`, `test(ar): verifica cota M de Johnson SU en malla de parámetros`, `docs(docs): demuestra la cota M_SU`.

- Commits atómicos y con significado (p. ej. implementación y pruebas en commits separados); no se exigen mínimos artificiales ni se parte el trabajo para inflar la cuenta.
- Mensaje con referencia a la tarea: `Refs: T1.04` en el cuerpo.
- `Co-authored-by:` solo si hubo trabajo en pareja efectivo. Prohibido commitear código de otra persona a su nombre o con identidad ajena.

**Pull requests** (plantilla de T0.5):
- Título en formato Conventional Commits; descripción con tarea (ID), resumen, **criterios de aceptación** marcables (DoD de TASKS §1 + criterios específicos de la tarea), pruebas ejecutadas y capturas cuando haya UI.
- Tamaño recomendado ≤ ~400 líneas; si es mayor, dividir.
- Criterios para aceptar: CI verde (ruff, pytest en Linux y Windows); ≥ 1 aprobación de un revisor distinto del autor; sin archivos ajenos modificados; docstrings y pruebas presentes; conversación resuelta.
- **PR de tipo RFC** para cambios a la planificación y, a partir de G0, al contrato compartido de PLAN §4, `app.py`, `pyproject.toml` o `requirements.txt`. Incluir título `rfc: ...`, justificación e impacto por integrante. El consenso de los cinco se registra con la conformidad explícita del autor en la PR y las cuatro aprobaciones de sus compañeros.

## 7. Revisiones cruzadas

Anillo fijo (el revisor principal de cada integrante): **I1 → revisa I2 · I2 → revisa I3 · I3 → revisa I4 · I4 → revisa I5 · I5 → revisa I1**. En PR de contratos (T0.2) y en RFC, además, revisa un segundo integrante. El revisor ejecuta el código localmente cuando la PR toque matemática (envolventes, momentos) o UI, comprueba la tabla de PLAN §5–6 y deja comentarios sustantivos; el autor responde con commits nuevos (no con reescritura de historia). Plazo orientativo: revisión en ≤ 24 h.

## 8. Orden de integración

1. **F0:** T0.0 local → T0.1 → T0.2, estilo de T0.4 y T0.5 en paralelo. T0.3 y las semillas de T0.4 dependen de T0.2. G0 sigue a T0.1–T0.5 y congela el contrato y los archivos compartidos.
2. **F1:** T1.3, T1.9, T1.6 y T1.12 en paralelo. T1.3 es G1 y habilita las nueve distribuciones. Con T1.6 se completan sus pruebas de tasa. Se exige el registro completo al cerrar F1.
3. **F2:** T2.1 habilita T2.2 con las nueve distribuciones y T2.2 habilita T2.7 y T2.9 junto con sus demás dependencias. Las otras tareas avanzan conforme a TASKS §5.
4. **F3:** se redactan T3.1–T3.5 en paralelo. T3.5 ensambla las secciones de T3.1–T3.4 y enlaza el video al completar T3.6. La verificación usa las evidencias de la corrida académica de PLAN §6.5.

Regla de conflicto: si una PR queda desactualizada, su autor trae `main` a su rama (`git merge main` o `git rebase main` solo sobre su propia rama aún sin revisión de terceros), resuelve el conflicto, repite pruebas y avisa al revisor. Los conflictos deberían ser raros: un archivo, un dueño.

## 9. Contribuciones individuales verificables

1. **Cuenta propia:** cada integrante trabaja con su propia cuenta de GitHub y su propia máquina; `git config user.name` y `user.email` coinciden con una dirección verificada de su cuenta (o el correo `noreply` de GitHub) para que los commits se vinculen a su perfil. Verificación inicial: `git log -1 --format='%an <%ae>'`.
2. **Integración con *merge commit* (no squash, no rebase-merge):** en la configuración del repositorio se habilita únicamente «Create a merge commit». Así `main` conserva cada commit individual con su autor y su fecha. En «Require linear history» → desactivado.
3. **Protección de `main`:** PR obligatoria, 1 aprobación (no del autor), verificaciones requeridas (CI: ruff + pytest, Linux y Windows), rama actualizada antes de mergear, sin push directo ni force-push, sin borrado. Si el repositorio es privado y el plan de GitHub no ofrece protección de rama, se compensa con la convención (nadie hace push a `main`), `CODEOWNERS`, revisión obligatoria por acuerdo del equipo y, si es posible, repositorio público.
4. **Código generado con Codex:** cada integrante ejecuta Codex en su propio clon, sobre su rama y con el alcance de su tarea (contratos + archivos propios); revisa el diff, ejecuta pruebas y **commitea él mismo**. Debe poder explicar cada línea en la defensa (criterio de evaluación «Defensa oral»).
5. Prohibido reescribir historia compartida (`push --force`, `rebase` de ramas ajenas o de `main`), commitear a nombre de otro y compartir credenciales.
6. **Evidencias para el docente** (comandos reproducibles): `git shortlog -sne --no-merges` (commits por autor), `git log --first-parent --merges --format='%h %an %s'` (PR mergeadas), `gh pr list --state merged --json number,title,author,reviews`, gráficos de colaboradores de GitHub (Insights → Contributors), y la tabla de tareas de TASKS.md con el enlace a cada PR. El tag `entrega-final` fija el estado evaluado.

## 10. Defensa: preguntas de control por integrante

Cada integrante domina sus módulos y responde dos preguntas de control (guía §7) en el informe y en la defensa:

| Int. | Preguntas de control |
|---|---|
| I1 | ¿Diferencia entre PDF y función de distribución acumulada? · ¿Diferencia entre variable discreta y continua? |
| I2 | ¿Qué información proporciona la varianza? · ¿Por qué no todas las distribuciones son apropiadas para cualquier fenómeno? |
| I3 | ¿Diferencia entre media teórica y experimental? · ¿Por qué los resultados no coinciden exactamente con los teóricos? |
| I4 | ¿Qué representa la esperanza matemática? · ¿En qué situaciones de Computación se usa Poisson? |
| I5 | ¿Qué ocurre con la precisión al aumentar el número de muestras? · ¿Qué ventajas ofrece la distribución normal? |

Reparto de la defensa y del video: cada integrante presenta sus distribuciones y su servicio/página; I2 explica aceptación-rechazo (incluida la cota de Johnson SU), I3 la teoría vs. experimental, I4 los gráficos, I5 el análisis de convergencia y la exportación, I1 la validación y la simulación individual.

## 11. Procedimiento de colaboración

1. **Inicio de tarea:** crear la rama desde `main` actualizado, abrir PR en borrador temprano (para visibilidad) con la plantilla.
2. **Desarrollo:** commits atómicos; ejecutar `ruff check .`, `ruff format .` y `pytest -q` localmente antes de empujar; desarrollar contra `FakeDistribution`/`SimulationResult` sintéticos cuando falte un módulo ajeno.
3. **Revisión:** marcar la PR como lista, pedir revisión al compañero del anillo (§7), responder con commits nuevos.
4. **Integración:** *merge commit*, borrar la rama remota, actualizar la tarea en TASKS.md (casilla de estado, enlace a la PR) mediante una PR de tipo RFC agrupada por el propietario de T3.5 al cierre de cada fase (no por cada tarea, para evitar conflictos en el archivo).
5. **Comunicación:** un *issue* por bloqueo o cambio en archivo ajeno; reunión corta al cerrar cada fase (G0, G1, fin de F2).
6. **Si falta tiempo:** se aplica el orden de recorte de TASKS §5.2 (primero T2.14 y T2.12, luego T2.11, T2.13, T2.15). Las tareas OBL no se recortan sin acuerdo explícito del equipo y, si afecta a la guía, sin confirmar con el docente (AMB-01/02 en SPEC §7).

## 12. Criterios de evaluación de las contribuciones individuales

Indicadores objetivos y verificables (no basta con las líneas de código):

| Indicador | Evidencia | Meta |
|---|---|---|
| Tareas OBL entregadas | PR mergeadas vinculadas a los IDs de TASKS.md | 100 % de las tareas asignadas |
| Esfuerzo entregado | SP de las tareas mergeadas / SP asignados | ≥ 90 % de los SP OBL |
| Commits propios en `main` | `git shortlog -sne --no-merges` | Commits de la cuenta del integrante en todas sus tareas |
| Calidad | Pruebas propias (tabla de pruebas por tarea), CI verde, sin regresiones atribuibles | Cobertura funcional de su módulo según DoD |
| Revisión cruzada | Revisiones sustantivas realizadas (comentarios o aprobaciones con observaciones) | ≥ 2 PR revisadas por integrante |
| Documentación | `docs/matematica/` e informe de su sección | Completos y revisados |
| Defensa | Explicación de sus módulos y respuestas a sus preguntas de control | Demostrable en el ensayo y en la defensa |

Los desbalances se corrigen redistribuyendo tareas OPT o apoyando con revisión, no con commits artificiales ni atribuciones falsas.
