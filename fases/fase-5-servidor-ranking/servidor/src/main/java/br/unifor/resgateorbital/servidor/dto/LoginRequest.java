package br.unifor.resgateorbital.servidor.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "obrigatório")
        String usuario,
        @NotBlank(message = "obrigatória")
        String senha
) {
}
