package br.unifor.resgateorbital.domain;

import java.util.Random;

public final class TerrenoPorSemente implements Terreno {
    private static final float TAMANHO = 200f;
    private static final float ESPACAMENTO = 10f;
    private final long semente;
    private final Local local;

    public TerrenoPorSemente(long semente, Local local) {
        this.semente = semente;
        this.local = java.util.Objects.requireNonNull(local);
    }

    @Override public float alturaEm(float x, float z) {
        float xLimitado = limitar(x, -TAMANHO / 2, TAMANHO / 2);
        float zLimitado = limitar(z, -TAMANHO / 2, TAMANHO / 2);
        if (local == Local.ESTACAO_ORBITAL) return 0;

        float gradeX = (xLimitado + TAMANHO / 2) / ESPACAMENTO;
        float gradeZ = (zLimitado + TAMANHO / 2) / ESPACAMENTO;
        int x0 = (int)Math.floor(gradeX), z0 = (int)Math.floor(gradeZ);
        float tx = suavizar(gradeX - x0), tz = suavizar(gradeZ - z0);
        float h00 = alturaCelula(x0, z0), h10 = alturaCelula(x0 + 1, z0);
        float h01 = alturaCelula(x0, z0 + 1), h11 = alturaCelula(x0 + 1, z0 + 1);
        float linhaInferior = interpolar(h00, h10, tx);
        float linhaSuperior = interpolar(h01, h11, tx);
        return interpolar(linhaInferior, linhaSuperior, tz);
    }

    private float alturaCelula(int x, int z) {
        long chave = semente ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL)
                ^ ((long)local.ordinal() * 0x165667B19E3779F9L);
        return new Random(chave).nextFloat() * local.relevoMaximo();
    }

    private static float suavizar(float t) { return t * t * (3 - 2 * t); }
    private static float interpolar(float a, float b, float t) { return a + (b - a) * t; }
    private static float limitar(float valor, float minimo, float maximo) { return Math.max(minimo, Math.min(maximo, valor)); }
    @Override public float tamanho() { return TAMANHO; }
}
