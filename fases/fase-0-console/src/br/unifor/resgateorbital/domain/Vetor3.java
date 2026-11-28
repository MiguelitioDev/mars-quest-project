package br.unifor.resgateorbital.domain;

public record Vetor3(float x, float y, float z) {
    public static final Vetor3 ZERO = new Vetor3(0, 0, 0);
    public Vetor3 mais(Vetor3 outro) { return new Vetor3(x + outro.x, y + outro.y, z + outro.z); }
    public Vetor3 menos(Vetor3 outro) { return new Vetor3(x - outro.x, y - outro.y, z - outro.z); }
    public Vetor3 vezes(float fator) { return new Vetor3(x * fator, y * fator, z * fator); }
    public float comprimento() { return (float)Math.sqrt(x * x + y * y + z * z); }
    public float distancia(Vetor3 outro) { return menos(outro).comprimento(); }
}
