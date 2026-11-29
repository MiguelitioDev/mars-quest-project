package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Vetor3;

/** Qualquer inimigo que uma arma pode atingir. */
public interface Alvo {
    /** O meio do corpo, onde a mira acerta. */
    Vetor3 centro();

    /** Metade da largura, em metros. */
    double raio();

    boolean podeSerAtingido();

    /** Aplica o dano; devolve verdadeiro quando o inimigo acaba de ser neutralizado. */
    boolean atingir(int pontos);

    /** Vida restante, de 0 a 1, para a barra sobre o inimigo. */
    double fracaoDeVida();
}
