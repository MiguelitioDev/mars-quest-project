package br.unifor.resgateorbital.domain.anim;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Vetor3;

/** Onde cada osso esta neste quadro, no espaco do personagem. */
public final class Postura {
    private final Esqueleto esqueleto;
    private final Giro[] giros = new Giro[Osso.values().length];
    private final Vetor3[] juntas = new Vetor3[Osso.values().length];

    Postura(Esqueleto esqueleto) {
        this.esqueleto = esqueleto;
        for (Osso o : Osso.values()) {
            giros[o.ordinal()] = new Giro();
            juntas[o.ordinal()] = esqueleto.junta(o).copia();
        }
    }

    /**
     * Encadeia os giros de cada osso a partir do quadril.
     *
     * @param locais giro de cada osso em relacao ao pai
     * @param desloca quanto o quadril saiu do lugar de repouso
     */
    void montar(Giro[] locais, Vetor3 desloca) {
        for (Osso o : Osso.values()) {
            int i = o.ordinal();
            int pai = o.pai();
            if (pai < 0) {
                giros[i].set(locais[i]);
                juntas[i].set(esqueleto.junta(o)).somar(desloca);
            } else {
                Osso p = Osso.values()[pai];
                giros[i].set(giros[pai]).vezes(locais[i]);
                juntas[i].set(esqueleto.junta(o)).subtrair(esqueleto.junta(p));
                giros[pai].girar(juntas[i]).somar(juntas[pai]);
            }
        }
    }

    /** Sobe ou desce o corpo inteiro. */
    void erguer(double dy) {
        for (Vetor3 j : juntas) {
            j.y += dy;
        }
    }

    public Giro giro(Osso o) {
        return giros[o.ordinal()];
    }

    public Vetor3 junta(Osso o) {
        return juntas[o.ordinal()];
    }

    /** Leva um ponto do repouso, preso ao osso, para a posicao deste quadro. */
    public Vetor3 levar(Osso o, Vetor3 emRepouso, Vetor3 saida) {
        saida.set(emRepouso).subtrair(esqueleto.junta(o));
        return giros[o.ordinal()].girar(saida).somar(juntas[o.ordinal()]);
    }

    /** Calcanhar (0, 2) e ponta (1, 3) dos pes esquerdo e direito. */
    public Vetor3 sola(int i) {
        return levar(i < 2 ? Osso.PE_E : Osso.PE_D, esqueleto.sola(i), new Vetor3());
    }

    /** Saida do jato: 0 esquerda, 1 direita. */
    public Vetor3 bocal(int i) {
        return levar(Osso.TRONCO, esqueleto.bocal(i), new Vetor3());
    }
}
