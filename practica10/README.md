# Práctica 10 · Simulador de distribuciones de probabilidad

![Python](https://img.shields.io/badge/Python-3.11%2B-3776AB?logo=python&logoColor=white)
![PySide6](https://img.shields.io/badge/PySide6-6.8%E2%80%937-41CD52?logo=qt&logoColor=white)
![NumPy](https://img.shields.io/badge/NumPy-1.26%2B-013243?logo=numpy&logoColor=white)
![SciPy](https://img.shields.io/badge/SciPy-1.11%2B-8CAAE6?logo=scipy&logoColor=white)
![Matplotlib](https://img.shields.io/badge/Matplotlib-3.8%2B-11557C?logo=matplotlib&logoColor=white)
![Pandas](https://img.shields.io/badge/Pandas-2.1%2B-150458?logo=pandas&logoColor=white)
![Pytest](https://img.shields.io/badge/pytest-8%2B-0A9EDC?logo=pytest&logoColor=white)
![Ruff](https://img.shields.io/badge/Ruff-0.5%2B-D7FF64?logo=ruff&logoColor=black)

Aplicación de escritorio desarrollada para la asignatura **Simulación** (quinto ciclo de Computación, FEIRNNR, Universidad Nacional de Loja). Permite generar muestras reproducibles de nueve distribuciones de probabilidad, comparar sus estadísticas experimentales con las teóricas, visualizar el efecto del tamaño de muestra y analizar la eficiencia del muestreo por aceptación-rechazo. [Guía Nro. 010](practica10-ejemplo-main/docs/guia-practica.pdf)

> El código ejecutable, las pruebas y la documentación técnica se encuentran en la carpeta [`practica10-ejemplo-main/`](practica10-ejemplo-main/). Este README describe el proyecto completo desde la carpeta contenedora.

## Tabla de contenidos

- [1. Descripción del proyecto](#1-descripción-del-proyecto)
- [2. Tecnologías utilizadas](#2-tecnologías-utilizadas)
- [3. Instalación](#3-instalación)
- [4. Configuración del proyecto](#4-configuración-del-proyecto)
- [5. Uso del proyecto](#5-uso-del-proyecto)
- [6. Estructura del proyecto](#6-estructura-del-proyecto)
- [7. Información adicional](#7-información-adicional)

## 1. Descripción del proyecto

**Nombre del paquete:** `practica10-simulador`  
**Nombre de la aplicación:** Práctica 10 · Simulador de probabilidad  
**Tipo de aplicación:** aplicación de escritorio con interfaz gráfica Qt para Linux y Windows.  
**Carpeta del código:** `practica10-ejemplo-main/`

El proyecto resuelve una necesidad académica concreta: estudiar de forma computacional cómo se comportan distintas distribuciones de probabilidad al generar muestras pseudoaleatorias, comparar los momentos empíricos con los valores teóricos y comprender la influencia del tamaño de muestra y del método de generación. La aplicación reúne todo el flujo en una sola ventana: configuración de parámetros, simulación, estadísticas, gráficos, interpretación automática, comparación entre distribuciones y exportación de resultados.

### Propósito principal

Proporcionar una herramienta local, reproducible y didáctica para analizar distribuciones de probabilidad continuas y discretas, usando una semilla fija y métodos de generación implementados sobre NumPy, con validación y teoría respaldadas por SciPy.

### Problema que busca resolver

La generación manual de muestras y el cálculo separado de estadísticas, gráficos y tasas de aceptación suelen dispersar el trabajo académico y dificultar la reproducibilidad. Este proyecto centraliza el proceso, registra la procedencia de cada corrida (distribución, parámetros, tamaño, semilla y método) y permite repetir exactamente los resultados.

### Objetivos principales

- Generar muestras reproducibles de las distribuciones Uniforme, Beta, Erlang, Triangular, Exponencial, Gamma, Poisson, Johnson SU y Normal.
- Comparar media, varianza y desviación estándar experimentales con sus valores teóricos.
- Representar gráficamente las muestras frente a la densidad o masa teórica.
- Analizar el efecto del tamaño de muestra mediante curvas de convergencia.
- Mostrar aplicaciones prácticas de cada distribución en Computación.
- Registrar y comparar las tasas de aceptación con la eficiencia teórica `1/M` y con la referencia académica del 50 %.
- Exportar resultados y gráficos para el informe y la defensa.

### Funcionalidades principales

- **Nueve distribuciones:** ocho continuas y una discreta (Poisson).
- **Dos métodos de generación:** generación directa y aceptación-rechazo.
- **Reproducibilidad:** semilla configurable, valor predeterminado `42`, con flujos independientes por distribución y método.
- **Estadísticas experimentales y teóricas:** media, varianza y desviación estándar; la varianza experimental usa `ddof=1`.
- **Gráficos integrados:** histograma o barras de frecuencia, densidad o masa teórica, medias teórica y experimental.
- **Comparación general:** tablas de la guía y ampliada para las nueve distribuciones en una misma corrida.
- **Análisis de convergencia:** varios tamaños de muestra, repeticiones independientes y referencia proporcional a `1/√n`.
- **Aceptación-rechazo:** conteos de propuestas, aceptadas y rechazadas; tasa experimental frente a `1/M` y al 50 %.
- **Aplicaciones prácticas:** fórmulas, soporte, parámetros y casos de uso en Computación.
- **Exportación local:** PNG por gráfico y CSV con estadísticas, errores, parámetros y procedencia.
- **Arquitectura modular y pruebas automatizadas:** contratos comunes, registro automático de distribuciones y suite con Pytest.

> **Alcance:** no utiliza bases de datos, servicios externos, autenticación, microservicios ni un frontend web independiente. Toda la lógica se ejecuta localmente en Python.

## 2. Tecnologías utilizadas

### Lenguaje y aplicación

| Tecnología | Uso en el proyecto | Versión declarada |
|---|---|---|
| Python | Lógica, servicios, pruebas e interfaz | `>=3.11` |
| PySide6-Essentials | Aplicación de escritorio Qt Widgets, navegación y prueba de interfaz con QtTest | `>=6.8,<7` |

### Análisis, cálculo y visualización

| Tecnología | Uso en el proyecto | Versión declarada |
|---|---|---|
| NumPy | Generación de muestras, estadísticas experimentales y operaciones vectoriales | `>=1.26` |
| SciPy | Distribuciones teóricas, momentos, PDF/PMF y funciones especiales | `>=1.11` |
| Matplotlib | Figuras, gráficos, lienzos Qt y exportación PNG | `>=3.8` |
| Pandas | Tablas comparativas, resúmenes y exportación CSV | `>=2.1` |

### Desarrollo, calidad y automatización

| Herramienta | Uso |
|---|---|
| Pytest | Pruebas unitarias, de integración y de interfaz |
| QtTest | Interacción con widgets Qt en las pruebas |
| Ruff | Lint y verificación de formato (línea 100; reglas `E`, `F`, `I`, `B`, `UP`) |
| setuptools | Construcción e instalación del paquete |
| GitHub Actions | CI en Ubuntu y Windows con Python 3.11, 3.12 y 3.13 |

### Base de datos y servicios externos

El proyecto **no utiliza base de datos ni servicios externos**. Las dependencias se declaran en [`pyproject.toml`](practica10-ejemplo-main/pyproject.toml) y se replican para ejecución en [`requirements.txt`](practica10-ejemplo-main/requirements.txt). El flujo de integración continua está en [`.github/workflows/ci.yml`](practica10-ejemplo-main/.github/workflows/ci.yml).

## 3. Instalación

### Requisitos previos

- Python 3.11 o superior. La CI del proyecto verifica Python 3.11, 3.12 y 3.13.
- `pip` y el módulo `venv`.
- Sesión gráfica para abrir la aplicación de escritorio.
- Git, si se va a clonar el repositorio.
- No se requiere servidor de base de datos ni configuración de red.

### Ubicación del proyecto y clonación

Los comandos de instalación y ejecución se ejecutan dentro de `practica10-ejemplo-main/`, que contiene `app.py`, `pyproject.toml` y el paquete `simulador/`.

Si se clona el repositorio publicado, sustituye `<URL_DEL_REPOSITORIO>` por la URL real y entra a la carpeta que contiene `app.py`:

```bash
git clone <URL_DEL_REPOSITORIO>
cd practica10-ejemplo-main
```

Si ya se trabaja sobre esta copia local, basta con entrar a la carpeta del proyecto desde esta raíz:

```bash
cd practica10-ejemplo-main
```

### Crear y activar el entorno virtual

**Linux / macOS:**

```bash
python3 -m venv .venv
source .venv/bin/activate
```

**Windows PowerShell:**

```powershell
py -3.12 -m venv .venv
.\.venv\Scripts\Activate.ps1
```

Si `py -3.12` no está disponible, usa la versión instalada, por ejemplo `py -3.11` o `python -m venv .venv`. Si PowerShell bloquea la activación, ejecuta los comandos siguientes con `.\.venv\Scripts\python.exe` en lugar de `python`.

### Instalar dependencias

Para desarrollo y ejecución de pruebas, instala el paquete en modo editable con el extra `dev`:

```bash
python -m pip install --upgrade pip
python -m pip install -e ".[dev]"
```

Si solo se necesita ejecutar la aplicación, también se pueden instalar las dependencias de ejecución:

```bash
python -m pip install -r requirements.txt
```

### Preparación de la base de datos

No aplica. El proyecto no utiliza base de datos ni migraciones. Los resultados se conservan en memoria y se exportan manualmente a PNG o CSV desde la interfaz.

## 4. Configuración del proyecto

### Variables de entorno

El proyecto no requiere archivo `.env` ni credenciales. No existe un `.env.example` en el repositorio. La única variable de entorno utilizada por la automatización es la plataforma de Qt para ejecutar pruebas sin pantalla:

| Variable | Descripción | Valor de ejemplo |
|---|---|---|
| `QT_QPA_PLATFORM` | Permite ejecutar Qt sin una sesión gráfica. La suite y la CI la usan en modo `offscreen`. | `offscreen` |

En Linux:

```bash
QT_QPA_PLATFORM=offscreen python -m pytest -q
```

En Windows PowerShell:

```powershell
$env:QT_QPA_PLATFORM = "offscreen"
python -m pytest -q
```

Para abrir la aplicación normalmente no es necesario definir esta variable.

### Parámetros de simulación configurables

| Parámetro | Descripción | Valores admitidos |
|---|---|---|
| Distribución | Modelo probabilístico que se desea simular | Las nueve distribuciones registradas |
| Método de generación | Generación directa o aceptación-rechazo | `Generación directa`, `Aceptación-rechazo` |
| Cantidad de muestras | Tamaño de la muestra de cada corrida | Entero entre `100` y `1 000 000`; predeterminado `10 000` |
| Semilla | Semilla entera no negativa para reproducibilidad | Predeterminada `42` |
| Tamaños de convergencia | Lista creciente de tamaños separados por comas | Mínimo dos tamaños distintos |
| Repeticiones | Réplicas independientes por tamaño en convergencia | Entero entre `1` y `999`; predeterminado `20` |

### Parámetros predeterminados por distribución

Los valores se obtienen de cada `ParamSpec` y se validan en [`simulador/core/params.py`](practica10-ejemplo-main/simulador/core/params.py). Los límites numéricos completos de la interfaz están definidos en los módulos de [`simulador/distributions/`](practica10-ejemplo-main/simulador/distributions/).

| Distribución | Tipo | Parámetros predeterminados | Restricciones matemáticas |
|---|---|---|---|
| Uniforme | Continua | `a=0`, `b=10` | `a < b`; anchura mínima `10⁻⁶` |
| Beta | Continua | `α=2`, `β=5` | `α>0`, `β>0`; aceptación-rechazo requiere `α>1` y `β>1` |
| Erlang | Continua | `k=3`, `λ=0.5` | `k` entero `≥1`, `λ>0` |
| Triangular | Continua | `a=0`, `c=3`, `b=10` | `a<b`, `a≤c≤b`; anchura mínima `10⁻⁶` |
| Exponencial | Continua | `λ=0.5` | `λ>0` |
| Gamma | Continua | `k=2.5`, `θ=2` | `k>0`, `θ>0`; aceptación-rechazo requiere `k≥1` |
| Poisson | Discreta | `λ=4` | `λ>0`; devuelve enteros no negativos |
| Johnson SU | Continua | `γ=-1`, `δ=1.5`, `ξ=0`, `λ=1` | `δ>0`, `λ>0`; aceptación-rechazo falla si `M>100` |
| Normal | Continua | `μ=50`, `σ=10` | `σ>0` |

La interpretación del método usado en la corrida académica y el tratamiento de la referencia del 50 % están **pendientes de confirmación docente**. La aplicación muestra ambas referencias por separado: `1/M` como eficiencia teórica de la envolvente y `50 %` como referencia académica de la guía.

## 5. Uso del proyecto

### Iniciar la aplicación

Desde `practica10-ejemplo-main/` y con el entorno virtual activado:

```bash
python app.py
```

Se abre la ventana **Práctica 10 · Simulador de probabilidad**. La navegación lateral mantiene disponibles las cinco páginas:

| Página | Qué permite hacer |
|---|---|
| **Simulación individual** | Elegir una distribución, ajustar sus parámetros y el método, generar una muestra y guardar el PNG o CSV de la última corrida. |
| **Comparación general** | Ejecutar las nueve distribuciones con una configuración común, consultar la tabla de la guía, la tabla ampliada y los nueve gráficos. |
| **Análisis de convergencia** | Analizar varios tamaños de muestra con repeticiones independientes y comparar el error observado con la referencia `1/√n`. |
| **Aplicaciones prácticas** | Consultar descripción, soporte, fórmulas, parámetros y aplicaciones en Computación de cada distribución. |
| **Aceptación-rechazo** | Muestrear una distribución, revisar conteos y tasas, o comparar las tasas de las nueve distribuciones. |

### Corrida académica de referencia

Para reproducir la corrida documentada en el informe:

1. Abre **Comparación general**.
2. Selecciona el método **Aceptación-rechazo**.
3. Ingresa **10000** muestras.
4. Conserva la semilla **42** y los parámetros predeterminados.
5. Pulsa **Ejecutar las nueve**.
6. Revisa las pestañas **Tabla de la guía**, **Tabla ampliada** y **Gráficos**.
7. Usa **Guardar comparación CSV** o los botones **Guardar PNG** de cada gráfico.

La corrida oficial utiliza `n=10 000`, semilla `42`, parámetros predeterminados y el método de aceptación-rechazo. En una corrida directa, las columnas de aceptación quedan sin valores. Si una distribución no dispone de una envolvente válida para los parámetros elegidos, la aplicación muestra un error en español y no sustituye el método.

### Exportaciones

| Origen | Archivo | Contenido |
|---|---|---|
| Simulación individual | `<distribución>.png` | Gráfico de la corrida |
| Simulación individual | `<distribución>.csv` | Estadísticas y procedencia de la corrida |
| Aceptación-rechazo por distribución | `<distribución>-ar.png` | Gráfico de las muestras aceptadas |
| Aceptación-rechazo por distribución | `<distribución>-ar.csv` | Conteos, tasas y estadísticas |
| Comparación general | `<distribución>.png` | Un gráfico por distribución |
| Comparación general | `comparacion.csv` | Tabla ampliada de las nueve distribuciones |

Los CSV se generan en UTF-8 con encabezados en español e incluyen método, tamaño de muestra, semilla, parámetros, medias, varianzas, desviaciones estándar, errores y métricas de aceptación cuando corresponden.

### Pruebas y calidad

Ejecuta los comandos desde `practica10-ejemplo-main/` con el entorno virtual activado:

```bash
python -m pytest -q
python -m ruff check .
python -m ruff format --check .
python -m pip check
```

Las pruebas de interfaz se ejecutan con Qt en modo `offscreen` mediante la configuración de [`tests/conftest.py`](practica10-ejemplo-main/tests/conftest.py). Para la aplicación manual se requiere una sesión gráfica normal.

## 6. Estructura del proyecto

```text
practica10/
├── README.md                          Documentación principal del proyecto
├── Documento/
│   └── APE10_Simulacion.pdf           Documento PDF de la práctica
└── practica10-ejemplo-main/
    ├── app.py                         Punto de entrada de la aplicación Qt
    ├── pyproject.toml                 Paquete, dependencias, Pytest y Ruff
    ├── requirements.txt               Dependencias de ejecución
    ├── README.md                      README técnico dentro de la carpeta del código
    ├── CONTRIBUTING.md                Guía de contribución
    ├── .gitignore                     Exclusiones de Git
    ├── .github/
    │   ├── workflows/ci.yml           Integración continua
    │   ├── CODEOWNERS                 Propietarios de archivos
    │   ├── pull_request_template.md   Plantilla de pull request
    │   └── ISSUE_TEMPLATE/            Plantillas de issues
    ├── simulador/
    │   ├── core/
    │   │   ├── contracts.py           Contratos, dataclasses y protocolo Distribution
    │   │   ├── params.py              Validación de parámetros, tamaño y semilla
    │   │   ├── registry.py            Descubrimiento automático de distribuciones
    │   │   └── seeds.py               Generadores PCG64 y flujos reproducibles
    │   ├── distributions/
    │   │   ├── uniform.py
    │   │   ├── beta.py
    │   │   ├── erlang.py
    │   │   ├── triangular.py
    │   │   ├── exponential.py
    │   │   ├── gamma.py
    │   │   ├── poisson.py
    │   │   ├── johnson.py
    │   │   └── normal.py              Las nueve distribuciones registradas
    │   ├── sampling/
    │   │   └── acceptance_rejection.py Motor de aceptación-rechazo
    │   ├── stats/
    │   │   └── engine.py              Resumen y comparación de estadísticas
    │   ├── plots/
    │   │   ├── style.py               Estilo común y backend de figuras
    │   │   ├── distribution_plot.py   Gráficos de distribución y PNG
    │   │   ├── grid.py                Composición de gráficos
    │   │   └── convergence_plot.py    Gráficos de convergencia
    │   ├── services/
    │   │   ├── simulation.py          Simulación individual
    │   │   ├── comparison.py          Comparación de las nueve distribuciones
    │   │   ├── convergence.py         Análisis de convergencia
    │   │   ├── export.py              Serialización CSV y PNG
    │   │   └── interpretation.py      Interpretación automática de resultados
    │   └── ui/
    │       ├── window.py              Ventana principal y navegación
    │       ├── components.py          Formularios, tablas y gráficos compartidos
    │       ├── style.py               Hoja de estilos Qt
    │       ├── tasks.py               Ejecución de cálculos en segundo plano
    │       └── pages/
    │           ├── individual.py
    │           ├── comparison.py
    │           ├── convergence.py
    │           ├── applications.py
    │           └── acceptance_rejection.py
    ├── tests/
    │   ├── conftest.py                Fixtures compartidas y Qt sin pantalla
    │   ├── fakes.py                   Doble de distribución para pruebas
    │   ├── core/
    │   ├── distributions/
    │   ├── sampling/
    │   ├── stats/
    │   ├── plots/
    │   ├── services/
    │   ├── contract/
    │   ├── integration/               Verificación de la corrida académica
    │   └── ui/
    └── docs/
        ├── SPEC.md                    Requerimientos y criterios de aceptación
        ├── PLAN.md                    Arquitectura, fórmulas y diseño técnico
        ├── TASKS.md                   Tareas, dependencias y estado
        ├── TEAM.md                    Equipo, Git/GitHub y colaboración
        ├── DEFENSA.md                 Guía de defensa
        ├── ENTREGA_GIT.md             Publicación y colaboración
        ├── guia-practica.pdf          Guía académica Nro. 010
        ├── matematica/                Fórmulas y justificación de cada modelo
        └── informe/                   Informe, evidencias, capturas y CSV
```

### Responsabilidad de las carpetas principales

- **`practica10-ejemplo-main/`**: contiene todo el código fuente, la configuración, las pruebas y la documentación técnica del proyecto.
- **`simulador/core/`**: contratos compartidos, validación de parámetros, registro automático y generación de flujos aleatorios reproducibles.
- **`simulador/distributions/`**: implementación de cada distribución, incluidos parámetros, momentos teóricos, densidad o masa, soporte y envolvente de aceptación-rechazo.
- **`simulador/sampling/`**: motor genérico de aceptación-rechazo con control de lotes, conteos y tasas.
- **`simulador/stats/`**: resumen de muestras y comparación entre estadísticas experimentales y teóricas.
- **`simulador/plots/`**: estilo visual, gráficos de distribución, convergencia y exportación PNG.
- **`simulador/services/`**: coordinación de simulación, comparación, convergencia, interpretación y exportación.
- **`simulador/ui/`**: ventana principal, componentes reutilizables y las cinco páginas Qt.
- **`tests/`**: pruebas unitarias, de contrato, de integración y de interfaz.
- **`docs/`**: planificación académica, documentación matemática, informe y evidencias.
- **`app.py`**: crea la `QApplication`, aplica el estilo `Fusion` y abre la ventana principal.
- **`Documento/`**: documentos PDF adjuntos de la práctica.

## 7. Información adicional

### Capturas de la aplicación

| Simulación individual | Comparación general |
|---|---|
| ![Simulación individual](practica10-ejemplo-main/docs/informe/evidencias/capturas/01-simulacion.png) | ![Comparación general](practica10-ejemplo-main/docs/informe/evidencias/capturas/02-comparacion.png) |

| Gráficos comparativos | Aceptación-rechazo |
|---|---|
| ![Gráficos comparativos](practica10-ejemplo-main/docs/informe/evidencias/capturas/03-graficos.png) | ![Aceptación-rechazo](practica10-ejemplo-main/docs/informe/evidencias/capturas/06-aceptacion-rechazo.png) |

También están disponibles las capturas de [convergencia](practica10-ejemplo-main/docs/informe/evidencias/capturas/04-convergencia.png), [aplicaciones](practica10-ejemplo-main/docs/informe/evidencias/capturas/05-aplicaciones.png) y [tasas de aceptación](practica10-ejemplo-main/docs/informe/evidencias/capturas/07-tasas.png).

### Documentación del proyecto

| Documento | Contenido |
|---|---|
| [Guía Nro. 010](practica10-ejemplo-main/docs/guia-practica.pdf) | Enunciado académico de la práctica |
| [Documento APE10](Documento/APE10_Simulacion.pdf) | Documento PDF adjunto de la práctica |
| [SPEC](practica10-ejemplo-main/docs/SPEC.md) | Requerimientos funcionales, no funcionales y criterios de aceptación |
| [PLAN](practica10-ejemplo-main/docs/PLAN.md) | Arquitectura, contratos, modelos matemáticos y parámetros |
| [TASKS](practica10-ejemplo-main/docs/TASKS.md) | Tareas, dependencias, estado y criterios de terminado |
| [TEAM](practica10-ejemplo-main/docs/TEAM.md) | Equipo, responsabilidades, Git/GitHub y revisiones |
| [Matemática](practica10-ejemplo-main/docs/matematica/README.md) | Fórmulas, soporte y justificación de las distribuciones |
| [Informe](practica10-ejemplo-main/docs/informe/README.md) | Informe integrado, resultados y evidencias |
| [Verificación técnica](practica10-ejemplo-main/docs/informe/verificacion.md) | Auditoría local y correspondencia con los requerimientos |
| [Defensa](practica10-ejemplo-main/docs/DEFENSA.md) | Guía de preparación de la exposición |
| [Entrega y Git](practica10-ejemplo-main/docs/ENTREGA_GIT.md) | Publicación, ramas, PR y etiquetas |

### Uso programático de los servicios

Aunque la aplicación principal es de escritorio, los servicios pueden usarse desde Python. Ejecuta el ejemplo desde `practica10-ejemplo-main/`:

```python
from simulador.core.registry import get
from simulador.services.comparison import guide_table
from simulador.services.simulation import run_simulation

dist = get("normal")
result = run_simulation(dist, dist.defaults(), n=10_000, seed=42, method="direct")

print(result.experimental.mean, result.theoretical.mean)
print(guide_table([result]).to_string(index=False))
```

No existe una API HTTP ni un servidor web: esta interfaz programática corresponde a los módulos internos del paquete.

### Pruebas y validaciones

La suite cubre contratos, registro, validación de parámetros, semillas, las nueve distribuciones, muestreo por aceptación-rechazo, estadísticas, gráficos, servicios, exportación, interfaz Qt e integración de la corrida académica. Las verificaciones están automatizadas con Pytest y Ruff, y la CI las ejecuta en Linux y Windows con Python 3.11, 3.12 y 3.13.

### Contribución

El flujo de trabajo, las convenciones de ramas, los commits, las pull requests, las revisiones cruzadas y los criterios de terminado están descritos en [`CONTRIBUTING.md`](practica10-ejemplo-main/CONTRIBUTING.md). Los cambios de planificación y de archivos compartidos se tramitan mediante RFC.

### Licencia

El repositorio no incluye actualmente un archivo `LICENSE`. La licencia de publicación queda pendiente de definir por el equipo.

### Equipo de desarrollo

| Integrante | Distribuciones | Responsabilidades adicionales |
|---|---|---|
| I1 | Uniforme y Triangular | Esqueleto, CI, validación común y página de simulación individual |
| I2 | Beta y Johnson SU | Contratos, motor de aceptación-rechazo, servicio de simulación y página de aceptación-rechazo |
| I3 | Erlang y Gamma | Registro, dobles, conformidad, motor estadístico, interpretación y página de aplicaciones |
| I4 | Exponencial y Poisson | Semillas, estilo, gráficos de distribución y comparación, y página de comparación general |
| I5 | Normal | Documentación colaborativa, comparación, convergencia, exportación y página de convergencia |

Los nombres y cuentas de GitHub de los integrantes están pendientes de confirmar en [`TEAM.md`](practica10-ejemplo-main/docs/TEAM.md).

### Estado y pendientes

- La aplicación de escritorio reúne las cinco páginas en una ventana Qt con gráficos Matplotlib integrados y exportación local a CSV y PNG.
- Las nueve distribuciones y los dos métodos de generación comparten los servicios matemáticos descritos en la documentación.
- La corrida académica local documentada usa `10 000` muestras por distribución, semilla `42`, parámetros predeterminados y aceptación-rechazo.
- La interpretación del método de la corrida y el tratamiento de la referencia del 50 % están pendientes de confirmación docente.

### Enlaces relacionados

- [Guía de la práctica](practica10-ejemplo-main/docs/guia-practica.pdf)
- [Documento APE10](Documento/APE10_Simulacion.pdf)
- [Verificación técnica local](practica10-ejemplo-main/docs/informe/verificacion.md)
- [Documentación matemática](practica10-ejemplo-main/docs/matematica/README.md)
- [Guía de contribución](practica10-ejemplo-main/CONTRIBUTING.md)
