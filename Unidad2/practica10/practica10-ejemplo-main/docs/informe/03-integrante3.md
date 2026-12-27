# I3 · Erlang, Gamma y estadística experimental

Con tres etapas independientes de tasa 0.5, Erlang representa un proceso de espera en etapas. Gamma con forma 2.5 y escala 2 describe una duración positiva asimétrica sin atribuirle un número entero de etapas. La media experimental de Erlang fue 6.034641 frente a 6. La varianza experimental de Gamma fue 10.390260 frente a 10.

La varianza experimental usa `ddof=1`. La desviación estándar recupera las unidades originales. El informe compara los tres estadísticos y las tolerancias se aplican con semilla fija. [Erlang](../matematica/erlang.md) · [Gamma](../matematica/gamma.md) · [Resumen estadístico](../matematica/estadistica.md)

## Preguntas de control

**5. ¿Qué diferencia existe entre la media teórica y la media experimental?** La media teórica es la esperanza del modelo y depende de sus parámetros. La experimental es el promedio de las observaciones de una corrida. Es una estimación que cambia con la muestra.

**6. ¿Por qué los resultados de la generación aleatoria no coinciden exactamente con los teóricos?** Una muestra finita asigna frecuencias aleatorias a distintas regiones del soporte. Las diferencias se deben a la variabilidad de esos conteos y valores. La semilla fija reproduce esa realización y permite compararla con la teoría.
