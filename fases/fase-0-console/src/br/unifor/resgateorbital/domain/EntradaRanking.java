package br.unifor.resgateorbital.domain;
import java.time.Instant;
public record EntradaRanking(String jogador, int pontuacao, Dificuldade dificuldade, Local local,
                             TipoMissao tipoMissao, Instant registradaEm) {}
