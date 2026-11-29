package br.unifor.resgateorbital.application;
import br.unifor.resgateorbital.domain.*;
public record ResultadoDaMissao(StatusPartida status, int pontuacao, int creditos, int resgatados, float duracaoSegundos) {}
