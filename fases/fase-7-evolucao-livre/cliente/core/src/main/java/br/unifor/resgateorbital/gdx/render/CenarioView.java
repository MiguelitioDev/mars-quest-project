package br.unifor.resgateorbital.gdx.render;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Mat;
import br.unifor.resgateorbital.domain.geo.Ruido;
import br.unifor.resgateorbital.domain.geo.Sorte;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.mundo.Cubo;
import br.unifor.resgateorbital.domain.mundo.Estacao;
import br.unifor.resgateorbital.domain.mundo.Local;
import br.unifor.resgateorbital.domain.mundo.Lua;
import br.unifor.resgateorbital.domain.mundo.Mapa;
import br.unifor.resgateorbital.domain.mundo.Relevo;
import br.unifor.resgateorbital.domain.mundo.Volume;

import com.badlogic.gdx.utils.Disposable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Tudo o que nao se mexe: construcoes, pistas, luas, estacao orbital, asteroides e balizas. */
public final class CenarioView implements Disposable {
    private static final class Fixo {
        private final Construtor.Malha malha;
        private final Vetor3 posicao;
        private final double raio;
        private final double alcance;
        private final int estilo;

        private Fixo(Construtor.Malha malha, Vetor3 posicao, double raio, double alcance, int estilo) {
            this.malha = malha;
            this.posicao = posicao;
            this.raio = raio;
            this.alcance = alcance;
            this.estilo = estilo;
        }
    }

    private static final class Baliza {
        private final Vetor3 posicao;
        private final Cor cor;
        private final double tamanho;
        private final double fase;

        private Baliza(Vetor3 posicao, Cor cor, double tamanho, double fase) {
            this.posicao = posicao;
            this.cor = cor;
            this.tamanho = tamanho;
            this.fase = fase;
        }
    }

    /** Pas de cata-vento, que giram. */
    private static final class Rotor {
        private final Vetor3 posicao;
        private final Giro giro;
        private final double escala;
        private final double fase;

        private Rotor(Vetor3 posicao, Giro giro, double escala, double fase) {
            this.posicao = posicao;
            this.giro = giro;
            this.escala = escala;
            this.fase = fase;
        }
    }

    private final List<Rotor> rotores = new ArrayList<>();
    private Construtor.Malha pas;
    private final Mapa mapa;
    private final Modelos modelos;
    private final List<Fixo> fixos = new ArrayList<>();
    private final List<Baliza> balizas = new ArrayList<>();
    private final List<Vetor3[]> luzesDeBase = new ArrayList<>();
    private final List<Cor> coresDeBase = new ArrayList<>();
    private final Map<String, Construtor> montagem = new HashMap<>();
    private final Sorte sorte = new Sorte(1969);
    private final Construtor.Malha[] luaPerto = new Construtor.Malha[2];
    private final Construtor.Malha[] luaLonge = new Construtor.Malha[2];

    public CenarioView(Mapa mapa, Modelos modelos) {
        this.mapa = mapa;
        this.modelos = modelos;
        for (Local l : mapa.locais()) {
            pista(l);
        }
        bases();
        estacao();
        for (Map.Entry<String, Construtor> e : montagem.entrySet()) {
            Local l = mapa.local(e.getKey());
            fixos.add(new Fixo(e.getValue().construir(), l.origem, 130, 1800, Desenhista.OBJETO));
        }
        luaLonge[0] = lua(mapa.fobos(), 14, 0x8b7668);
        luaLonge[1] = lua(mapa.deimos(), 14, 0xa08c76);
        asteroides();
    }

    private Construtor montagemDe(Local l) {
        return montagem.computeIfAbsent(l.id, k -> new Construtor());
    }

