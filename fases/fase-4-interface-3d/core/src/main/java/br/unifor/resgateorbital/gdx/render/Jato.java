package br.unifor.resgateorbital.gdx.render;

import br.unifor.resgateorbital.domain.geo.Mat;
import br.unifor.resgateorbital.domain.geo.Vetor3;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Mochila a jato. Em Marte, chama nos dois bocais, fumaca e faiscas; onde nao ha ar para queimar (luas e estacao),
 * jatos de gas frio em rajadas, com vapor que se abre em linha reta e cristais de gelo. Nos dois casos levanta a
 * poeira do chao.
 */
public final class Jato {
    private static final int MAXIMO = 260;
    private static final Cor CHAMA = Cor.de(0x4f9dff);
    private static final Cor MIOLO = Cor.de(0xe4f8ff);
    private static final Cor FAISCA = Cor.de(0xffd9a0);
    private static final Cor FUMACA = new Cor(0.88f, 0.84f, 0.80f);
    private static final Cor VAPOR = new Cor(0.82f, 0.90f, 1f);
    private static final Cor GAS = Cor.de(0xbfe6ff);
    private static final Cor GELO = Cor.de(0xe8f6ff);

    /** O que o efeito precisa saber do astronauta em cada quadro. */
    public static final class Estado {
        public final Vetor3[] bocais = {new Vetor3(), new Vetor3()};
        public final Vetor3 posicao = new Vetor3();
        public final Vetor3 cima = new Vetor3(0, 1, 0);
        public final Vetor3 velocidade = new Vetor3();
        /** Ponto do terreno logo abaixo. */
        public final Vetor3 chao = new Vetor3();
        public double altura;
        public double subida;
        public double carga = 1;
        public boolean ligado;
        public boolean noChao = true;
        /** Cor da poeira do lugar, ou nulo onde o piso e de metal. */
        public Cor poeira;
        /** Fora de Marte quase nao ha ar para segurar fumaca. */
        public boolean comAr = true;
    }

    private static final class Particula {
        final Vetor3 p = new Vetor3();
        final Vetor3 v = new Vetor3();
        final Vetor3 cima = new Vetor3();
        Cor cor;
        double idade;
        double vida;
        double tamanho;
        double tamanhoFinal;
        double giro;
        double giroPorSegundo;
        double alfa;
        double arrasto;
        double peso;
        int celula;
        boolean faisca;
    }

    private final List<Particula> vivas = new ArrayList<>();
    private final Random sorte = new Random(11);
    private final Estado atual = new Estado();
    private final Vetor3 ultimaPosicao = new Vetor3();
    private double forca;
    private double relogio;
    private double restoFumaca;
    private double restoFaisca;
    private double restoPoeira;
    private double ultimaSubida;
    private final Vetor3 ultimaVelocidade = new Vetor3();
    private double restoDeLado;
    private boolean estavaLigado;
    private boolean estavaNoChao = true;
    private boolean visivel;

    /** Apaga tudo (o astronauta entrou na nave ou mudou de lugar). */
    public void limpar() {
        vivas.clear();
        forca = 0;
        estavaLigado = false;
        estavaNoChao = true;
        visivel = false;
    }

    public void atualizar(double dt, Estado e) {
        if (visivel && e.posicao.distancia(ultimaPosicao) > 25) {
            limpar();
        }
        ultimaPosicao.set(e.posicao);
        if (!visivel) {
            ultimaVelocidade.set(e.velocidade);
        }
        copiar(e);
        visivel = true;
        if (dt <= 0) {
            return;
        }
        relogio += dt;
        // Acende em um instante e apaga um pouco mais devagar.
        forca = Mat.misturar(forca, e.ligado ? 1 : 0, Mat.suave(e.ligado ? 18 : 11, dt));
        boolean fraco = e.ligado && e.carga < 0.22;

        if (!e.comAr) {
            gasFrio(dt, e, fraco);
        } else if (e.ligado) {
            restoFumaca += dt * (fraco ? 40 : 26);
            for (; restoFumaca >= 1; restoFumaca--) {
                fumaca(sorte.nextInt(2), fraco ? 0.5 : 0.34);
            }
            restoFaisca += dt * (fraco ? 34 : 18);
            for (; restoFaisca >= 1; restoFaisca--) {
                faisca(sorte.nextInt(2));
            }
        }
        if (e.ligado) {
            double perto = Mat.limitar(1 - e.altura / 4.5, 0, 1);
            restoPoeira += dt * 46 * perto;
            for (; restoPoeira >= 1; restoPoeira--) {
                poeira(0.25 + sorte.nextDouble() * 0.5, 1.6 + perto * 2.4, 0.75);
            }
        }
        if (e.ligado && !estavaLigado) {
            for (int i = 0; i < 6; i++) {
                if (e.comAr) {
                    fumaca(i % 2, 0.5);
                } else {
                    vapor(i % 2, 0.7);
                }
            }
            if (e.altura < 1.2) {
                anelDePoeira(14, 2.6);
            }
        }
        if (!e.ligado && estavaLigado && e.comAr) {
            for (int i = 0; i < 6; i++) {
                fumaca(i % 2, 0.4);
            }
        }
        if (e.noChao && !estavaNoChao && ultimaSubida < -2) {
            anelDePoeira((int) Math.min(26, -ultimaSubida * 3), -ultimaSubida * 0.5);
        }
        estavaLigado = e.ligado;
        estavaNoChao = e.noChao;
        ultimaSubida = e.subida;

        for (int i = vivas.size() - 1; i >= 0; i--) {
            Particula q = vivas.get(i);
            q.idade += dt;
            if (q.idade >= q.vida) {
                vivas.remove(i);
                continue;
            }
            q.v.escalar(Math.max(0, 1 - q.arrasto * dt)).somar(q.cima, -q.peso * dt);
            q.p.somar(q.v, dt);
            q.giro += q.giroPorSegundo * dt;
        }
    }

