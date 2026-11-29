package br.unifor.resgateorbital.gdx.render;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Mat;
import br.unifor.resgateorbital.domain.geo.Sorte;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.jogo.Nave;
import br.unifor.resgateorbital.domain.mundo.Corpo;
import br.unifor.resgateorbital.domain.mundo.Mapa;
import br.unifor.resgateorbital.domain.mundo.Volume;

import com.badlogic.gdx.utils.Disposable;

/** A aparencia da Jangada: casco, motores, rampa, interior, calor da entrada e poeira do pouso. */
public final class NaveView implements Disposable {
    public static final double PISO = -1.2;

    private final Nave nave;
    private final Mapa mapa;
    private Construtor.Malha casco;
    private final Modelos modelos;
    private final java.util.Map<String, Construtor.Malha> pinturas = new java.util.HashMap<>();
    private Apoios atual;
    private final Construtor.Malha interior;
    private final Construtor.Malha porta;
    private final Construtor.Malha rampa;
    /** Calor da entrada na atmosfera, de 0 a 1. */
    public double calor;
    private double inclinaZ;
    private double inclinaX;
    private double forcaMotor;

    private final Vetor3[] poeiraPos = new Vetor3[36];
    private final Vetor3[] poeiraVel = new Vetor3[36];
    private final double[] poeiraVida = new double[36];
    private int proximaPoeira;
    private double relogioPoeira;
    private final Sorte sorte = new Sorte(77);
    private final double[][] riscos = new double[200][3];

    public NaveView(Nave nave, Mapa mapa, Modelos modelos) {
        this.nave = nave;
        this.mapa = mapa;
        this.modelos = modelos;
        casco = montarCasco("nave_casco", -1);
        pinturas.put("nave_casco-1", casco);
        interior = semHologramaFixo(modelos);
        porta = escalada(modelos, "interior_porta", 1, false);
        rampa = montarRampa();
        atual = apoios.computeIfAbsent("nave_casco", this::montarApoios);
        nave.definirCasco(atual.solido);
        for (int i = 0; i < poeiraPos.length; i++) {
            poeiraPos[i] = new Vetor3();
            poeiraVel[i] = new Vetor3();
        }
        for (double[] r : riscos) {
            r[0] = sorte.entre(-70, 70);
            r[1] = sorte.entre(-35, 45);
            r[2] = sorte.entre(-220, 40);
        }
    }

    private static Construtor.Malha escalada(Modelos modelos, String nome, double escala, boolean clarear) {
        Construtor c = new Construtor();
        c.copiar(escalados(modelos, nome, escala, clarear), 1, null, new Vetor3());
        return c.construir();
    }

    private static float[] escalados(Modelos modelos, String nome, double escala, boolean clarear) {
        float[] v = modelos.carregar(nome).vertices.clone();
        if (clarear) {
            // O casco foi pintado escuro para o contraluz; clareado, le melhor no chao.
            for (int i = 0; i < v.length; i += Construtor.FLOATS_POR_VERTICE) {
                if (v[i + 9] == 0) {
                    v[i + 6] *= 1.9f;
                    v[i + 7] *= 1.9f;
                    v[i + 8] *= 1.9f;
                }
            }
        }
        Construtor c = new Construtor();
        c.copiar(v, escala, null, new Vetor3());
        return c.vertices();
    }

    /** O modelo do interior traz discos parados sobre a mesa; o holograma de verdade e desenhado a parte. */
    private static Construtor.Malha semHologramaFixo(Modelos modelos) {
        float[] v = modelos.carregar("interior").vertices;
        int triangulo = Construtor.FLOATS_POR_VERTICE * 3;
        float[] limpo = new float[v.length];
        int usados = 0;
        for (int i = 0; i + triangulo <= v.length; i += triangulo) {
            boolean disco = true;
            for (int k = i; k < i + triangulo; k += Construtor.FLOATS_POR_VERTICE) {
                disco &= Math.abs(v[k] + 2.05f) < 0.4f && Math.abs(v[k + 2] + 1) < 0.4f && v[k + 1] > 1.05f
                        && v[k + 1] < 1.7f;
            }
            if (!disco) {
                System.arraycopy(v, i, limpo, usados, triangulo);
                usados += triangulo;
            }
        }
        Construtor c = new Construtor();
        c.copiar(java.util.Arrays.copyOf(limpo, usados), 1, null, new Vetor3());
        return c.construir();
    }

