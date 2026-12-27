# Guía de defensa · Práctica 10

La aplicación simula nueve distribuciones, compara sus momentos experimentales con los teóricos y muestra cómo cambia el error con el tamaño muestral. La defensa combina una ejecución en la aplicación de escritorio, la lectura de los resultados y la explicación de cómo se eligió cada modelo. [Guía académica, secciones 2, 5 y 8](guia-practica.pdf) · [Informe](informe/informe.md)

## Reparto y secuencia de la demostración

Se proponen dos minutos por integrante, con preguntas al final. Antes del ensayo, activar el entorno virtual, ejecutar el comando del README y abrir el informe, los CSV y el video de respaldo. En la corrida académica usar 10 000 muestras por distribución, semilla 42, parámetros predeterminados y aceptación-rechazo. [Arranque local](../README.md#instalar-y-arrancar) · [Reparto acordado](TEAM.md#10-defensa-preguntas-de-control-por-integrante)

| Turno | Tema de exposición | Demostración y resultado que conviene explicar |
|---|---|---|
| I1 | Objetivo, arquitectura, validación, Uniforme y Triangular. Preguntas 1 y 4. | En **Simulación individual**, elegir Triangular, mostrar sus tres parámetros y ejecutar **Generación directa** con los valores predeterminados. Identificar el histograma y las dos medias. Explicar la regla $a\le c\le b$ y volver a esta página al final para mostrar que conservó la corrida. |
| I2 | Contratos, Beta, Johnson SU y motor de aceptación-rechazo. Preguntas 3 y 10. | En **Aceptación-rechazo**, elegir Triangular para mostrar 10 000 aceptadas, 20 280 propuestas y 49,31 % experimental frente a 50 % teórico. Explicar por qué se utiliza una propuesta de Cauchy para Johnson SU y por qué su cota arroja otra tasa. |
| I3 | Registro, Erlang, Gamma, media, dispersión e interpretación. Preguntas 5 y 6. | En **Aplicaciones prácticas**, enseñar las fórmulas y parámetros de Erlang y Gamma. Explicar cómo modelan una espera en etapas de igual tasa y una duración positiva con forma fraccionaria, respectivamente. Usar la varianza de Gamma en el informe para ilustrar el error experimental y `ddof=1`. |
| I4 | Exponencial, Poisson, semillas y representación gráfica. Preguntas 2 y 8. | En **Comparación general**, elegir **Aceptación-rechazo**, confirmar n y semilla, pulsar **Ejecutar las nueve** y mostrar la tabla de la guía, la ampliada y el gráfico de Poisson. Explicar la PMF, las dos medias y la relación entre conteos e intervalos de espera. |
| I5 | Normal, comparación, convergencia, exportación e informe. Preguntas 7 y 9. | Descargar el CSV y señalar sus parámetros, método, semilla y tasas. En **Análisis de convergencia**, elegir Normal y aceptación-rechazo con los siete tamaños y 20 réplicas. Mostrar la referencia $1/\sqrt{n}$ y cerrar la demostración con la evidencia de la corrida y sus límites. |

Si el tiempo de exposición es menor, conservar la corrida completa preparada en otra pestaña y ejecutar en vivo la simulación individual y la demostración de la tasa. Los datos de respaldo pertenecen a la corrida oficial. [Tabla](informe/evidencias/tabla-guia.csv) · [Gráficos](informe/informe.md#gráficos-de-las-nueve-distribuciones) · [Video técnico](informe/evidencias/demostracion-tecnica.mp4)

## Arquitectura y flujo de ejecución

1. `app.py` abre la ventana Qt y su navegación lateral por las cinco páginas. Los controles obtienen las distribuciones del registro y construyen los campos con `ParamSpec`. Cada módulo declara una implementación de `Distribution` con momentos, soporte, generador y envolvente cuando aplica.
2. `services/simulation.py` valida los datos y obtiene un generador NumPy con `SeedSequence`. Los flujos se separan por distribución, método y, en convergencia, por tamaño y réplica. La misma configuración en el mismo entorno reproduce las muestras y mantiene su independencia del orden de ejecución.
3. El servicio usa generación directa o ejecuta el motor de aceptación-rechazo. Devuelve un `SimulationResult` con muestras, método, parámetros, semilla y resultados estadísticos. Las tasas se adjuntan para aceptación-rechazo.
4. Los módulos de estadísticas, gráficos y exportación consumen el resultado. Cada página conserva la última corrida mientras la ventana permanece abierta. Así el CSV, el histograma, las medias y la interpretación se refieren a las mismas muestras. [Arquitectura y contratos](PLAN.md#2-arquitectura)

## Fundamentos matemáticos

- La densidad continua se integra para calcular probabilidades y el área total del histograma normalizado es uno antes de cualquier recorte visual. En Poisson la PMF asigna probabilidad a cada entero y las barras indican frecuencias relativas. La CDF $F(x)=P(X\le x)$ se aplica a ambos tipos.
- Se calculan $\bar{x}=\sum_i x_i/n$, $s^2=\sum_i(x_i-\bar{x})^2/(n-1)$ y $s=\sqrt{s^2}$. Los valores teóricos dependen de los parámetros del modelo. Para muestras independientes e idénticamente distribuidas con varianza finita, el error estándar de la media es $\sigma/\sqrt{n}$.
- Uniforme y Triangular tienen soporte acotado por sus extremos. Beta describe proporciones entre 0 y 1. Erlang es Gamma con forma entera y Exponencial corresponde a forma 1. Poisson modela conteos. Johnson SU transforma una Normal y admite asimetría. Normal permite modelar variaciones aproximadamente simétricas. [Fórmulas, parámetros y aplicaciones por modelo](matematica/README.md)

## Aceptación-rechazo y resultados

Sean $f$ el objetivo, $g$ la propuesta y $M$ una cota tal que $f(x)\le M g(x)$. Se generan $X\sim g$ y $U\sim U(0,1)$ de forma independiente. Se acepta $X$ si $\log U<\log f(X)-\log g(X)-\log M$. Integrar o sumar la probabilidad conjunta de propuesta y aceptación da $1/M$. Al condicionar en la aceptación se recupera el objetivo $f$. El muestreador limita el tamaño de los lotes y cuenta hasta la última aceptación requerida. [Algoritmo](matematica/acceptance_rejection.md) · [Cota de Johnson SU](matematica/johnson.md)

La tasa observada es aceptadas sobre propuestas. En la corrida oficial, Triangular dio 49,31 % y Exponencial 50,11 %, ambas con tasa teórica de 50 %. Johnson SU dio 34,50 % frente a 34,61 % teórico. Las diferencias deben leerse en puntos porcentuales. El 50 % es la referencia solicitada en la guía y cada envolvente tiene su propia tasa $1/M$. La interpretación del método oficial y de esta referencia se confirmará con el docente. [Tasas y conteos](informe/evidencias/tasas-de-aceptacion.csv)

La varianza experimental de Gamma fue 10,390260 frente a 10. En Normal, el error absoluto medio de la media bajó de 0,856540 a 0,022061 entre 100 y 100 000 muestras en 20 réplicas por tamaño. La pendiente log-log de −0,523 es cercana a −0,5. El resultado ilustra una tendencia promedio. [Comparación y convergencia](informe/informe.md#influencia-del-tamaño-de-muestra)

## Preguntas de control y respuestas breves

| Pregunta | Respuesta para preparar la exposición |
|---|---|
| 1 · I1 · ¿PDF frente a CDF? | La PDF describe densidad local. Su integral sobre un intervalo da una probabilidad. La CDF da $P(X\le x)$ para variables discretas y continuas. |
| 2 · I4 · ¿Qué representa la esperanza? | Es la media ponderada por probabilidades. Con las condiciones de la ley de los grandes números, el promedio de la muestra se aproxima a ella. |
| 3 · I2 · ¿Qué informa la varianza? | La dispersión cuadrática respecto de la media. Su raíz, la desviación estándar, recupera las unidades originales. |
| 4 · I1 · ¿Qué distingue una variable discreta de una continua? | La discreta toma valores de un conjunto contable y puede dar masa positiva a un punto. En los modelos continuos con densidad, la probabilidad de un punto es cero. |
| 5 · I3 · ¿Media teórica frente a experimental? | La primera depende del modelo y sus parámetros. La segunda es el promedio de la muestra generada. |
| 6 · I3 · ¿Por qué difieren de la teoría las estimaciones? | Los valores y frecuencias de una muestra finita fluctúan por azar. Fijar la semilla reproduce esa realización. |
| 7 · I5 · ¿Qué pasa con la precisión al aumentar n? | El error estándar de la media cae como $1/\sqrt{n}$. Cuadruplicar n lo reduce a la mitad bajo las hipótesis anteriores. |
| 8 · I4 · ¿Dónde usar Poisson? | Para modelar llegadas a un servidor por intervalo o errores por unidad transmitida cuando la intensidad es estable y los eventos cumplen las hipótesis del proceso. |
| 9 · I5 · ¿Qué ventajas ofrece Normal? | Dos parámetros describen centro y dispersión. Su simetría facilita interpretación y aproxima sumas y medias bajo las condiciones del teorema central del límite. |
| 10 · I2 · ¿Por qué elegir el modelo según el fenómeno? | El soporte, la forma, las colas y el mecanismo de generación deben reflejar el fenómeno. Por ejemplo, para llegadas por intervalo importa usar conteos enteros. |

## Preguntas sobre la implementación

- **¿Qué ocurre si un parámetro válido carece de envolvente?** El servicio informa el problema al seleccionar aceptación-rechazo. La generación directa sigue disponible. Un ejemplo es Beta con $\alpha<1$ y la propuesta uniforme prevista.
- **¿Por qué usar logaritmos?** Permiten comparar la probabilidad de aceptación sin dividir densidades muy pequeñas que pueden redondearse a cero.
- **¿Cómo se comprueba que la evidencia pertenece a la misma corrida?** Los consumidores usan los mismos resultados y el manifiesto conserva las huellas SHA-256 de los nueve arreglos. El informe documenta su reproducción con los parámetros y versiones de la corrida.
- **¿Por qué son distintas dos corridas con la misma semilla y métodos diferentes?** Cada método usa un flujo separado y un algoritmo distinto. La igualdad exacta se comprueba para la misma configuración, incluido el método.
- **¿Por qué usar $n-1$ en la varianza experimental?** Estimar la media desde la misma muestra consume un grado de libertad. Con $n-1$, la varianza muestral estima sin sesgo la varianza poblacional bajo muestreo independiente e idénticamente distribuido.

## Ensayo con el equipo

Cada integrante prueba su turno, practica su demostración y responde sus dos preguntas. El equipo confirma la duración, los nombres del informe y el formato de exposición o video requerido por el docente. Luego realiza el ensayo y, si corresponde, graba una demostración con los cinco integrantes. El video técnico de la Fase 3 usa narración sintética y muestra la interfaz anterior. Para el ensayo se usa la aplicación de escritorio. [Video local](informe/evidencias/demostracion-tecnica.mp4) · [Evaluación de la práctica](guia-practica.pdf)
