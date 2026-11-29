package br.unifor.resgateorbital.application;

/** Falha ao falar com o servidor: o código da API ou {@code SEM_CONEXAO} e {@code RESPOSTA_INVALIDA}. */
public final class FalhaDoRanking extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final String codigo;

    public FalhaDoRanking(String codigo, String mensagem) {
        super(mensagem);
        this.codigo = codigo;
    }

    public String codigo() {
        return codigo;
    }
}
