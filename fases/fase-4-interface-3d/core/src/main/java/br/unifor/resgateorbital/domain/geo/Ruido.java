package br.unifor.resgateorbital.domain.geo;

/** Ruido de valor em 3D, sempre igual para a mesma posicao. */
public final class Ruido {
    private Ruido() {
    }

    private static double sorteio(int x, int y, int z) {
        int h = x * 374761393 + y * 668265263 + z * 1440662683;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h ^ (h >>> 16)) & 0xffffffffL) / 4294967296.0;
    }

    /** Valor de 0 a 1, suave no espaco. */
    public static double em(double x, double y, double z) {
        int xi = (int) Math.floor(x);
        int yi = (int) Math.floor(y);
        int zi = (int) Math.floor(z);
        double u = x - xi;
        double v = y - yi;
        double w = z - zi;
        u = u * u * (3 - 2 * u);
        v = v * v * (3 - 2 * v);
        w = w * w * (3 - 2 * w);
        double a = sorteio(xi, yi, zi);
        double b = sorteio(xi + 1, yi, zi);
        double c = sorteio(xi, yi + 1, zi);
        double d = sorteio(xi + 1, yi + 1, zi);
        double e = sorteio(xi, yi, zi + 1);
        double f = sorteio(xi + 1, yi, zi + 1);
        double g = sorteio(xi, yi + 1, zi + 1);
        double h = sorteio(xi + 1, yi + 1, zi + 1);
        double k = a + (b - a) * u;
        double l = c + (d - c) * u;
        double m = e + (f - e) * u;
        double n = g + (h - g) * u;
        double p = k + (l - k) * v;
        double q = m + (n - m) * v;
        return p + (q - p) * w;
    }
}
