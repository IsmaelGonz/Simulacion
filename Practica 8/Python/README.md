# APE N.º 008 — Generación de variables aleatorias mediante Transformada Inversa

[![Python](https://img.shields.io/badge/Python-3.14.6-3776AB?logo=python&logoColor=white)](https://www.python.org/)
[![NumPy](https://img.shields.io/badge/NumPy-2.5.4-013243?logo=numpy&logoColor=white)](https://numpy.org/)
[![pandas](https://img.shields.io/badge/pandas-3.1.1-150458?logo=pandas&logoColor=white)](https://pandas.pydata.org/)
[![Matplotlib](https://img.shields.io/badge/Matplotlib-3.11.2-11557C?logo=matplotlib&logoColor=white)](https://matplotlib.org/)

**Asignatura:** Simulación  
**Práctica:** APE 008  
**Tema:** Generación de variables aleatorias mediante Transformada Inversa  
**Entorno probado:** Windows 11, Python 3.14.6, Tkinter, NumPy 2.5.4, pandas 3.1.1 y Matplotlib 3.11.2

## 1. Descripción

Aplicación de escritorio MVC que genera 10 000 números `U(0,1)`, aplica

```text
X = -ln(1 - U) / λ
```

y compara los resultados experimentales con `μ = 1/λ` y `σ² = 1/λ²`. Los λ obligatorios son `0.5`, `1.0` y `2.0`, todos con la misma muestra uniforme.

La interfaz Tkinter tiene cuatro secciones: distribución uniforme, transformada inversa, distribución exponencial y comparación de λ.

## 2. Instalación

Desde `Practica 8/Python`:

```powershell
py -m pip install -r requirements.txt
```

## 3. Ejecución

```powershell
py main.py
py main.py --verificar
```

`--verificar` crea la ventana de forma oculta, invoca los botones, valida fórmulas y tablas, guarda gráficas y sobrescribe `results/resultados/verificacion.txt`.

## 4. Estructura

```text
Python/
├── models/
│   ├── simulacion_model.py
│   └── resultados_repository.py
├── graficas/
│   ├── simulacion_view.py
│   └── graficas_view.py
├── controller/
│   ├── simulacion_controller.py
│   └── verificar_aplicacion.py
├── results/
│   ├── graficas/
│   └── resultados/
├── main.py
├── requirements.txt
└── README.md
```

| Capa | Archivos | Responsabilidad |
|---|---|---|
| Modelo | `models/simulacion_model.py`, `models/resultados_repository.py` | Genera muestras, aplica la transformada, calcula estadísticas, prepara gráficas y persiste resultados. |
| Vista | `graficas/simulacion_view.py`, `graficas/graficas_view.py` | Construye la ventana, tablas, mensajes y figuras Matplotlib. |
| Controlador | `controller/simulacion_controller.py` | Valida entradas, coordina modelo y vista y gestiona errores. |
| Verificación | `controller/verificar_aplicacion.py` | Ejecuta las comprobaciones automáticas. |
| Entrada | `main.py` | Configura el backend de Matplotlib e inicia el MVC. |

## 5. Metodología

1. Se fijan `N = 10 000`, `λ = 0.5` y la semilla `20261127`.
2. `np.random.default_rng(semilla).random(N)` genera los uniformes.
3. `np.log1p(-U)` calcula la transformada con mayor precisión cerca de cero.
4. Se calculan medias y varianzas experimentales con `ddof = 0`.
5. Se preparan histogramas normalizados y curvas teóricas.
6. Se repite la transformación con los tres λ usando la misma muestra uniforme.
7. Se exportan CSV, PNG y el informe de verificación.

## 6. Interfaz

Barra de acciones: generar uniformes, transformar, calcular estadísticas, mostrar gráficas, comparar λ y nueva simulación.

Las secciones muestran métricas, primeros 10 valores, tablas comparativas, histogramas, densidades teóricas y mensajes de validación. Los valores `λ = 0`, `λ < 0` y el texto no numérico son rechazados.

## 7. Resultados

Los datos se guardan en `results/resultados/`:

| Archivo | Contenido |
|---|---|
| `tabla_comparativa.csv` | Comparación de los tres λ |
| `resumen_estadistico.csv` | Resumen de uniformes y exponencial |
| `primeros_10_valores.csv` | Primeros 10 valores |
| `verificacion.txt` | Informe de 32 comprobaciones |

Las gráficas se guardan en `results/graficas/`: histograma uniforme, exponencial por λ y comparación.

Resultado de la ejecución documentada con semilla `20261127`:

| λ | Media experimental | Varianza experimental | Error media (%) | Error varianza (%) |
|---:|---:|---:|---:|---:|
| 0.5 | 1.9879272266 | 3.9702354572 | 0.6036386710 | 0.7441135691 |
| 1.0 | 0.9939636133 | 0.9925588643 | 0.6036386710 | 0.7441135691 |
| 2.0 | 0.4969818066 | 0.2481397161 | 0.6036386710 | 0.7441135691 |

Los errores relativos coinciden porque las tres distribuciones derivan de la misma muestra uniforme.

## 8. Pruebas

`py main.py --verificar` comprueba fórmulas, intervalos, tamaños de muestra, gráficas, tablas, archivos, comunicación MVC, cuatro secciones, validación de λ y todos los botones de la interfaz y sus barras de herramientas (26 invocados en la ejecución documentada).

Resultado final: **32/32 pruebas aprobadas**.

## 9. Notas

La guía PDF de la APE 008 no estaba en el workspace; se usó la descripción de la práctica proporcionada como referencia. Las siete respuestas de control están en `../Preguntas_control.md`.
