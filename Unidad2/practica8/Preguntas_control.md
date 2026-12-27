# Preguntas de control — APE 008

## 1. ¿Por qué es necesario generar primero números aleatorios uniformes para aplicar el método de la Transformada Inversa?

El método parte de la propiedad fundamental de la función de distribución acumulada: si `X` tiene FDC `F`, entonces `F(X)` se distribuye uniformemente en `(0,1)`. Por ello, el camino inverso consiste en tomar un valor uniforme `U` y convertirlo en `X` mediante `X = F⁻¹(U)`. Los generadores pseudoaleatorios producen uniformes; la transformada inversa es el mecanismo que los adapta a la distribución deseada.

## 2. ¿Qué relación existe entre la función de distribución acumulada y su función inversa?

La FDC `F(x) = P(X ≤ x)` es monótona no decreciente y lleva valores de la variable al intervalo `[0,1]`. Su inversa generalizada se define como `F⁻¹(u) = inf{x : F(x) ≥ u}`. Cuando `F` es continua y estrictamente creciente, la inversa ordinaria cumple `F(F⁻¹(u)) = u`. Así, si `U ~ U(0,1)`, entonces `X = F⁻¹(U)` tiene exactamente la distribución `F`. En la exponencial, `F(x) = 1 - e⁻λx` y `F⁻¹(u) = -ln(1 - u)/λ`.

## 3. ¿Por qué la distribución exponencial presenta una mayor concentración de valores cerca de cero?

Porque su densidad `f(x) = λe⁻λx` alcanza su valor máximo en `x = 0` y decrece de forma exponencial a medida que `x` aumenta. Esto significa que los intervalos cortos entre eventos son más probables que los largos. Además, la exponencial posee la propiedad de memoria: el tiempo adicional de espera no depende del tiempo ya transcurrido, lo que refuerza la concentración de observaciones pequeñas.

## 4. ¿Qué sucede con la media y la varianza cuando aumenta el parámetro λ?

La media teórica es `μ = 1/λ` y la varianza es `σ² = 1/λ²`. Al aumentar `λ`, ambas disminuyen: los eventos ocurren con mayor frecuencia, las esperas son más cortas y presentan menor dispersión. Gráficamente, la curva de densidad es más alta cerca de cero y su cola derecha cae más rápidamente. En la práctica, λ = 0.5, 1.0 y 2.0 producen medias teóricas de 2.00, 1.00 y 0.50, y varianzas de 4.00, 1.00 y 0.25.

## 5. ¿Por qué existen diferencias entre las medidas estadísticas experimentales y las teóricas?

Porque los valores experimentales provienen de una muestra finita de 10 000 observaciones generadas por un algoritmo pseudoaleatorio, no de toda la población teórica. Cada muestra presenta fluctuaciones de muestreo: algunos valores son algo más altos o más bajos de lo esperado. Por la ley de los grandes números, al aumentar el tamaño de la muestra las diferencias suelen reducirse. La elección de la varianza poblacional (`ddof = 0`) también debe ser consistente con `σ² = 1/λ²` para que la comparación sea válida.

## 6. ¿Qué ventajas ofrece el método de la Transformada Inversa frente a la generación directa de variables aleatorias?

Ofrece un procedimiento general y sistemático: una vez conocida la FDC y su inversa, cualquier distribución continua unidimensional puede generarse a partir de uniformes. No necesita métodos de rechazo ni constantes de ajuste, conserva exactamente la forma teórica de la distribución y es fácil de implementar y reproducir. Su principal limitación es que requiere una inversa analítica o una aproximación numérica de la FDC.

## 7. ¿En qué situaciones reales podría utilizarse una distribución exponencial para modelar tiempos de espera?

Se emplea cuando los eventos ocurren de forma independiente y con una tasa constante `λ`. Por ejemplo: tiempo entre llegadas de clientes a una fila, entre llamadas a un centro de atención, entre solicitudes a un servidor web, entre fallos de un componente con tasa de falla constante o entre vehículos que pasan por un punto de control. En todos esos casos, `X` representa el intervalo aleatorio entre dos eventos consecutivos.
