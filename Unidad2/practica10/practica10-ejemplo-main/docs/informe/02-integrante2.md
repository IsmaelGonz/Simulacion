# I2 · Beta, Johnson SU y aceptación-rechazo

Beta modela una proporción en un intervalo acotado, como la de aciertos de una caché. Johnson SU ajusta asimetría y colas con soporte real, por ejemplo para modelar desviaciones de latencia. En la corrida, Beta obtuvo 40.66 % de aceptación frente a 40.69 % teórico. Johnson SU obtuvo 34.50 % frente a 34.61 %. Sus propuestas y cotas explican esas diferencias con la referencia académica.

Se evaluó la aceptación en escala logarítmica y se contaron las propuestas hasta la 10 000.ª aceptación. El tamaño de lote acota la memoria de trabajo. El motor señala una envolvente numéricamente incompatible o la falta prolongada de progreso. [Beta](../matematica/beta.md) · [Johnson SU y su cota](../matematica/johnson.md) · [Algoritmo](../matematica/acceptance_rejection.md)

## Preguntas de control

**3. ¿Qué información proporciona la varianza sobre el comportamiento de una distribución?** Mide la dispersión cuadrática respecto de la esperanza. Un valor mayor indica que las observaciones típicamente se separan más del centro bajo esa medida. Su unidad es el cuadrado de la variable.

**10. ¿Por qué no todas las distribuciones son apropiadas para cualquier fenómeno?** El soporte, el mecanismo que produce la variable, la asimetría y las colas determinan qué modelos son plausibles. Para un conteo importan los enteros no negativos. Para una proporción, el intervalo unitario. Para tiempos de espera, la forma y el soporte deben ser coherentes con el proceso simulado.
