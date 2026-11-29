package br.unifor.resgateorbital.application;

import br.unifor.resgateorbital.domain.Dificuldade;
import br.unifor.resgateorbital.domain.Local;
import br.unifor.resgateorbital.domain.TipoMissao;

/** Uma linha do ranking global, como a API devolve. */
public record PosicaoGlobal(int posicao, String usuario, int pontuacao, Dificuldade dificuldade, Local local,
        TipoMissao tipoMissao) {
}
