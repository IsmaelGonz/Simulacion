# I5 · Normal, convergencia y evidencias

La Normal con media 50 y desviación estándar 10 representa variaciones de latencia aproximadamente simétricas. En la corrida oficial obtuvo una media de 50.094817 y una varianza de 99.741538, cercanas a 50 y 100. La tabla y los archivos PNG se construyeron a partir de la misma colección de resultados.

En el experimento de convergencia de la Normal se realizaron 20 réplicas por tamaño mediante aceptación-rechazo. El error absoluto medio bajó de 0.856540 a 0.022061 entre 100 y 100 000 muestras. La pendiente log-log de −0.523 se aproxima a −0.5. El error relativo medio de la varianza pasó de 10.02 % a 0.32 %. [Normal](../matematica/normal.md) · [Datos de convergencia](evidencias/convergencia-normal.csv)

## Preguntas de control

**7. ¿Qué sucede con la precisión de las estimaciones cuando aumenta el número de muestras?** Para observaciones independientes de una misma distribución con varianza finita, el error estándar de la media baja como $\sigma/\sqrt{n}$. Cuadruplicar el tamaño reduce a la mitad ese error estándar. Una realización aislada todavía puede alejarse más del valor teórico por azar.

**9. ¿Qué ventajas ofrece la distribución normal en el modelado de fenómenos aleatorios?** Media y desviación estándar describen su centro y dispersión con dos parámetros. Es simétrica, sus probabilidades se calculan con herramientas ampliamente disponibles y sirve de aproximación para muchas sumas o medias bajo las condiciones del teorema central del límite.