    private String forma = "nave_casco";
    private final java.util.Map<String, Apoios> apoios = new java.util.HashMap<>();

    /** Uma peca que sai do casco: a malha tem a origem no ponto onde ela se prende. */
    private static final class Peca {
        private final Vetor3 preso;
        private final Construtor.Malha malha;

        private Peca(Vetor3 preso, Construtor.Malha malha) {
            this.preso = preso;
            this.malha = malha;
        }
    }

    /** O que muda de um casco para outro alem da carcaca: pernas, ancoras, motores e a forma solida. */
    private static final class Apoios {
        private final java.util.List<Peca> pernas = new java.util.ArrayList<>();
        private final java.util.List<Peca> ancoras = new java.util.ArrayList<>();
        private Propulsores motores;
        private Volume solido;
    }

    /** Troca o casco e a pintura; pernas, rampa, motores e a forma solida acompanham o casco. */
    public void escolher(String nome, int cor) {
        casco = pinturas.computeIfAbsent(nome + cor, k -> montarCasco(nome, cor));
        if (!nome.equals(forma)) {
            forma = nome;
            atual = apoios.computeIfAbsent(nome, this::montarApoios);
            nave.definirCasco(atual.solido);
        }
    }

    private Apoios montarApoios(String nome) {
        Apoios r = new Apoios();
        float[] carcaca = Construtor.posicoes(modelos.carregar(nome).vertices, Nave.ESCALA, new Vetor3());
        r.motores = Propulsores.de(nome, carcaca);
        if (nome.equals("nave_casco")) {
            double[][] pes = {{-4.2, -1.4, 3.9}, {4.2, -1.4, 3.9}, {0, -1.4, -4.5}};
            float[] pronto = escalados(modelos, "nave_trem", Nave.ESCALA, true);
            separarPernas(r, pronto, pes);
            ancorar(r, pes);
            r.solido = new Volume(juntar(carcaca,
                    Construtor.posicoes(modelos.carregar("nave_trem").vertices, Nave.ESCALA, new Vetor3())));
            return r;
        }
        Volume so = new Volume(carcaca);
        Construtor passagem = new Construtor();
        float[] solido = carcaca;
        Cor metal = Cor.de(0x7d838d);
        Cor escuro = Cor.de(0x353a44);
        double[][] quer = {{-3.4, 3.2}, {3.4, 3.2}, {0, -4.4}};
        double[][] presas = new double[quer.length][];
        for (int i = 0; i < quer.length; i++) {
            double x = quer[i][0];
            double z = quer[i][1];
            double barriga = so.teto(x, z, 0.4, -50);
            // Sem casco em cima, a perna chega mais para o meio.
            for (int k = 0; k < 14 && Double.isInfinite(barriga); k++) {
                x *= 0.82;
                z *= 0.84;
                barriga = so.teto(x, z, 0.4, -50);
            }
            barriga = Double.isInfinite(barriga) ? 0 : barriga;
            double topo = barriga + 0.15;
            double comprimento = topo + Nave.PE;
            Construtor perna = new Construtor();
            perna.cilindro(new Vetor3(0, -comprimento, 0), 0.7, 0.55, 0.2, 10, metal, 0);
            perna.cilindro(new Vetor3(0, -comprimento + 0.2, 0), 0.24, 0.2, comprimento - 0.2, 8, escuro, 0);
            perna.cilindro(new Vetor3(0, -comprimento * 0.55, 0), 0.34, 0.34, comprimento * 0.55, 8, metal, 0);
            Vetor3 preso = new Vetor3(x, topo, z);
            solido = juntar(solido, Construtor.posicoes(perna.vertices(), 1, preso.copia().escalar(-1)));
            r.pernas.add(new Peca(preso, perna.construir()));
            presas[i] = new double[] {x, (barriga - Nave.PE) / 2, z};
        }
        // Passagem entre o topo da rampa e a barriga, quando ela fica mais alta.
        double alcapao = so.teto(0, 1.0, 0.8, -50);
        alcapao = Double.isInfinite(alcapao) ? 0.4 : alcapao;
        if (alcapao > -1.25) {
            double alto = alcapao + 0.25 + 1.36;
            passagem.caixa(new Vetor3(0, -1.36 + alto / 2, 0.85), 2.3, alto, 1.1, null, metal, 0);
            passagem.caixa(new Vetor3(0, -1.36 + alto / 2, 1.42), 1.5, alto * 0.8, 0.06, null, escuro, 0);
            passagem.caixa(new Vetor3(0, -1.3, 1.45), 2.4, 0.14, 0.1, null, Cor.de(0xd9661a), 0.6f);
            solido = juntar(solido, Construtor.posicoes(passagem.vertices(), 1, new Vetor3()));
            r.pernas.add(new Peca(new Vetor3(), passagem.construir()));
        }
        r.solido = new Volume(solido);
        ancorar(r, presas);
        return r;
    }

