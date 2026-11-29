package br.unifor.resgateorbital.gdx.render;

import java.util.regex.Pattern;

/** Troca o cabeçalho dos sombreadores do computador (GLSL 1.20) pelo do celular (GLSL ES 1.00). */
public final class AdaptadorDeSombreador {
    private static final String COMPUTADOR = "#version 120";
    private static final String VERSAO = "#version 100\n";
    private static final String PRECISAO = "precision highp float;\nprecision highp int;";
    /* No celular as derivadas são uma extensão, que precisa vir antes de qualquer declaração. */
    private static final String DERIVADAS = "#extension GL_OES_standard_derivatives : enable\n";
    private static final Pattern USA_DERIVADAS = Pattern.compile("\\b(fwidth|dFdx|dFdy)\\s*\\(");

    private AdaptadorDeSombreador() {
    }

    public static String paraCelular(String fonte) {
        String extensao = USA_DERIVADAS.matcher(fonte).find() ? DERIVADAS : "";
        return fonte.replace(COMPUTADOR, VERSAO + extensao + PRECISAO);
    }
}
