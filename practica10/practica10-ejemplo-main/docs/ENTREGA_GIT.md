# Preparación para la publicación y la colaboración

Este procedimiento se aplica cuando se autorice publicar. El material de la entrega está verificado en local y los historiales individuales, las revisiones y GitHub Actions quedan pendientes. Las asignaciones indican quién mantiene y revisa cada área. La autoría se acredita con el trabajo que cada persona realice. [Equipo](TEAM.md) · [Tareas y dependencias](TASKS.md) · [Guía de contribución](../CONTRIBUTING.md)

## Inventario de los cinco paquetes de trabajo

Los módulos y las pruebas de cada fila están en `simulador/` y `tests/`, respectivamente. Los documentos matemáticos están en `docs/matematica/`. Cada sección del informe se encuentra en `docs/informe/`.

| Integrante | Archivos de código y configuración | Archivos de pruebas | Documentación y evidencias |
|---|---|---|---|
| I1 | `core/params.py`, `distributions/uniform.py`, `distributions/triangular.py`, `ui/components.py`, `ui/window.py`, `ui/style.py`, `ui/tasks.py`, `ui/pages/individual.py`. En la raíz, `app.py`, `pyproject.toml`, `requirements.txt`, `.gitignore` y `.github/workflows/ci.yml`. | `test_smoke.py`, `core/test_params.py`, `distributions/test_uniform.py`, `distributions/test_triangular.py`, `ui/test_individual.py` | `uniform.md`, `triangular.md`, `01-integrante1.md`. Captura de simulación individual. |
| I2 | `core/contracts.py`, `distributions/beta.py`, `distributions/johnson.py`, `sampling/acceptance_rejection.py`, `services/simulation.py`, `ui/pages/acceptance_rejection.py` | `core/test_contracts.py`, `distributions/test_beta.py`, `distributions/test_johnson.py`, `sampling/test_acceptance_rejection.py`, `services/test_simulation.py`, `ui/test_acceptance_rejection.py` | `beta.md`, `johnson.md`, `acceptance_rejection.md`, `02-integrante2.md`. Capturas de aceptación-rechazo. |
| I3 | `core/registry.py`, `distributions/erlang.py`, `distributions/gamma.py`, `stats/engine.py`, `services/interpretation.py`, `ui/pages/applications.py` | `fakes.py`, `conftest.py`, `contract/test_conformance.py`, `core/test_registry.py`, `distributions/test_erlang.py`, `distributions/test_gamma.py`, `stats/test_engine.py`, `services/test_interpretation.py`, `ui/test_applications.py` | `erlang.md`, `gamma.md`, `estadistica.md`, `03-integrante3.md`. Captura de aplicaciones. |
| I4 | `core/seeds.py`, `distributions/exponential.py`, `distributions/poisson.py`, `plots/style.py`, `plots/distribution_plot.py`, `plots/grid.py`, `ui/pages/comparison.py` | `core/test_seeds.py`, `distributions/test_exponential.py`, `distributions/test_poisson.py`, `plots/test_style.py`, `plots/test_distribution_plot.py`, `plots/test_grid.py`, `ui/test_comparison.py` | `exponential.md`, `poisson.md`, `04-integrante4.md`. Capturas de comparación y gráficos. |
| I5 | `distributions/normal.py`, `services/comparison.py`, `services/convergence.py`, `services/export.py`, `plots/convergence_plot.py`, `ui/pages/convergence.py`. En la raíz, `README.md`, `CONTRIBUTING.md`, `.github/CODEOWNERS`, `.github/pull_request_template.md` y `.github/ISSUE_TEMPLATE/`. | `distributions/test_normal.py`, `services/test_comparison.py`, `services/test_convergence.py`, `services/test_export.py`, `plots/test_convergence_plot.py`, `ui/test_convergence.py` | `normal.md`, `05-integrante5.md`, los índices de matemática e informe, y `informe.md`. Captura, CSV y gráfico de convergencia. Consolida las evidencias oficiales en el informe. |