    /** Divide um trem pronto em pernas, cada uma presa pelo seu ponto mais alto. */
    private static void separarPernas(Apoios r, float[] v, double[][] pes) {
        int triangulo = Construtor.FLOATS_POR_VERTICE * 3;
        for (int p = 0; p < pes.length; p++) {
            float[] dela = new float[v.length];
            int usados = 0;
            for (int i = 0; i + triangulo <= v.length; i += triangulo) {
                double x = 0;
                double z = 0;
                for (int k = i; k < i + triangulo; k += Construtor.FLOATS_POR_VERTICE) {
                    x += v[k] / 3.0;
                    z += v[k + 2] / 3.0;
                }
                int perto = 0;
                for (int q = 1; q < pes.length; q++) {
                    if (Math.hypot(x - pes[q][0], z - pes[q][2]) < Math.hypot(x - pes[perto][0], z - pes[perto][2])) {
                        perto = q;
                    }
                }
                if (perto == p) {
                    System.arraycopy(v, i, dela, usados, triangulo);
                    usados += triangulo;
                }
            }
            if (usados == 0) {
                continue;
            }
            float topo = -1000;
            for (int k = 0; k < usados; k += Construtor.FLOATS_POR_VERTICE) {
                topo = Math.max(topo, dela[k + 1]);
            }
            double sx = 0;
            double sz = 0;
            int altos = 0;
            for (int k = 0; k < usados; k += Construtor.FLOATS_POR_VERTICE) {
                if (dela[k + 1] > topo - 0.5f) {
                    sx += dela[k];
                    sz += dela[k + 2];
                    altos++;
                }
            }
            Vetor3 preso = new Vetor3(sx / altos, topo, sz / altos);
            Construtor c = new Construtor();
            c.copiar(java.util.Arrays.copyOf(dela, usados), 1, null, preso.copia().escalar(-1));
            r.pernas.add(new Peca(preso, c.construir()));
        }
    }

    /** Cabos que prendem a nave ao chao nas luas, saindo de cada perna. */
    private static void ancorar(Apoios r, double[][] presas) {
        Cor cabo = Cor.de(0xffa95c);
        for (double[] p : presas) {
            Vetor3 de = new Vetor3(p[0] * 0.85, p[1], p[2] * 0.85);
            Vetor3 eixo = new Vetor3(p[0] * 1.55, -Nave.PE, p[2] * 1.45).subtrair(de);
            Giro g = Giro.entre(new Vetor3(0, 1, 0), eixo.copia().normalizar());
            Construtor c = new Construtor();
            c.caixa(eixo.copia().escalar(0.5), 0.12, eixo.tamanho(), 0.12, g, cabo, 0.8f);
            c.cilindro(eixo.copia(), 0.45, 0.05, 0.5, 6, cabo, 0.8f);
            r.ancoras.add(new Peca(de, c.construir()));
        }
    }

