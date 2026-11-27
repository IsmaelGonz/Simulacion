# APE N.º 008 — Generación de variables aleatorias mediante Transformada Inversa

![Java](https://img.shields.io/badge/Java-26.0.1-007396)
![Python](https://img.shields.io/badge/Python-3.14.6-3776AB)
![Arquitectura](https://img.shields.io/badge/Arquitectura-MVC-6C757D)
![Interfaz](https://img.shields.io/badge/Interfaz-Escritorio-28A745)
![Pruebas Java](https://img.shields.io/badge/Verificaci%C3%B3n_Java-28%2F28-2E86AB)
![Pruebas Python](https://img.shields.io/badge/Verificaci%C3%B3n_Python-32%2F32-2A9D8F)

## Tabla de contenidos

- [1. Descripción del proyecto](#1-descripción-del-proyecto)
- [2. Tecnologías utilizadas](#2-tecnologías-utilizadas)
- [3. Instalación](#3-instalación)
- [4. Configuración del proyecto](#4-configuración-del-proyecto)
- [5. Uso del proyecto](#5-uso-del-proyecto)
- [6. Estructura del proyecto](#6-estructura-del-proyecto)
- [7. Información adicional](#7-información-adicional)

---

## 1. Descripción del proyecto

### Nombre y propósito

**APE N.º 008 — Transformada Inversa** es una práctica de simulación que implementa, de forma independiente y equivalente, el método de la transformada inversa para generar variables aleatorias exponenciales a partir de números uniformes.

El sistema ofrece dos aplicaciones de escritorio:

- **Java/Swing:** implementación con Java estándar, interfaz Swing y gráficas Java2D.
- **Python/Tkinter:** implementación con NumPy, pandas, Matplotlib y Tkinter.

Ambas versiones persisten tablas CSV, gráficas PNG e informes de verificación, y permiten comparar el comportamiento experimental con los valores teóricos de la distribución exponencial.

### Problema que resuelve

Los generadores pseudoaleatorios producen números uniformes, pero muchas simulaciones necesitan variables de otras distribuciones. Este proyecto aplica la relación entre la función de distribución acumulada y su inversa para transformar una muestra `U(0,1)` en una muestra exponencial:

```text
X = -ln(1 - U) / λ
```

Además, resuelve la necesidad de validar visual y estadísticamente el resultado: compara medias y varianzas experimentales con sus valores teóricos y analiza cómo cambia la distribución al variar `λ`.

### Objetivos principales

- Generar `N = 10 000` números uniformes en el intervalo abierto `(0, 1)`.
- Aplicar la transformada inversa para obtener variables exponenciales no negativas.
- Comparar los resultados experimentales con `μ = 1/λ` y `σ² = 1/λ²`.
- Evaluar simultáneamente `λ = 0.5`, `1.0` y `2.0` usando la **misma muestra uniforme**.
- Mostrar tablas, métricas, histogramas y densidades teóricas en una interfaz de cuatro secciones.
- Exportar resultados reproducibles y ejecutar verificaciones automáticas.

### Funcionalidades más importantes

| Funcionalidad | Descripción |
|---|---|
| Generación de uniformes | Crea 10 000 valores con semilla documentada por defecto o con una nueva muestra aleatoria. |
| Transformada inversa | Calcula `X = -log1p(-U) / λ` para mejorar la precisión numérica. |
| Estadística descriptiva | Calcula media, varianza poblacional (`ddof = 0`), mínimo, máximo y primeros 10 valores. |
| Comparación teórica | Calcula errores porcentuales de la media y la varianza frente a `1/λ` y `1/λ²`. |
| Comparación de λ | Transforma la misma muestra uniforme con los tres valores obligatorios de λ. |
| Visualización | Muestra histogramas experimentales y curvas de densidad teórica. |
| Persistencia | Escribe CSV, PNG y un informe `verificacion.txt`. |
| Validación de entradas | Rechaza `λ = 0`, valores negativos, texto no numérico y valores no finitos. |
| Verificación automática | Ejecuta 28 comprobaciones en Java y 32 en Python mediante `--verificar`. |

No hay servidor, API, base de datos ni servicios externos: ambas aplicaciones son locales y basadas en archivos.

---

## 2. Tecnologías utilizadas

| Categoría | Tecnología | Uso concreto |
|---|---|---|
| Lenguajes | Java | Implementación Swing; verificado con JDK 26.0.1. |
| Lenguajes | Python | Implementación Tkinter; verificado con Python 3.14.6. |
| Interfaces | Java Swing / AWT | `JFrame`, `JTabbedPane`, `JTable`, `JTextField` y componentes Java2D. |
| Interfaces | Tkinter / ttk | Ventana, pestañas, tablas `Treeview`, entradas y barras de herramientas. |
| Gráficas | Java2D (`Graphics2D`, `ImageIO`) | Histogramas, curvas teóricas y exportación PNG sin bibliotecas externas. |
| Gráficas | Matplotlib | Gráficas incrustadas con backend `TkAgg` y exportación PNG. |
| Cálculo numérico | `java.util.Random`, `Math.log1p`, `Math.exp` | Generación uniforme y transformada inversa en Java. |
| Cálculo numérico | NumPy | `default_rng`, `clip`, `log1p`, `histogram`, `quantile` y operaciones vectorizadas. |
| Persistencia | `java.nio.file`, `ImageIO` | Escritura de CSV/TXT y PNG en Java. |
| Persistencia | pandas | Construcción y exportación de los CSV en Python. |
| Arquitectura | MVC + repositorio | Modelo estadístico, vista de escritorio, controlador y repositorio de resultados. |
| Herramientas | `javac` / `java` | Compilación y ejecución de la versión Java; sin sistema de build. |
| Herramientas | `py`, `pip`, entornos virtuales | Instalación y ejecución de la versión Python. |
| Pruebas | `--verificar` | Verificadores internos; no se usa un framework de pruebas externo. |
| Base de datos | Ninguna | Los resultados se guardan directamente en archivos. |
| Servicios externos | Ninguno | No hay integraciones de red, credenciales ni APIs. |

### Dependencias Python

Declaradas en `Python/requirements.txt`:

| Paquete | Restricción | Versión verificada en el entorno |
|---|---|---|
| NumPy | `>=2.0` | 2.5.4 |
| pandas | `>=2.0` | 3.1.1 |
| Matplotlib | `>=3.8` | 3.11.2 |

Tkinter forma parte de la biblioteca estándar de Python, aunque en algunas distribuciones Linux debe instalarse por separado (por ejemplo, `python3-tk`).

### Dependencias Java

No hay dependencias externas ni archivos `pom.xml`, `build.gradle` o equivalente. Solo se requiere el JDK; el código usa características modernas como expresiones `switch`, `instanceof` con patrón y `Stream.toList()`, por lo que se recomienda JDK 17 o superior. La versión verificada es JDK 26.0.1.

---

## 3. Instalación

### Requisitos previos

| Requisito | Estado | Notas |
|---|---|---|
| JDK | Verificado: 26.0.1 | Recomendado: JDK 17 o superior por las características de lenguaje usadas. |
| Python | Verificado: 3.14.6 | Es necesario el módulo `tkinter` para la interfaz. |
| pip | Requerido para Python | Se usa para instalar `requirements.txt`. |
| Interfaz gráfica | Requerida | Ambas aplicaciones abren una ventana de escritorio. |
| Git | Opcional | Solo necesario para clonar el repositorio. |

### 3.1 Clonar el repositorio

El repositorio remoto configurado contiene varias prácticas; este proyecto está en el subdirectorio `Practica 8`.

```powershell
git clone https://github.com/IsmaelGonz/Simulacion.git
cd "Simulacion/Practica 8"
```

En Linux o macOS:

```bash
git clone https://github.com/IsmaelGonz/Simulacion.git
cd "Simulacion/Practica 8"
```

Si el proyecto ya está disponible localmente, trabaja desde esa carpeta. Todos los comandos siguientes asumen que el directorio actual es `Practica 8` o su subcarpeta `Java` / `Python`, según se indique.

### 3.2 Preparar la versión Java

No requiere instalación de dependencias ni entorno virtual. Compila desde `Practica 8/Java`.

**Windows (PowerShell):**

```powershell
$fuentes = @(Get-ChildItem -Path models,graficas,controller -Filter *.java | ForEach-Object { $_.FullName })
javac -encoding UTF-8 -d out Main.java @fuentes
```

**Linux/macOS (bash):**

```bash
fuentes=$(find models graficas controller -name '*.java' -print)
javac -encoding UTF-8 -d out Main.java $fuentes
```

La compilación genera los `.class` en `Java/out/`. Ese directorio es un artefacto de compilación, no código fuente.

### 3.3 Preparar la versión Python

**Windows (PowerShell):**

```powershell
cd Python
py -m venv .venv
.\.venv\Scripts\Activate.ps1
py -m pip install -r requirements.txt
```

Si PowerShell bloquea la activación del entorno virtual, permite la ejecución de scripts solo para la sesión actual:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
.\.venv\Scripts\Activate.ps1
```

**Linux/macOS (bash):**

```bash
cd Python
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements.txt
```

En Debian/Ubuntu, si falta Tkinter:

```bash
sudo apt-get install python3-tk
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements.txt
```

### 3.4 Preparación de datos

No hay base de datos ni scripts de migración. Las carpetas de salida se crean automáticamente cuando se ejecuta la aplicación o el verificador:

- Java: `resultados/resultados/` y `resultados/graficas/` relativos al directorio de trabajo.
- Python: `Python/results/resultados/` y `Python/results/graficas/`.

---

## 4. Configuración del proyecto

No existe un archivo `.env`, `.env.example` ni archivo de configuración externo. Los parámetros de la simulación están definidos como constantes en el código y las rutas de salida se derivan del directorio de trabajo o de la ubicación de `main.py`.

### Variables de entorno

| Variable | Descripción | Valor de ejemplo |
|---|---|---|
| `MPLBACKEND` | Backend de Matplotlib. Si no está definida, `Python/main.py` usa `TkAgg`. Si está definida, el programa respeta el valor indicado. El verificador Python fuerza `TkAgg`. | `TkAgg` |

Ejemplo temporal en PowerShell:

```powershell
$env:MPLBACKEND = "TkAgg"
py main.py
```

Ejemplo temporal en bash:

```bash
export MPLBACKEND=TkAgg
python main.py
```

No hay credenciales, tokens ni claves API que configurar.

### Parámetros del modelo

Definidos en `Java/models/SimulacionModel.java` y `Python/models/simulacion_model.py`:

| Parámetro | Java | Python | Descripción |
|---|---|---|---|
| Tamaño de muestra | `TAMANO_MUESTRA = 10_000` | `TAMANO_MUESTRA = 10_000` | Cantidad de uniformes y exponenciales por simulación. |
| λ inicial | `LAMBDA_INICIAL = 0.5` | `LAMBDA_INICIAL = 0.5` | Valor usado al abrir la aplicación. |
| λ comparados | `{0.5, 1.0, 2.0}` | `(0.5, 1.0, 2.0)` | Valores obligatorios de la comparación. |
| Semilla por defecto | `20261127L` | `20261127` | Semilla de la simulación inicial y del verificador. |
| Transformada | `-Math.log1p(-u) / λ` | `-np.log1p(-u) / λ` | Cálculo estable cerca de `u = 0`. |
| Media teórica | `1 / λ` | `1 / λ` | Valor teórico comparado con la media experimental. |
| Varianza teórica | `1 / λ²` | `1 / λ²` | Se compara con la varianza poblacional (`ddof = 0` en Python). |
| Validación de λ | Finito y `> 0` | Real, finito y `> 0` | Rechaza cero, negativos y valores no numéricos. |

### Rutas de salida

| Implementación | Resultados tabulares | Gráficas | Reporte |
|---|---|---|---|
| Java | `<directorio de trabajo>/resultados/resultados/` | `<directorio de trabajo>/resultados/graficas/` | `verificacion.txt` |
| Python | `Python/results/resultados/` | `Python/results/graficas/` | `verificacion.txt` |

En Java las rutas se resuelven desde el directorio de trabajo actual; por eso ejecutar desde `Java/` genera `Java/resultados/`, mientras que ejecutar desde la raíz de `Practica 8` genera `Practica 8/resultados/`. En Python las rutas se anclan al directorio donde está `main.py`.

### Seguridad

La aplicación no acepta credenciales, no realiza llamadas de red y no expone puertos. La única entrada del usuario es el valor de `λ`, validado en el controlador y en el modelo antes de cualquier cálculo.

---

## 5. Uso del proyecto

### 5.1 Ejecutar la versión Java

Desde `Practica 8/Java`, después de compilar:

```powershell
java -cp out Main
```

En bash:

```bash
java -cp out Main
```

Se abre la ventana **“APE 008 — Transformada Inversa | Simulación”** con tamaño inicial `1280x820`. La simulación inicial se ejecuta automáticamente con semilla `20261127` y `λ = 0.5`.

### 5.2 Ejecutar la versión Python

Desde `Practica 8/Python`, con el entorno virtual activado:

```powershell
py main.py
```

En bash:

```bash
python main.py
```

Se abre la misma ventana y la simulación inicial también se ejecuta automáticamente. No hay dirección web ni puerto de acceso: la aplicación es una ventana de escritorio.

### 5.3 Interfaz y flujo de uso

Ambas versiones tienen cuatro pestañas:

| Pestaña | Contenido |
|---|---|
| Distribución uniforme | Cantidad, media, varianza, mínimo, máximo, semilla, primeros 10 valores e histograma. |
| Transformada inversa | Fórmula, campo de `λ`, estadísticas de la transformación y primeros 10 exponenciales. |
| Distribución exponencial | Métricas experimentales y teóricas, errores porcentuales e histograma con densidad teórica. |
| Comparación de λ | Tabla comparativa de los tres λ y gráfica superpuesta. |

Barra de acciones disponible en ambas implementaciones:

- **Generar uniformes:** reemplaza la muestra por una nueva muestra aleatoria y recalcula resultados.
- **Transformar:** aplica la transformada inversa con el `λ` escrito en el campo de entrada.
- **Calcular estadísticas:** recalcula medidas experimentales, teóricas y errores.
- **Mostrar gráficas:** actualiza las figuras y selecciona la sección exponencial.
- **Comparar λ:** ejecuta la comparación con `0.5`, `1.0` y `2.0` y selecciona la sección de comparación.
- **Nueva simulación:** reinicia el proceso con una muestra aleatoria y el `λ` indicado.

Ejemplo práctico:

1. Escribe `1.5` en el campo **Ingrese λ**.
2. Haz clic en **Transformar**.
3. Haz clic en **Calcular estadísticas** para comparar con `μ = 0.666667` y `σ² = 0.444444`.
4. Haz clic en **Comparar λ** para contrastar las tres distribuciones obligatorias.
5. Revisa los CSV y PNG generados en la carpeta de resultados correspondiente.

Los valores `0`, negativos, no numéricos y no finitos son rechazados; el mensaje de error se muestra en la barra inferior de la ventana.

### 5.4 Modo de verificación

**Java:**

```powershell
java -cp out Main --verificar
```

**Python:**

```powershell
py main.py --verificar
```

En Linux/macOS:

```bash
java -cp out Main --verificar
python main.py --verificar
```

Características del modo de verificación:

- No requiere interacción manual.
- Java comprueba 28 condiciones y Python 32.
- Ambos sobrescriben su archivo `verificacion.txt`.
- El proceso termina con código `0` si todas las comprobaciones pasan y con `1` si alguna falla.
- La versión Python crea la ventana de forma oculta; la versión Java construye los componentes Swing sin abrir la ventana interactiva.

Salida observada en la consola:

```text
PRUEBAS APROBADAS: 28/28
INFORME: <ruta>/resultados/resultados/verificacion.txt
```

En Python el resumen se escribe en el informe y el comando termina con estado `0` cuando todas las pruebas pasan.

---

## 6. Estructura del proyecto

```text
Practica 8/
├── Java/
│   ├── Main.java
│   ├── README.md
│   ├── controller/
│   │   ├── SimulacionController.java
│   │   └── Verificacion.java
│   ├── graficas/
│   │   ├── ChartPanel.java
│   │   ├── SimulacionGraficaExportador.java
│   │   └── SimulacionView.java
│   ├── models/
│   │   ├── CurvaData.java
│   │   ├── DatosExponencial.java
│   │   ├── DatosGrafica.java
│   │   ├── DatosUniforme.java
│   │   ├── Estadisticas.java
│   │   ├── ExperimentoLambda.java
│   │   ├── HistogramaData.java
│   │   ├── ResumenMuestra.java
│   │   ├── ResultadoSimulacion.java
│   │   ├── ResultadosRepository.java
│   │   ├── SerieGrafica.java
│   │   └── SimulacionModel.java
│   └── resultados/
│       ├── graficas/
│       └── resultados/
├── Python/
│   ├── main.py
│   ├── README.md
│   ├── requirements.txt
│   ├── controller/
│   │   ├── __init__.py
│   │   ├── simulacion_controller.py
│   │   └── verificar_aplicacion.py
│   ├── graficas/
│   │   ├── __init__.py
│   │   ├── graficas_view.py
│   │   └── simulacion_view.py
│   ├── models/
│   │   ├── __init__.py
│   │   ├── resultados_repository.py
│   │   └── simulacion_model.py
│   └── results/
│       ├── graficas/
│       └── resultados/
├── resultados/
│   ├── graficas/
│   └── resultados/
├── Preguntas_control.md
└── README.md
```

### Responsabilidad de carpetas y archivos principales

| Ruta | Responsabilidad |
|---|---|
| `Java/Main.java` | Punto de entrada; decide entre interfaz Swing y `--verificar`, y conecta MVC. |
| `Java/models/SimulacionModel.java` | Generación uniforme, transformada inversa, estadísticas, histogramas, comparación y validaciones. |
| `Java/models/ResultadosRepository.java` | Escritura de CSV e informes de verificación. |
| `Java/models/*Data.java`, `ResumenMuestra.java`, `Estadisticas.java` | Estructuras de datos del modelo. |
| `Java/graficas/SimulacionView.java` | Ventana Swing, pestañas, tablas, campos y mensajes de estado. |
| `Java/graficas/ChartPanel.java` | Dibujo Java2D de histogramas y curvas; exportación PNG. |
| `Java/graficas/SimulacionGraficaExportador.java` | Exportación de gráficas de los experimentos por λ. |
| `Java/controller/SimulacionController.java` | Valida entradas, coordina modelo/vista/repositorio y guarda resultados. |
| `Java/controller/Verificacion.java` | Ejecuta las 28 comprobaciones automáticas. |
| `Python/main.py` | Punto de entrada; configura Matplotlib, crea MVC y gestiona `--verificar`. |
| `Python/models/simulacion_model.py` | Lógica numérica y estadística equivalente a la versión Java. |
| `Python/models/resultados_repository.py` | Exportación de CSV e informes usando pandas. |
| `Python/graficas/simulacion_view.py` | Ventana Tkinter, pestañas, tablas y actualización de datos. |
| `Python/graficas/graficas_view.py` | Dibujo y exportación de figuras Matplotlib. |
| `Python/controller/simulacion_controller.py` | Coordinación MVC, validación y persistencia. |
| `Python/controller/verificar_aplicacion.py` | Ejecuta las 32 comprobaciones automáticas. |
| `Python/requirements.txt` | Dependencias mínimas de la implementación Python. |
| `Java/resultados/`, `Python/results/`, `resultados/` | Salidas generadas: CSV, PNG e informes. |
| `Preguntas_control.md` | Respuestas a las siete preguntas de control de la práctica. |

No se listan artefactos generados como `Java/out/`, `__pycache__/` ni archivos `.pyc`.

---

## 7. Información adicional

### Resultados y evidencias

Informes de verificación disponibles:

| Implementación | Informe | Resultado documentado |
|---|---|---|
| Java | [`Java/resultados/resultados/verificacion.txt`](Java/resultados/resultados/verificacion.txt) | 28/28 pruebas aprobadas |
| Python | [`Python/results/resultados/verificacion.txt`](Python/results/resultados/verificacion.txt) | 32/32 pruebas aprobadas |

Resultados de la ejecución Python documentada con semilla `20261127`, extraídos de `Python/results/resultados/tabla_comparativa.csv`:

| λ | Media experimental | Varianza experimental | Error media (%) | Error varianza (%) |
|---:|---:|---:|---:|---:|
| 0.5 | 1.9879272266 | 3.9702354572 | 0.6036386710 | 0.7441135691 |
| 1.0 | 0.9939636133 | 0.9925588643 | 0.6036386710 | 0.7441135691 |
| 2.0 | 0.4969818066 | 0.2481397161 | 0.6036386710 | 0.7441135691 |

Los errores relativos coinciden porque las tres distribuciones se derivan de la misma muestra uniforme.

Archivos generados por cada implementación:

| Archivo | Contenido |
|---|---|
| `tabla_comparativa.csv` | λ, medias, varianzas y errores porcentuales. |
| `resumen_estadistico.csv` | Resumen de la muestra uniforme y de la exponencial actual. |
| `primeros_10_valores.csv` | Primeros diez valores de ambas distribuciones con su λ. |
| `verificacion.txt` | Estado de cada comprobación y total de pruebas aprobadas. |
| `histograma_uniforme.png` | Histograma de `U(0,1)` con densidad teórica. |
| `histograma_exponencial_lambda_*.png` | Histogramas exponenciales por λ. |
| `comparacion_distribuciones.png` | Comparación gráfica de `λ = 0.5`, `1.0` y `2.0`. |

### Capturas de pantalla

Comparación generada por la implementación Java:

![Comparación de distribuciones en Java](Java/resultados/graficas/comparacion_distribuciones.png)

Comparación generada por la implementación Python:

![Comparación de distribuciones en Python](Python/results/graficas/comparacion_distribuciones.png)

### API y endpoints

No aplica. El proyecto no expone API REST, endpoints HTTP ni servicios de red; toda la interacción ocurre mediante la interfaz de escritorio y archivos locales.

### Pruebas y validaciones

Los verificadores comprueban, entre otros aspectos:

- Tamaño e intervalo de las muestras uniformes y exponenciales.
- Fórmula de la transformada y valores no negativos.
- Medias, varianzas y errores porcentuales teóricos.
- Los tres valores de λ obligatorios con muestra uniforme común.
- Tablas, gráficas, archivos CSV y PNG.
- Comunicación entre modelo, vista y controlador.
- Botones, secciones y rechazo de valores inválidos de λ.

Para volver a validar después de cualquier cambio:

```powershell
cd Java
javac -encoding UTF-8 -d out Main.java @(Get-ChildItem -Path models,graficas,controller -Filter *.java | ForEach-Object { $_.FullName })
java -cp out Main --verificar
cd ../Python
py main.py --verificar
```

### Guía de contribución

No hay una guía formal (`CONTRIBUTING.md`). Al modificar cualquiera de las dos implementaciones se recomienda:

1. Mantener los parámetros comunes del modelo y la equivalencia entre Java y Python.
2. Preservar la separación modelo-vista-controlador.
3. Ejecutar el verificador de la implementación afectada.
4. Actualizar los informes y la documentación correspondiente si cambian las salidas.

### Documentación adicional y enlaces

- [Detalles de la implementación Java](Java/README.md)
- [Detalles de la implementación Python](Python/README.md)
- [Preguntas de control](Preguntas_control.md)
- Repositorio de origen: https://github.com/IsmaelGonz/Simulacion.git

### Pendiente de confirmar

- No se encontró archivo `LICENSE`, por lo que la licencia del proyecto queda pendiente de definir.
- La guía PDF original de la APE 008 no está incluida en el workspace.
- La versión mínima de JDK no está declarada en un archivo de configuración; JDK 17 o superior es una recomendación basada en las características de lenguaje utilizadas. La versión verificada es JDK 26.0.1.
