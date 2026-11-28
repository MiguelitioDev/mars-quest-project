package br.unifor.resgateorbital.application;
import br.unifor.resgateorbital.domain.Vetor3;
public record NaveVisao(Vetor3 posicao, Vetor3 velocidade, float orientacaoGraus, float combustivel,
                        float combustivelMaximo, int casco, int cascoMaximo, float energia,
                        boolean ancorada, float distanciaRestante) {}
