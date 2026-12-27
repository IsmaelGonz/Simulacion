# Práctica 10 · Análisis y generación computacional de distribuciones de probabilidad

**Universidad Nacional de Loja · FEIRNNR · Computación**  
**Simulación · quinto ciclo · Unidad U2**  
**Guía Nro. 010 · Docente José O. Guamán Q.**  
**Equipo:** integrantes I1–I5, con identificación pendiente de confirmar.

## Objetivo

Generar muestras reproducibles de las nueve distribuciones en Python, calcular su media, varianza y desviación estándar, y comparar esos resultados con las propiedades de cada modelo. Representar las muestras con histogramas y funciones de densidad o de masa. Analizar el efecto del tamaño muestral y relacionar cada modelo con una aplicación en Computación. [Guía académica](../guia-practica.pdf)

## Procedimiento

1. Se validaron los parámetros y se generaron **10 000 muestras aceptadas por distribución** con semilla **42** y parámetros predeterminados. La corrida usa aceptación-rechazo como interpretación conservadora de la guía, pendiente de confirmación docente.
2. Se calcularon la media, la varianza y la desviación estándar teóricas y experimentales. La varianza experimental usa `ddof=1`. Se contabilizaron las propuestas hasta la última aceptación.
3. Se construyeron las tablas y los gráficos a partir de la misma colección de muestras. Cada gráfico continuo usa un histograma normalizado y su PDF. Poisson usa frecuencias relativas de ancho uno y su PMF.
4. Se ejecutó un experimento adicional de convergencia con la Normal y 20 réplicas por tamaño. Se registraron los parámetros, las versiones de las librerías y la huella SHA-256 del arreglo de muestras de cada distribución.

Las fases de muestreo, estadística, gráficos y exportación usan NumPy, SciPy, Matplotlib y Pandas. La aplicación de escritorio Qt permite ejecutar y revisar las corridas. [Configuración, versiones y huellas](evidencias/corrida.json)

## Parámetros de la corrida

| Distribución | Parámetros | Justificación |
|---|---|---|
| Uniforme | $a=0$, $b=10$ | Intervalo de escala fácil de comprobar. |
| Beta | $\alpha=2$, $\beta=5$ | Proporciones con asimetría a la derecha. |
| Erlang | $k=3$, $\lambda=0.5$ | Tres etapas de espera de igual tasa. |
| Triangular | $a=0$, $c=3$, $b=10$ | Estimación de tres puntos con moda desplazada. |
| Exponencial | $\lambda=0.5$ | Espera media de dos unidades. |
| Gamma | $k=2.5$, $\theta=2$ | Forma fraccionaria para una duración positiva. |
| Poisson | $\lambda=4$ | Conteo moderado con asimetría visible. |
| Johnson SU | $\gamma=-1$, $\delta=1.5$, $\xi=0$, $\lambda=1$ | Asimetría positiva y cota de Cauchy utilizable. |
| Normal | $\mu=50$, $\sigma=10$ | Variación simétrica alrededor de una latencia de referencia. |

Las fórmulas, la parametrización de SciPy y las envolventes se detallan en el [índice matemático](../matematica/README.md).

## Resultados

### Tabla comparativa de la guía

| Distribución | Media teórica | Media experimental | Varianza teórica | Varianza experimental |
|---|---:|---:|---:|---:|
| Uniforme | 5.000000 | 4.987407 | 8.333333 | 8.241429 |
| Beta | 0.285714 | 0.286680 | 0.025510 | 0.025236 |
| Erlang | 6.000000 | 6.034641 | 12.000000 | 12.137790 |
| Triangular | 4.333333 | 4.342589 | 4.388889 | 4.403655 |
| Exponencial | 2.000000 | 1.967350 | 4.000000 | 3.839897 |
| Gamma | 5.000000 | 5.032518 | 10.000000 | 10.390260 |
| Poisson | 4.000000 | 4.020300 | 4.000000 | 3.922480 |
| Johnson SU | 0.895623 | 0.900258 | 1.165109 | 1.158976 |
| Normal | 50.000000 | 50.094817 | 100.000000 | 99.741538 |

