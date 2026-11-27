# APE 008 — Implementación Java

Aplicación Swing que genera variables exponenciales por el método de Transformada Inversa y verifica los resultados mediante Java2D, tablas y archivos CSV.

## Entorno

- JDK 26.0.1
- Sin dependencias externas
- Interfaz Swing; gráficas Java2D

## Compilación y ejecución

Desde `Practica 8/Java`:

```powershell
$fuentes = @(Get-ChildItem -Path models,graficas,controller -Filter *.java | ForEach-Object { $_.FullName })
javac -encoding UTF-8 -d out Main.java @fuentes
java -cp out Main
```

Verificación automática:

```powershell
java -cp out Main --verificar
```

## Estructura MVC

```text
Java/
├── Main.java
├── models/
│   ├── SimulacionModel.java
│   ├── ResultadosRepository.java
│   ├── Estadisticas.java
│   ├── ResumenMuestra.java
│   ├── DatosUniforme.java
│   ├── DatosExponencial.java
│   ├── DatosGrafica.java
│   ├── SerieGrafica.java
│   ├── HistogramaData.java
│   ├── CurvaData.java
│   ├── ExperimentoLambda.java
│   └── ResultadoSimulacion.java
├── graficas/
│   ├── SimulacionView.java
│   ├── ChartPanel.java
│   └── SimulacionGraficaExportador.java
├── controller/
│   ├── SimulacionController.java
│   └── Verificacion.java
└── resultados/
    ├── graficas/
    └── resultados/
```

| Capa | Responsabilidad |
|---|---|
| Modelo | Genera 10 000 uniformes, aplica `X = -ln(1-U)/λ`, calcula medias, varianzas, errores y prepara histogramas y curvas. |
| Vista | Cuatro pestañas Swing con tablas, métricas, mensajes de validación y gráficas Java2D. |
| Controlador | Valida λ, coordina modelo y vista, guarda CSV/PNG y gestiona errores. |

## Interfaz

La ventana contiene cuatro secciones:

1. Distribución uniforme
2. Transformada inversa
3. Distribución exponencial
4. Comparación de λ

Botones disponibles: generar uniformes, transformar, calcular estadísticas, mostrar gráficas, comparar λ y nueva simulación, además de los botones de sección.

## Algoritmos

- Semilla documentada: `20261127`
- Muestra común: la misma para `λ = 0.5`, `1.0` y `2.0`
- Transformada: `X = -log1p(-U) / λ`
- Media teórica: `1/λ`
- Varianza teórica: `1/λ²`
- Error porcentual: valor absoluto de la diferencia relativa multiplicado por 100

## Resultados

Los archivos se escriben en `resultados/`:

| Archivo | Contenido |
|---|---|
| `resultados/tabla_comparativa.csv` | Comparación de los tres valores de λ |
| `resultados/resumen_estadistico.csv` | Resumen de uniformes y exponencial |
| `resultados/primeros_10_valores.csv` | Primeros 10 valores de ambas distribuciones |
| `resultados/verificacion.txt` | Informe de 28 comprobaciones |

Las gráficas PNG se guardan en `resultados/graficas/`: histograma uniforme, histograma exponencial, comparación y archivos individuales por λ.

## Verificación

`java -cp out Main --verificar` comprueba:

- 10 000 uniformes en `(0,1)`
- 10 000 exponenciales no negativos
- Medias y varianzas teóricas
- Errores porcentuales
- Tres λ obligatorios con muestra uniforme común
- Cuatro pestañas y botones funcionales
- Rechazo de λ = 0, λ negativo y texto no numérico
- Archivos CSV y PNG generados
- Comunicación modelo-vista-controlador

Resultado obtenido: **28/28 pruebas aprobadas**.