    /** Coloca um modelo do kit em um local; quando solido, vira obstaculo. */
    private void construcao(String localId, String modelo, double escala, double leste, double norte, double giro,
            boolean solido) {
        Local l = mapa.local(localId);
        Vetor3 p = l.ponto(leste, norte, -0.15);
        Giro g = l.orientacao(p, giro);
        Modelos.Peca peca = modelos.carregar(modelo);
        Vetor3 meio = new Vetor3((peca.minimo.x + peca.maximo.x) / 2, peca.minimo.y,
                (peca.minimo.z + peca.maximo.z) / 2).escalar(escala);
        Vetor3 origem = p.copia().subtrair(g.girar(meio)).subtrair(l.origem);
        montagemDe(l).copiar(peca.vertices, escala, g, origem);
        if (modelo.equals("k_windturbine_tall")) {
            Vetor3 eixo = modelos.pivo(modelo + "_pas").escalar(escala).subtrair(meio);
            rotores.add(new Rotor(g.girar(eixo).somar(p), g, escala, sorte.proximo() * 6));
        }
        if (solido) {
            mapa.adicionarSolido(p, g, (peca.maximo.x - peca.minimo.x) * escala * 0.46,
                    (peca.maximo.z - peca.minimo.z) * escala * 0.46, (peca.maximo.y - peca.minimo.y) * escala * 0.96,
                    new Volume(Construtor.posicoes(peca.vertices, escala, meio)));
        }
    }

    private void baliza(String localId, double leste, double norte, double alto, int cor, double tamanho) {
        Local l = mapa.local(localId);
        balizas.add(new Baliza(l.ponto(leste, norte, alto), Cor.de(cor), tamanho, sorte.proximo() * 6));
    }

    private void luzDeBase(String localId, double leste, double norte, int cor) {
        luzesDeBase.add(new Vetor3[] {mapa.local(localId).ponto(leste, norte, 5)});
        coresDeBase.add(Cor.de(cor));
    }

    /** Disco de pouso com aro e luzes. */
    private void pista(Local l) {
        Local.Pista p = l.pista();
        Giro g = Giro.emPe(p.cima, p.frente);
        Construtor c = new Construtor();
        Cor piso = Cor.de(0x4c4440);
        Cor aro = Cor.de(0xff8a2a);
        c.cilindro(new Vetor3(0, -0.9, 0), 16, 15, 0.9, 28, piso, 0);
        for (int i = 0; i < 40; i++) {
            double a = 2 * Math.PI * i / 40;
            double b = 2 * Math.PI * (i + 1) / 40;
            c.quadrilatero(anel(12.4, a), anel(13.1, a), anel(13.1, b), anel(12.4, b), aro, 0.3f);
        }
        float[] v = c.vertices();
        c = montagemDe(l);
        c.copiar(v, 1, g, p.posicao.copia().subtrair(l.origem));
        for (int i = 0; i < 8; i++) {
            double a = i / 8.0 * Math.PI * 2;
            Vetor3 ponto = g.girar(new Vetor3(Math.cos(a) * 14.2, 0.45, Math.sin(a) * 14.2)).somar(p.posicao);
            balizas.add(new Baliza(ponto, Cor.de(0x6fc2ff), 1.3, i));
        }
    }

    private static Vetor3 anel(double r, double a) {
        return new Vetor3(Math.cos(a) * r, 0.04, -Math.sin(a) * r);
    }

