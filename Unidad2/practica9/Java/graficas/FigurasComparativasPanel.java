package graficas;

import models.ModeloAceptacionRechazo;
import models.ModeloAceptacionRechazo.Distribucion;
import models.ModeloAceptacionRechazo.Resultado;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class FigurasComparativasPanel extends JPanel {

    private final ModeloAceptacionRechazo modelo = new ModeloAceptacionRechazo();
    private final FiguraSeisPaneles figura2x;
    private final FiguraSeisPaneles figura3x2;

    public FigurasComparativasPanel() {
        super(new BorderLayout());
        this.figura2x = new FiguraSeisPaneles(modelo, Distribucion.F_2X);
        this.figura3x2 = new FiguraSeisPaneles(modelo, Distribucion.F_3X2);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Figura f(x) = 2x — 6 paneles", new JScrollPane(figura2x));
        pestanas.addTab("Figura f(x) = 3x² — 6 paneles", new JScrollPane(figura3x2));
        add(pestanas, BorderLayout.CENTER);
    }

    public void setResultados(List<Resultado> resultados) throws IOException {
        figura2x.setResultados(resultados);
        figura3x2.setResultados(resultados);

        File directorio = new File("resultados");
        if (!directorio.exists() && !directorio.mkdirs()) {
            throw new IOException("No se pudo crear el directorio " + directorio.getAbsolutePath());
        }
        figura2x.guardar(new File(directorio, "grafica_distribucion_2x.png"));
        figura3x2.guardar(new File(directorio, "grafica_distribucion_3x2.png"));
    }

    public void limpiar() {
        figura2x.setResultados(List.of());
        figura3x2.setResultados(List.of());
    }
}

final class FiguraSeisPaneles extends JPanel {

    private static final int ANCHO = 1500;
    private static final int ALTO = 820;
    private static final Color AZUL = new Color(30, 64, 120);
    private static final Color AZUL_Borde = new Color(52, 120, 190);
    private static final Color VERDE = new Color(34, 150, 110);
    private static final Color ROJO = new Color(204, 72, 72);
    private static final Color GRIS = new Color(92, 105, 125);
    private static final Color REJILLA = new Color(226, 232, 240);
    private static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font FUENTE_PANEL = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FUENTE_TEXTO = new Font("Segoe UI", Font.PLAIN, 10);

    private final ModeloAceptacionRechazo modelo;
    private final Distribucion distribucion;
    private List<Resultado> resultados = List.of();

    FiguraSeisPaneles(ModeloAceptacionRechazo modelo, Distribucion distribucion) {
        this.modelo = modelo;
        this.distribucion = distribucion;
        setPreferredSize(new Dimension(ANCHO, ALTO));
        setBackground(Color.WHITE);
    }

    void setResultados(List<Resultado> resultados) {
        this.resultados = List.copyOf(resultados);
        repaint();
    }

    void guardar(File archivo) throws IOException {
        BufferedImage imagen = new BufferedImage(ANCHO * 2, ALTO * 2, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = imagen.createGraphics();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, ANCHO * 2, ALTO * 2);
            g2.scale(2, 2);
            dibujar(g2, ANCHO, ALTO);
        } finally {
            g2.dispose();
        }
        ImageIO.write(imagen, "png", archivo);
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

    private void dibujar(Graphics2D g2, int ancho, int alto) {
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, ancho, alto);
        g2.setColor(AZUL);
        g2.setFont(FUENTE_TITULO);
        g2.drawString("Método de aceptación-rechazo — " + distribucion.getEtiqueta(), 46, 48);

        int margenIzquierdo = 60;
        int margenDerecho = 30;
        int margenSuperior = 85;
        int margenInferior = 55;
        int separacionX = 24;
        int separacionY = 34;
        double anchoPanel = (ancho - margenIzquierdo - margenDerecho - 2.0 * separacionX) / 3.0;
        double altoPanel = (alto - margenSuperior - margenInferior - separacionY) / 2.0;

