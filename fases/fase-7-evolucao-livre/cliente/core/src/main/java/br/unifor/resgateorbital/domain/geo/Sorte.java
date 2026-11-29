package br.unifor.resgateorbital.domain.geo;

/** Gerador com semente fixa: o mundo nasce sempre igual. */
public final class Sorte {
    private int estado;

    public Sorte(int semente) {
        estado = semente;
    }

    public double proximo() {
        estado = estado * 1664525 + 1013904223;
        return (estado & 0xffffffffL) / 4294967296.0;
    }

    public double entre(double a, double b) {
        return a + (b - a) * proximo();
    }

    public Vetor3 direcao() {
        return new Vetor3(entre(-1, 1), entre(-1, 1), entre(-1, 1)).normalizar();
    }
}