    /** Gas comprimido: vapor em rajadas, cristais de gelo e sopros laterais que corrigem o rumo no vazio. */
    private void gasFrio(double dt, Estado e, boolean fraco) {
        Vetor3 mudou = e.velocidade.copia().subtrair(ultimaVelocidade);
        ultimaVelocidade.set(e.velocidade);
        if (e.ligado) {
            boolean rajada = Math.sin(relogio * (fraco ? 22 : 46)) > -0.35;
            restoFumaca += rajada ? dt * (fraco ? 30 : 70) : 0;
            for (; restoFumaca >= 1; restoFumaca--) {
                vapor(sorte.nextInt(2), fraco ? 0.35 : 0.5);
            }
            restoFaisca += dt * 22;
            for (; restoFaisca >= 1; restoFaisca--) {
                cristal(sorte.nextInt(2));
            }
        }
        // Manobrando no ar, um sopro curto sai para o lado oposto ao empurrao.
        mudou.noPlano(e.cima);
        if (!e.noChao && dt > 0 && mudou.tamanho() / dt > 3) {
            restoDeLado += dt * 40;
            Vetor3 sopro = mudou.normalizar().escalar(-1);
            for (; restoDeLado >= 1; restoDeLado--) {
                Particula q = nova();
                q.p.set(e.bocais[0]).misturar(e.bocais[1], 0.5).somar(e.cima, 0.35).somar(sopro, 0.28);
                q.v.set(e.velocidade).escalar(0.8).somar(sopro, entre(3, 5)).somar(espalhar(0.6));
                q.celula = Brilhos.FUMACA + sorte.nextInt(3);
                q.cor = VAPOR;
                q.vida = entre(0.18, 0.35);
                q.tamanho = 0.07;
                q.tamanhoFinal = 0.5;
                q.alfa = 0.55;
                q.arrasto = 0.3;
            }
        }
    }

    /** Sem ar nem peso para segura-lo, o vapor segue reto, abre e some depressa. */
    private void vapor(int lado, double alfa) {
        Particula q = nova();
        q.p.set(atual.bocais[lado]).somar(atual.cima, -entre(0.12, 0.35));
        q.v.set(atual.velocidade).escalar(0.7).somar(atual.cima, -entre(5.5, 8.5)).somar(espalhar(0.9));
        q.celula = Brilhos.FUMACA + sorte.nextInt(3);
        q.cor = VAPOR;
        q.vida = entre(0.25, 0.55);
        q.tamanho = 0.07;
        q.tamanhoFinal = entre(0.55, 0.95);
        q.giroPorSegundo = entre(-2.5, 2.5);
        q.alfa = alfa;
        q.arrasto = 0.25;
    }

    private void cristal(int lado) {
        Particula q = nova();
        q.faisca = true;
        q.p.set(atual.bocais[lado]).somar(atual.cima, -0.2);
        q.v.set(atual.velocidade).escalar(0.8).somar(atual.cima, -entre(2.5, 6)).somar(espalhar(1.9));
        q.cor = GELO;
        q.vida = entre(0.35, 0.9);
        q.tamanho = entre(0.012, 0.026);
        q.alfa = 0.9;
    }

    private void copiar(Estado e) {
        atual.bocais[0].set(e.bocais[0]);
        atual.bocais[1].set(e.bocais[1]);
        atual.posicao.set(e.posicao);
        atual.cima.set(e.cima);
        atual.velocidade.set(e.velocidade);
        atual.chao.set(e.chao);
        atual.altura = e.altura;
        atual.subida = e.subida;
        atual.carga = e.carga;
        atual.ligado = e.ligado;
        atual.noChao = e.noChao;
        atual.poeira = e.poeira;
        atual.comAr = e.comAr;
    }

