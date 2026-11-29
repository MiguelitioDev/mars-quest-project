package br.unifor.resgateorbital.servidor.dto;

import java.time.Instant;

public record PartidaResponse(Long id, int pontuacao, Instant registradaEm) {
}
