# I1 · Validación y muestreo acotado

La validación común exige una semilla entera no negativa, entre 100 y 1 000 000 muestras por corrida y parámetros reales finitos en los límites declarados. Uniforme y Triangular requieren un ancho de intervalo de al menos $10^{-6}$. En Triangular la moda puede coincidir con un extremo. Ambas distribuciones permiten comprobar visualmente el soporte y la forma del histograma.

La Uniforme obtuvo una media de 4.987407 frente a 5. En la Triangular fue 4.342589 frente a 4.333333. Ambas diferencias son pequeñas en comparación con la dispersión de su muestra. La Uniforme puede repartir reintentos en una ventana y la Triangular puede representar una estimación mínima, máxima y más probable de la duración de una tarea. [Uniforme](../matematica/uniform.md) · [Triangular](../matematica/triangular.md)

## Preguntas de control

**1. ¿Cuál es la diferencia entre una función de densidad y una función de distribución acumulada?** La PDF describe densidad local y su integral en un intervalo da la probabilidad de caer allí. La CDF da directamente $F(x)=P(X\le x)$ y existe también para variables discretas. Cuando la distribución tiene densidad, se puede recuperar la PDF derivando la CDF casi en todas partes.

**4. ¿Cuál es la diferencia entre una variable discreta y una continua?** Una variable discreta toma valores de un conjunto contable y puede asignar probabilidad positiva a un valor concreto. Una variable con densidad continua distribuye la probabilidad sobre intervalos. Cada punto aislado tiene probabilidad cero.
