package br.unifor.resgateorbital.gdx;

import br.unifor.resgateorbital.domain.anim.Animador;
import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.mundo.Local;
import br.unifor.resgateorbital.gdx.render.Bonecos;
import br.unifor.resgateorbital.gdx.render.Brilhos;
import br.unifor.resgateorbital.gdx.render.Construtor;
import br.unifor.resgateorbital.gdx.render.Cor;
import br.unifor.resgateorbital.gdx.render.Desenhista;

import com.badlogic.gdx.utils.Disposable;

/** Desenha os atores e os enfeites de um plano das cenas contadas. */
final class PalcoView implements Disposable {
    private final Bonecos bonecos;
    private final Construtor.Malha console;
    private final Construtor.Malha caixote;
    private final Construtor.Malha planta;
    private final Construtor.Malha fruto;
    private final Construtor.Malha estufa;

    PalcoView(Bonecos bonecos) {
        this.bonecos = bonecos;
        console = console();
        caixote = caixote();
        planta = planta();
        fruto = fruto();
        estufa = estufa();
    }

    private static Vetor3 no(Local l, double[] p) {
        return l.ponto(p[0], p[2], p[1]);
    }

    private static Giro virado(Local l, Vetor3 posicao, double leste, double norte) {
        Vetor3 cima = l.corpo.cima(posicao, new Vetor3());
        return Giro.emPe(cima, l.ponto(leste, norte, 0).subtrair(posicao));
    }

    /**
     * @param brilhos onde acender olhos, raios e aneis, ou nulo enquanto as sombras sao gravadas
     * @param tempo instante dentro do plano
     */
    void desenhar(Desenhista d, Brilhos brilhos, Local l, Animacao a, Jogo jogo, double tempo) {
        Animacao.Plano plano = a.plano();
        if (plano.cenario != Animacao.Cenario.BASE) {
            return;
        }
        double relogio = jogo.relogio;
        for (int i = 0; i < plano.atores.size(); i++) {
            Animacao.Ator ator = plano.atores.get(i);
            double[] mira = ator.mira(tempo);
            Vetor3 p = l.ponto(ator.leste(tempo), ator.norte(tempo), ator.altura());
            Giro g = virado(l, p, mira[0], mira[1]);
            if (ator.quem == Animacao.Quem.PESSOA) {
                Animador pose = jogo.animadorDaCena(ator);
                bonecos.astronauta(d, p, g, ator.cor(tempo), pose, false, relogio);
            } else if (ator.quem == Animacao.Quem.FAISCA) {
                bonecos.faisca(d, p, g, new Bonecos.Humor(), relogio, 0.85);
                if (brilhos != null) {
                    brilhos.luz(p.copia().somar(g.cima(), -0.35), 0.8, 0.5, Cor.de(0x7cf6ff), 0.6, Brilhos.REDONDO);
                }
            } else {
                ciborgue(d, brilhos, ator, i, p, g, tempo, relogio);
            }
        }
        for (Animacao.Efeito e : plano.efeitos) {
            efeito(d, brilhos, l, e, tempo, relogio);
        }
    }

    private void ciborgue(Desenhista d, Brilhos brilhos, Animacao.Ator ator, int i, Vetor3 p, Giro g, double tempo,
            double relogio) {
        boolean george = ator.quem == Animacao.Quem.GEORGE;
        String clipe = ator.clipe(tempo);
        boolean parado = clipe.equals("Idle");
        // Cada um respira em um compasso proprio; apagado, fica imovel.
        double doClipe = ator.tempoDoClipe(tempo) + (parado ? i * 0.43 : 0);
        int cor = ator.cor(tempo);
        if (parado && cor == Animacao.APAGADO) {
            doClipe = 0;
        }
        Vetor3[] olhos = bonecos.ciborgue(d, george ? "george" : "mike", p, g, george ? 0.9 : 1.02, clipe, doClipe,
                !clipe.equals("Death"), cor, relogio);
        if (brilhos == null || cor == Animacao.APAGADO) {
            return;
        }
        double troca = ator.desdeATroca(tempo);
        double clarao = troca >= 0 && troca < 0.7 ? 1 - troca / 0.7 : 0;
        Vetor3 frente = g.frente();
        for (Vetor3 olho : olhos) {
            Vetor3 q = olho.somar(frente, 0.08);
            double tamanho = 0.34 + clarao * 1.4;
            brilhos.luz(q, tamanho, tamanho, Cor.de(cor), 0.75 + clarao * 0.25, Brilhos.REDONDO);
        }
    }