    private void bases() {
        construcao("ares", "k_basemodule_garage", 17, -24, 24, 0.5, true);
        construcao("ares", "k_basemodule_B", 16, 29, 34, -0.35, true);
        construcao("ares", "satelliteDish_detailed", 9, -42, -4, 2.2, true);
        construcao("ares", "k_cargodepot_A", 6, 30, 7, -0.7, true);
        construcao("ares", "k_containers_A", 3.5, 34, -4, 0.4, true);
        construcao("ares", "k_solarpanel", 4.5, 22, 15, 0.3, true);
        construcao("ares", "craterLarge", 14, 60, 38, 0.2, false);
        construcao("ares", "k_windturbine_tall", 3.6, 46, 18, 0, true);
        construcao("ares", "rocket_fuelA", 6, -36, 34, 0, true);
        baliza("ares", -24, 24, 7.5, 0xff9a3c, 3.2);
        baliza("ares", 29, 34, 7, 0x6fc2ff, 3.4);
        baliza("ares", -42, -4, 9.5, 0xff3b30, 2.2);
        baliza("ares", 30, 7, 3.6, 0x59ffb0, 2.2);
        baliza("ares", -19, 17, 1.8, 0xffc27a, 3.6);
        luzDeBase("ares", -14, 15, 0xffa45c);
        luzDeBase("ares", 24, 10, 0x4dffb0);

        double[][] cristais = {{0, 0, 9}, {-12, 8, 6}, {15, 4, 5}, {4, -15, 7}, {-18, -9, 4}, {11, 17, 4}};
        for (double[] k : cristais) {
            construcao("cristais", "rock_crystalsLargeA", k[2], k[0], k[1], sorte.proximo() * 6, k[2] > 5);
            baliza("cristais", k[0], k[1], k[2] * 0.5, 0x35e09a, k[2] * 1.5);
        }
        luzDeBase("cristais", 0, 0, 0x35e09a);

        construcao("hellas", "k_basemodule_A", 15, -16, 14, 0.4, true);
        construcao("hellas", "k_cargodepot_A", 6, 16, 9, 1.4, true);
        construcao("hellas", "satelliteDish_detailed", 6, 34, -14, 1.1, true);
        construcao("hellas", "k_containers_A", 3, 24, 0, 0, true);
        construcao("hellas", "k_windturbine_tall", 4.2, 6, 38, 0, true);
        baliza("hellas", -16, 14, 6.4, 0xffc27a, 5);
        baliza("hellas", 16, 9, 3.4, 0x59ffb0, 3);
        baliza("hellas", 6, 38, 8, 0xff3b30, 2.6);
        baliza("hellas", 0, 2, 1.4, 0xffc27a, 3.2);
        luzDeBase("hellas", -6, 8, 0xffa45c);

        construcao("marineris", "k_lander_A", 10, -30, 24, 0.8, true);
        construcao("marineris", "k_containers_A", 3, 18, -14, 0, true);
        construcao("marineris", "k_drill_structure", 4.5, 34, -8, 0, true);
        construcao("marineris", "q_pedra5", 6, -12, 30, 1, true);
        construcao("marineris", "q_pedra3", 3.6, 40, 14, 2, true);
        baliza("marineris", 18, -14, 3, 0xffc27a, 3);
        baliza("marineris", -30, 24, 4, 0x6fc2ff, 3);
        luzDeBase("marineris", 0, 12, 0xffa45c);

        construcao("olimpo", "k_structure_tall", 7, -22, 34, 0.3, true);
        construcao("olimpo", "satelliteDish_detailed", 10, 24, 36, -0.6, true);
        construcao("olimpo", "k_basemodule_C", 13, -34, -20, 1.2, true);
        construcao("olimpo", "turret_single", 6, 36, 14, 0, true);
        baliza("olimpo", -22, 34, 8, 0xff9a3c, 3.4);
        baliza("olimpo", 24, 36, 10, 0xff3b30, 2.4);
        luzDeBase("olimpo", 0, 20, 0xffa45c);

        construcao("polo", "k_basemodule_garage", 15, -30, 30, 0.7, true);
        construcao("polo", "k_basemodule_B", 13, 36, 30, -0.9, true);
        construcao("polo", "gate_complex", 9, 0, 46, 0, false);
        construcao("polo", "k_solarpanel", 5, 22, -24, 0.4, true);
        construcao("polo", "rock_crystalsLargeB", 6, -44, 4, 1, true);
        construcao("polo", "rock_crystalsLargeB", 4, 46, -2, 2, true);
        baliza("polo", -30, 30, 6, 0xffc27a, 5);
        baliza("polo", 36, 30, 6, 0x6fc2ff, 4);
        baliza("polo", -7, 45, 7, 0x35e09a, 3);
        baliza("polo", 7, 45, 7, 0x35e09a, 3);
        luzDeBase("polo", -18, 20, 0x9fd0ff);
        luzDeBase("polo", 20, 22, 0xffa45c);

        construcao("fobos", "k_lander_A", 11, -34, 4, 0.5, true);
        construcao("fobos", "k_drill_structure", 6, -6, 38, 0, true);
        construcao("fobos", "k_containers_A", 3, 30, 8, 0, true);
        construcao("fobos", "k_structure_tall", 3.4, 16, 38, 0, true);
        baliza("fobos", -34, 4, 5, 0xffc27a, 3.4);
        baliza("fobos", -6, 38, 7, 0xff3b30, 2.4);
        luzDeBase("fobos", -10, 20, 0xffa45c);

        construcao("deimos", "k_basemodule_C", 13, -4, 38, 0, true);
        construcao("deimos", "satelliteDish_detailed", 7, -34, 10, 1.6, true);
        construcao("deimos", "k_windturbine_tall", 4, 36, 2, 0, true);
        baliza("deimos", -4, 38, 6, 0x6fc2ff, 4);
        baliza("deimos", -34, 10, 7, 0xff3b30, 2.2);
        luzDeBase("deimos", -8, 22, 0x9fd0ff);
    }

