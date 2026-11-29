package br.unifor.resgateorbital.domain;
public enum TipoPassageiro {
    PROFESSOR(100), ENGENHEIRO(50), ASTRONAUTA(30), CIENTISTA(60);
    private final int pontos;
    TipoPassageiro(int pontos) { this.pontos = pontos; }
    public int pontos() { return pontos; }
}
