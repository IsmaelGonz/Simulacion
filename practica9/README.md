# Práctica 9 — Método de aceptación-rechazo de Von Neumann

![Java](https://img.shields.io/badge/Java-JDK%2026-007396?logo=openjdk&logoColor=white)
![Python](https://img.shields.io/badge/Python-3.14.6-3776AB?logo=python&logoColor=white)
![NumPy](https://img.shields.io/badge/NumPy-%3E%3D1.24-013243?logo=numpy&logoColor=white)
![Matplotlib](https://img.shields.io/badge/Matplotlib-%3E%3D3.7-11557C)
![Interfaz](https://img.shields.io/badge/UI-Swing%20%2F%20Tkinter-5C697D)

Dos aplicaciones de escritorio —una en **Java** y otra en **Python**— que generan variables aleatorias con el método de aceptación-rechazo de Von Neumann, comparan su eficiencia teórica con la experimental y visualizan los resultados.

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

**Nombre:** Práctica 9 — Método de aceptación-rechazo de Von Neumann  
**Asignatura:** Simulación  
**Implementaciones:** Java (Swing) y Python (Tkinter + Matplotlib), con arquitectura MVC en ambas.

### Propósito y problema que resuelve

La simulación de sistemas requiere con frecuencia muestras de una distribución objetivo de la que no se dispone de un generador directo. El proyecto resuelve ese problema partiendo únicamente de números uniformes en `[0, 1]`: genera un candidato `X`, calcula una probabilidad de aceptación `R` y decide, con otro uniforme `U`, si `X` se conserva o se descarta.

Además de generar la muestra, el sistema cuantifica cuántos candidatos se desperdician y verifica gráficamente que los valores aceptados se ajustan a la densidad buscada.

### Objetivos principales

- Implementar el algoritmo de Von Neumann para dos densidades objetivo.
- Calcular la eficiencia experimental `E = (NA/NG)·100` y compararla con la teórica `ET = (1/M)·100`.
- Ejecutar los seis experimentos obligatorios: dos distribuciones × `N = 1000, 5000, 10000`.
- Permitir simulaciones personalizadas con semilla opcional para reproducir resultados.
- Presentar tablas, indicadores y gráficas sin bloquear la interfaz durante el cálculo.

### Fundamento matemático

Se dispone de una densidad objetivo `f(x)` en `[0,1]` y de una densidad propuesta uniforme `g(x) = 1`. Se elige `M ≥ max(f(x)/g(x))`, se generan `X, U ~ U(0,1)` y se calcula:

```text
R = f(X) / (M · g(X))
```

Si `U ≤ R` se acepta `X`; en caso contrario se rechaza.

| Distribución | `f(x)` en `[0,1]` | `M` | Criterio | `ET` |
|---|---|---:|---|---:|
| 1 | `2x` | 2 | `M · U ≤ 2X` | 50.00 % |
| 2 (complementaria) | `3x²` | 3 | `M · U ≤ 3X²` | 33.33 % |

Ambas densidades están normalizadas en `[0,1]`: `∫2x dx = 1` y `∫3x² dx = 1`, por lo que `E[X] = 2/3 ≈ 0.6667` y `E[X] = 3/4 = 0.75`, respectivamente.

### Funcionalidades más importantes

- Selección de distribución objetivo y de número de candidatos.
- Semilla entera opcional; si se deja vacía se usa aleatoriedad del generador correspondiente.
- Botones **Ejecutar simulación**, **Ejecutar todos los experimentos** y **Limpiar resultados**.
- Cinco indicadores: candidatos, aceptados, rechazados, eficiencia experimental y eficiencia teórica.
- Tabla comparativa con la diferencia de eficiencias.
- Tres gráficas: densidad e histograma, aceptados y rechazados, y comparación de eficiencia.
- Dos figuras comparativas de seis paneles (2 × 3): histogramas normalizados en la fila superior y diagramas de dispersión `X` frente a `M · U` en la inferior, una figura por distribución.
- Conservación de `X`, `U`, `M · U` y estado de aceptación para cada candidato, sin regenerar aleatorios en la vista.
- Validación visible de entradas y verificación de la invariante `aceptados + rechazados = N`.
- Ejecución en segundo plano (`SwingWorker` en Java, `threading.Thread` en Python).

---

## 2. Tecnologías utilizadas

| Categoría | Java | Python |
|---|---|---|
| Lenguaje | Java 21 o superior (verificado con JDK 26.0.1) | Python 3.x (verificado con 3.14.6) |
| Interfaz gráfica | Swing (`JFrame`, `JTabbedPane`, `JTable`, `JSpinner`) | Tkinter / `ttk` (`Tk`, `Notebook`, `Treeview`) |
| Gráficas | Nativas con `Graphics2D` | Matplotlib con backend `TkAgg` |
| Generación aleatoria | `java.util.Random` | `numpy.random.default_rng` |
| Concurrencia | `SwingWorker` | `threading.Thread` + `queue.Queue` + `after()` |
| Tipos y datos | `enum`, clase inmutable `Resultado`, arreglos y `List` | `Enum`, `@dataclass(frozen=True)`, `np.ndarray` |

### Bibliotecas y dependencias

| Dependencia | Versión declarada | Uso |
|---|---|---|
| `numpy` | `>=1.24` | Generación uniforme, histograma, media y desviación |
| `matplotlib` | `>=3.7` | Gráficas embebidas y exportación a PNG |

`requirements.txt` declara únicamente esas dos dependencias. Tkinter forma parte de la biblioteca estándar de Python, aunque en algunas distribuciones Linux debe instalarse como paquete del sistema. La implementación Java no usa dependencias externas.

| Categoría | Estado en el proyecto |
|---|---|
| Base de datos | No se utiliza; los resultados se exportan a CSV y PNG |
| Servicios externos / integraciones | No se utilizan; no hay cliente HTTP ni credenciales |
| Gestores de dependencias | `pip` para Python; no existe `pom.xml` ni `build.gradle` para Java |
| Herramientas de desarrollo | `javac`, `java`, `py`/`python3`, `pip`, `compileall`, Git |

---

## 3. Instalación

### Requisitos previos

| Requisito | Versión / detalle |
|---|---|
| JDK | 21 o superior; verificado con `javac`/`java` 26.0.1 |
| Python | 3.x; verificado con 3.14.6 |
| pip | Disponible para el intérprete seleccionado |
| Tkinter | Disponible en la instalación de Python |
| Entorno gráfico | Necesario para abrir las ventanas Swing/Tkinter |
| Git | Opcional, solo para obtener el repositorio |

Las versiones `numpy 2.5.4` y `matplotlib 3.11.2` estaban instaladas en el entorno donde se verificó el proyecto; los mínimos declarados son `1.24` y `3.7`.

### Obtención del código

El repositorio contenedor tiene configurado el remoto `https://github.com/IsmaelGonz/Simulacion.git`. En el estado actual, `practica9/` aparece como directorio no versionado, por lo que **pendiente de confirmar** si esta práctica ya fue publicada en dicho remoto. Si trabajas con el workspace local, omite el clonado; si ya está publicada:

```bash
git clone https://github.com/IsmaelGonz/Simulacion.git
cd Simulacion/practica9
```

### Java

No requiere dependencias ni creación de entorno virtual. Desde `practica9/Java`:

**Windows (PowerShell):**

```powershell
cd Java
javac -encoding UTF-8 -d out Main.java models\ModeloAceptacionRechazo.java graficas\VistaPrincipal.java graficas\FigurasComparativasPanel.java controller\ControladorSimulacion.java
```

**Linux / macOS:**

```bash
cd Java
javac -encoding UTF-8 -d out Main.java models/ModeloAceptacionRechazo.java graficas/VistaPrincipal.java graficas/FigurasComparativasPanel.java controller/ControladorSimulacion.java
```

La compilación genera los `.class` en `Java/out/`. No es necesario crear esa carpeta manualmente.

### Python

Se recomienda un entorno virtual para aislar las dependencias.

**Windows (PowerShell):**

```powershell
cd Python
py -3 -m venv .venv
.\.venv\Scripts\Activate.ps1
py -m pip install -r requirements.txt
```

**Linux / macOS:**

```bash
cd Python
python3 -m venv .venv
source .venv/bin/activate
python3 -m pip install -r requirements.txt
```

Si el intérprete del sistema no incluye Tkinter en Linux, instala el paquete de Tkinter correspondiente a tu distribución antes de ejecutar la interfaz.

### Preparación de datos

No hay base de datos ni scripts de migración. Los directorios `Python/results/graficas/` y `Python/results/resultados/` se crean automáticamente cuando la aplicación exporta resultados; las imágenes incluidas en el repositorio ya están disponibles.

---

## 4. Configuración del proyecto

### Variables de entorno

La aplicación **no utiliza variables de entorno** y no existe un archivo `.env.example`. No hay parámetros de conexión, credenciales ni claves API que configurar.

### Parámetros de la simulación

Se introducen en la interfaz; no requieren editar archivos.

| Parámetro | Descripción | Valor de ejemplo |
|---|---|---|
| Distribución objetivo | `f(x) = 2x` (M = 2, R = x) o `f(x) = 3x²` (M = 3, R = x²) | `f(x) = 2x` |
| Número de candidatos (N) | Entero positivo; en Java el selector permite de 1 a 20 000 000 | `1000` |
| Semilla | Entero opcional; vacío = generador aleatorio | `20261127` |

Los experimentos obligatorios usan fijamente `N = 1000, 5000, 10000`, definidos en el modelo (`CANTIDADES_OBLIGATORIAS` en Python y `CANTIDADES_OBLIGATORIAS` en Java).

### Archivos de configuración

| Archivo | Función |
|---|---|
| `Python/requirements.txt` | Versiones mínimas de NumPy y Matplotlib |
| `Python/main.py` | Selecciona el backend `TkAgg` y conecta modelo, vista y controlador |
| `Python/graficas/vista_principal.py` | Define las rutas de salida de gráficas y CSV |
| `Python/graficas/figuras_comparativas.py` | Construye y guarda las dos figuras de seis paneles |
| `Java/graficas/FigurasComparativasPanel.java` | Dibuja y guarda las dos figuras de seis paneles |

### Salidas generadas

| Ruta | Contenido |
|---|---|
| `Python/results/graficas/distribucion_e_histograma.png` | Histograma normalizado y curva teórica |
| `Python/results/graficas/aceptados_y_rechazados.png` | Conteos y porcentajes de aceptación |
| `Python/results/graficas/comparacion_eficiencia.png` | Eficiencia experimental frente a teórica |
| `Python/results/resultados/tabla_resultados.csv` | Tabla separada por punto y coma, con encabezado |
| `Python/resultados/grafica_distribucion_2x.png` | Figura de seis paneles para `f(x) = 2x` |
| `Python/resultados/grafica_distribucion_3x2.png` | Figura de seis paneles para `f(x) = 3x²` |
| `Java/resultados/grafica_distribucion_2x.png` | Figura de seis paneles para `f(x) = 2x` |
| `Java/resultados/grafica_distribucion_3x2.png` | Figura de seis paneles para `f(x) = 3x²` |

Las figuras comparativas se guardan automáticamente tras cada simulación. En Python, cada actualización de resultados sobrescribe el CSV; **Limpiar resultados** elimina ese CSV, vacía tabla, tarjetas y gráficas, y deja las figuras comparativas en estado vacío sin borrar los PNG ya exportados. Java guarda sus PNG en `Java/resultados/` cuando se ejecuta desde `Java/`, tal como indican los comandos de esta guía.

### Seguridad

No hay autenticación, red ni secretos. La validación se realiza en el controlador antes de invocar al modelo: campo vacío, entero inválido, `N ≤ 0` y semilla no entera muestran un mensaje de error en la interfaz.

---

## 5. Uso del proyecto

### Java

Desde `practica9/Java`, tras compilar:

```powershell
java -cp out Main
```

Alternativa con el lanzador de archivo único (JDK 11 o superior):

```powershell
java Main.java
```

### Python

Con el entorno virtual activado y desde `practica9/Python`:

```powershell
py -3 main.py
```

En Linux/macOS:

```bash
python3 main.py
```

La aplicación es una ventana de escritorio; **no inicia servidor ni expone URL o endpoints HTTP**.

### Flujo de uso

1. Elegir la distribución en el desplegable.
2. Introducir `N` (por ejemplo, `1000`) y, opcionalmente, una semilla (por ejemplo, `20261127`).
3. Pulsar **Ejecutar simulación** para una sola configuración, o **Ejecutar todos los experimentos** para generar las seis filas obligatorias.
4. Revisar las cinco tarjetas y las tres gráficas originales.
5. Abrir la pestaña **Figuras 2x / 3x² (6 paneles)** en Java, o las pestañas **Figura f(x) = 2x — 6 paneles** y **Figura f(x) = 3x² — 6 paneles** en Python.
6. En cada figura, comparar los histogramas normalizados de la fila superior con los diagramas `X` frente a `M · U` de la inferior; verde = aceptados, rojo = rechazados, negro = `f(x)` y azul discontinuo = `M · g(x)`.
7. Consultar la tabla comparativa; la columna de diferencia muestra `E − ET`.
8. Pulsar **Limpiar resultados** para reiniciar la vista.

Tras cualquier simulación se calculan las seis configuraciones obligatorias para alimentar las figuras. Si la simulación individual coincide con una de esas configuraciones, se reutiliza exactamente; si no, se generan experimentos adicionales reales con la misma semilla cuando se proporciona una.

### Comandos adicionales

Verificación sintáctica de los módulos Python, desde `practica9/Python`:

```powershell
py -3 -m compileall -q main.py models controller graficas
```

Para volver a compilar Java después de cambiar el código fuente, repite el comando `javac` de la sección de instalación.

---

## 6. Estructura del proyecto

```text
practica9/
├── Java/
│   ├── Main.java                              # Punto de entrada; delega en el controlador
│   ├── models/
│   │   └── ModeloAceptacionRechazo.java       # Muestreo, estados X/U/M·U y estadísticas
│   ├── controller/
│   │   └── ControladorSimulacion.java         # Validación, SwingWorker y coordinación MVC
│   ├── graficas/
│   │   ├── VistaPrincipal.java                # Swing: controles, tabla, tarjetas y Graphics2D
│   │   └── FigurasComparativasPanel.java      # Dos figuras de 2 × 3 paneles y exportación PNG
│   └── resultados/
│       ├── grafica_distribucion_2x.png
│       └── grafica_distribucion_3x2.png
├── Python/
│   ├── main.py                                # Backend TkAgg y ensamblado MVC
│   ├── requirements.txt                       # numpy>=1.24, matplotlib>=3.7
│   ├── models/
│   │   ├── __init__.py
│   │   └── modelo_aceptacion_rechazo.py       # Enum, dataclass de resultado y algoritmo
│   ├── controller/
│   │   ├── __init__.py
│   │   └── controlador_simulacion.py          # Validación, hilo de trabajo y cola de resultados
│   ├── graficas/
│   │   ├── __init__.py
│   │   ├── vista_principal.py                 # Tkinter, Matplotlib, tabla y exportación
│   │   └── figuras_comparativas.py            # Dos figuras de 2 × 3 paneles y exportación PNG
│   ├── results/
│   │   ├── graficas/
│   │   │   ├── distribucion_e_histograma.png
│   │   │   ├── aceptados_y_rechazados.png
│   │   │   └── comparacion_eficiencia.png
│   │   └── resultados/
│   │       └── tabla_resultados.csv
│   └── resultados/
│       ├── grafica_distribucion_2x.png
│       └── grafica_distribucion_3x2.png
└── README.md
```

### Responsabilidad por capa

| Capa | Java | Python | Responsabilidad |
|---|---|---|---|
| Modelo | `models/ModeloAceptacionRechazo.java` | `models/modelo_aceptacion_rechazo.py` | Genera `X` y `U`, conserva `M · U` y el estado de cada candidato, aplica `M · U ≤ f(x)`, calcula eficiencias, media, desviación y datos de gráficas. Sin GUI. |
| Vista | `graficas/VistaPrincipal.java` y `graficas/FigurasComparativasPanel.java` | `graficas/vista_principal.py` y `graficas/figuras_comparativas.py` | Ventana, controles, tarjetas, tabla, pestañas y dibujo/exportación de gráficas. Solo presenta datos ya calculados. |
| Controlador | `controller/ControladorSimulacion.java` | `controller/controlador_simulacion.py` | Valida entradas, ejecuta en segundo plano, comprueba consistencia y actualiza la vista. |

Los archivos `__init__.py` permiten importar los paquetes Python. No se incluyen en el árbol los cachés `__pycache__/` ni el directorio `out/` generado por `javac`.

---

## 7. Información adicional

### Resultados documentados

Ejecución con semilla `20261127` registrada en la documentación previa y verificada de nuevo tras la mejora de las gráficas. Los generadores de Java y Python son distintos, por lo que los conteos difieren ligeramente entre implementaciones, pero convergen a los valores teóricos.

**Python (`numpy.default_rng`):**

| Distribución | N | Aceptados | Rechazados | E. experimental | E. teórica | Diferencia |
|---|---:|---:|---:|---:|---:|---:|
| `f(x) = 2x` | 1000 | 504 | 496 | 50.40 % | 50.00 % | +0.40 |
| `f(x) = 2x` | 5000 | 2508 | 2492 | 50.16 % | 50.00 % | +0.16 |
| `f(x) = 2x` | 10000 | 5003 | 4997 | 50.03 % | 50.00 % | +0.03 |
| `f(x) = 3x²` | 1000 | 324 | 676 | 32.40 % | 33.33 % | −0.93 |
| `f(x) = 3x²` | 5000 | 1649 | 3351 | 32.98 % | 33.33 % | −0.35 |
| `f(x) = 3x²` | 10000 | 3268 | 6732 | 32.68 % | 33.33 % | −0.65 |

**Java (`Random`):**

| Distribución | N | Aceptados | Rechazados | E. experimental | E. teórica | Media de X |
|---|---:|---:|---:|---:|---:|---:|
| `f(x) = 2x` | 1000 | 530 | 470 | 53.00 % | 50.00 % | 0.6709 |
| `f(x) = 2x` | 5000 | 2538 | 2462 | 50.76 % | 50.00 % | 0.6695 |
| `f(x) = 2x` | 10000 | 5080 | 4920 | 50.80 % | 50.00 % | 0.6677 |
| `f(x) = 3x²` | 1000 | 365 | 635 | 36.50 % | 33.33 % | 0.7417 |
| `f(x) = 3x²` | 5000 | 1718 | 3282 | 34.36 % | 33.33 % | 0.7438 |
| `f(x) = 3x²` | 10000 | 3403 | 6597 | 34.03 % | 33.33 % | 0.7465 |

En todos los casos se cumple `aceptados + rechazados = N`. Las medias se acercan a `2/3` y `3/4`. El CSV actual de `Python/results/resultados/tabla_resultados.csv` corresponde a **otra ejecución sin semilla registrada**, por lo que sus cifras no deben atribuirse a la semilla `20261127`.

### Interpretación

La eficiencia de `2x` oscila alrededor del 50 % y la de `3x²` alrededor del 33.33 %, coincidiendo con `1/M`. Las diferencias tienden a disminuir al aumentar `N`, como corresponde a la ley de los grandes números. Los histogramas crecen con `x` y se ajustan a las curvas objetivo; `3x²` es menos eficiente porque su constante `M` es mayor.

### Gráficas generadas

| Densidad e histograma | Aceptados y rechazados | Comparación de eficiencia |
|---|---|---|
| ![Densidad e histograma](Python/results/graficas/distribucion_e_histograma.png) | ![Aceptados y rechazados](Python/results/graficas/aceptados_y_rechazados.png) | ![Comparación de eficiencia](Python/results/graficas/comparacion_eficiencia.png) |

### Figuras comparativas de seis paneles

Cada figura usa `subplots` de 2 × 3: arriba, histogramas normalizados de los aceptados con la curva teórica; abajo, dispersión de todos los candidatos con `X` en el eje horizontal y `M · U` en el vertical. Los títulos muestran `N` y la eficiencia experimental. Las leyendas identifican aceptados (verde), rechazados (rojo), `f(x)` (negro) y `M · g(x)` (azul discontinuo).

| Python — `f(x) = 2x` | Python — `f(x) = 3x²` |
|---|---|
| ![Figura 2x Python](Python/resultados/grafica_distribucion_2x.png) | ![Figura 3x² Python](Python/resultados/grafica_distribucion_3x2.png) |
| Java — `f(x) = 2x` | Java — `f(x) = 3x²` |
| ![Figura 2x Java](Java/resultados/grafica_distribucion_2x.png) | ![Figura 3x² Java](Java/resultados/grafica_distribucion_3x2.png) |

### Documentación de API y endpoints

No aplica: ambos programas son aplicaciones de escritorio locales. No existe servidor, API REST ni endpoints HTTP en el código fuente.

### Pruebas y validaciones

- Compilación Java con `javac -encoding UTF-8 -d out ...`: verificada en este entorno con JDK 26.0.1, código de salida 0.
- Inicialización de la ventana Java con `VistaPrincipal`, controlador y las nuevas pestañas: `JAVA_GUI_INIT=OK`; la ejecución de `java -cp out Main` y `java Main.java` sigue documentada como correcta y requiere entorno gráfico.
- Pruebas de interfaz Java documentadas: `JButton.doClick()` para `N = 1000/5000/10000`, seis experimentos, actualización de gráficas y limpieza de tabla.
- Verificación sintáctica Python con `compileall` tras los cambios: código de salida 0. Inicialización de `VistaPrincipal` con su controlador y las nuevas pestañas: `PYTHON_GUI_INIT=OK`.
- Pruebas de interfaz Python documentadas: `ttk.Button.invoke()`, cambio de distribución, semilla repetible, validaciones visibles y regeneración de los tres PNG; resultado registrado `PYTHON_UI_TESTS=ALL_PASS`.
- Corrección documentada de la conexión MVC de Python: `main.py` llama a `vista.asignar_controlador(controlador)`; la vista usa `_controlador_activo()` para mostrar un error visible si falta el controlador, y el sondeo con `after()` se detiene al cerrar la ventana.
- Verificación Python de las nuevas figuras: seis experimentos con semilla `20261127`, longitudes de `X`/`U`/`M · U`/estado iguales a `N`, `M · U = M × U`, colores según `M · U ≤ f(x)`, histogramas con área 1, curvas con extremos `0` y `M`, seis ejes por figura, leyendas con los límites `2` y `3`, y PNG exportados; resultado `PYTHON_FIGURES=ALL_PASS`.
- Verificación Java equivalente con `FigurasComparativasPanel` en modo headless: mismas comprobaciones de datos y criterio, curvas teóricas, histogramas normalizados y PNG de 3000 × 1640 px; resultado `JAVA_FIGURES=ALL_PASS`.
- Las eficiencias de las figuras coinciden con las tablas anteriores porque los paneles consumen los mismos objetos de resultado, sin recalcular aleatorios en la vista.

### Contribución

No existe un archivo `CONTRIBUTING.md` ni una política formal. Los cambios deben conservar la separación MVC, la validación en el controlador, la invariante `aceptados + rechazados = N` y los comandos de compilación/ejecución anteriores. Las verificaciones mínimas son `javac ...` para Java y `py -3 -m compileall -q main.py models controller graficas` para Python.

### Licencia y autoría

No hay archivo `LICENSE` ni declaración de licencia o autoría dentro de `practica9/`. El repositorio contenedor está asociado a la cuenta `IsmaelGonz`.

### Datos pendientes de confirmar

- Guía PDF de la Práctica 9: no se encontró en el workspace; las fórmulas y requisitos documentados proceden del código y de la documentación previa del proyecto.
- Publicación de `practica9/` en el remoto configurado: el directorio figura como no versionado en el estado actual.
- Licencia y autoría formal.
- Compilación con Maven: no hay `pom.xml` y Maven no estaba disponible en el entorno de verificación; no se afirma compatibilidad con Maven.
