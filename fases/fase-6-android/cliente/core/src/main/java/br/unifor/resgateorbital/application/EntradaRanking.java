package br.unifor.resgateorbital.application;
import br.unifor.resgateorbital.domain.*;
import java.time.Instant;
public record EntradaRanking(String jogador, int pontuacao, Dificuldade dificuldade, Local local,
                             TipoMissao tipoMissao, Instant registradaEm) {}
