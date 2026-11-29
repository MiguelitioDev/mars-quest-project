package br.unifor.resgateorbital.application;
import br.unifor.resgateorbital.domain.Vetor3;
public record AlienVisao(int id, Vetor3 posicao, float orientacaoGraus, int vida, boolean vivo) {}
