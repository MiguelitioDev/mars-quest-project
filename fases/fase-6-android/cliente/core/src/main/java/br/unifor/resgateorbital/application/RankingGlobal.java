package br.unifor.resgateorbital.application;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Porta do ranking no servidor. Toda chamada é assíncrona para não travar o desenho; as falhas chegam como
 * {@link FalhaDoRanking}.
 */
public interface RankingGlobal {
    CompletableFuture<Void> cadastrar(String usuario, String senha);

    CompletableFuture<Void> entrar(String usuario, String senha);

    /** Há um token válido guardado na memória. */
    boolean autenticado();

    void sair();

    CompletableFuture<Void> registrar(EntradaRanking entrada, int passageirosResgatados, int duracaoSegundos);

    CompletableFuture<List<PosicaoGlobal>> top(int limite);
}
