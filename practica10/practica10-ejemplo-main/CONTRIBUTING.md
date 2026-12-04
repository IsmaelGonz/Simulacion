# Guía de contribución

El equipo integra el trabajo en `main` con ramas cortas y pull requests. El flujo de GitHub comienza cuando I1 publique el repositorio y los cuatro colaboradores tengan acceso `Write`. El orden de integración, las asignaciones y los criterios de terminado están en los documentos de planificación. [Equipo](docs/TEAM.md) · [Tareas](docs/TASKS.md)

## Flujo de trabajo

1. Identifica la tarea y consulta su responsable, sus dependencias y sus criterios de aceptación. Para trabajar en archivos de otro integrante, abre un issue y coordina el cambio con su dueño.
2. Crea una rama desde `main` actualizado para una tarea o una parte clara de ella. Usa `<tipo>/<id-tarea>-<slug>`, como `feat/t1-04-beta`. Los tipos de rama son `feat`, `fix`, `test`, `docs`, `chore` y `refactor`. Procura integrarla en dos días o menos.
3. Abre una PR en borrador hacia `main` para dar visibilidad al cambio. Mantén el alcance acotado y divide las PR grandes. El tamaño orientativo es de 400 líneas.
4. Usa commits atómicos y ejecuta las verificaciones locales. Puedes desarrollar contra `FakeDistribution` y `SimulationResult` sintéticos cuando falte un módulo ajeno.
5. Marca la PR como lista, solicita la revisión asignada y responde a las observaciones con commits nuevos. Si la rama se desactualiza, incorpora `main`. Reserva el rebase para la rama propia antes de la revisión de terceros.
6. Con las revisiones y CI aprobadas, integra con un *merge commit* y borra la rama remota de la tarea. Al cierre de cada fase, I5 recopila en la actualización de `TASKS.md` los estados y enlaces de las PR según el procedimiento de RFC.

## Conventional Commits y autoría

Usa `tipo(scope): descripción`, en español, en imperativo y con un máximo de 72 caracteres. Los tipos de commit son `feat`, `fix`, `test`, `docs`, `refactor`, `chore` y `ci`. Los ámbitos acordados son `core`, `dist`, `ar`, `stats`, `plots`, `svc`, `ui`, `export`, `ci`, `docs` y `test`. Añade la referencia en el cuerpo del commit.

```text
feat(dist): agrega distribución Beta con envolvente uniforme

Refs: T1.04
```

Cada integrante trabaja con su cuenta y su clon, usa su identidad y un correo verificado o `noreply` de GitHub, revisa el diff, ejecuta las pruebas y crea sus propios commits. Usa `Co-authored-by:` solo para trabajo conjunto efectivo y declara la asistencia de IA según la política de la asignatura. Conserva la historia compartida mediante *merge commits*. Después del primer commit propio, verifica el autor con `git log -1 --format='%an <%ae>'`. [Autoría y evidencias](docs/TEAM.md)

## Pull requests y verificaciones

Usa un título en formato Conventional Commits y la [plantilla de PR](.github/pull_request_template.md). Incluye el ID, el alcance, los criterios verificables, los resultados de las pruebas y capturas si cambia la interfaz. La PR debe incorporar pruebas del módulo cuando corresponda, docstrings en español y cambios dentro de su responsabilidad. La integración requiere conversaciones resueltas, CI verde y al menos una aprobación del revisor asignado, distinto del autor. [Definición de terminado](docs/TASKS.md)

Ejecuta estos comandos desde la raíz con el entorno virtual activado.

```text
python -m pytest -q
python -m ruff check .
python -m ruff format --check .
python -m pip check
```

## Revisiones y responsables

El anillo se lee de revisor a persona revisada. La PR de contratos T0.2 requiere un segundo revisor. Para cambios de matemática o interfaz, los revisores ejecutan el código y contrastan el resultado con el plan. El plazo de revisión orientativo es de 24 horas. [Revisiones y asignaciones](docs/TEAM.md)

| Integrante | Revisa a | Áreas a cargo |
|---|---|---|
| I1 | I2 | Uniforme, Triangular, validación común, esqueleto, CI y simulación individual |
| I2 | I3 | Beta, Johnson SU, contratos, aceptación-rechazo y servicio de simulación |
| I3 | I4 | Erlang, Gamma, registro, conformidad, estadísticas, interpretación y aplicaciones |
| I4 | I5 | Exponencial, Poisson, semillas, estilo, gráficos de distribución y página de comparación |
| I5 | I1 | Normal, documentación colaborativa, comparación, convergencia y exportación |

## Cambios compartidos y RFC

Los cambios de planificación se tramitan por RFC. En G0 también se congelan `app.py`, `pyproject.toml`, `requirements.txt` y el contrato compartido de PLAN §4. Para cambiarlos desde ese hito, abre una PR titulada `rfc: ...` con la justificación, el impacto por integrante y las verificaciones. Registra la conformidad explícita del autor y cuatro aprobaciones de los compañeros. [Contratos e integración](docs/PLAN.md) · [Convenciones de RFC](docs/TEAM.md)

## Lista de verificación de GitHub y `main`

Pendiente de ejecutar al publicar el repositorio.

- [ ] Confirmar los cinco nombres y cuentas, y comprobar el acceso `Write` de los colaboradores.
- [ ] Sustituir los marcadores de [.github/CODEOWNERS](.github/CODEOWNERS) por las cuentas confirmadas y activar los patrones retirando el comentario de cada regla. Verificar que GitHub reconozca el archivo en la rama base.
- [ ] Habilitar únicamente la integración por *merge commit* y mantener desactivada la exigencia de historial lineal.
- [ ] Requerir PR y al menos una aprobación válida del revisor asignado. Solicitar la revisión mediante el anillo de TEAM §7.
- [ ] Exigir las verificaciones de CI para Linux y Windows con Python 3.11, 3.12 y 3.13, y que la rama de la PR esté actualizada antes de integrar.
- [ ] Restringir la escritura directa, el *force-push* y el borrado de `main`.
- [ ] Completar las revisiones cruzadas, confirmar que T0.1–T0.5 estén integradas en `main` y verificar CI remota verde. I1 registra `v0.1-contratos` cuando se autorice el cierre de G0.

Si la modalidad del repositorio limita la protección de ramas, documenta la limitación y aplica el acuerdo de revisión obligatoria indicado en TEAM §9. [Protección de ramas en GitHub](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/about-protected-branches) · [Uso de CODEOWNERS](https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/about-code-owners)
