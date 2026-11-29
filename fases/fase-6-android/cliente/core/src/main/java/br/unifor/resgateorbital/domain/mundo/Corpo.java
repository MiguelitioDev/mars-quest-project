package br.unifor.resgateorbital.domain.mundo;

import br.unifor.resgateorbital.domain.geo.Vetor3;

/** Um lugar onde se pode pousar e andar: um planeta, uma lua ou o conves de uma estacao. */
public interface Corpo {
    String id();

    String nome();

    /** Gravidade em metros por segundo ao quadrado (valores de jogo). */
    double gravidade();

    /** Verdadeiro quando a gravidade e tao fraca que a nave precisa ser ancorada. */
    boolean precisaAncorar();

    /** Para onde fica "cima" naquele ponto. */
    Vetor3 cima(Vetor3 p, Vetor3 saida);

    /** Altura do ponto acima do chao. */
    double altura(Vetor3 p);

    /** Move o ponto, na vertical, para a altura pedida acima do chao. */
    Vetor3 colocar(Vetor3 p, double altura);

    /** O ponto esta na vizinhanca deste corpo? */
    boolean contem(Vetor3 p);

    /** Impede que quem anda caia para fora. Marte e as luas nao precisam. */
    default void prender(Vetor3 p) {
    }
}