La tabla ampliada incluye las desviaciones estándar teóricas y experimentales, los errores, el método, los parámetros y los conteos. Por ejemplo, la varianza Gamma quedó 3.90 % por encima de la teórica y la Exponencial quedó 4.00 % por debajo. Esas diferencias corresponden a esta corrida finita. [CSV de la guía](evidencias/tabla-guia.csv) · [CSV ampliado](evidencias/resultados.csv)

### Aceptación y referencia académica

Cada fila registra 10 000 aceptaciones. La tasa teórica es $1/M$ y la referencia de la guía es 50 % para todas las filas. Las diferencias se expresan en puntos porcentuales.

| Distribución | Propuestas | Tasa experimental | Tasa teórica $1/M$ | Diferencia experimental frente al 50 % |
|---|---:|---:|---:|---:|
| Uniforme | 10 000 | 100.00 % | 100.00 % | +50.00 pp |
| Beta | 24 595 | 40.66 % | 40.69 % | −9.34 pp |
| Erlang | 18 158 | 55.07 % | 54.73 % | +5.07 pp |
| Triangular | 20 280 | 49.31 % | 50.00 % | −0.69 pp |
| Exponencial | 19 958 | 50.11 % | 50.00 % | +0.11 pp |
| Gamma | 16 719 | 59.81 % | 60.29 % | +9.81 pp |
| Poisson | 23 965 | 41.73 % | 41.93 % | −8.27 pp |
| Johnson SU | 28 987 | 34.50 % | 34.61 % | −15.50 pp |
| Normal | 13 089 | 76.40 % | 76.02 % | +26.40 pp |

El mayor alejamiento de la tasa propia fue el de Triangular, con aproximadamente 0.69 puntos porcentuales. Todas las tasas cumplen la tolerancia de CA-10. Uniforme acepta todas las propuestas porque su objetivo coincide con la propuesta. Triangular y Exponencial coinciden teóricamente con el 50 % con sus envolventes previstas. [CSV de tasas, rechazos y ambas diferencias](evidencias/tasas-de-aceptacion.csv)

### Gráficos de las nueve distribuciones

![Uniforme, histograma y densidad](evidencias/uniform.png)

![Beta, histograma y densidad](evidencias/beta.png)

![Erlang, histograma y densidad](evidencias/erlang.png)

![Triangular, histograma y densidad](evidencias/triangular.png)

![Exponencial, histograma y densidad](evidencias/exponential.png)

![Gamma, histograma y densidad](evidencias/gamma.png)

![Poisson, frecuencias relativas y masa](evidencias/poisson.png)

![Johnson SU, histograma y densidad](evidencias/johnson.png)

![Normal, histograma y densidad](evidencias/normal.png)

### Influencia del tamaño de muestra

En la Normal, el error absoluto medio de la estimación de la media bajó de **0.856540** con 100 muestras a **0.022061** con 100 000. En los mismos tamaños, el error relativo medio de la varianza bajó de **10.02 %** a **0.32 %**. El ajuste log-log de la media dio una pendiente de **−0.523**, cercana a la referencia asintótica de **−0.5**. Esta tendencia se interpreta sobre réplicas y permite fluctuaciones en otras corridas. [CSV de convergencia](evidencias/convergencia-normal.csv)

![Convergencia de media y varianza para la Normal](evidencias/convergencia-normal.png)

## Aplicaciones y preguntas de control

| Sección | Aplicaciones tratadas | Preguntas de la guía |
|---|---|---|
| [I1 · Validación y muestreo acotado](01-integrante1.md) | Reintentos escalonados y duración de tareas. | 1 y 4 |
| [I2 · Beta y Johnson SU](02-integrante2.md) | Aciertos de caché y variaciones de latencia con colas amplias. | 3 y 10 |
| [I3 · Erlang y Gamma](03-integrante3.md) | Solicitudes con varias etapas y duración de operaciones de almacenamiento. | 5 y 6 |
| [I4 · Exponencial y Poisson](04-integrante4.md) | Intervalos entre solicitudes y conteos por intervalo. | 2 y 8 |
| [I5 · Normal y convergencia](05-integrante5.md) | Perturbaciones simétricas de latencia y precisión muestral. | 7 y 9 |

