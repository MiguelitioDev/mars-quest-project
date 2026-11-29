package br.unifor.resgateorbital.application;
import br.unifor.resgateorbital.domain.*;
public record PassageiroVisao(int id, TipoPassageiro tipo, Vetor3 posicao, CondicaoPassageiro condicao,
                              SituacaoPassageiro situacao, float oxigenio) {}