    private double entre(double de, double ate) {
        return de + sorte.nextDouble() * (ate - de);
    }

    private Vetor3 espalhar(double raio) {
        return new Vetor3(entre(-raio, raio), entre(-raio, raio), entre(-raio, raio));
    }

    private Particula nova() {
        if (vivas.size() >= MAXIMO) {
            vivas.remove(0);
        }
        Particula q = new Particula();
        q.cima.set(atual.cima);
        q.giro = entre(0, Math.PI * 2);
        vivas.add(q);
        return q;
    }

    private void fumaca(int lado, double alfa) {
        Particula q = nova();
        q.p.set(atual.bocais[lado]).somar(atual.cima, -entre(0.55, 0.85));
        q.v.set(atual.velocidade).escalar(0.25).somar(atual.cima, -entre(2.0, 3.4)).somar(espalhar(0.7));
        q.celula = Brilhos.FUMACA + sorte.nextInt(3);
        q.cor = FUMACA;
        q.vida = entre(0.6, 1.1) * (atual.comAr ? 1 : 0.6);
        q.tamanho = 0.16;
        q.tamanhoFinal = entre(0.7, 1.15);
        q.giroPorSegundo = entre(-1.6, 1.6);
        q.alfa = alfa * (atual.comAr ? 1 : 0.45);
        q.arrasto = atual.comAr ? 2.4 : 0.4;
        q.peso = atual.comAr ? -0.6 : 0;
    }

    private void faisca(int lado) {
        Particula q = nova();
        q.faisca = true;
        q.p.set(atual.bocais[lado]).somar(atual.cima, -0.2);
        q.v.set(atual.velocidade).escalar(0.5).somar(atual.cima, -entre(3.5, 6)).somar(espalhar(1.4));
        q.cor = FAISCA;
        q.vida = entre(0.18, 0.45);
        q.tamanho = entre(0.018, 0.034);
        q.alfa = 0.95;
        q.arrasto = 1.2;
        q.peso = 4;
    }

    private void poeira(double raio, double impulso, double alfa) {
        if (atual.poeira == null) {
            return;
        }
        Vetor3 fora = new Vetor3(entre(-1, 1), entre(-1, 1), entre(-1, 1)).noPlano(atual.cima);
        if (fora.tamanho2() < 1e-4) {
            return;
        }
        fora.normalizar();
        Particula q = nova();
        boolean pedrisco = sorte.nextDouble() < 0.18;
        q.p.set(atual.chao).somar(fora, raio).somar(atual.cima, 0.12);
        q.v.set(fora).escalar(impulso * entre(0.6, 1.2)).somar(atual.cima, entre(0.2, pedrisco ? 2.6 : 0.9));
        q.celula = pedrisco ? Brilhos.PEDRISCOS : Brilhos.FUMACA + sorte.nextInt(3);
        q.cor = atual.poeira;
        q.vida = entre(0.7, 1.4);
        q.tamanho = pedrisco ? 0.3 : 0.28;
        q.tamanhoFinal = pedrisco ? 0.5 : entre(0.9, 1.7);
        q.giroPorSegundo = entre(-1.2, 1.2);
        q.alfa = pedrisco ? 0.8 : alfa;
        q.arrasto = atual.comAr ? 2.2 : 0.5;
        q.peso = pedrisco ? 5 : atual.comAr ? -0.1 : 0.9;
    }

    private void anelDePoeira(int quantas, double impulso) {
        for (int i = 0; i < quantas; i++) {
            poeira(0.35, impulso, 0.85);
        }
    }

    /** Luz azulada que a chama joga no chao e no astronauta; ocupa a ultima lampada do ambiente. */
    public void iluminar(Ambiente a) {
        if (!visivel || forca < 0.05) {
            return;
        }
        int i = a.lampadas.length - 1;
        // Abaixo dos bocais: ilumina mais o chao do que o traje.
        a.lampadas[i].set(atual.bocais[0]).misturar(atual.bocais[1], 0.5).somar(atual.cima, -0.8);
        // O gas frio quase nao ilumina: so um reflexo esbranquicado.
        double intensidade = forca * (0.15 + a.escuro * 0.75) * (0.85 + 0.15 * Math.sin(relogio * 47));
        a.lampadasCor[i].set(atual.comAr ? CHAMA : GAS).vezes(intensidade * (atual.comAr ? 1 : 0.25));
    }

