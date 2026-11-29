package br.unifor.resgateorbital.servidor.dto;

import br.unifor.resgateorbital.servidor.dominio.Dificuldade;
import br.unifor.resgateorbital.servidor.dominio.Local;
import br.unifor.resgateorbital.servidor.dominio.TipoMissao;
import java.time.Instant;

public record PartidaResumo(
        Long id,
        Dificuldade dificuldade,
        Local local,
        TipoMissao tipoMissao,
        int pontuacao,
        int passageirosResgatados,
        int duracaoSegundos,
        Instant registradaEm
) {
}
