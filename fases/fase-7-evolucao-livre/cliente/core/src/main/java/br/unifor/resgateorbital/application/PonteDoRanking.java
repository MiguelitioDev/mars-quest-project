package br.unifor.resgateorbital.application;

import br.unifor.resgateorbital.domain.Dificuldade;
import br.unifor.resgateorbital.domain.Local;
import br.unifor.resgateorbital.domain.TipoMissao;
import br.unifor.resgateorbital.domain.TipoPassageiro;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Liga a campanha da história ao contrato do domínio: um capítulo concluído vira uma {@link EntradaRanking}.
 * Adapter entre os nomes da história (texto) e os tipos do contrato.
 */
public final class PonteDoRanking {
    private static final Map<String, Local> LOCAIS = Map.of("ares", Local.BASE_ARES, "hellas",
            Local.PLANICIE_HELLAS, "marineris", Local.VALLES_MARINERIS, "olimpo", Local.OLYMPUS_MONS, "polo",
            Local.POLO_SUL, "fobos", Local.FOBOS, "deimos", Local.DEIMOS, "estacao", Local.ESTACAO_ORBITAL);
    private static final Map<String, TipoMissao> TIPOS = Map.of("Transporte", TipoMissao.TRANSPORTE, "Resgate",
            TipoMissao.RESGATE, "Evacuação", TipoMissao.EVACUACAO);

    private final RankingRepository ranking;

    public PonteDoRanking(RankingRepository ranking) {
        this.ranking = Objects.requireNonNull(ranking);
    }

    public static Local local(String id) {
        Local local = LOCAIS.get(id);
        if (local == null) {
            throw new IllegalArgumentException("Local desconhecido na história: " + id);
        }
        return local;
    }

    public static TipoMissao tipo(String nome) {
        TipoMissao tipo = TIPOS.get(nome);
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo de missão desconhecido na história: " + nome);
        }
        return tipo;
    }

    /** Pontos dos passageiros, mais o combustível que sobrou, menos um ponto a cada dez segundos. */
    public static int pontuacao(int passageiros, double combustivel, double segundos) {
        int pontos = passageiros * TipoPassageiro.ASTRONAUTA.pontos() + (int) Math.floor(combustivel)
                - (int) Math.floor(segundos / 10);
        return Math.max(0, pontos);
    }

    public EntradaRanking registrar(String jogador, String local, String tipo, int passageiros, double combustivel,
            double segundos, Instant quando) {
        EntradaRanking entrada = new EntradaRanking(jogador, pontuacao(passageiros, combustivel, segundos),
                Dificuldade.NORMAL, local(local), tipo(tipo), Objects.requireNonNull(quando));
        ranking.registrar(entrada);
        return entrada;
    }

    /** Um arquivo de ranking ilegível não pode derrubar o jogo: devolve a lista vazia. */
    public List<EntradaRanking> top(int limite) {
        try {
            return ranking.top(limite);
        } catch (RuntimeException erro) {
            return List.of();
        }
    }
}