    private void estacao() {
        Local l = mapa.local("estacao");
        Construtor c = montagemDe(l);
        Giro g = l.orientacao(l.origem, 0);
        Construtor deck = new Construtor();
        Cor chapa = Cor.de(0x59616e);
        Cor escura = Cor.de(0x262b35);
        Cor laranja = Cor.de(0xd9661a);
        double r = Estacao.RAIO_DO_CONVES;
        deck.cilindro(new Vetor3(0, -3, 0), r - 6, r, 3, 36, chapa, 0);
        deck.cilindro(new Vetor3(0, -12, 0), 12, 20, 9, 18, escura, 0);
        deck.cilindro(new Vetor3(0, -34, 0), 3, 5, 22, 10, chapa, 0);
        for (int anelDeFaixas = 1; anelDeFaixas <= 3; anelDeFaixas++) {
            double raioDoAnel = anelDeFaixas * 15;
            for (int i = 0; i < 48; i += 2) {
                double a = 2 * Math.PI * i / 48;
                double b = 2 * Math.PI * (i + 1) / 48;
                deck.quadrilatero(anel(raioDoAnel, a), anel(raioDoAnel + 0.5, a), anel(raioDoAnel + 0.5, b),
                        anel(raioDoAnel, b), anelDeFaixas == 3 ? laranja : escura, anelDeFaixas == 3 ? 0.5f : 0);
            }
        }
        for (int i = 0; i < 36; i++) {
            double a = 2 * Math.PI * i / 36;
            Vetor3 p = new Vetor3(Math.cos(a) * (r - 0.4), 0.55, -Math.sin(a) * (r - 0.4));
            deck.caixa(p, 0.3, 1.1, 0.3, null, escura, 0);
            double b = a + Math.PI / 36;
            deck.caixa(new Vetor3(Math.cos(b) * (r - 0.4), 1.05, -Math.sin(b) * (r - 0.4)), 0.12, 0.12, 8.9,
                    new Giro().deEixo(0, 1, 0, b), laranja, 0.6f);
        }
        // Paineis solares.
        for (int lado = -1; lado <= 1; lado += 2) {
            deck.caixa(new Vetor3(lado * (r + 20), -4, 0), 40, 0.8, 1.2, null, chapa, 0);
            for (int i = 0; i < 4; i++) {
                deck.caixa(new Vetor3(lado * (r + 12 + i * 9), -4, 0), 8, 0.3, 30, new Giro().deEixo(1, 0, 0, 0.25),
                        Cor.de(0x1b3a6b), 0.25f);
            }
        }
        detalhesDaEstacao(deck, r, chapa, escura, laranja);
        c.copiar(deck.vertices(), 1, g, new Vetor3());
        construcao("estacao", "k_basemodule_A", 13, -4, 36, 0, false);
        construcao("estacao", "k_structure_tall", 5, -36, 26, 0.8, true);
        construcao("estacao", "k_solarpanel", 4, 36, 26, -0.8, true);
        construcao("estacao", "k_lander_A", 8, 34, -26, 2.4, true);
        for (int i = 0; i < 6; i++) {
            double a = i / 6.0 * Math.PI * 2;
            baliza("estacao", Math.cos(a) * 49, Math.sin(a) * 49, 1.8, i % 2 == 0 ? 0xff3b4a : 0x6fc2ff, 3);
        }
        luzDeBase("estacao", -16, 10, 0x9fd0ff);
        luzDeBase("estacao", 18, 10, 0xffa45c);
    }

