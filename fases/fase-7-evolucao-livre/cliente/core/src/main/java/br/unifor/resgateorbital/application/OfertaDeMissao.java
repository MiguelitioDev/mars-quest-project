package br.unifor.resgateorbital.application;
import br.unifor.resgateorbital.domain.*;
public record OfertaDeMissao(int id, TipoMissao tipo, Local local, int creditos, String chaveFala) {}
