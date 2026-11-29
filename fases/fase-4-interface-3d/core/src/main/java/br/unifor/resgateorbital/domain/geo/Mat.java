package br.unifor.resgateorbital.domain.geo;

/** Contas usadas em toda parte. */
public final class Mat {
    private Mat() {
    }

    public static double limitar(double v, double min, double max) {
        return v < min ? min : v > max ? max : v;
    }

    public static double misturar(double a, double b, double k) {
        return a + (b - a) * k;
    }

    /** 0 antes de a, 1 depois de b, com transicao suave. Aceita a maior que b para inverter. */
    public static double rampa(double a, double b, double x) {
        double t = limitar((x - a) / (b - a), 0, 1);
        return t * t * (3 - 2 * t);
    }

    /** Fracao a avancar neste quadro para aproximar um valor do alvo, independente da taxa de quadros. */
    public static double suave(double rapidez, double dt) {
        return 1 - Math.exp(-rapidez * dt);
    }
}