    /**
     * @param escuro quanto o lugar esta escuro, de 0 a 1
     */
    public void desenhar(Brilhos b, double escuro) {
        if (!visivel) {
            return;
        }
        double claro = 0.25 + 0.75 * (1 - Mat.limitar(escuro, 0, 1));
        for (Particula q : vivas) {
            double k = q.idade / q.vida;
            if (q.faisca) {
                Vetor3 cauda = q.p.copia().somar(q.v, -0.035);
                b.faixa(q.p, cauda, q.tamanho, q.tamanho * 0.3, q.cor, q.alfa * (1 - k), Brilhos.TRACO);
            } else {
                // Cresce depressa no comeco e some aos poucos.
                double tamanho = Mat.misturar(q.tamanho, q.tamanhoFinal, 1 - (1 - k) * (1 - k));
                double alfa = q.alfa * Math.min(1, k * 7) * (1 - k);
                Cor cor = q.cor.copia().vezes(claro);
                // No escuro a propria chama ilumina a nuvem que esta perto.
                double reflexo = forca * (1 - claro) * Mat.limitar(1 - q.p.distancia(atual.posicao) / 3.5, 0, 1);
                cor.r += (float) (reflexo * 0.30);
                cor.g += (float) (reflexo * 0.55);
                cor.b += (float) (reflexo * 0.95);
                b.nuvem(q.p, tamanho, q.giro, q.celula, cor, alfa);
            }
        }
        if (forca < 0.03) {
            return;
        }
        // Sem carga a chama engasga.
        double engasgo = atual.ligado && atual.carga < 0.22 ? (Math.sin(relogio * 38) > -0.2 ? 0.8 : 0.35) : 1;
        for (int lado = 0; !atual.comAr && lado < 2; lado++) {
            // Cone de gas em rajadas e aneis de vapor que descem.
            double rajada = Math.sin((relogio + lado * 0.021) * 46) > -0.35 ? 1 : 0.35;
            Vetor3 bocal = atual.bocais[lado];
            Vetor3 abaixo = atual.cima.copia().escalar(-1);
            Vetor3 ponta = bocal.copia().somar(abaixo, 1.5 * forca * engasgo).somar(atual.velocidade, -0.025);
            b.faixa(bocal, ponta, 0.07, 0.62 * forca, GAS, 0.5 * forca * rajada, Brilhos.RASTRO);
            b.faixa(bocal, bocal.copia().misturar(ponta, 0.45), 0.06, 0.16, GELO, 0.85 * forca * rajada,
                    Brilhos.RASTRO);
            for (int k = 0; k < 3; k++) {
                double fase = (relogio * 3.2 + k / 3.0 + lado * 0.17) % 1;
                b.deitado(bocal.copia().somar(abaixo, 0.15 + fase * 1.5), atual.cima, 0.06 + fase * 0.34, GAS,
                        (1 - fase) * 0.55 * forca * engasgo, Brilhos.ANEL);
            }
            b.luz(bocal, 0.2, 0.2, GELO, 0.7 * forca * rajada, Brilhos.REDONDO);
        }
        for (int lado = 0; atual.comAr && lado < 2; lado++) {
            double fase = relogio + lado * 0.37;
            double tremor = 1 + 0.14 * Math.sin(fase * 53) + 0.09 * Math.sin(fase * 31 + 1.3);
            double comprimento = (1.25 + 0.16 * Math.sin(fase * 12)) * tremor * forca * engasgo;
            Vetor3 bocal = atual.bocais[lado];
            // A velocidade entorta a ponta, como um rabo de fogo.
            Vetor3 ponta = bocal.copia().somar(atual.cima, -comprimento).somar(atual.velocidade, -0.06);
            Vetor3 base = bocal.copia().somar(atual.cima, 0.08);
            int quadro = (int) (fase * 24) % 3;
            boolean espelhar = (int) (fase * 17) % 2 == 0;
            // Tres camadas: o clarao que pisca, a lingua azul comprida e o miolo quase branco.
            b.chama(base, base.copia().misturar(ponta, 0.8), 0.42 * forca * tremor, Brilhos.CHAMA + quadro, espelhar,
                    CHAMA, 0.45 * forca);
            b.chama(base, ponta, 0.27 * forca, Brilhos.LINGUA, espelhar, CHAMA, 0.95 * forca);
            b.chama(base, base.copia().misturar(ponta, 0.4), 0.12 * forca, Brilhos.LINGUA, !espelhar, MIOLO,
                    0.65 * forca);
            b.luz(bocal, 0.22 * tremor, 0.22 * tremor, MIOLO, 0.5 * forca, Brilhos.REDONDO);
            b.luz(bocal.copia().somar(atual.cima, -0.55), 1.1, 1.1, CHAMA, 0.18 * forca * engasgo, Brilhos.REDONDO);
        }
        if (atual.altura < 4.5 && atual.poeira != null) {
            double perto = Mat.limitar(1 - atual.altura / 4.5, 0, 1);
            b.deitado(atual.chao.copia().somar(atual.cima, 0.06), atual.cima, 0.5 + atual.altura * 0.35,
                    atual.comAr ? CHAMA : GAS,
                    0.5 * perto * forca, Brilhos.REDONDO);
        }
    }
}
