package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Vetor3;

/** Estado de quem anda do lado de fora: posicao, velocidade e a mochila a jato. */
public class Andarilho {
    public final Vetor3 posicao = new Vetor3();
    public final Vetor3 rumo = new Vetor3(1, 0, 0);
    public final Vetor3 velocidade = new Vetor3();
    public final Vetor3 cima = new Vetor3(0, 1, 0);
    /** Velocidade vertical (positiva subindo). */
    public double subida;
    public boolean noChao = true;
    public double rapidez;
    /** Carga da mochila a jato, de 0 a 1. */
    public double jato = 1;
    public boolean jatoLigado;
    /** A carga acabou com o botao apertado; e preciso soltar para ligar de novo. */
    boolean jatoEsgotado;
    /** Segundos que ainda faltam para se levantar depois de um tombo. */
    public double tombo;

    public Giro orientacao() {
        return Giro.emPe(cima, rumo);
    }

    public void parar() {
        velocidade.set(0, 0, 0);
        subida = 0;
        noChao = true;
        tombo = 0;
        jatoLigado = false;
        jatoEsgotado = false;
    }
}
