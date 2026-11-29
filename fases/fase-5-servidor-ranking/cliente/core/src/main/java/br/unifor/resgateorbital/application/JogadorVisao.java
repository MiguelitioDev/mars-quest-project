package br.unifor.resgateorbital.application;
import br.unifor.resgateorbital.domain.*;
public record JogadorVisao(Vetor3 posicao, Vetor3 velocidade, float orientacaoGraus, EstadoJogador estado,
                           int vida, int vidaMaxima, float oxigenio, boolean cambaleando) {}
