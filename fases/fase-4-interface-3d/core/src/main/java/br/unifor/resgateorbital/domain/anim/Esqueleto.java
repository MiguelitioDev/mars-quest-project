package br.unifor.resgateorbital.domain.anim;

import br.unifor.resgateorbital.domain.geo.Vetor3;

/**
 * Medidas do astronauta em repouso: x para a direita, y para cima, z para tras, com os pes em y = 0.
 */
public final class Esqueleto {
    private final Vetor3[] juntas;
    private final Vetor3[] solas;
    private final Vetor3[] bocais;

    /**
     * @param juntas inicio de cada osso, na ordem de {@link Osso}
     * @param solas calcanhar e ponta do pe esquerdo, depois do direito
     * @param bocais saidas do jato embaixo da mochila, esquerda e direita
     */
    public Esqueleto(Vetor3[] juntas, Vetor3[] solas, Vetor3[] bocais) {
        if (juntas.length != Osso.values().length || solas.length != 4 || bocais.length != 2) {
            throw new IllegalArgumentException("Esqueleto incompleto");
        }
        this.juntas = juntas;
        this.solas = solas;
        this.bocais = bocais;
    }

    /** As medidas do modelo que acompanha o jogo (usadas nos testes). */
    public static Esqueleto padrao() {
        Vetor3[] juntas = new Vetor3[Osso.values().length];
        juntas[Osso.QUADRIL.ordinal()] = new Vetor3(0, 0.749, 0.019);
        juntas[Osso.TRONCO.ordinal()] = new Vetor3(0, 0.879, 0.019);
        juntas[Osso.CABECA.ordinal()] = new Vetor3(0, 1.304, 0);
        for (int s = -1; s <= 1; s += 2) {
            boolean e = s < 0;
            juntas[(e ? Osso.BRACO_E : Osso.BRACO_D).ordinal()] = new Vetor3(0.259 * s, 1.193, 0);
            juntas[(e ? Osso.ANTEBRACO_E : Osso.ANTEBRACO_D).ordinal()] = new Vetor3(0.364 * s, 0.981, -0.007);
            juntas[(e ? Osso.MAO_E : Osso.MAO_D).ordinal()] = new Vetor3(0.398 * s, 0.755, -0.046);
            juntas[(e ? Osso.COXA_E : Osso.COXA_D).ordinal()] = new Vetor3(0.126 * s, 0.703, -0.015);
            juntas[(e ? Osso.CANELA_E : Osso.CANELA_D).ordinal()] = new Vetor3(0.154 * s, 0.435, -0.046);
            juntas[(e ? Osso.PE_E : Osso.PE_D).ordinal()] = new Vetor3(0.176 * s, 0.176, 0);
        }
        Vetor3[] solas = {new Vetor3(-0.19, 0, 0.14), new Vetor3(-0.19, 0, -0.31), new Vetor3(0.19, 0, 0.14),
            new Vetor3(0.19, 0, -0.31)};
        Vetor3[] bocais = {new Vetor3(-0.115, 0.688, 0.278), new Vetor3(0.115, 0.688, 0.278)};
        return new Esqueleto(juntas, solas, bocais);
    }

    public Vetor3 junta(Osso o) {
        return juntas[o.ordinal()];
    }

    Vetor3 sola(int i) {
        return solas[i];
    }

    Vetor3 bocal(int i) {
        return bocais[i];
    }
}
