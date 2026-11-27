package graficas;

import controller.ControladorSimulacion;
import graficas.FigurasComparativasPanel;
import models.ModeloAceptacionRechazo;
import models.ModeloAceptacionRechazo.Distribucion;
import models.ModeloAceptacionRechazo.Resultado;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SingleSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;

public class VistaPrincipal extends JFrame {

    private static final Color AZUL = new Color(30, 64, 120);
    private static final Color AZUL_CLARO = new Color(52, 120, 190);
    private static final Color NARANJA = new Color(226, 126, 34);
    private static final Color VERDE = new Color(34, 150, 110);
    private static final Color ROJO = new Color(204, 72, 72);
    private static final Color FONDO = new Color(244, 247, 252);
    private static final Color TEXTO_SUAVE = new Color(92, 105, 125);
    private static final NumberFormat ENTERO = NumberFormat.getIntegerInstance();
    private static final NumberFormat DECIMAL = NumberFormat.getNumberInstance();

    private final ControladorSimulacion controlador;
    private final JComboBox<String> selectorDistribucion;
    private final JSpinner campoCandidatos;
    private final JTextField CampoSemilla;
    private final JButton botonSimular;
    private final JButton botonTodos;
    private final JButton botonLimpiar;
    private final JLabel etiquetaEstado;
    private final DefaultTableModel modeloTabla;
    private final JTable tablaResultados;
    private final List<Resultado> resultados = new ArrayList<>();
    private final JPanel panelCarteles;

    private final GraficaDensidadPanel graficaDensidad;
    private final GraficaBarrasPanel graficaAceptacion;
    private final GraficaEficienciaPanel graficaEficiencia;
    private final FigurasComparativasPanel figurasComparativas;
    private final JLabel etiquetaDetalleGrafica;
    private Resultado resultadoActual;

    public VistaPrincipal(ControladorSimulacion controlador) {
        super("Práctica 9 — Método de aceptación-rechazo de Von Neumann");
        this.controlador = controlador;
        this.selectorDistribucion = new JComboBox<>(new DefaultComboBoxModel<>(
                new String[]{"f(x) = 2x  (M = 2, R = x)", "f(x) = 3x²  (M = 3, R = x²)"}));
        this.campoCandidatos = new JSpinner(new SpinnerNumberModel(1000, 1, 20_000_000, 1));
        this.CampoSemilla = new JTextField(12);
        this.botonSimular = new JButton("Ejecutar simulación");
        this.botonTodos = new JButton("Ejecutar todos los experimentos");
        this.botonLimpiar = new JButton("Limpiar resultados");
        this.etiquetaEstado = new JLabel("Listo. Introduzca los parámetros y ejecute una simulación.");
        this.modeloTabla = crearModeloTabla();
        this.tablaResultados = new JTable(modeloTabla);
        this.panelCarteles = new JPanel(new GridLayout(1, 5, 10, 0));
        this.graficaDensidad = new GraficaDensidadPanel();
        this.graficaAceptacion = new GraficaBarrasPanel();
        this.graficaEficiencia = new GraficaEficienciaPanel();
        this.figurasComparativas = new FigurasComparativasPanel();
        this.etiquetaDetalleGrafica = new JLabel(" ");
        this.resultadoActual = null;

        configurarVentana();
        configurarEventos();
        construirInterfaz();
    }

