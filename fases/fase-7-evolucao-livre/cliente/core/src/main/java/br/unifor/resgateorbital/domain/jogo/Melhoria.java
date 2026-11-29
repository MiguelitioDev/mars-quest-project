package br.unifor.resgateorbital.domain.jogo;

/** Melhorias da nave (design do jogo, secao 8). Cada uma tem dois niveis. */
public enum Melhoria {
    TANQUE, CASCO, TREM, AQUECEDOR, MOTOR;

    public static final int NIVEL_MAXIMO = 2;

    /** Preco para subir do nivel atual para o seguinte. */
    public static int preco(int nivelAtual) {
        return nivelAtual == 0 ? 150 : 300;
    }

    public String id() {
        return name().toLowerCase();
    }
}
