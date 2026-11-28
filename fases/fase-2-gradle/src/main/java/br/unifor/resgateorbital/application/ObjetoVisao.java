package br.unifor.resgateorbital.application;
import br.unifor.resgateorbital.domain.*;
public record ObjetoVisao(int id, TipoDeObjeto tipo, Vetor3 posicao, boolean ativo) {}