    private static float[] juntar(float[] a, float[] b) {
        float[] juntos = java.util.Arrays.copyOf(a, a.length + b.length);
        System.arraycopy(b, 0, juntos, a.length, b.length);
        return juntos;
    }

    /** Na pintura, as faixas laranja recebem a cor escolhida e o resto ganha um leve tom dela. */
    private Construtor.Malha montarCasco(String nome, int rgb) {
        float[] v = modelos.carregar(nome).vertices.clone();
        // O casco original foi pintado escuro para o contraluz; clareado, le melhor no chao.
        float clarear = nome.equals("nave_casco") ? 1.9f : 1.55f;
        Cor nova = rgb < 0 ? null : Cor.de(rgb);
        for (int i = 0; i < v.length; i += Construtor.FLOATS_POR_VERTICE) {
            if (v[i + 9] != 0) {
                continue;
            }
            float r = v[i + 6] * clarear;
            float g = v[i + 7] * clarear;
            float b = v[i + 8] * clarear;
            if (nova != null) {
                boolean faixa = r > 0.12f && r > g * 1.6f && g >= b;
                float claro = faixa ? 1 : (r + g + b) / 3;
                float quanto = faixa ? 1 : 0.55f;
                r += (nova.r * claro - r) * quanto;
                g += (nova.g * claro - g) * quanto;
                b += (nova.b * claro - b) * quanto;
            }
            v[i + 6] = r;
            v[i + 7] = g;
            v[i + 8] = b;
        }
        Construtor c = new Construtor();
        c.copiar(v, Nave.ESCALA, null, new Vetor3());
        return c.construir();
    }

    private Construtor.Malha montarRampa() {
        Construtor c = new Construtor();
        Cor metal = Cor.de(0x5b616c);
        Cor friso = Cor.de(0xd9661a);
        double comp = 5.2;
        c.caixa(new Vetor3(0, -0.07, comp / 2), 2.4, 0.14, comp, null, metal, 0);
        for (int lado = -1; lado <= 1; lado += 2) {
            c.caixa(new Vetor3(lado * 1.2, -0.03, comp / 2), 0.14, 0.22, comp, null, friso, 0.15f);
        }
        for (int i = 1; i < 8; i++) {
            c.caixa(new Vetor3(0, 0.02, i * comp / 8), 1.9, 0.05, 0.12, null, friso, 0.3f);
        }
        return c.construir();
    }

    public void atualizar(double dt, Nave.Comando comando, boolean pairar, boolean calma) {
        boolean pousada = nave.modo() == Nave.Modo.POUSADA;
        double rapido = Mat.limitar(nave.velocidade() / 200, 0, 1);
        forcaMotor = pousada ? 0 : 0.35 + rapido * 0.9 + (comando.turbo && !pairar ? 0.35 : 0);
        boolean mira = nave.modo() == Nave.Modo.VOANDO && !pairar;
        inclinaZ = Mat.misturar(inclinaZ, mira ? -comando.x * 0.45 : 0, Mat.suave(4, dt));
        inclinaX = Mat.misturar(inclinaX, mira ? comando.y * 0.07 : 0, Mat.suave(4, dt));
        Corpo corpo = mapa.corpoDe(nave.posicao);
        Vetor3 cima = corpo.cima(nave.posicao, new Vetor3());
        double descendo = -nave.giro.frente().ponto(cima);
        double alt = nave.altitudeSobreMarte();
        double querer = corpo == mapa.marte() && nave.modo() == Nave.Modo.VOANDO
                ? Mat.rampa(960, 700, alt) * Mat.rampa(230, 480, alt) * Mat.rampa(80, 220, nave.velocidade())
                        * Mat.rampa(0.05, 0.4, descendo) : 0;
        calor = Mat.misturar(calor, querer, Mat.suave(2.2, dt));
        // Poeira levantada perto do chao.
        if (!calma && !pousada && corpo != mapa.estacao() && nave.altura() < 24) {
            relogioPoeira += dt * Mat.rampa(24, 6, nave.altura()) * 34;
            while (relogioPoeira > 1) {
                relogioPoeira -= 1;
                int i = proximaPoeira++ % poeiraPos.length;
                Vetor3 lado = sorte.direcao().noPlano(cima).normalizar();
                poeiraPos[i].set(nave.posicao).somar(lado, sorte.entre(3, 8));
                mapa.corpoDe(poeiraPos[i]).colocar(poeiraPos[i], 0.9);
                poeiraVel[i].set(lado).escalar(sorte.entre(6, 17)).somar(cima, sorte.entre(0.5, 3));
                poeiraVida[i] = 1;
            }
        }
        for (int i = 0; i < poeiraPos.length; i++) {
            if (poeiraVida[i] > 0) {
                poeiraVida[i] -= dt * 0.55;
                poeiraPos[i].somar(poeiraVel[i], dt);
                poeiraVel[i].escalar(1 - dt * 1.4);
            }
        }
        if (nave.modo() == Nave.Modo.VOANDO) {
            for (double[] r : riscos) {
                r[2] += nave.velocidade() * dt * 1.3;
                if (r[2] > 40) {
                    r[2] -= 260;
                }
            }
        }
    }