    /**
     * Anel habitado, raios, tanques e torres. Tudo fica fora do conves ou abaixo dele, para nao atrapalhar
     * quem anda e quem pousa.
     */
    private void detalhesDaEstacao(Construtor deck, double r, Cor chapa, Cor escura, Cor laranja) {
        Cor clara = Cor.de(0xb9c2d0);
        Cor janela = Cor.de(0x9fd8ff);
        Cor ouro = Cor.de(0xc99a3a);
        double raio = r + 8;
        int pecas = 60;
        for (int i = 0; i < pecas; i++) {
            double a = 2 * Math.PI * i / pecas;
            Giro giro = new Giro().deEixo(0, 1, 0, a);
            Vetor3 meio = new Vetor3(Math.cos(a) * raio, -9, -Math.sin(a) * raio);
            double comprimento = 2 * Math.PI * raio / pecas * 1.04;
            deck.caixa(meio, 3.4, 2.6, comprimento, giro, i % 10 == 0 ? laranja : chapa, 0);
            if (i % 2 == 0) {
                Vetor3 fora = new Vetor3(Math.cos(a) * (raio + 1.75), -9, -Math.sin(a) * (raio + 1.75));
                deck.caixa(fora, 0.12, 0.7, comprimento * 0.6, giro, janela, 1.3f);
            }
        }
        for (int i = 0; i < 6; i++) {
            double a = 2 * Math.PI * i / 6 + 0.26;
            Giro giro = new Giro().deEixo(0, 1, 0, a);
            double meio = (raio + 16) / 2;
            deck.caixa(new Vetor3(Math.cos(a) * meio, -9, -Math.sin(a) * meio), raio - 16, 0.7, 0.9, giro, escura, 0);
            Vetor3 modulo = new Vetor3(Math.cos(a) * raio, -9, -Math.sin(a) * raio);
            deck.caixa(modulo, 6.5, 5, 5.5, giro, clara, 0);
            deck.caixa(modulo.copia().somar(0, 3.1, 0), 4, 1.2, 3.4, giro, escura, 0);
            deck.cilindro(modulo.copia().somar(0, 3.7, 0), 0.18, 0.08, 4, 6, clara, 0);
            deck.esfera(modulo.copia().somar(0, 7.9, 0), 0.35, 0.35, 0.35, 5,
                    Cor.de(i % 2 == 0 ? 0xff3b4a : 0x59ffb0), 2.4f);
        }
        // Tanques e tubulacao sob o conves.
        for (int i = 0; i < 4; i++) {
            double a = 2 * Math.PI * i / 4 + 0.78;
            Vetor3 tanque = new Vetor3(Math.cos(a) * 24, -17, -Math.sin(a) * 24);
            deck.esfera(tanque, 5.5, 5.5, 5.5, 10, i % 2 == 0 ? ouro : clara, 0);
            deck.cilindro(tanque.copia().somar(0, 4.5, 0), 0.8, 0.8, 8, 8, escura, 0);
            deck.cilindro(tanque.copia().somar(0, -1, 0), 5.7, 5.7, 0.5, 14, laranja, 0.2f);
        }
        // Mastro inferior de comunicacao.
        deck.cilindro(new Vetor3(0, -52, 0), 0.5, 1.6, 19, 8, clara, 0);
        for (int i = 0; i < 4; i++) {
            deck.cilindro(new Vetor3(0, -50 + i * 4.5, 0), 4.5 - i * 0.6, 4.5 - i * 0.6, 0.35, 16, escura, 0);
        }
        deck.esfera(new Vetor3(0, -53, 0), 0.9, 0.9, 0.9, 6, Cor.de(0xff3b4a), 3);
        // Torres altas nas bordas, com pratos.
        for (int lado = -1; lado <= 1; lado += 2) {
            Vetor3 pe = new Vetor3(lado * (raio + 4), -9, lado * 18);
            deck.cilindro(pe, 1.1, 0.45, 30, 8, chapa, 0);
            deck.cilindro(pe.copia().somar(0, 24, 0), 4.2, 3.4, 0.5, 18, clara, 0);
            deck.cilindro(pe.copia().somar(0, 18, 0), 2.4, 2.0, 0.4, 14, clara, 0);
            deck.esfera(pe.copia().somar(0, 30.5, 0), 0.5, 0.5, 0.5, 5, janela, 3);
            // Divisorias que desenham as celulas dos paineis solares.
            for (int i = 0; i < 4; i++) {
                for (int k = -2; k <= 2; k++) {
                    deck.caixa(new Vetor3(lado * (r + 12 + i * 9), -4 - k * 6 * Math.sin(0.25) + 0.2,
                            k * 6 * Math.cos(0.25)), 8.1, 0.08, 0.14, new Giro().deEixo(1, 0, 0, 0.25), clara, 0.15f);
                }
            }
        }
    }

