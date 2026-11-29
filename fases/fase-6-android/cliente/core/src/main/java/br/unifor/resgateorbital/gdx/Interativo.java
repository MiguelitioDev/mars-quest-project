package br.unifor.resgateorbital.gdx;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.historia.Historia;
import br.unifor.resgateorbital.domain.jogo.Servico;

/** Algo no chao com que da para interagir: objeto de missao, gerador, terminal ou segredo. */
public final class Interativo {
    public final String id;
    public final String tipo;
    public final String rotulo;
    public final Vetor3 posicao;
    public final Giro giro;
    public final Historia.Segredo segredo;
    /** Segundos ate o gerador poder ser usado de novo. */
    public double espera;

    /** O terminal de base deste objeto, ou nulo se ele nao for um terminal. */
    public Servico servico() {
        return tipo.startsWith("servico:") ? Servico.valueOf(tipo.substring(8)) : null;
    }

    public Interativo(String id, String tipo, String rotulo, Vetor3 posicao, Giro giro, Historia.Segredo segredo) {
        this.id = id;
        this.tipo = tipo;
        this.rotulo = rotulo;
        this.posicao = posicao;
        this.giro = giro;
        this.segredo = segredo;
    }
}