## Conclusiones

- Python generó 10 000 muestras reproducibles para cada uno de los nueve modelos. Las medias y varianzas experimentales cumplieron las tolerancias acordadas y el CSV registró también ambas desviaciones estándar. Por ejemplo, Poisson obtuvo una media de 4.020300 y una varianza de 3.922480 frente a 4 en ambas medidas teóricas.
- Los histogramas normalizados y las PDF muestran la forma y dispersión de las ocho distribuciones continuas. Las barras centradas en enteros y la PMF muestran el patrón discreto de Poisson. Las líneas verticales permiten ubicar las dos medias sobre cada gráfico.
- Las nueve tasas experimentales quedaron dentro de la tolerancia frente a su respectivo $1/M$. La Triangular y la Exponencial tienen una tasa teórica del 50 % con sus envolventes predeterminadas. Se registró la comparación con esa referencia académica para las nueve.
- En la Normal, el error absoluto medio de la media se redujo de 0.856540 a 0.022061 entre 100 y 100 000 observaciones. Esa tendencia explica por qué una muestra mayor suele acercar la estimación al valor teórico.
- La elección del modelo depende del fenómeno y su soporte. Poisson permite simular el conteo de llegadas por intervalo y Exponencial el tiempo entre ellas bajo tasa constante. Para proporciones de acierto se empleó Beta como ejemplo de soporte acotado. Las secciones del informe cubren una aplicación de cada modelo.

## Reproducción y demostración

Para reproducir los resultados en la aplicación de escritorio, ejecuta `python app.py`, abre **Comparación general** y selecciona **Aceptación-rechazo**, **10 000 muestras** y **semilla 42**. Para verificar el material de entrega, abre `python` desde la raíz con el entorno virtual activado y ejecuta el siguiente bloque. Escribe en una carpeta de reproducción independiente y contrasta las muestras con el manifiesto. Usa las mismas versiones y plataforma del manifiesto para comparar las huellas.

```python
import hashlib
import json
from pathlib import Path
from tempfile import mkdtemp

from simulador.services.comparison import ACCEPTANCE_COLUMNS, extended_table, guide_table, run_all
from simulador.services.export import save_all

evidence = Path("docs/informe/evidencias")
manifest = json.loads((evidence / "corrida.json").read_text(encoding="utf-8"))
results = run_all(10_000, 42, method="acceptance_rejection")
for result, record in zip(results, manifest["distribuciones"], strict=True):
    assert result.dist_id == record["distribucion"] and result.params == record["parametros"]
    sample_bytes = result.samples.astype(record["dtype_para_huella"], copy=False).tobytes()
    assert hashlib.sha256(sample_bytes).hexdigest() == record["sha256_muestras"], result.dist_id

output = Path(mkdtemp(prefix="practica10-corrida-"))
save_all(results, output)
guide_table(results).to_csv(output / "tabla-guia.csv", index=False)
extended_table(results)[["Distribución", *ACCEPTANCE_COLUMNS]].to_csv(
    output / "tasas-de-aceptacion.csv", index=False
)
print(output)
```

El video técnico de 1 min 36 s se conserva como evidencia de la Fase 3. Usa narración sintética, capturas de la interfaz original y el gráfico de Poisson de la corrida oficial. El ensayo, la demostración con los cinco integrantes y la defensa oral corresponden al equipo. Queda por confirmar con el docente la interpretación del método de la corrida y el uso del 50 % como referencia separada de $1/M$. [Video](evidencias/demostracion-tecnica.mp4) · [Guía de defensa](../DEFENSA.md) · [Verificación técnica](verificacion.md) · [Reparto del equipo](../TEAM.md)

## Referencias

- [Guía de Actividades Práctico-Experimentales Nro. 010](../guia-practica.pdf), Universidad Nacional de Loja, asignatura Simulación.
- [Especificación](../SPEC.md) y [plan técnico](../PLAN.md) del proyecto.