    private Construtor.Malha lua(Lua lua, int resolucao, int tom) {
        Construtor c = new Construtor();
        Cor claro = Cor.de(tom);
        Cor escuro = claro.copia().vezes(0.35);
        double raio = lua.raio();
        for (int f = 0; f < 6; f++) {
            Vetor3[] p = new Vetor3[(resolucao + 1) * (resolucao + 1)];
            Cor[] cores = new Cor[p.length];
            for (int j = 0; j <= resolucao; j++) {
                for (int i = 0; i <= resolucao; i++) {
                    Vetor3 d = Cubo.direcao(f, (double) i / resolucao * 2 - 1, (double) j / resolucao * 2 - 1,
                            new Vetor3());
                    double h = lua.relevo(d);
                    int k = j * (resolucao + 1) + i;
                    p[k] = d.copia().escalar(raio + h);
                    double mancha = Ruido.em(d.x * 7, d.y * 7, d.z * 7 + lua.semente());
                    cores[k] = escuro.copia().misturar(claro, Mat.limitar(h / (raio * 0.12) + 0.55 + (mancha - 0.5), 0, 1))
                            .vezes(0.85 + Ruido.em(p[k].x * 0.4, p[k].y * 0.4, p[k].z * 0.4) * 0.3);
                }
            }
            for (int j = 0; j < resolucao; j++) {
                for (int i = 0; i < resolucao; i++) {
                    int a = j * (resolucao + 1) + i;
                    int[][] triangulos = {{a, a + 1, a + resolucao + 1}, {a + 1, a + resolucao + 2, a + resolucao + 1}};
                    for (int[] t : triangulos) {
                        Vetor3 n = p[t[1]].copia().subtrair(p[t[0]]).vetorial(p[t[2]].copia().subtrair(p[t[0]]))
                                .normalizar();
                        for (int k : t) {
                            c.vertice(p[k].x, p[k].y, p[k].z, n.x, n.y, n.z, cores[k], 0);
                        }
                    }
                }
            }
        }
        return c.construir();
    }

    /** Asteroides com as rochas do Space Kit; o raio 1 corresponde a um diametro de 2. */
    private float[] pedraEspacial(int i) {
        float[] v = modelos.carregar("q_pedra" + (i + 1)).vertices.clone();
        for (int k = 0; k < v.length; k += Construtor.FLOATS_POR_VERTICE) {
            v[k] *= 2;
            v[k + 1] *= 2;
            v[k + 2] *= 2;
        }
        return v;
    }

    /** Cinturao na rota de chegada e destrocos em volta da estacao. */
    private void asteroides() {
        float[][] variantes = new float[4][];
        for (int i = 0; i < 4; i++) {
            variantes[i] = pedraEspacial(i);
        }
        Vetor3 inicio = inicioDaRota();
        Vetor3 alvo = olharInicial();
        Vetor3 rumo = alvo.copia().subtrair(inicio).normalizar();
        Vetor3 lado = rumo.copia().vetorial(inicio).normalizar();
        Vetor3 alto = lado.copia().vetorial(rumo).normalizar();
        Construtor c = new Construtor();
        Vetor3 centro = inicio.copia().somar(rumo, 900);
        for (int i = 0; i < 170; i++) {
            double raio = 0;
            Vetor3 p = null;
            for (int tentativa = 0; tentativa < 20; tentativa++) {
                raio = sorte.proximo() < 0.1 ? sorte.entre(34, 80) : sorte.entre(3, 22);
                p = inicio.copia().somar(rumo, sorte.entre(-300, 2100)).somar(lado, sorte.entre(-900, 900))
                        .somar(alto, sorte.entre(-420, 480));
                Vetor3 d = p.copia().subtrair(inicio);
                double fora = Math.hypot(d.ponto(lado), d.ponto(alto));
                // Corredor livre no meio, com uma pedra ou outra cruzando.
                if (fora > 110 + raio * 1.5 || sorte.proximo() < 0.04 && d.ponto(rumo) > 350) {
                    break;
                }
            }
            c.copiar(variantes[i % 4], raio, new Giro().deEixo(0.577, 0.577, 0.577, sorte.proximo() * 6),
                    p.copia().subtrair(centro));
            rochas.add(new Mapa.Rocha(p, raio * 0.95, raio));
        }
        fixos.add(new Fixo(c.construir(), centro, 1800, 30000, Desenhista.ASTEROIDE));
        Estacao e = mapa.estacao();
        Construtor destrocos = new Construtor();
        for (int i = 0; i < 40; i++) {
            Vetor3 d = sorte.direcao();
            double distancia = sorte.entre(230, 520);
            double raio = sorte.entre(3, 14);
            destrocos.copiar(variantes[i % 4], raio, null, d.copia().escalar(distancia));
            rochas.add(new Mapa.Rocha(e.centro().copia().somar(d, distancia), raio * 0.95, raio));
        }
        fixos.add(new Fixo(destrocos.construir(), e.centro(), 540, 9000, Desenhista.ASTEROIDE));
    }