    private void efeito(Desenhista d, Brilhos brilhos, Local l, Animacao.Efeito e, double tempo, double relogio) {
        Vetor3 p = no(l, e.de);
        Vetor3 cima = l.corpo.cima(p, new Vetor3());
        Giro g = l.orientacao(p, 0);
        switch (e.tipo) {
            case CONSOLE -> {
                d.solido(console, p, g, 1, Desenhista.OBJETO, 1, relogio);
                if (brilhos != null) {
                    brilhos.luz(p.copia().somar(cima, 1.45), 1.8, 1.2, Cor.de(e.cor), 0.45, Brilhos.REDONDO);
                }
            }
            case CANTEIRO -> canteiro(d, brilhos, l, e, p, g, tempo, relogio);
            case ESTUFA -> d.solido(estufa, p, g, 1, Desenhista.OBJETO, 1, relogio);
            case RAIO -> {
                if (brilhos == null || tempo < e.inicio || tempo > e.fim + 0.5) {
                    return;
                }
                Vetor3 ate = no(l, e.ate);
                double k = e.fracao(tempo);
                double forca = tempo > e.fim ? 1 - (tempo - e.fim) / 0.5 : 1;
                int contas = (int) Math.max(6, p.distancia(ate) * k / 0.16);
                for (int i = 0; i <= contas; i++) {
                    double s = k * i / contas;
                    double treme = Math.sin(s * 31 + relogio * 23) * 0.12 * Math.sin(s * Math.PI);
                    Vetor3 q = p.copia().misturar(ate, s).somar(cima, treme);
                    double tamanho = i == contas ? 0.75 : 0.26;
                    brilhos.luz(q, tamanho, tamanho, Cor.de(e.cor), forca * 0.85, Brilhos.REDONDO);
                }
            }
            case ONDA -> {
                double k = e.fracao(tempo);
                if (brilhos != null && k > 0 && k < 1) {
                    double raio = 0.6 + k * (e.fim - e.inicio) * 3.2;
                    brilhos.anel(p, cima, raio, Cor.de(e.cor), 1 - k);
                    brilhos.anel(p.copia().somar(cima, 0.9), cima, raio * 0.8, Cor.de(e.cor), (1 - k) * 0.55);
                }
            }
        }
    }

    private void canteiro(Desenhista d, Brilhos brilhos, Local l, Animacao.Efeito e, Vetor3 p, Giro g, double tempo,
            double relogio) {
        d.solido(caixote, p, g, 1, Desenhista.OBJETO, 1, relogio);
        double k = e.fracao(tempo);
        for (int i = 0; i < 8; i++) {
            // Cada muda cresce um pouco depois da vizinha.
            double c = Math.max(0, Math.min(1, k * 1.5 - i * 0.07));
            if (c <= 0.02) {
                continue;
            }
            Vetor3 onde = g.girar(new Vetor3(-1.2 + (i % 4) * 0.8, 0.38, i < 4 ? -0.38 : 0.38)).somar(p);
            Giro virada = g.copia().vezes(new Giro().deEixo(0, 1, 0, i * 2.1));
            d.solido(planta, onde, virada, 0.2 + c * (0.75 + (i % 3) * 0.12), Desenhista.OBJETO, 1, relogio);
            if (e.cor != 0 && c > 0.75) {
                d.solido(fruto, onde, virada, (c - 0.75) * 4 * (0.75 + (i % 3) * 0.12), Desenhista.OBJETO, 1,
                        relogio);
                if (brilhos != null && i % 2 == 0) {
                    brilhos.luz(onde.copia().somar(g.cima(), 0.5), 0.45, 0.45, Cor.de(0xffb090),
                            (c - 0.75) * 0.9, Brilhos.REDONDO);
                }
            }
        }
    }

