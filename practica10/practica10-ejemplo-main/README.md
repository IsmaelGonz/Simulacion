# Práctica 10 · Análisis y generación computacional de distribuciones de probabilidad

Proyecto de la asignatura Simulación, quinto ciclo de Computación, FEIRNNR, Universidad Nacional de Loja. La práctica busca generar muestras reproducibles, comparar sus estadísticas experimentales con las teóricas y explicar el efecto del tamaño de muestra y las aplicaciones de cada distribución. [Guía Nro. 010](docs/guia-practica.pdf)

La aplicación incluye Uniforme, Beta, Erlang, Triangular, Exponencial, Gamma, Poisson, Johnson SU y Normal. La corrida académica local generó 10 000 muestras por distribución con semilla 42 y aceptación-rechazo. El informe presenta las tasas observadas, la tasa teórica de cada envolvente y la referencia del 50 % de la guía. La interpretación del método de la corrida y el tratamiento de la referencia del 50 % están pendientes de confirmación docente. [Requerimientos](docs/SPEC.md) · [Plan técnico](docs/PLAN.md)

## Estado del desarrollo

La aplicación de escritorio reúne las cinco páginas en una ventana Qt con gráficos de Matplotlib integrados y exportación local a CSV y PNG. Las nueve distribuciones y los dos métodos de generación usan los mismos servicios matemáticos de la corrida académica. [Verificación de la migración](docs/TASKS.md#10-migración-a-pyside6) · [Informe](docs/informe/informe.md) · [Guía de defensa](docs/DEFENSA.md) · [Publicación y colaboración](docs/ENTREGA_GIT.md)

El cierre formal requiere confirmar nombres, cuentas y criterios docentes, realizar las revisiones cruzadas, el ensayo y la defensa, y completar publicación, Windows, CI remota y las etiquetas previstas. [Estado de las tareas](docs/TASKS.md#9-preparación-local-de-la-entrega-fase-4)

## Tecnologías

Python 3.11 o superior y PySide6 para la aplicación de escritorio. La dependencia `PySide6-Essentials` proporciona Qt Widgets. NumPy y SciPy se usan para el muestreo y la teoría, Matplotlib para los gráficos y Pandas para las tablas y CSV. Pytest, QtTest y Ruff cubren las verificaciones de desarrollo. GitHub Actions está configurado para Linux y Windows con Python 3.11, 3.12 y 3.13. [Dependencias](pyproject.toml) · [Flujo de CI](.github/workflows/ci.yml)

## Arquitectura

La interfaz obtiene las distribuciones del registro y usa los servicios para coordinar el muestreo, las estadísticas y los gráficos. Los módulos de distribución comparten los contratos de `core`. El registro admite conjuntos parciales durante el desarrollo y exige las nueve distribuciones en la comparación. Las pruebas pueden usar dobles. [Arquitectura y contratos](docs/PLAN.md)

```text
Practica10/
├── app.py                 Punto de entrada de la aplicación Qt
├── pyproject.toml         Paquete, dependencias y configuración de calidad
├── requirements.txt      Dependencias de ejecución
├── .github/               CI, plantillas y mapa de propietarios
├── simulador/
│   ├── core/              Contratos, registro, semillas y validación
│   ├── distributions/     Nueve distribuciones de probabilidad
│   ├── sampling/           Motor de aceptación-rechazo
│   ├── stats/              Resumen y comparación de estadísticas
│   ├── plots/              Estilo, gráficos de distribuciones, convergencia y PNG
│   ├── services/           Simulación, comparación, convergencia, interpretación y exportación
│   └── ui/                 Ventana Qt, componentes compartidos y cinco páginas
├── tests/                 Pruebas de dominio, servicios, interfaz e integración
└── docs/                  Guía, planificación, matemática, informe y evidencias
```

## Instalación local

Se requiere Python 3.11 o superior con `venv`, `pip` y una sesión gráfica de Linux o Windows. Ejecuta los comandos desde la raíz del repositorio. Los ejemplos de activación usan Bash en Linux y PowerShell en Windows. Si ya existe `.venv`, actívalo y actualiza la instalación del proyecto con el comando del apartado siguiente.

### Linux

```bash
python3 -m venv .venv
source .venv/bin/activate
```

### Windows

En PowerShell, usa el lanzador de Python con la versión 3.12 instalada.

```powershell
py -3.12 -m venv .venv
.\.venv\Scripts\Activate.ps1
```

Si PowerShell restringe la activación, usa `.\.venv\Scripts\python.exe` en lugar de `python` en los comandos siguientes. [Entornos virtuales en Python](https://docs.python.org/3.12/library/venv.html)

### Instalar y arrancar

```text
python -m pip install -e ".[dev]"
python app.py
```

Se abre la ventana principal. Usa el menú lateral para elegir una página. Para reproducir la corrida académica, en **Comparación general** selecciona **Aceptación-rechazo**, ingresa **10 000 muestras** y la **semilla 42**, y pulsa **Ejecutar las nueve**. Elige **Gráficos** para ver las figuras y **Guardar comparación CSV** para exportar la tabla. La corrida usa los parámetros predeterminados. El extra `dev` instala Pytest y Ruff junto con las dependencias de la aplicación. [Dependencias de ejecución](requirements.txt)

## Pruebas y calidad

Ejecuta estos comandos desde la raíz con el entorno virtual activado.

```text
python -m pytest -q
python -m ruff check .
python -m ruff format --check .
python -m pip check
```

Las pruebas de interfaz usan Qt en modo `offscreen`. Para abrir la aplicación manualmente, ejecuta el comando de arranque desde una sesión gráfica con la configuración normal de Qt.

## Responsabilidades

| Integrante | Distribuciones | Responsabilidades adicionales |
|---|---|---|
| I1 | Uniforme y Triangular | Esqueleto, CI, validación común y página de simulación individual |
| I2 | Beta y Johnson SU | Contratos, motor de aceptación-rechazo, servicio de simulación y página de aceptación-rechazo |
| I3 | Erlang y Gamma | Registro, dobles, conformidad, motor estadístico, interpretación y página de aplicaciones |
| I4 | Exponencial y Poisson | Semillas, estilo, gráficos de distribución y comparación, y página de comparación general |
| I5 | Normal | Documentación colaborativa, comparación, convergencia, exportación y página de convergencia |

Los nombres y cuentas de los integrantes se incorporarán al publicar el repositorio. [Equipo](docs/TEAM.md) · [Guía de contribución](CONTRIBUTING.md) · [Índice matemático](docs/matematica/README.md) · [Índice del informe](docs/informe/README.md)