    /** Rochas soltas no espaco, para a nave bater. */
    public final List<Mapa.Rocha> rochas = new ArrayList<>();

    /** De onde a Jangada parte no comeco do jogo. */
    public Vetor3 inicioDaRota() {
        return Relevo.deslocar(mapa.relevo().sitio("ares").direcao, 750, -2600).escalar(Relevo.RAIO + 2900);
    }

    public Vetor3 olharInicial() {
        return mapa.relevo().sitio("ares").direcao.copia().escalar(Relevo.RAIO + 1500);
    }

    public void desenhar(Desenhista d, Vista vista, double tempo) {
        double alt = vista.posicao.tamanho() - Relevo.RAIO;
        for (Fixo f : fixos) {
            if (f.estilo == Desenhista.ASTEROIDE && alt < 420) {
                continue;
            }
            if (vista.posicao.distancia(f.posicao) < f.alcance && vista.ve(f.posicao, f.raio)) {
                d.solido(f.malha, f.posicao, null, 1, f.estilo, 1, tempo);
            }
        }
        if (pas == null) {
            Construtor c = new Construtor();
            c.copiar(modelos.carregar("k_windturbine_tall_pas").vertices, 1, null, new Vetor3());
            pas = c.construir();
        }
        for (Rotor r : rotores) {
            if (vista.posicao.distancia(r.posicao) < 700) {
                Giro girando = r.giro.copia().vezes(new Giro().deEixo(0, 0, 1, tempo * 2.2 + r.fase));
                d.solido(pas, r.posicao, girando, r.escala, Desenhista.OBJETO, 0, tempo);
            }
        }
        Lua[] luas = {mapa.fobos(), mapa.deimos()};
        int[] tons = {0x8b7668, 0xa08c76};
        for (int i = 0; i < 2; i++) {
            boolean perto = vista.posicao.distancia(luas[i].centro()) < luas[i].raio() + 900;
            if (perto && luaPerto[i] == null) {
                luaPerto[i] = lua(luas[i], Lua.RESOLUCAO, tons[i]);
            }
            if (vista.ve(luas[i].centro(), luas[i].raio() * 1.3)) {
                d.solido(perto ? luaPerto[i] : luaLonge[i], luas[i].centro(), null, 1, Desenhista.OBJETO, 0, tempo);
            }
        }
    }

    public void brilhos(Brilhos b, Vista vista, Ambiente a, double tempo) {
        for (Baliza s : balizas) {
            if (vista.posicao.distancia2(s.posicao) > 700 * 700) {
                continue;
            }
            double pulso = 0.8 + 0.2 * Math.sin(tempo * 2.6 + s.fase);
            double tamanho = s.tamanho * (0.8 + a.escuro * 0.7);
            b.luz(s.posicao, tamanho, tamanho, s.cor, (0.22 + a.escuro * 0.78) * pulso, Brilhos.REDONDO);
        }
        // A luz verde dos cristais, visivel de longe.
        Local cristais = mapa.local("cristais");
        if (vista.posicao.distancia(cristais.origem) < 2500) {
            b.faixa(cristais.ponto(0, 0, 1), cristais.ponto(0, 0, 190), 9, 2, Cor.de(0x35e09a),
                    (0.12 + a.escuro * 0.4) * (0.75 + 0.25 * Math.sin(tempo * 1.7)), Brilhos.TRACO);
        }
    }

    /** Acende as luzes das bases mais proximas nas posicoes 1 a 3 do ambiente. */
    public void luzes(Ambiente a, Vetor3 foco) {
        int usadas = 1;
        for (int i = 0; i < luzesDeBase.size() && usadas < 4; i++) {
            Vetor3 p = luzesDeBase.get(i)[0];
            if (p.distancia2(foco) < 90 * 90) {
                a.lampadas[usadas].set(p);
                a.lampadasCor[usadas].set(coresDeBase.get(i)).vezes(0.6 + a.escuro * 2.8);
                usadas++;
            }
        }
    }

    @Override
    public void dispose() {
        for (Fixo f : fixos) {
            f.malha.dispose();
        }
        if (pas != null) {
            pas.dispose();
        }
        for (int i = 0; i < 2; i++) {
            luaLonge[i].dispose();
            if (luaPerto[i] != null) {
                luaPerto[i].dispose();
            }
        }
    }
}
