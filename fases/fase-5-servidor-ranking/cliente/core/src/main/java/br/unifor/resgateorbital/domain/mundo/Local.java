package br.unifor.resgateorbital.domain.mundo;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Vetor3;

/** Um ponto do mapa com eixos proprios (leste e norte) e uma pista de pouso. */
public final class Local {
    public final String id;
    public final String nome;
    public final Corpo corpo;
    public final Vetor3 origem;
    public final Vetor3 cima;
    public final Vetor3 leste;
    public final Vetor3 norte;
    private Pista pista;

    /** Onde a nave para: ponto no chao, vertical e para onde o bico aponta. */
    public static final class Pista {
        public final Vetor3 posicao;
        public final Vetor3 cima;
        public final Vetor3 frente;

        public Pista(Vetor3 posicao, Vetor3 cima, Vetor3 frente) {
            this.posicao = posicao;
            this.cima = cima;
            this.frente = frente;
        }
    }

    public Local(String id, String nome, Corpo corpo, Vetor3 origem, Vetor3 dicaDeNorte) {
        this.id = id;
        this.nome = nome;
        this.corpo = corpo;
        this.origem = corpo.colocar(origem.copia(), 0);
        this.cima = corpo.cima(this.origem, new Vetor3());
        this.norte = dicaDeNorte.copia().noPlano(cima).normalizar();
        this.leste = norte.copia().vetorial(cima).normalizar();
    }

    /** Ponto a (leste, norte) metros da origem, na altura dada acima do chao. */
    public Vetor3 ponto(double metrosLeste, double metrosNorte, double altura) {
        Vetor3 p = origem.copia().somar(leste, metrosLeste).somar(norte, metrosNorte);
        return corpo.colocar(p, altura);
    }

    /**
     * Rotacao de um objeto em pe naquele ponto: x para leste, y para cima, z para o sul. O giro e em volta
     * da vertical, no sentido de norte para oeste.
     */
    public Giro orientacao(Vetor3 p, double giro) {
        Vetor3 c = corpo.cima(p, new Vetor3());
        Vetor3 n = norte.copia().noPlano(c).normalizar();
        Giro g = Giro.emPe(c, n);
        return g.vezes(new Giro().deEixo(0, 1, 0, giro));
    }

    public void definirPista(double metrosLeste, double metrosNorte, double giro) {
        Vetor3 p = ponto(metrosLeste, metrosNorte, 0.08);
        Giro g = orientacao(p, giro);
        pista = new Pista(p, corpo.cima(p, new Vetor3()), g.frente());
    }

    public Pista pista() {
        return pista;
    }
}
