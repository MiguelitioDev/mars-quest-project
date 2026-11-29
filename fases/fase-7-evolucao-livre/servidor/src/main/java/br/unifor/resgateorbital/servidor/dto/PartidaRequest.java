package br.unifor.resgateorbital.servidor.dto;

import br.unifor.resgateorbital.servidor.dominio.Dificuldade;
import br.unifor.resgateorbital.servidor.dominio.Local;
import br.unifor.resgateorbital.servidor.dominio.TipoMissao;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PartidaRequest(
        @NotNull(message = "obrigatória")
        Dificuldade dificuldade,
        @NotNull(message = "obrigatório")
        Local local,
        @NotNull(message = "obrigatório")
        TipoMissao tipoMissao,
        @NotNull(message = "obrigatória")
        @Min(value = 0, message = "deve ser maior ou igual a 0")
        Integer pontuacao,
        @NotNull(message = "obrigatório")
        @Min(value = 0, message = "deve ser maior ou igual a 0")
        Integer passageirosResgatados,
        @NotNull(message = "obrigatória")
        @Min(value = 1, message = "deve ser maior que 0")
        Integer duracaoSegundos
) {
}