        int[] cantidades = ModeloAceptacionRechazo.CANTIDADES_OBLIGATORIAS;
        for (int i = 0; i < cantidades.length; i++) {
            double x = margenIzquierdo + i * (anchoPanel + separacionX);
            Rectangle2D superior = new Rectangle2D.Double(x, margenSuperior, anchoPanel, altoPanel);
            Rectangle2D inferior = new Rectangle2D.Double(
                    x, margenSuperior + altoPanel + separacionY, anchoPanel, altoPanel);
            Resultado resultado = resultadoPara(cantidades[i]);
            dibujarHistograma(g2, superior, resultado, cantidades[i]);
            dibujarDispersion(g2, inferior, resultado, cantidades[i]);
        }
    }

    private Resultado resultadoPara(int candidatos) {
        for (Resultado resultado : resultados) {
            if (resultado.getDistribucion() == distribucion
                    && resultado.getCandidatosGenerados() == candidatos) {
                return resultado;
            }
        }
        return null;
    }

    private void dibujarHistograma(Graphics2D g2, Rectangle2D celda, Resultado resultado, int candidatos) {
        Rectangle2D area = areaGrafico(celda);
        dibujarMarco(g2, celda, area, titulo(resultado, candidatos), "x", "Densidad f(x)");
        if (resultado == null) {
            dibujarMensaje(g2, area, "Sin datos para N = " + candidatos);
            return;
        }

        double[][] histograma = modelo.prepararHistograma(resultado, 30);
        double[][] curva = modelo.curvaTeorica(distribucion, 201);
        double maxY = Math.max(3.2, distribucion.getConstanteM() + 0.2);
        for (double[] barra : histograma) {
            maxY = Math.max(maxY, barra[1] * 1.1);
        }
        double escalaY = area.getHeight() / maxY;
        double anchoBarra = area.getWidth() / histograma.length;

        g2.setColor(new Color(34, 150, 110, 140));
        for (int i = 0; i < histograma.length; i++) {
            int x = (int) (area.getMinX() + i * anchoBarra) + 1;
            int altura = (int) (histograma[i][1] * escalaY);
            g2.fillRect(x, (int) (area.getMaxY() - altura), (int) anchoBarra - 2, altura);
        }

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2.0f));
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

        dibujarLeyenda(
                g2,
                area,
                new String[]{"Muestras aceptadas", "Teórica " + distribucion.getFormula()},
                new Color[]{VERDE, Color.BLACK},
                new boolean[]{false, false}
        );
    }

    private void dibujarDispersion(Graphics2D g2, Rectangle2D celda, Resultado resultado, int candidatos) {
        Rectangle2D area = areaGrafico(celda);
        dibujarMarco(g2, celda, area, titulo(resultado, candidatos), "X", "M · U");
        if (resultado == null) {
            dibujarMensaje(g2, area, "Sin datos para N = " + candidatos);
            return;
        }

        double[] xs = resultado.getCandidatosX();
        double[] mus = resultado.getCandidatosMU();
        boolean[] estados = resultado.getEstadosAceptacion();
        double escalaY = area.getHeight() / (distribucion.getConstanteM() * 1.05);

        for (int i = 0; i < xs.length; i++) {
            if (!estados[i]) {
                dibujarPunto(g2, area, xs[i], mus[i], escalaY, ROJO);
            }
        }
        for (int i = 0; i < xs.length; i++) {
            if (estados[i]) {
                dibujarPunto(g2, area, xs[i], mus[i], escalaY, VERDE);
            }
        }

        double[][] curva = modelo.curvaTeorica(distribucion, 201);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2.0f));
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

        int yLimite = (int) (area.getMaxY() - distribucion.getConstanteM() * escalaY);
        g2.setColor(AZUL_Borde);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10.0f, new float[]{6.0f, 4.0f}, 0.0f));
        g2.drawLine((int) area.getMinX(), yLimite, (int) area.getMaxX(), yLimite);

        dibujarLeyenda(
                g2,
                area,
                new String[]{
                        "Rechazados (" + String.format(Locale.US, "%,d", resultado.getRechazados()) + ")",
                        "Aceptados (" + String.format(Locale.US, "%,d", resultado.getAceptados()) + ")",
                        "f(x) = " + distribucion.getFormula(),
                        "M · g(x) = " + distribucion.getConstanteM()
                },
                new Color[]{ROJO, VERDE, Color.BLACK, AZUL_Borde},
                new boolean[]{false, false, false, true}
        );
    }

    private void dibujarPunto(Graphics2D g2, Rectangle2D area, double x, double y,
                              double escalaY, Color color) {
        int px = (int) (area.getMinX() + x * area.getWidth());
        int py = (int) (area.getMaxY() - y * escalaY);
        g2.setColor(color);
        g2.fillOval(px - 1, py - 1, 3, 3);
    }

    private Rectangle2D areaGrafico(Rectangle2D celda) {
        return new Rectangle2D.Double(
                celda.getMinX() + 52,
                celda.getMinY() + 34,
                celda.getWidth() - 70,
                celda.getHeight() - 74
        );
    }

    private void dibujarMarco(Graphics2D g2, Rectangle2D celda, Rectangle2D area,
                              String titulo, String etiquetaX, String etiquetaY) {
        g2.setColor(new Color(215, 224, 238));
        g2.setStroke(new BasicStroke(1.0f));
        g2.draw(celda);

        g2.setColor(GRIS);
        g2.setFont(FUENTE_PANEL);
        g2.drawString(titulo, (int) celda.getMinX() + 8, (int) celda.getMinY() + 21);

        g2.setColor(REJILLA);
        for (int i = 0; i <= 4; i++) {
            int y = (int) (area.getMinY() + i * area.getHeight() / 4.0);
            g2.drawLine((int) area.getMinX(), y, (int) area.getMaxX(), y);
        }
        for (int i = 0; i <= 4; i++) {
            int x = (int) (area.getMinX() + i * area.getWidth() / 4.0);
            g2.drawLine(x, (int) area.getMinY(), x, (int) area.getMaxY());
        }
        g2.setColor(GRIS);
        g2.draw(area);

        g2.setFont(FUENTE_TEXTO);
        g2.drawString("0", (int) area.getMinX() - 4, (int) area.getMaxY() + 14);
        String finX = "1";
        g2.drawString(finX, (int) area.getMaxX() - g2.getFontMetrics().stringWidth(finX) / 2,
                (int) area.getMaxY() + 14);
        g2.drawString(etiquetaX,
                (int) area.getCenterX() - g2.getFontMetrics().stringWidth(etiquetaX) / 2,
                (int) area.getMaxY() + 29);

        Graphics2D giro = (Graphics2D) g2.create();
        giro.translate((int) area.getMinX() - 38, (int) area.getCenterY());
        giro.rotate(-Math.PI / 2);
        giro.setColor(GRIS);
        giro.setFont(FUENTE_TEXTO);
        giro.drawString(etiquetaY, -giro.getFontMetrics().stringWidth(etiquetaY) / 2, 0);
        giro.dispose();
    }

    private void dibujarLeyenda(Graphics2D g2, Rectangle2D area, String[] textos,
                                Color[] colores, boolean[] discontinuo) {
        g2.setFont(FUENTE_TEXTO);
        int altura = textos.length * 14 + 8;
        int anchura = 20;
        for (String texto : textos) {
            anchura = Math.max(anchura, g2.getFontMetrics().stringWidth(texto) + 30);
        }
        int x = (int) area.getMinX() + 8;
        int y = (int) area.getMinY() + 6;
        Color anterior = g2.getColor();
        java.awt.Stroke trazoAnterior = g2.getStroke();
        g2.setColor(new Color(255, 255, 255, 220));
        g2.fillRect(x, y, anchura, altura);
        g2.setColor(new Color(215, 224, 238));
        g2.drawRect(x, y, anchura, altura);

        for (int i = 0; i < textos.length; i++) {
            int fila = y + 14 + i * 14;
            g2.setColor(colores[i]);
            if (discontinuo[i]) {
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        10.0f, new float[]{4.0f, 3.0f}, 0.0f));
                g2.drawLine(x + 5, fila - 3, x + 21, fila - 3);
            } else {
                g2.fillRect(x + 5, fila - 7, 10, 8);
            }
            g2.setColor(GRIS);
            g2.drawString(textos[i], x + 23, fila);
        }
        g2.setColor(anterior);
        g2.setStroke(trazoAnterior);
    }

    private void dibujarMensaje(Graphics2D g2, Rectangle2D area, String mensaje) {
        g2.setColor(GRIS);
        g2.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        g2.drawString(mensaje,
                (int) area.getCenterX() - g2.getFontMetrics().stringWidth(mensaje) / 2,
                (int) area.getCenterY());
    }

    private String titulo(Resultado resultado, int candidatos) {
        if (resultado == null) {
            return "N = " + candidatos + " | sin datos";
        }
        return String.format(Locale.US, "N = %,d | Efic: %.2f%%",
                candidatos, resultado.getEficienciaExperimental());
    }
}
