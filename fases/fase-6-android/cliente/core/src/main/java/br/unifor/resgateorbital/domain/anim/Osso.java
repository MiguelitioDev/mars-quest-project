package br.unifor.resgateorbital.domain.anim;

/**
 * Ossos do astronauta, na mesma ordem de ferramentas/preparar_astronauta.py. O pai sempre vem antes do filho.
 * "E" e "D" sao a esquerda e a direita do personagem.
 */
public enum Osso {
    QUADRIL(-1), TRONCO(0), CABECA(1),
    BRACO_E(1), ANTEBRACO_E(3), MAO_E(4),
    BRACO_D(1), ANTEBRACO_D(6), MAO_D(7),
    COXA_E(0), CANELA_E(9), PE_E(10),
    COXA_D(0), CANELA_D(12), PE_D(13);

    private final int pai;

    Osso(int pai) {
        this.pai = pai;
    }

    /** Posicao do osso pai nesta enumeracao, ou -1 na raiz. */
    public int pai() {
        return pai;
    }
}
