package graficas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import controller.SimulacionController;
import models.DatosExponencial;
import models.DatosGrafica;
import models.DatosUniforme;
import models.Estadisticas;
import models.ExperimentoLambda;

public final class SimulacionView extends JFrame {
    private final Map<String, JLabel> etiquetas = new HashMap<>();
    private final JTabbedPane pestanas = new JTabbedPane();
    private final JTextField campoLambda = new JTextField("0.5", 8);
    private final JLabel estado = new JLabel(
            "Listo. La simulación inicial se ejecuta al abrir la aplicación.");
    private final ChartPanel graficaUniforme = new ChartPanel();
    private final ChartPanel graficaExponencial = new ChartPanel();
    private final ChartPanel graficaComparacion = new ChartPanel();
    private JTable tablaUniformes;
    private JTable tablaTransformada;
    private JTable tablaComparativa;
    private SimulacionController controlador;

    public SimulacionView() {
        configurarVentana();
        construirInterfaz();
    }

    private void configurarVentana() {
        setTitle("APE 008 — Transformada Inversa | Simulación");
        setSize(1280, 820);
        setMinimumSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(243, 246, 250));
    }

    private void construirInterfaz() {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(new Color(18, 60, 105));
        cabecera.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel titulo = new JLabel("APE 008 — Generación de variables aleatorias");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        JLabel subtitulo = new JLabel(
                "Asignatura: Simulación  |  Tema: método de Transformada Inversa");
        subtitulo.setForeground(new Color(217, 231, 245));
        cabecera.add(titulo, BorderLayout.NORTH);
        cabecera.add(subtitulo, BorderLayout.SOUTH);
        add(cabecera, BorderLayout.NORTH);

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        barra.setBackground(new Color(18, 60, 105));
        barra.add(crearBoton("Generar uniformes", () -> controlador.generarUniformes()));
        barra.add(crearBoton("Transformar", () -> controlador.transformar()));
        barra.add(crearBoton("Calcular estadísticas", () -> controlador.calcularEstadisticas()));
        barra.add(crearBoton("Mostrar gráficas", () -> controlador.mostrarGraficas()));
        barra.add(crearBoton("Comparar λ", () -> controlador.compararLambdas()));
        barra.add(crearBoton("Nueva simulación", () -> controlador.nuevaSimulacion()));
        estado.setForeground(new Color(217, 231, 245));
        barra.add(estado);
        add(barra, BorderLayout.SOUTH);

        construirPestanas();
        add(pestanas, BorderLayout.CENTER);
    }

    private void construirPestanas() {
        pestanas.addTab("Distribución uniforme", construirUniforme());
        pestanas.addTab("Transformada inversa", construirTransformada());
        pestanas.addTab("Distribución exponencial", construirExponencial());
        pestanas.addTab("Comparación de λ", construirComparacion());
    }

    private java.awt.Component construirUniforme() {
        JPanel campos = campos(
                new String[] {"Cantidad", "Media experimental", "Varianza experimental",
                        "Valor mínimo", "Valor máximo", "Semilla"},
                new String[] {"uniform_cantidad", "uniform_media", "uniform_varianza",
                        "uniform_minimo", "uniform_maximo", "uniform_semilla"}
        );
        tablaUniformes = crearTabla(new String[] {"#", "Valor U", "Valor X"}, 10);
        JPanel izquierda = new JPanel(new BorderLayout(8, 8));
        izquierda.add(tarjeta("Resultados de la muestra", campos), BorderLayout.NORTH);
        izquierda.add(tarjeta("Primeros 10 valores",
                new JScrollPane(tablaUniformes)), BorderLayout.CENTER);
        JSplitPane divisor = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                izquierda, tarjeta("Histograma uniforme", graficaUniforme));
        divisor.setResizeWeight(0.34);
        return divisor;
    }

    private java.awt.Component construirTransformada() {
        JPanel izquierda = new JPanel();
        izquierda.setLayout(new BoxLayout(izquierda, BoxLayout.Y_AXIS));
        izquierda.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel formula = new JLabel("X = -ln(1 - U) / λ");
        formula.setFont(new Font("Serif", Font.BOLD, 22));
        formula.setForeground(new Color(18, 60, 105));
        formula.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        izquierda.add(formula);
        JPanel entrada = new JPanel(new FlowLayout(FlowLayout.LEFT));
        entrada.setOpaque(false);
        entrada.add(new JLabel("Ingrese λ (mayor que cero):"));
        entrada.add(campoLambda);
        entrada.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        izquierda.add(entrada);
        JButton ejecutar = crearBoton("Ejecutar Transformada Inversa",
                () -> controlador.transformar());
        ejecutar.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        izquierda.add(ejecutar);
        JPanel resultados = campos(
                new String[] {"λ utilizado", "Variables generadas", "Valor mínimo", "Valor máximo"},
                new String[] {"transformada_lambda", "transformada_cantidad",
                        "transformada_minimo", "transformada_maximo"}
        );
        resultados.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        izquierda.add(resultados);

        tablaTransformada = crearTabla(new String[] {"#", "Valor X"}, 10);
        JPanel derecha = tarjeta("Primeros 10 valores exponenciales",
                new JScrollPane(tablaTransformada));
        JSplitPane divisor = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                izquierda, derecha);
        divisor.setResizeWeight(0.45);
        return divisor;
    }

    private java.awt.Component construirExponencial() {
        JPanel campos = campos(
                new String[] {"λ", "Media experimental", "Media teórica",
                        "Varianza experimental", "Varianza teórica",
                        "Error media (%)", "Error varianza (%)"},
                new String[] {"exponencial_lambda", "exponencial_media_exp",
                        "exponencial_media_teo", "exponencial_varianza_exp",
                        "exponencial_varianza_teo", "exponencial_error_media",
                        "exponencial_error_varianza"}
        );
        JPanel izquierda = new JPanel(new BorderLayout(8, 8));
        izquierda.add(tarjeta("Medidas estadísticas", campos), BorderLayout.NORTH);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(crearBoton("Calcular estadísticas", () -> controlador.calcularEstadisticas()));
        botones.add(crearBoton("Mostrar gráficas", () -> controlador.mostrarGraficas()));
        izquierda.add(botones, BorderLayout.SOUTH);
        JSplitPane divisor = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                izquierda, tarjeta("Histograma y densidad teórica", graficaExponencial));
        divisor.setResizeWeight(0.34);
        return divisor;
    }

    private java.awt.Component construirComparacion() {
        tablaComparativa = crearTabla(new String[] {"λ", "μ teórica", "μ experimental",
                "σ² teórica", "σ² experimental", "Error μ (%)", "Error σ² (%)"}, 7);
        JPanel izquierda = new JPanel(new BorderLayout(8, 8));
        izquierda.add(tarjeta("Tabla estadística comparativa",
                new JScrollPane(tablaComparativa)), BorderLayout.CENTER);
        JLabel explicacion = new JLabel(
                "<html>Al aumentar λ, la media 1/λ y la varianza 1/λ² disminuyen.</html>");
        explicacion.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
        izquierda.add(explicacion, BorderLayout.NORTH);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(crearBoton("Comparar valores de λ", () -> controlador.compararLambdas()));
        botones.add(crearBoton("Nueva simulación", () -> controlador.nuevaSimulacion()));
        izquierda.add(botones, BorderLayout.SOUTH);
        JSplitPane divisor = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                izquierda, tarjeta("Distribuciones λ = 0.5, 1.0 y 2.0", graficaComparacion));
        divisor.setResizeWeight(0.48);
        return divisor;
    }

    private JButton crearBoton(String texto, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.addActionListener(evento -> accion.run());
        return boton;
    }

    private JPanel campos(String[] nombres, String[] claves) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.insets = new Insets(3, 6, 3, 6);
        restricciones.anchor = GridBagConstraints.WEST;
        for (int indice = 0; indice < nombres.length; indice++) {
            restricciones.gridx = 0;
            restricciones.gridy = indice;
            restricciones.weightx = 0;
            restricciones.fill = GridBagConstraints.NONE;
            panel.add(new JLabel(nombres[indice]), restricciones);
            JLabel valor = new JLabel("—");
            valor.setForeground(new Color(18, 60, 105));
            valor.setFont(new Font("SansSerif", Font.BOLD, 11));
            etiquetas.put(claves[indice], valor);
            restricciones.gridx = 1;
            restricciones.weightx = 1;
            restricciones.fill = GridBagConstraints.HORIZONTAL;
            panel.add(valor, restricciones);
        }
        return panel;
    }

    private JPanel tarjeta(String titulo, java.awt.Component contenido) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(203, 216, 230)),
                titulo,
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12),
                new Color(18, 60, 105)));
        panel.add(contenido, BorderLayout.CENTER);
        return panel;
    }

    private JTable crearTabla(String[] columnas, int altura) {
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(22);
        tabla.setPreferredScrollableViewportSize(new Dimension(360, altura * 22));
        return tabla;
    }

    private void llenarTabla(JTable tabla, Object[][] filas) {
        DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
        modelo.setRowCount(0);
        for (Object[] fila : filas) {
            modelo.addRow(fila);
        }
    }

    public void setControlador(SimulacionController controlador) {
        this.controlador = controlador;
    }

    public void mostrarMensaje(String texto, String tipo) {
        estado.setText(texto);
        Color color = switch (tipo) {
            case "error" -> new Color(255, 179, 179);
            case "advertencia" -> new Color(255, 224, 138);
            case "exito" -> new Color(183, 228, 199);
            default -> new Color(217, 231, 245);
        };
        estado.setForeground(color);
    }

    public String lambdaTexto() {
        return campoLambda.getText().trim();
    }

    public void fijarLambda(double lambda) {
        campoLambda.setText(String.format(Locale.US, "%g", lambda));
    }

    public void fijarTextoLambda(String texto) {
        campoLambda.setText(texto);
    }

    public String mensajeEstado() {
        return estado.getText();
    }

    public void seleccionarPestana(int indice) {
        pestanas.setSelectedIndex(indice);
    }

    public int pestanaSeleccionada() {
        return pestanas.getSelectedIndex();
    }

    public Map<String, ChartPanel> getGraficas() {
        return Map.of(
                "uniforme", graficaUniforme,
                "exponencial", graficaExponencial,
                "comparacion", graficaComparacion
        );
    }

    public JFrame getFrame() {
        return this;
    }

    public void actualizarSemilla(Long semilla) {
        etiquetas.get("uniform_semilla").setText(
                semilla == null ? "Aleatoria" : String.valueOf(semilla));
    }

    public void actualizarUniforme(DatosUniforme datos, DatosGrafica grafica) {
        var resumen = datos.getResumen();
        etiquetas.get("uniform_cantidad").setText(
                String.format(Locale.US, "%,d", resumen.getCantidad()));
        etiquetas.get("uniform_media").setText(String.format(Locale.US, "%.6f", resumen.getMedia()));
        etiquetas.get("uniform_varianza").setText(
                String.format(Locale.US, "%.6f", resumen.getVarianza()));
        etiquetas.get("uniform_minimo").setText(String.format(Locale.US, "%.10f", resumen.getMinimo()));
        etiquetas.get("uniform_maximo").setText(String.format(Locale.US, "%.10f", resumen.getMaximo()));
        double[] primeros = resumen.getPrimeros();
        Object[][] filas = new Object[primeros.length][3];
        for (int indice = 0; indice < primeros.length; indice++) {
            filas[indice] = new Object[] {indice + 1,
                    String.format(Locale.US, "%.10f", primeros[indice]), ""};
        }
        llenarTabla(tablaUniformes, filas);
        graficaUniforme.setDatos(grafica);
    }

    public void actualizarTransformada(DatosExponencial datos) {
        fijarLambda(datos.getLambda());
        var resumen = datos.getResumen();
        etiquetas.get("transformada_lambda").setText(
                String.format(Locale.US, "%g", datos.getLambda()));
        etiquetas.get("transformada_cantidad").setText(
                String.format(Locale.US, "%,d", resumen.getCantidad()));
        etiquetas.get("transformada_minimo").setText(
                String.format(Locale.US, "%.10f", resumen.getMinimo()));
        etiquetas.get("transformada_maximo").setText(
                String.format(Locale.US, "%.10f", resumen.getMaximo()));
        double[] primeros = resumen.getPrimeros();
        Object[][] filas = new Object[primeros.length][2];
        for (int indice = 0; indice < primeros.length; indice++) {
            filas[indice] = new Object[] {indice + 1,
                    String.format(Locale.US, "%.10f", primeros[indice])};
        }
        llenarTabla(tablaTransformada, filas);
    }

    public void actualizarExponencial(DatosExponencial datos, DatosGrafica grafica) {
        Estadisticas estadisticas = datos.getEstadisticas();
        etiquetas.get("exponencial_lambda").setText(String.format(Locale.US, "%g", datos.getLambda()));
        etiquetas.get("exponencial_media_exp").setText(
                String.format(Locale.US, "%.6f", estadisticas.getMediaExperimental()));
        etiquetas.get("exponencial_media_teo").setText(
                String.format(Locale.US, "%.6f", estadisticas.getMediaTeorica()));
        etiquetas.get("exponencial_varianza_exp").setText(
                String.format(Locale.US, "%.6f", estadisticas.getVarianzaExperimental()));
        etiquetas.get("exponencial_varianza_teo").setText(
                String.format(Locale.US, "%.6f", estadisticas.getVarianzaTeorica()));
        etiquetas.get("exponencial_error_media").setText(
                String.format(Locale.US, "%.4f %%", estadisticas.getErrorMediaPct()));
        etiquetas.get("exponencial_error_varianza").setText(
                String.format(Locale.US, "%.4f %%", estadisticas.getErrorVarianzaPct()));
        graficaExponencial.setDatos(grafica);
    }

    public void actualizarComparacion(List<ExperimentoLambda> experimentos, DatosGrafica grafica) {
        Object[][] filas = new Object[experimentos.size()][7];
        for (int indice = 0; indice < experimentos.size(); indice++) {
            filas[indice] = experimentos.get(indice).getEstadisticas().filaTabla();
        }
        llenarTabla(tablaComparativa, filas);
        graficaComparacion.setDatos(grafica);
    }

    public void actualizarTablaPrimeros(double[] uniformes, double[] exponenciales) {
        Object[][] filas = new Object[uniformes.length][3];
        for (int indice = 0; indice < uniformes.length; indice++) {
            filas[indice] = new Object[] {indice + 1,
                    String.format(Locale.US, "%.10f", uniformes[indice]),
                    String.format(Locale.US, "%.10f", exponenciales[indice])};
        }
        llenarTabla(tablaUniformes, filas);
    }

    public int cantidadPestanas() {
        return pestanas.getTabCount();
    }

    public int cantidadBotones() {
        int total = 0;
        for (java.awt.Component componente : getComponents()) {
            total += contarBotones(componente);
        }
        return total;
    }

    private int contarBotones(java.awt.Component componente) {
        int total = componente instanceof JButton ? 1 : 0;
        if (componente instanceof java.awt.Container contenedor) {
            for (java.awt.Component hijo : contenedor.getComponents()) {
                total += contarBotones(hijo);
            }
        }
        return total;
    }
}
