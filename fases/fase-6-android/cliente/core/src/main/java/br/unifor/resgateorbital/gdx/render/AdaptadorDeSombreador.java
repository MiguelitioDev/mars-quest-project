package br.unifor.resgateorbital.gdx.render;

/** Troca o cabeçalho dos sombreadores do computador (GLSL 1.20) pelo do celular (GLSL ES 1.00). */
public final class AdaptadorDeSombreador {
    private static final String COMPUTADOR = "#version 120";
    private static final String CELULAR = "#version 100\nprecision highp float;\nprecision highp int;";

    private AdaptadorDeSombreador() {
    }

    public static String paraCelular(String fonte) {
        return fonte.replace(COMPUTADOR, CELULAR);
    }
}
