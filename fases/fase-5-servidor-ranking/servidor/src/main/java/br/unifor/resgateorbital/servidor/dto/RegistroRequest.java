package br.unifor.resgateorbital.servidor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @NotBlank(message = "obrigatório")
        @Pattern(
                regexp = "^[A-Za-z0-9_]{3,20}$",
                message = "deve ter entre 3 e 20 caracteres (letras, números ou _)"
        )
        String usuario,
        @NotBlank(message = "obrigatória")
        @Size(min = 8, message = "mínimo de 8 caracteres")
        String senha
) {
}