**Base y archivos compartidos.** I1 prepara los `__init__.py` del paquete y de pruebas, y las páginas provisionales de T0.1. La planificación (`SPEC.md`, `PLAN.md`, `TASKS.md`, `TEAM.md`) se actualiza mediante RFC. En G0 se congelan además `app.py`, `pyproject.toml`, `requirements.txt` y `simulador/core/contracts.py`. Se revisan en conjunto la guía académica, la prueba `tests/integration/test_academic_run.py`, la auditoría del informe, las guías de defensa y publicación y los artefactos completos de la misma corrida en `docs/informe/evidencias/`. El script `scripts/generar_evidencias.py` es la mejora opcional T2.15 y no forma parte del inventario actual. [Archivos asignados](TEAM.md#3-archivos-y-módulos-asignados)

## Dependencias y orden de integración

| Hito | Orden y dependencias |
|---|---|
| T0.0 y F0 | I1 publica la base de planificación y prepara la estructura de T0.1. I2 aporta los contratos de T0.2, I4 puede trabajar en el estilo de T0.4 e I5 en la colaboración de T0.5. Tras T0.2, I3 integra el registro y los dobles de T0.3 e I4 integra las semillas. G0 requiere T0.1–T0.5, las revisiones y la CI remota. |
| F1 y G1 | En paralelo, I1 integra la validación común T1.3 (G1), I2 el motor T1.6, I3 la estadística T1.9 e I4 los gráficos T1.12. Con G1, los cinco integran sus distribuciones de manera independiente. Las pruebas de tasa necesitan T1.6. El cierre de F1 requiere las nueve distribuciones registradas, las envolventes y la conformidad. |
| F2, servicios | I2 integra simulación T2.1 sobre validación, semillas, estadística y muestreo. I5 integra comparación T2.2 cuando estén T2.1 y las nueve distribuciones. Convergencia T2.3 usa las funciones de muestreo de T2.1 y los flujos de convergencia. Exportación T2.4 consume los gráficos y la tabla ampliada de T2.2. I3 integra interpretación T2.5 sobre estadística. |
| F2, páginas | Integrar los controles de I1 (`ui/components.py`, parte de T2.6) antes de completar las páginas que los importan. I1 completa individual con T2.1, gráficos, exportación e interpretación. I2 completa aceptación-rechazo con T2.1, T2.2, gráficos y exportación. I3 completa aplicaciones con el registro y las nueve distribuciones. I4 integra comparación con T2.2, gráficos y exportación. I5 integra la página de convergencia con T2.3 y la utilidad de exportación de figuras. |
| F3 y entrega | Los cinco preparan sus secciones T3.1–T3.5. I5 reúne el informe, las tasas y los nueve gráficos de una sola corrida tras recibir las secciones. El equipo revisa los resultados, el aporte de cada integrante, el ensayo y la demostración. Tras la validación formal se identifica el estado evaluado con la etiqueta de entrega. |

Las ramas se crean por tarea o parte clara de ella desde `main` actualizado. El flujo acordado usa PR hacia `main` sin rama de integración. Si se trabaja con un doble, se sustituye por el módulo real al alcanzar el hito que lo exige. [Mapa de dependencias](TASKS.md#8-mapa-de-paralelismo) · [Orden acordado](TEAM.md#8-orden-de-integración)

## Cuando se autorice publicar

### 1. Acordar la base y preparar el primer envío

I1 confirma los nombres y cuentas con el equipo, la visibilidad autorizada y qué documentos y evidencias se publicarán. El árbol local sirve como referencia para conservar la entrega y su procedencia. Revisar con los integrantes qué cambios o historiales auténticos existen antes de construir PR. Si se incorpora trabajo ya preparado con asistencia de IA, identificarlo como tal e indicar en la PR quién lo adaptó, validó o documentó y qué hizo efectivamente. El criterio de contribuciones verificables se evalúa a partir del trabajo individual real y las PR correspondientes.

En Bash, después de autorizar el uso de Git, consultar el estado, la rama, los remotos y la identidad efectiva. El repositorio local ya fue preparado en T0.0. Si se parte de una carpeta independiente que carece de repositorio, usar `git init -b main` en esa carpeta.

```bash
git status --short --branch
git branch --show-current
git remote -v
git var GIT_AUTHOR_IDENT
git check-ignore -v -- .venv/ .pytest_cache/ .ruff_cache/ planeacionSimulacion.zip
```

Si `main` sigue sin commits, I1 puede registrar la base de planificación de T0.0 después de revisar el material bajo su propia identidad. El siguiente ejemplo selecciona únicamente la planificación y las exclusiones de archivos locales. Revisar en el diff cualquier otro archivo antes de añadirlo al envío inicial.

```bash
git add -- .gitignore docs/SPEC.md docs/PLAN.md docs/TASKS.md docs/TEAM.md
git diff --cached --check
git diff --cached --stat
git diff --cached
git commit -m "docs(docs): registra la planificación de la práctica" -m "Refs: T0.0"
```

I1 crea un repositorio vacío en GitHub, sin inicializar README, licencia ni archivo de exclusiones. Copia su URL y verifica `origin` antes del primer envío. Si `origin` ya existe, comprobar que coincide con el destino acordado antes de usarlo. Después del primer envío, invitar a los otros cuatro integrantes con acceso `Write`. [Publicación de un repositorio local en GitHub](https://docs.github.com/en/migrations/importing-source-code/using-the-command-line-to-import-source-code/adding-locally-hosted-code-to-github)

```bash
# Sustituir el valor por la URL copiada del repositorio autorizado.
URL_REPOSITORIO='URL_DEL_REPOSITORIO'
git remote add origin "$URL_REPOSITORIO"
git remote -v
git push -u origin main
```

### 2. Trabajar y validar en el clon de cada integrante

Cada persona clona con su cuenta, verifica su identidad efectiva y usa su nombre y correo verificado o `noreply` de GitHub al registrar contribuciones. Si debe configurar la identidad, hacerlo solo en su propio clon y con sus datos confirmados. I1 abre primero T0.1 con la estructura base y la CI. El resto sigue las dependencias de la tabla. El ejemplo muestra una rama de Beta después de G1.

```bash
# En el equipo de cada integrante, usar la URL del repositorio autorizado.
URL_REPOSITORIO='URL_DEL_REPOSITORIO'
git clone "$URL_REPOSITORIO" Practica10
cd Practica10
git var GIT_AUTHOR_IDENT
git switch main
git pull --ff-only origin main
git switch -c feat/t1-04-beta
```

Tras preparar el cambio real y sus pruebas, ejecutar las comprobaciones del README en el entorno virtual. Inspeccionar los archivos y el contenido que se van a registrar. Si un archivo de otro dueño requiere cambios, coordinar la modificación antes de incluirla. El ejemplo presupone cambios efectivos en los dos archivos.

```bash
python -m pytest -q
python -m ruff check .
python -m ruff format --check .
python -m pip check
git status --short
git diff --check
git add -- simulador/distributions/beta.py tests/distributions/test_beta.py
git diff --cached --check
git diff --cached
git commit -m "feat(dist): agrega la distribución Beta" -m "Refs: T1.4"
git log -1 --format='%an <%ae>'
git push -u origin feat/t1-04-beta
```

Abrir una PR en borrador hacia `main` con la [plantilla](../.github/pull_request_template.md). Indicar tarea, alcance, cambios reales, criterios, resultados de pruebas y capturas cuando corresponda. Si se necesita actualizar la rama antes de integrar, su autor ejecuta `git fetch origin` y `git merge origin/main` estando en su rama de tarea. Resuelve conflictos, repite las pruebas y actualiza la PR.

### 3. Revisar e integrar cada PR

- El anillo asigna revisores así. I5 revisa a I1, I1 a I2, I2 a I3, I3 a I4 e I4 a I5. T0.2 requiere además un segundo revisor. Los RFC de planificación y contratos requieren el consenso de los cinco.
- El revisor ejecuta las pruebas del paquete y valida la matemática o la interfaz cuando corresponda. Contrasta los criterios de TASKS, revisa la procedencia del cambio y deja observaciones sustantivas. El autor responde con commits propios.
- Con las revisiones requeridas, las conversaciones resueltas y la CI verde, usar **Create a merge commit** en GitHub para conservar los commits de la rama. Borrar la rama remota desde la PR integrada. I5 enlaza las PR reales en las actualizaciones de TASKS conforme al cierre de fase. [Revisiones cruzadas](TEAM.md#7-revisiones-cruzadas) · [Métodos de integración de GitHub](https://docs.github.com/en/pull-requests/reference/pull-request-merges)

Cada commit lleva la identidad de quien hizo ese aporte. Un título de tarea o un archivo asignado no acredita que su dueño haya escrito un cambio previo. Mantener la procedencia del material recibido, declarar la asistencia de IA según el criterio docente y reservar `Co-authored-by:` para trabajo conjunto efectivo. Conservar los commits originales y las observaciones de revisión. El consenso de un RFC y las revisiones de un compañero se registran como tales en la PR.

## Configuración pendiente de GitHub

1. **CODEOWNERS.** I5 sustituye `@<USUARIO_GITHUB_Ix>` por cuentas confirmadas con acceso `Write` y habilita las reglas mediante revisión. GitHub toma el archivo de la rama base de la PR. Verificar rutas y coincidencias en `main` y seguir solicitando explícitamente al revisor del anillo. [CODEOWNERS provisional](../.github/CODEOWNERS) · [Reglas de GitHub para propietarios de código](https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/about-code-owners)
2. **GitHub Actions.** I1 comprueba que Actions esté habilitado, integra el flujo con T0.1 y verifica sus seis trabajos en una PR y en `main`. La matriz declarada ejecuta Ruff y Pytest en Ubuntu y Windows con Python 3.11, 3.12 y 3.13 con Qt en modo `offscreen`. Tras la primera ejecución, usar los nombres de los seis trabajos que muestra GitHub para configurar las comprobaciones obligatorias. [Flujo CI](../.github/workflows/ci.yml)
3. **Protección de `main`.** I1 configura PR obligatoria, al menos una aprobación válida del revisor asignado, CI requerida, rama actualizada y restricciones de escritura directa, borrado y *force-push*. Habilita solo *merge commits* y deja desactivado el historial lineal obligatorio. Si la modalidad del repositorio limita alguna regla, aplica el acuerdo de revisión del equipo y documenta la limitación. [Acuerdo del equipo](TEAM.md#9-contribuciones-individuales-verificables) · [Protección de ramas en GitHub](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/about-protected-branches)

## Etiquetas y evidencia de contribuciones

Solo con la autorización correspondiente, I1 etiqueta el commit que cumple G0 formal. El equipo identifica el commit de entrega al cerrar T3.6. Antes de cada etiqueta, confirmar que el SHA corresponde al hito revisado y que está integrado en `origin/main` con CI verde. Estos son ejemplos para cada momento.

```bash
git fetch origin
git log --first-parent --oneline origin/main
# Sustituir cada valor SHA por el commit confirmado.
git tag -a v0.1-contratos SHA_G0 -m "Cierre formal de G0"
git push origin v0.1-contratos
# Al cerrar la entrega, en otro momento.
git tag -a entrega-final SHA_ENTREGA -m "Entrega académica aprobada"
git push origin entrega-final
```

El equipo puede verificar los autores, merges y revisiones mediante estos comandos y los enlaces de `TASKS.md`. El último comando utiliza GitHub CLI si se dispone de ella.

```bash
git fetch origin
git shortlog -sne --no-merges origin/main
git log origin/main --first-parent --merges --format='%h %an %s'
gh pr list --state merged --json number,title,url,author,reviews
```

La entrega formal requiere completar la verificación de Windows y CI remota, revisar el informe entre los cinco integrantes, resolver las confirmaciones con el docente y realizar el ensayo y la defensa. [Estado local y pendientes](TASKS.md#9-preparación-local-de-la-entrega-fase-4) · [Guía de defensa](DEFENSA.md)
