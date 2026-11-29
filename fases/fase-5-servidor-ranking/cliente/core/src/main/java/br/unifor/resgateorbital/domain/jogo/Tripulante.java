package br.unifor.resgateorbital.domain.jogo;

/** Uma pessoa a resgatar. */
public final class Tripulante extends Andarilho {
    public enum Estado { ESPERANDO, SEGUINDO, EMBARCADO }

    public final String id;
    public final String nome;
    public final int cor;
    public final boolean ferido;
    public Estado estado = Estado.ESPERANDO;
    double preso;

    public Tripulante(String id, String nome, int cor, boolean ferido) {
        this.id = id;
        this.nome = nome;
        this.cor = cor;
        this.ferido = ferido;
    }
}
