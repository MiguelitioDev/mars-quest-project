package br.unifor.resgateorbital.gdx;

import br.unifor.resgateorbital.application.FalhaDoRanking;
import br.unifor.resgateorbital.application.PosicaoGlobal;
import br.unifor.resgateorbital.application.RankingGlobal;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

/** Estado da tela do ranking global: carregando, lista ou aviso de servidor fora do ar. */
public final class TelaRankingGlobal {
    private final Executor naInterface;
    private List<PosicaoGlobal> posicoes = List.of();
    private String aviso = "";
    private boolean carregando;

    public TelaRankingGlobal(Executor naInterface) {
        this.naInterface = naInterface;
    }

    public void atualizar(Supplier<RankingGlobal> conexao) {
        if (carregando) {
            return;
        }
        try {
            RankingGlobal ranking = conexao.get();
            carregando = true;
            aviso = "Carregando...";
            ranking.top(10).whenComplete((lista, erro) -> naInterface.execute(() -> {
                carregando = false;
                if (erro == null) {
                    posicoes = lista;
                    aviso = lista.isEmpty() ? "Ainda não há partidas no servidor." : "";
                } else {
                    posicoes = List.of();
                    aviso = TelaEntrada.mensagem(erro);
                }
            }));
        } catch (FalhaDoRanking falha) {
            posicoes = List.of();
            aviso = falha.getMessage();
        }
    }

    public List<PosicaoGlobal> posicoes() {
        return posicoes;
    }

    public String aviso() {
        return aviso;
    }
}
