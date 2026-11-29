package br.unifor.resgateorbital.domain.mundo;

import br.unifor.resgateorbital.domain.geo.Vetor3;

public final class Marte implements Corpo {
    private final Relevo relevo;
    private final Vetor3 temporario = new Vetor3();

    public Marte(Relevo relevo) {
        this.relevo = relevo;
    }

    @Override
    public String id() {
        return "marte";
    }

    @Override
    public String nome() {
        return "Marte";
    }

    @Override
    public double gravidade() {
        return 3.7;
    }

    @Override
    public boolean precisaAncorar() {
        return false;
    }

    @Override
    public Vetor3 cima(Vetor3 p, Vetor3 saida) {
        return saida.set(p).normalizar();
    }

    @Override
    public double altura(Vetor3 p) {
        return p.tamanho() - raioDoChao(temporario.set(p).normalizar());
    }

    @Override
    public Vetor3 colocar(Vetor3 p, double altura) {
        double r = raioDoChao(temporario.set(p).normalizar()) + altura;
        return p.comTamanho(r);
    }

    @Override
    public boolean contem(Vetor3 p) {
        return true;
    }

    public double raioDoChao(Vetor3 direcao) {
        return Relevo.RAIO + relevo.alturaDoChao(direcao);
    }
}
