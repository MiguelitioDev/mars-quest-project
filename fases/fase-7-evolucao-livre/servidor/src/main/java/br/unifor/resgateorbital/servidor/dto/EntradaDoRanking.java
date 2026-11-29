package br.unifor.resgateorbital.servidor.dto;

import br.unifor.resgateorbital.servidor.dominio.Dificuldade;
import br.unifor.resgateorbital.servidor.dominio.Local;
import br.unifor.resgateorbital.servidor.dominio.TipoMissao;

public record EntradaDoRanking(
        int posicao,
        String usuario,
        int pontuacao,
        Dificuldade dificuldade,
        Local local,
        TipoMissao tipoMissao
) {
}