    private static Construtor.Malha console() {
        Construtor c = new Construtor();
        Cor escuro = Cor.de(0x23272f);
        c.cilindro(new Vetor3(), 0.45, 0.28, 0.95, 8, escuro, 0);
        Giro inclinado = new Giro().deEixo(1, 0, 0, -0.35);
        c.caixa(new Vetor3(0, 1.2, 0), 1.5, 0.9, 0.2, inclinado, Cor.de(0x4a505c), 0);
        c.caixa(new Vetor3(0, 1.22, 0.13), 1.3, 0.7, 0.04, inclinado, Cor.de(0x1f9e58), 0.9f);
        return c.construir();
    }

    private static Construtor.Malha caixote() {
        Construtor c = new Construtor();
        c.caixa(new Vetor3(0, 0.17, 0), 3.4, 0.34, 1.5, null, Cor.de(0x9aa1ab), 0);
        c.caixa(new Vetor3(0, 0.36, 0), 3.15, 0.08, 1.25, null, Cor.de(0x3a2315), 0);
        return c.construir();
    }

    private static Construtor.Malha planta() {
        Construtor c = new Construtor();
        Cor caule = Cor.de(0x3f7a34);
        Cor folha = Cor.de(0x55b845);
        c.cilindro(new Vetor3(), 0.035, 0.02, 0.62, 5, caule, 0);
        c.esfera(new Vetor3(0.14, 0.26, 0.02), 0.17, 0.05, 0.1, 4, folha, 0.08f);
        c.esfera(new Vetor3(-0.13, 0.4, -0.03), 0.16, 0.05, 0.1, 4, folha, 0.08f);
        c.esfera(new Vetor3(0.02, 0.62, 0.08), 0.11, 0.09, 0.11, 4, folha, 0.08f);
        return c.construir();
    }

    private static Construtor.Malha fruto() {
        Construtor c = new Construtor();
        Cor vermelho = Cor.de(0xe3402a);
        c.esfera(new Vetor3(0.13, 0.46, 0.09), 0.1, 0.1, 0.1, 5, vermelho, 0.35f);
        c.esfera(new Vetor3(-0.1, 0.3, 0.1), 0.085, 0.085, 0.085, 5, vermelho, 0.35f);
        c.esfera(new Vetor3(-0.04, 0.52, -0.12), 0.07, 0.07, 0.07, 5, vermelho, 0.35f);
        return c.construir();
    }

    /** Arcos de uma estufa aberta, com tres vigas ligando um no outro. */
    private static Construtor.Malha estufa() {
        Construtor c = new Construtor();
        Cor metal = Cor.de(0xd8dde4);
        Cor luz = Cor.de(0xbfe6ff);
        double largura = 8.6;
        double altura = 4.6;
        int trechos = 16;
        for (int z = -2; z <= 2; z++) {
            for (int i = 0; i < trechos; i++) {
                double a = Math.PI * i / trechos;
                double b = Math.PI * (i + 1) / trechos;
                double x0 = Math.cos(a) * largura;
                double y0 = Math.sin(a) * altura;
                double x1 = Math.cos(b) * largura;
                double y1 = Math.sin(b) * altura;
                c.caixa(new Vetor3((x0 + x1) / 2, (y0 + y1) / 2, z * 2.6), Math.hypot(x1 - x0, y1 - y0) + 0.05, 0.12,
                        0.12, new Giro().deEixo(0, 0, 1, Math.atan2(y1 - y0, x1 - x0)), metal, 0);
            }
        }
        for (double a : new double[] {Math.PI * 0.25, Math.PI * 0.5, Math.PI * 0.75}) {
            c.caixa(new Vetor3(Math.cos(a) * largura, Math.sin(a) * altura, 0), 0.1, 0.1, 10.5, null, luz, 0.9f);
        }
        return c.construir();
    }

    @Override
    public void dispose() {
        console.dispose();
        caixote.dispose();
        planta.dispose();
        fruto.dispose();
        estufa.dispose();
    }
}
