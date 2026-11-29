package br.unifor.resgateorbital.domain;
public enum Melhoria {
    TANQUE, CASCO, TREM_DE_POUSO, AQUECEDOR;
    public int custo(int proximoNivel) {
        return switch (proximoNivel) { case 1 -> 150; case 2 -> 300; default -> Integer.MAX_VALUE; };
    }
}
