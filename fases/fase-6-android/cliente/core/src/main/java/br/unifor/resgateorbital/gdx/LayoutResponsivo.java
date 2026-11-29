package br.unifor.resgateorbital.gdx;

/** Quantos pixels vale um ponto da interface, no computador e no celular. */
public final class LayoutResponsivo {
    private LayoutResponsivo() {
    }

    public static float escala(int largura, int altura, boolean toque) {
        double escala = toque
                // No celular os alvos precisam ficar grandes: o lado menor vale 620 pontos.
                ? limitar(Math.min(largura, altura) / 620.0, 0.9, 3.0)
                : limitar(Math.min(altura / 760.0, largura / 1080.0), 0.62, 2.0);
        return (float) escala;
    }

    private static double limitar(double valor, double minimo, double maximo) {
        return Math.max(minimo, Math.min(maximo, valor));
    }
}
