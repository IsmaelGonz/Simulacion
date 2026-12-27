package graficas;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import models.DatosGrafica;
import models.SerieGrafica;

public final class ChartPanel extends JPanel {
    private static final Color REJILLA = new Color(220, 228, 236);
    private static final Color EJE = new Color(70, 88, 106);
    private DatosGrafica datos;

    public ChartPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new java.awt.Dimension(520, 360));
    }

    public void setDatos(DatosGrafica datosGrafica) {
        this.datos = datosGrafica;
        repaint();
    }

    public DatosGrafica getDatos() {
        return datos;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        pintar(g2, getWidth(), getHeight());
        g2.dispose();
    }

    public void guardar(Path ruta) throws IOException {
        int ancho = Math.max(getWidth(), 520);
        int alto = Math.max(getHeight(), 360);
        BufferedImage imagen = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = imagen.createGraphics();
        pintar(g2, ancho, alto);
        g2.dispose();
        ImageIO.write(imagen, "png", ruta.toFile());
    }

    private void pintar(Graphics2D g2, int ancho, int alto) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, ancho, alto);
        if (datos == null || ancho < 120 || alto < 120) {
            return;
        }
        int izquierda = 72;
        int derecha = 24;
        int superior = 48;
        int inferior = 62;
        int areaAncho = ancho - izquierda - derecha;
        int areaAlto = alto - superior - inferior;
        if (areaAncho <= 10 || areaAlto <= 10) {
            return;
        }

        g2.setColor(new Color(18, 60, 105));
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        FontMetrics tituloMetrica = g2.getFontMetrics();
        String titulo = datos.getTitulo();
        g2.drawString(titulo, (ancho - tituloMetrica.stringWidth(titulo)) / 2, 24);

        double xMax = datos.getxMax() <= 0.0 ? 1.0 : datos.getxMax();
        double yMax = datos.getyMax() <= 0.0 ? 1.0 : datos.getyMax();

        g2.setColor(REJILLA);
        g2.setStroke(new BasicStroke(1f));
        for (int indice = 0; indice <= 5; indice++) {
            int x = izquierda + (int) Math.round(areaAncho * indice / 5.0);
            int y = superior + areaAlto - (int) Math.round(areaAlto * indice / 5.0);
            g2.drawLine(x, superior, x, superior + areaAlto);
            g2.drawLine(izquierda, y, izquierda + areaAncho, y);
        }

        g2.setColor(EJE);
        g2.setStroke(new BasicStroke(1.4f));
        g2.drawLine(izquierda, superior, izquierda, superior + areaAlto);
        g2.drawLine(izquierda, superior + areaAlto, izquierda + areaAncho, superior + areaAlto);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g2.setColor(new Color(82, 102, 122));
        for (int indice = 0; indice <= 5; indice++) {
            double valorX = xMax * indice / 5.0;
            double valorY = yMax * indice / 5.0;
            String textoX = String.format(java.util.Locale.US, "%.2f", valorX);
            String textoY = String.format(java.util.Locale.US, "%.2f", valorY);
            int x = izquierda + (int) Math.round(areaAncho * indice / 5.0);
            int y = superior + areaAlto - (int) Math.round(areaAlto * indice / 5.0);
            g2.drawString(textoX, x - g2.getFontMetrics().stringWidth(textoX) / 2,
                    superior + areaAlto + 16);
            g2.drawString(textoY, izquierda - 8 - g2.getFontMetrics().stringWidth(textoY), y + 4);
        }

        FontMetrics metricaEje = g2.getFontMetrics();
        g2.setColor(new Color(18, 60, 105));
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.drawString(datos.getEtiquetaX(),
                izquierda + (areaAncho - metricaEje.stringWidth(datos.getEtiquetaX())) / 2,
                alto - 14);
        Graphics2D g2Etiqueta = (Graphics2D) g2.create();
        g2Etiqueta.translate(16, superior + areaAlto / 2.0);
        g2Etiqueta.rotate(-Math.PI / 2.0);
        g2Etiqueta.drawString(datos.getEtiquetaY(),
                -metricaEje.stringWidth(datos.getEtiquetaY()) / 2, 0);
        g2Etiqueta.dispose();

        List<SerieGrafica> series = datos.getSeries();
        for (SerieGrafica serie : series) {
            dibujarHistograma(g2, serie, izquierda, superior, areaAncho, areaAlto, xMax, yMax);
            dibujarCurva(g2, serie, izquierda, superior, areaAncho, areaAlto, xMax, yMax);
        }
        dibujarLeyenda(g2, series, izquierda + areaAncho - 178, superior + 12);
    }

    private void dibujarHistograma(Graphics2D g2, SerieGrafica serie, int izquierda,
                                   int superior, int areaAncho, int areaAlto,
                                   double xMax, double yMax) {
        double[] centros = serie.getHistograma().getCentros();
        double[] anchos = serie.getHistograma().getAnchos();
        double[] densidades = serie.getHistograma().getDensidades();
        java.awt.Composite original = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.32f));
        g2.setColor(serie.getColor());
        int base = superior + areaAlto;
        for (int indice = 0; indice < centros.length; indice++) {
            int x = izquierda + (int) Math.round(centros[indice] / xMax * areaAncho
                    - anchos[indice] / xMax * areaAncho / 2.0);
            int ancho = Math.max(1, (int) Math.round(anchos[indice] / xMax * areaAncho));
            int altura = (int) Math.round(densidades[indice] / yMax * areaAlto);
            g2.fillRect(x, base - altura, ancho, altura);
        }
        g2.setComposite(original);
    }

    private void dibujarCurva(Graphics2D g2, SerieGrafica serie, int izquierda,
                              int superior, int areaAncho, int areaAlto,
                              double xMax, double yMax) {
        double[] x = serie.getCurva().getX();
        double[] y = serie.getCurva().getY();
        g2.setColor(serie.getColor());
        g2.setStroke(new BasicStroke(2.2f));
        int anteriorX = 0;
        int anteriorY = 0;
        for (int indice = 0; indice < x.length; indice++) {
            int px = izquierda + (int) Math.round(x[indice] / xMax * areaAncho);
            int py = superior + areaAlto - (int) Math.round(y[indice] / yMax * areaAlto);
            if (indice > 0) {
                g2.drawLine(anteriorX, anteriorY, px, py);
            }
            anteriorX = px;
            anteriorY = py;
        }
    }

    private void dibujarLeyenda(Graphics2D g2, List<SerieGrafica> series, int x, int y) {
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        int fila = 0;
        for (SerieGrafica serie : series) {
            g2.setColor(serie.getColor());
            g2.fillRect(x, y + fila * 30, 14, 9);
            g2.drawString(serie.getNombre() + " (hist.)", x + 20, y + fila * 30 + 9);
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(x, y + fila * 30 + 20, x + 14, y + fila * 30 + 20);
            g2.drawString(serie.getNombre() + " (teórica)", x + 20, y + fila * 30 + 21);
            fila++;
        }
    }
}
