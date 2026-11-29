package br.unifor.resgateorbital.servidor.dto;

public record LoginResponse(String token, long expiraEmSegundos) {
}
