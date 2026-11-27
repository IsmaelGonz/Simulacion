package models;

/** Pares (x, y) de una curva de densidad. */
public final class CurvaData {
    private final double[] x;
    private final double[] y;

    public CurvaData(double[] x, double[] y) {
        this.x = x;
        this.y = y;
    }

    public double[] getX() {
        return x;
    }

    public double[] getY() {
        return y;
    }
}
