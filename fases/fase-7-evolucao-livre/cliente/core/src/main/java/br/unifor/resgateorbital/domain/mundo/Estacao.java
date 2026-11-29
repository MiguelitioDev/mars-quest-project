package br.unifor.resgateorbital.domain.mundo;

import br.unifor.resgateorbital.domain.geo.Vetor3;

/** O conves redondo da Estacao Marte I. Um campo de forca na borda impede quedas. */
public final class Estacao implements Corpo {
    public static final double RAIO_DO_CONVES = 52;

    private final Vetor3 centro;
    private final Vetor3 cima;
    private final Vetor3 relativo = new Vetor3();

    public Estacao(Vetor3 centro) {
        this.centro = centro;
        this.cima = centro.copia().normalizar();
    }

    @Override
    public String id() {
        return "estacao";
    }

    @Override
    public String nome() {
        return "Estação Marte I";
    }

    @Override
    public double gravidade() {
        return 0.5;
    }

    @Override
    public boolean precisaAncorar() {
        return true;
    }

    @Override
    public Vetor3 cima(Vetor3 p, Vetor3 saida) {
        return saida.set(cima);
    }

    @Override
    public double altura(Vetor3 p) {
        return relativo.set(p).subtrair(centro).ponto(cima);
    }

    @Override
    public Vetor3 colocar(Vetor3 p, double altura) {
        return p.somar(cima, altura - altura(p));
    }

    @Override
    public boolean contem(Vetor3 p) {
        return p.distancia(centro) < 190;
    }

    /** Distancia na horizontal ate o meio do conves. */
    public double distanciaDoMeio(Vetor3 p) {
        return relativo.set(p).subtrair(centro).noPlano(cima).tamanho();
    }

    @Override
    public void prender(Vetor3 p) {
        relativo.set(p).subtrair(centro);
        double alto = relativo.ponto(cima);
        relativo.somar(cima, -alto);
        if (relativo.tamanho() > RAIO_DO_CONVES - 1) {
            relativo.comTamanho(RAIO_DO_CONVES - 1);
            p.set(centro).somar(relativo).somar(cima, alto);
        }
    }

    public Vetor3 centro() {
        return centro;
    }
}