    private Giro giroDoCasco() {
        return nave.giro.copia().vezes(new Giro().deEixo(0, 0, 1, inclinaZ))
                .vezes(new Giro().deEixo(1, 0, 0, inclinaX));
    }

    public void desenharFora(Desenhista d, double tempo) {
        Giro g = giroDoCasco();
        double motores = nave.modo() == Nave.Modo.POUSADA ? 0.12 : 1;
        d.solido(casco, nave.posicao, g, 1, Desenhista.OBJETO, motores, tempo);
        desenharPernas(d, g, tempo);
        if (nave.modo() == Nave.Modo.POUSADA) {
            if (nave.rampa > 0.01) {
                Giro inclinada = nave.giro.copia().vezes(new Giro().deEixo(1, 0, 0, nave.rampa * nave.anguloDaRampa()));
                d.solido(rampa, nave.paraMundo(0, -1.36, 1.4), inclinada, 1, Desenhista.OBJETO, 1, tempo);
            }
            if (nave.ancoragem > 0) {
                double k = Mat.rampa(0, 1, nave.ancoragem);
                for (Peca a : atual.ancoras) {
                    d.solido(a.malha, nave.paraMundo(a.preso.x, a.preso.y, a.preso.z), nave.giro, Math.max(0.02, k),
                            Desenhista.OBJETO, 1, tempo);
                }
            }
        }
    }

    /** Cada perna sai de dentro do casco, esticando e girando ate ficar em pe; no recolhimento faz o contrario. */
    private void desenharPernas(Desenhista d, Giro g, double tempo) {
        double k = Mat.rampa(0, 1, nave.trem);
        if (k <= 0.001) {
            return;
        }
        for (Peca p : atual.pernas) {
            Vetor3 preso = p.preso.copia();
            // A passagem da rampa (presa no meio) so aparece e some; as pernas dobram para o centro.
            boolean perna = preso.tamanho2() > 0.01;
            preso.y += perna ? (1 - k) * 0.7 : 0;
            Giro giro = g.copia();
            if (perna) {
                Vetor3 paraDentro = new Vetor3(-p.preso.x, 0, -p.preso.z).normalizar();
                Vetor3 eixo = new Vetor3(0, -1, 0).vetorial(paraDentro).normalizar();
                giro.vezes(Giro.eixo(eixo, (1 - Mat.rampa(0.15, 1, k)) * 1.45));
            }
            Vetor3 mundo = g.girar(preso).somar(nave.posicao);
            double largura = perna ? 0.35 + 0.65 * Mat.rampa(0, 0.5, k) : 1;
            double alto = perna ? 0.04 + 0.96 * Mat.rampa(0, 0.85, k) : k;
            d.esticado(p.malha, mundo, giro, largura, alto, largura, 0, tempo);
        }
    }