    private void configurarVentana() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 920);
        setMinimumSize(new Dimension(1060, 760));
        setLocationRelativeTo(null);
        setBackground(FONDO);
    }

    private void configurarEventos() {
        botonSimular.addActionListener(e -> controlador.ejecutarSimulacion(
                (String) selectorDistribucion.getSelectedItem(),
                campoCandidatos.getValue().toString(),
                CampoSemilla.getText()));
        botonTodos.addActionListener(e -> controlador.ejecutarTodosLosExperimentos(CampoSemilla.getText()));
        botonLimpiar.addActionListener(e -> controlador.limpiarResultados());
        selectorDistribucion.addActionListener(e -> controlador.cambiarDistribucion(
                (String) selectorDistribucion.getSelectedItem()));
    }

    private void construirInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout(12, 12));
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));
        raiz.setBackground(FONDO);
        raiz.add(crearCabecera(), BorderLayout.NORTH);
        raiz.add(crearContenido(), BorderLayout.CENTER);
        raiz.add(crearBarraEstado(), BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout(8, 4));
        cabecera.setBackground(FONDO);
        JLabel titulo = new JLabel("PRÁCTICA 9 — MÉTODO DE ACEPTACIÓN-RECHAZO DE VON NEUMANN");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 19));
        titulo.setForeground(AZUL);
        JLabel descripcion = new JLabel(
                "<html><div style='width:1150px;'>Se generan candidatos X y U uniformes en (0,1). Se calcula "
                        + "R = f(X)/(M·g(X)) y se acepta X si U ≤ R. La eficiencia experimental es E = (NA/NG)·100."
                        + "</div></html>");
        descripcion.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descripcion.setForeground(TEXTO_SUAVE);
        cabecera.add(titulo, BorderLayout.NORTH);
        cabecera.add(descripcion, BorderLayout.CENTER);
        return cabecera;
    }

    private JComponent crearContenido() {
        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(FONDO);
        contenido.add(crearPanelControles());
        contenido.add(Box.createVerticalStrut(12));
        contenido.add(panelCarteles);
        contenido.add(Box.createVerticalStrut(12));
        contenido.add(crearPanelGraficas());
        contenido.add(Box.createVerticalStrut(12));
        contenido.add(crearPanelTabla());
        return contenido;
    }

    private JPanel crearPanelControles() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 8, 8));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 224, 238)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        panel.setBackground(Color.WHITE);

        JPanel primeraFila = new JPanel(new GridLayout(1, 4, 14, 0));
        primeraFila.setBackground(Color.WHITE);
        primeraFila.add(crearCampo("Distribución objetivo", selectorDistribucion));
        primeraFila.add(crearCampo("Número de candidatos (N)", campoCandidatos));
        primeraFila.add(crearCampo("Semilla aleatoria (opcional)", CampoSemilla));
        primeraFila.add(crearCampo("Criterio de aceptación", new JLabel("U ≤ f(X) / M")));

        JPanel segundaFila = new JPanel(new GridLayout(1, 3, 14, 0));
        segundaFila.setBackground(Color.WHITE);
        botonSimular.setBackground(AZUL);
        botonSimular.setForeground(Color.WHITE);
        botonSimular.setFocusPainted(false);
        botonTodos.setBackground(VERDE);
        botonTodos.setForeground(Color.WHITE);
        botonTodos.setFocusPainted(false);
        botonLimpiar.setBackground(new Color(235, 239, 245));
        botonLimpiar.setFocusPainted(false);
        segundaFila.add(botonSimular);
        segundaFila.add(botonTodos);
        segundaFila.add(botonLimpiar);

        panel.add(primeraFila);
        panel.add(segundaFila);
        return panel;
    }

    private JPanel crearCampo(String etiqueta, JComponent componente) {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBackground(Color.WHITE);
        JLabel titulo = new JLabel(etiqueta);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titulo.setForeground(TEXTO_SUAVE);
        panel.add(titulo, BorderLayout.NORTH);
        panel.add(componente, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelCarteles() {
        panelCarteles.setPreferredSize(new Dimension(100, 108));
        for (int i = 0; i < 5; i++) {
            panelCarteles.add(new TarjetaIndicador());
        }
        return panelCarteles;
    }

    private JComponent crearPanelGraficas() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 224, 238)),
                BorderFactory.createEmptyBorder(10, 12, 12, 12)));

        JPanel titulo = new JPanel(new BorderLayout());
        titulo.setBackground(Color.WHITE);
        JLabel etiqueta = new JLabel("Gráficas estadísticas");
        etiqueta.setFont(new Font("Segoe UI", Font.BOLD, 13));
        etiqueta.setForeground(AZUL);
        etiquetaDetalleGrafica.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        etiquetaDetalleGrafica.setForeground(TEXTO_SUAVE);
        titulo.add(etiqueta, BorderLayout.WEST);
        titulo.add(etiquetaDetalleGrafica, BorderLayout.EAST);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Densidad e histograma", graficaDensidad);
        pestanas.addTab("Aceptados y rechazados", graficaAceptacion);
        pestanas.addTab("Comparación de eficiencia", graficaEficiencia);
        pestanas.addTab("Figuras 2x / 3x² (6 paneles)", figurasComparativas);
        SingleSelectionModel modeloSeleccion = pestanas.getModel();

        panel.add(titulo, BorderLayout.NORTH);
        panel.add(pestanas, BorderLayout.CENTER);
        panel.putClientProperty("pestanas", modeloSeleccion);
        return panel;
    }

    private JComponent crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 224, 238)),
                BorderFactory.createEmptyBorder(10, 12, 12, 12)));
        JLabel titulo = new JLabel("Tabla comparativa de experimentos");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titulo.setForeground(AZUL);
        tablaResultados.setRowHeight(24);
        tablaResultados.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaResultados.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        panel.add(titulo, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaResultados), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearBarraEstado() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(232, 238, 247));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        etiquetaEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaEstado.setForeground(AZUL);
        panel.add(etiquetaEstado, BorderLayout.WEST);
        return panel;
    }

    private DefaultTableModel crearModeloTabla() {
        return new DefaultTableModel(new Object[]{
                "Distribución", "N", "Aceptados", "Rechazados",
                "Eficiencia exp. (%)", "Eficiencia teórica (%)", "Diferencia (%)"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public void mostrarResultados(List<Resultado> nuevosResultados) {
        resultados.clear();
        resultados.addAll(nuevosResultados);
        modeloTabla.setRowCount(0);
        for (Resultado r : resultados) {
            modeloTabla.addRow(new Object[]{
                    r.getDistribucion().getEtiqueta(),
                    ENTERO.format(r.getCandidatosGenerados()),
                    ENTERO.format(r.getAceptados()),
                    ENTERO.format(r.getRechazados()),
                    String.format("%.2f", r.getEficienciaExperimental()),
                    String.format("%.2f", r.getEficienciaTeorica()),
                    String.format("%+.2f", r.getDiferenciaEficiencia())
            });
        }
        if (!resultados.isEmpty()) {
            resultadoActual = resultados.get(resultados.size() - 1);
        }
        graficaEficiencia.setResultados(resultados);
        mostrarDetalle(resultadoActual);
    }

    public void mostrarFiguras(List<Resultado> resultados) {
        try {
            figurasComparativas.setResultados(resultados);
        } catch (Exception ex) {
            ex.printStackTrace();
            mostrarError("No se pudieron generar las figuras comparativas: " + ex.getMessage());
        }
    }

    public void mostrarDetalle(Resultado resultado) {
        this.resultadoActual = resultado;
        actualizarCarteles(resultado);
        if (resultado == null) {
            etiquetaDetalleGrafica.setText(" ");
            graficaDensidad.setDatos(null, null, null);
            graficaAceptacion.setDatos(null);
        } else {
            etiquetaDetalleGrafica.setText(String.format(
                    "%s | N = %s | media = %.4f | desv. = %.4f | semilla = %s",
                    resultado.getDistribucion().getEtiqueta(),
                    ENTERO.format(resultado.getCandidatosGenerados()),
                    resultado.getMedia(), resultado.getDesviacion(),
                    resultado.getSemilla() < 0 ? "aleatoria" : String.valueOf(resultado.getSemilla())));
            graficaDensidad.setDatos(resultado,
                    new ModeloAceptacionRechazo().prepararHistograma(resultado, 30),
                    new ModeloAceptacionRechazo().curvaTeorica(resultado.getDistribucion(), 201));
            graficaAceptacion.setDatos(resultado);
        }
        repaint();
    }

    public void limpiar() {
        resultados.clear();
        resultadoActual = null;
        modeloTabla.setRowCount(0);
        actualizarCarteles(null);
        graficaDensidad.setDatos(null, null, null);
        graficaAceptacion.setDatos(null);
        graficaEficiencia.setResultados(List.of());
        figurasComparativas.limpiar();
        etiquetaDetalleGrafica.setText(" ");
        repaint();
    }

    private void actualizarCarteles(Resultado resultado) {
        String[] titulos = {"Total de candidatos", "Candidatos aceptados", "Candidatos rechazados",
                "Eficiencia experimental", "Eficiencia teórica"};
        Color[] colores = {AZUL, VERDE, ROJO, NARANJA, AZUL_CLARO};
        String[] valores = {"—", "—", "—", "—", "—"};
        if (resultado != null) {
            valores[0] = ENTERO.format(resultado.getCandidatosGenerados());
            valores[1] = ENTERO.format(resultado.getAceptados());
            valores[2] = ENTERO.format(resultado.getRechazados());
            valores[3] = String.format("%.2f %%", resultado.getEficienciaExperimental());
            valores[4] = String.format("%.2f %%", resultado.getEficienciaTeorica());
        }
        if (panelCarteles.getComponentCount() < titulos.length) {
            return;
        }
        for (int i = 0; i < titulos.length; i++) {
            TarjetaIndicador tarjeta = (TarjetaIndicador) panelCarteles.getComponent(i);
            tarjeta.actualizar(titulos[i], valores[i], colores[i]);
        }
    }

    public void establecerEstado(String mensaje) {
        etiquetaEstado.setText(mensaje);
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Validación", JOptionPane.ERROR_MESSAGE);
        etiquetaEstado.setText("Error: " + mensaje);
    }

    public void establecerDistribucion(String texto) {
        selectorDistribucion.setSelectedItem(texto);
    }

    public Distribucion distribucionSeleccionada() {
        return Distribucion.fromTexto((String) selectorDistribucion.getSelectedItem());
    }

    private static class TarjetaIndicador extends JPanel {
        private final JLabel titulo = new JLabel();
        private final JLabel valor = new JLabel();

        TarjetaIndicador() {
            setLayout(new BorderLayout(4, 2));
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(215, 224, 238)),
                    BorderFactory.createEmptyBorder(12, 14, 10, 14)));
            titulo.setFont(new Font("Segoe UI", Font.BOLD, 11));
            titulo.setForeground(TEXTO_SUAVE);
            valor.setFont(new Font("Segoe UI", Font.BOLD, 20));
            add(titulo, BorderLayout.NORTH);
            add(valor, BorderLayout.CENTER);
        }

        void actualizar(String texto, String numero, Color color) {
            titulo.setText(texto);
            valor.setText(numero);
            valor.setForeground(color);
        }
    }

    private abstract static class GraficaBase extends JPanel {
        private static final Font FUENTE_EJES = new Font("Segoe UI", Font.PLAIN, 11);

        GraficaBase() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(1100, 330));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                dibujar(g2, getWidth(), getHeight());
            } finally {
                g2.dispose();
            }
        }

        abstract void dibujar(Graphics2D g2, int ancho, int alto);

        void dibujarEjes(Graphics2D g2, Rectangle2D area, String etiquetaX, String etiquetaY) {
            g2.setColor(new Color(220, 226, 235));
            g2.draw(area);
            g2.setColor(TEXTO_SUAVE);
            g2.setFont(FUENTE_EJES);
            g2.drawString(etiquetaX, (int) area.getCenterX() - g2.getFontMetrics().stringWidth(etiquetaX) / 2,
                    (int) (area.getMaxY() + 20));
            Graphics2D giro = (Graphics2D) g2.create();
            giro.translate((int) area.getMinX() - 22, (int) area.getCenterY());
            giro.rotate(-Math.PI / 2);
            giro.drawString(etiquetaY, -giro.getFontMetrics().stringWidth(etiquetaY) / 2, 0);
            giro.dispose();
            g2.drawString("0", (int) area.getMinX() - 4, (int) area.getMaxY() + 13);
            g2.drawString("1", (int) area.getMaxX() - 3, (int) area.getMaxY() + 13);
        }
    }

    private static class GraficaDensidadPanel extends GraficaBase {
        private Resultado resultado;
        private double[][] histograma;
        private double[][] curva;

        void setDatos(Resultado resultado, double[][] histograma, double[][] curva) {
            this.resultado = resultado;
            this.histograma = histograma;
            this.curva = curva;
            repaint();
        }

        @Override
        void dibujar(Graphics2D g2, int ancho, int alto) {
            Rectangle2D area = new Rectangle2D.Double(70, 24, ancho - 110, alto - 70);
            dibujarEjes(g2, area, "Valor de X", "Densidad de probabilidad");
            if (resultado == null || histograma == null || curva == null) {
                dibujarMensaje(g2, area, "Ejecute una simulación para ver el histograma y la densidad.");
                return;
            }

            double maxY = Math.max(3.1, resultado.getDistribucion().getConstanteM() + 0.2);
            for (double[] barra : histograma) {
                maxY = Math.max(maxY, barra[1] * 1.05);
            }
            double escalaY = area.getHeight() / maxY;
            double anchoBarra = area.getWidth() / histograma.length;

            for (int i = 0; i < histograma.length; i++) {
                double altura = histograma[i][1] * escalaY;
                int x = (int) (area.getMinX() + i * anchoBarra) + 1;
                int y = (int) (area.getMaxY() - altura);
                g2.setColor(new Color(52, 120, 190, 165));
                g2.fillRect(x, y, (int) anchoBarra - 2, (int) altura);
            }

            g2.setColor(NARANJA);
            g2.setStroke(new BasicStroke(2.5f));
            int xAnterior = 0;
            int yAnterior = 0;
            for (int i = 0; i < curva.length; i++) {
                int x = (int) (area.getMinX() + curva[i][0] * area.getWidth());
                int y = (int) (area.getMaxY() - curva[i][1] * escalaY);
                if (i > 0) {
                    g2.drawLine(xAnterior, yAnterior, x, y);
                }
                xAnterior = x;
                yAnterior = y;
            }

            int leyendaX = (int) area.getMinX() + 14;
            int leyendaY = (int) area.getMinY() + 16;
            g2.setColor(new Color(52, 120, 190, 165));
            g2.fillRect(leyendaX, leyendaY - 10, 14, 10);
            g2.setColor(TEXTO_SUAVE);
            g2.drawString("Histograma normalizado", leyendaX + 20, leyendaY);
            g2.setColor(NARANJA);
            g2.fillRect(leyendaX + 190, leyendaY - 8, 14, 3);
            g2.setColor(TEXTO_SUAVE);
            g2.drawString("Densidad teórica " + resultado.getDistribucion().getFormula(), leyendaX + 210, leyendaY);
        }
    }

    private static class GraficaBarrasPanel extends GraficaBase {
        private Resultado resultado;

        void setDatos(Resultado resultado) {
            this.resultado = resultado;
            repaint();
        }

        @Override
        void dibujar(Graphics2D g2, int ancho, int alto) {
            Rectangle2D area = new Rectangle2D.Double(70, 24, ancho - 110, alto - 70);
            dibujarEjes(g2, area, "Estado del candidato", "Número de candidatos");
            if (resultado == null) {
                dibujarMensaje(g2, area, "Ejecute una simulación para ver aceptados y rechazados.");
                return;
            }

            int total = Math.max(1, resultado.getCandidatosGenerados());
            double maxY = Math.max(resultado.getAceptados(), resultado.getRechazados()) * 1.12;
            double escalaY = area.getHeight() / maxY;
            double anchoBarra = area.getWidth() / 4.2;
            dibujarBarra(g2, area, escalaY, anchoBarra, 0.9, resultado.getAceptados(), VERDE,
                    "Aceptados", total);
            dibujarBarra(g2, area, escalaY, anchoBarra, 3.1, resultado.getRechazados(), ROJO,
                    "Rechazados", total);
        }

        private void dibujarBarra(Graphics2D g2, Rectangle2D area, double escalaY, double anchoBarra,
                                  double posicion, int valor, Color color, String nombre, int total) {
            double altura = valor * escalaY;
            double x = area.getMinX() + area.getWidth() * posicion / 4.0;
            int y = (int) (area.getMaxY() - altura);
            g2.setColor(color);
            g2.fillRect((int) x, y, (int) anchoBarra, (int) altura);
            g2.setColor(TEXTO_SUAVE);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            String texto = ENTERO.format(valor) + String.format(" (%.1f%%)", 100.0 * valor / total);
            g2.drawString(texto, (int) (x + anchoBarra / 2 - g2.getFontMetrics().stringWidth(texto) / 2),
                    Math.max((int) area.getMinY() + 12, y - 8));
            g2.drawString(nombre,
                    (int) (x + anchoBarra / 2 - g2.getFontMetrics().stringWidth(nombre) / 2),
                    (int) area.getMaxY() + 14);
        }
    }

    private static class GraficaEficienciaPanel extends GraficaBase {
        private List<Resultado> resultados = List.of();

        void setResultados(List<Resultado> resultados) {
            this.resultados = resultados;
            repaint();
        }

        @Override
        void dibujar(Graphics2D g2, int ancho, int alto) {
            Rectangle2D area = new Rectangle2D.Double(70, 24, ancho - 110, alto - 70);
            dibujarEjes(g2, area, "Número de candidatos (N)", "Eficiencia (%)");
            if (resultados.isEmpty()) {
                dibujarMensaje(g2, area, "Ejecute los experimentos para comparar eficiencias.");
                return;
            }

            double escalaY = area.getHeight() / 105.0;
            for (int i = 0; i <= 100; i += 25) {
                int y = (int) (area.getMaxY() - i * escalaY);
                g2.setColor(new Color(235, 239, 245));
                g2.drawLine((int) area.getMinX(), y, (int) area.getMaxX(), y);
                g2.setColor(TEXTO_SUAVE);
                g2.drawString(String.valueOf(i), (int) area.getMinX() - 24, y + 4);
            }

            double paso = area.getWidth() / Math.max(1, resultados.size());
            double anchoBarra = Math.min(34, paso / 3.2);
            for (int i = 0; i < resultados.size(); i++) {
                Resultado r = resultados.get(i);
                double centro = area.getMinX() + paso * (i + 0.5);
                dibujarBarraEficiencia(g2, area, escalaY, centro - anchoBarra - 2, anchoBarra,
                        r.getEficienciaExperimental(), i % 2 == 0 ? AZUL_CLARO : AZUL);
                dibujarBarraEficiencia(g2, area, escalaY, centro + 2, anchoBarra,
                        r.getEficienciaTeorica(), NARANJA);
                String etiqueta = r.getDistribucion().getFormula() + "\n" + r.getCandidatosGenerados();
                g2.setColor(TEXTO_SUAVE);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                String[] lineas = etiqueta.split("\n");
                g2.drawString(lineas[0], (int) (centro - g2.getFontMetrics().stringWidth(lineas[0]) / 2),
                        (int) area.getMaxY() + 14);
                g2.drawString(lineas[1], (int) (centro - g2.getFontMetrics().stringWidth(lineas[1]) / 2),
                        (int) area.getMaxY() + 26);
            }

            g2.setColor(AZUL);
            g2.fillRect((int) area.getMinX() + 12, (int) area.getMinY() + 6, 12, 10);
            g2.setColor(TEXTO_SUAVE);
            g2.drawString("Experimental", (int) area.getMinX() + 30, (int) area.getMinY() + 15);
            g2.setColor(NARANJA);
            g2.fillRect((int) area.getMinX() + 145, (int) area.getMinY() + 6, 12, 10);
            g2.setColor(TEXTO_SUAVE);
            g2.drawString("Teórica", (int) area.getMinX() + 163, (int) area.getMinY() + 15);
        }

        private void dibujarBarraEficiencia(Graphics2D g2, Rectangle2D area, double escalaY,
                                            double x, double ancho, double valor, Color color) {
            int altura = (int) (valor * escalaY);
            g2.setColor(color);
            g2.fillRect((int) x, (int) (area.getMaxY() - altura), (int) ancho, altura);
        }
    }

    private static void dibujarMensaje(Graphics2D g2, Rectangle2D area, String mensaje) {
        g2.setColor(TEXTO_SUAVE);
        g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        g2.drawString(mensaje,
                (int) (area.getCenterX() - g2.getFontMetrics().stringWidth(mensaje) / 2.0),
                (int) area.getCenterY());
    }
}