    public void desenharDentro(Desenhista d, Ambiente a, double tempo) {
        Vetor3 fora = nave.giro.inverso().girar(a.sol.copia());
        Vetor3 origem = nave.paraMundo(0, PISO, 0);
        double solFora = 0.5 * a.dia * (1 - a.po);
        d.interior(interior, origem, nave.giro, fora, solFora, tempo);
        d.interior(porta, nave.paraMundo(0, PISO + nave.porta * 2.55, 0), nave.giro, fora, solFora, tempo);
    }

    public void brilhos(Brilhos b, Ambiente a, double tempo, boolean visivelDeFora) {
        Giro g = giroDoCasco();
        double pulso = 0.93 + Math.sin(tempo * 47) * 0.04 + Math.sin(tempo * 13) * 0.03;
        if (nave.falhaDoMotor > 0) {
            pulso *= 0.35 + 0.65 * Math.max(0, Math.sin(tempo * 23) * Math.sin(tempo * 7));
        }
        Corpo corpo = mapa.corpoDe(nave.posicao);
        double claridade = corpo == mapa.marte() ? a.dia : 0.6;
        for (int i = 0; i < poeiraPos.length; i++) {
            if (poeiraVida[i] > 0) {
                double t = 3 + (1 - poeiraVida[i]) * 11;
                b.luz(poeiraPos[i], t, t, Cor.de(0xd19870).vezes(0.2 + claridade * 0.8), poeiraVida[i] * 0.5,
                        Brilhos.POEIRA);
            }
        }
        if (!visivelDeFora) {
            return;
        }
        if (forcaMotor > 0) {
            atual.motores.desenhar(b, nave.posicao, g, forcaMotor, Mat.limitar(nave.velocidade() / 200, 0, 1), pulso,
                    tempo);
        }
        // Plasma da entrada na atmosfera.
        if (calor > 0.02) {
            Vetor3 frente = nave.giro.frente();
            for (int i = 0; i < 70; i++) {
                double ang = i * 2.39996 + tempo * 3;
                double fase = (i * 0.137 + tempo * 2.6) % 1;
                double r = 3 + fase * 8;
                Vetor3 p = nave.paraMundo(Math.cos(ang) * r, Math.sin(ang) * r * 0.35, -10 + fase * 14);
                b.faixa(p, p.copia().somar(frente, -4 - fase * 9), 1.4, 0.1, Cor.de(fase < 0.35 ? 0xffd9a0 : 0xff5a14),
                        calor * (1 - fase * 0.6), Brilhos.TRACO);
            }
            Vetor3 nariz = nave.paraMundo(0, 0, -11);
            b.luz(nariz, 22, 14, Cor.de(0xff7a30), calor * 0.5, Brilhos.REDONDO);
        }
        // Riscos de velocidade no espaco.
        double opacidade = nave.modo() == Nave.Modo.VOANDO
                ? Mat.rampa(60, 260, nave.velocidade()) * (0.4 - a.atm * 0.3) : 0;
        if (opacidade > 0.01) {
            double comp = 0.5 + nave.velocidade() * 0.035;
            Cor c = Cor.de(0x7fb0ea);
            for (double[] r : riscos) {
                b.faixa(nave.paraMundo(r[0], r[1], r[2]), nave.paraMundo(r[0], r[1], r[2] - comp), 0.14, 0.14, c,
                        opacidade, Brilhos.TRACO);
            }
        }
        if (nave.modo() == Nave.Modo.POUSADA && nave.rampa > 0.1) {
            b.luz(nave.paraMundo(0, -1.6, 2.6), 4, 4, Cor.de(0xffc27a), nave.rampa * (0.15 + a.escuro * 0.6),
                    Brilhos.REDONDO);
        }
    }

    @Override
    public void dispose() {
        pinturas.values().forEach(Construtor.Malha::dispose);
        interior.dispose();
        porta.dispose();
        rampa.dispose();
        apoios.values().forEach(a -> {
            a.pernas.forEach(p -> p.malha.dispose());
            a.ancoras.forEach(p -> p.malha.dispose());
        });
    }
}
