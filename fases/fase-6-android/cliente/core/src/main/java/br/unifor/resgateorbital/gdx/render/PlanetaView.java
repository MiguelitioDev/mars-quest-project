package br.unifor.resgateorbital.gdx.render;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Mat;
import br.unifor.resgateorbital.domain.geo.Ruido;
import br.unifor.resgateorbital.domain.geo.Sorte;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.mundo.Cubo;
import br.unifor.resgateorbital.domain.mundo.Mapa;
import br.unifor.resgateorbital.domain.mundo.Relevo;

import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.TimeUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** O terreno de Marte: cada face do cubo e dividida em quadros menores perto da camera. */
public final class PlanetaView implements Disposable {
    private static final double RAIO = Relevo.RAIO;

    private static final class No {
        private final int face;
        private final int nivel;
        private final double u0;
        private final double v0;
        private final double tamanho;
        private final Vetor3 direcao = new Vetor3();
        private final Vetor3 centro;
        private final double metros;
        private No[] filhos;
        private Construtor.Malha malha;
        private long usado;
        private double peso;

        private No(Relevo relevo, int face, int nivel, double u0, double v0) {
            this.face = face;
            this.nivel = nivel;
            this.u0 = u0;
            this.v0 = v0;
            this.tamanho = 2.0 / (1 << nivel);
            Cubo.direcao(face, u0 + tamanho / 2, v0 + tamanho / 2, direcao);
            this.metros = RAIO * Math.PI / 2 / (1 << nivel);
            this.centro = direcao.copia().escalar(RAIO + relevo.altura(direcao));
        }
    }

    private static final Cor BASALTO = Cor.de(0x563026);
    private static final Cor FERRO = Cor.de(0x8f4a2c);
    private static final Cor AREIA = Cor.de(0xb57852);
    private static final Cor PO = Cor.de(0xcb9c7c);
    private static final Cor GELO = Cor.de(0xe9e2dd);

    private final Mapa mapa;
    private final Relevo relevo;
    private final No[] raizes = new No[6];
    private final List<No> visiveis = new ArrayList<>();
    private final List<No> fila = new ArrayList<>();
    private long quadro;
    private static final double FATOR_ALTO = 1.9;
    private double fator = FATOR_ALTO;
    private Construtor.Malha pedras;
    private final Vetor3 centroDasPedras = new Vetor3();
    private long celulaAtual = Long.MIN_VALUE;
    private final float[] rochaModelo = rochaModelo();

    public PlanetaView(Mapa mapa) {
        this.mapa = mapa;
        this.relevo = mapa.relevo();
        for (int f = 0; f < 6; f++) {
            raizes[f] = new No(relevo, f, 0, -1, -1);
            construir(raizes[f]);
        }
    }

    /**
     * So as cores que mudam devagar ficam no vertice. Camadas de rocha, manchas e graos sao pintados por pixel no
     * sombreador: no vertice eles viravam quadrados, porque ao longe ha um vertice a cada dezenas de metros.
     * O canal de brilho leva a quantidade de gelo, que cobre ate os paredoes.
     */
    private Cor corDoChao(Vetor3 d, double h) {
        double x = d.x * RAIO;
        double y = d.y * RAIO;
        double z = d.z * RAIO;
        double manto = Ruido.em(x / 1150 + 3, y / 1150, z / 1150) * 0.68
                + Ruido.em(x / 270, y / 270 + 2, z / 270) * 0.32;
        Cor c = BASALTO.copia().misturar(FERRO, Mat.rampa(0.3, 0.5, manto)).misturar(AREIA, Mat.rampa(0.52, 0.72, manto));
        c.misturar(PO, Mat.rampa(45, 150, h) * 0.8);
        c.misturar(BASALTO, Mat.rampa(-30, -85, h) * 0.45);
        return c;
    }

    private static double gelo(Vetor3 d) {
        double polo = Math.abs(d.y)
                + (Ruido.em(d.x * RAIO / 240, d.y * RAIO / 240, d.z * RAIO / 240 + 6) - 0.5) * 0.09;
        return Mat.rampa(0.88, 0.915, polo);
    }

    private void construir(No no) {
        int n = relevo.resolucao();
        int l = n + 3;
        double passo = no.tamanho / n;
        double[] alturas = new double[l * l];
        Vetor3[] pontos = new Vetor3[l * l];
        for (int j = 0; j < l; j++) {
            for (int i = 0; i < l; i++) {
                Vetor3 d = Cubo.direcao(no.face, no.u0 + (i - 1) * passo, no.v0 + (j - 1) * passo, new Vetor3());
                double h = relevo.altura(d);
                alturas[j * l + i] = h;
                pontos[j * l + i] = d.escalar(RAIO + h);
            }
        }
        Vetor3[] p = new Vetor3[(n + 1) * (n + 1)];
        Cor[] cores = new Cor[p.length];
        Vetor3[] normais = new Vetor3[p.length];
        float[] gelos = new float[p.length];
        for (int j = 0; j <= n; j++) {
            for (int i = 0; i <= n; i++) {
                int k = j * (n + 1) + i;
                int g = (j + 1) * l + i + 1;
                Vetor3 ponto = pontos[g];
                Vetor3 d = ponto.copia().normalizar();
                Vetor3 a = pontos[g + 1].copia().subtrair(pontos[g - 1]);
                Vetor3 b = pontos[g + l].copia().subtrair(pontos[g - l]);
                Vetor3 normal = a.vetorial(b).normalizar();
                gelos[k] = (float) gelo(d);
                cores[k] = corDoChao(d, alturas[g]).misturar(GELO, gelos[k]);
                normais[k] = normal;
                p[k] = ponto.copia().subtrair(no.centro);
            }
        }
        Construtor c = new Construtor();
        for (int j = 0; j < n; j++) {
            for (int i = 0; i < n; i++) {
                int a = j * (n + 1) + i;
                // Normais por vertice: a luz passa suave de um triangulo para o outro.
                for (int v : new int[] {a, a + 1, a + n + 1, a + 1, a + n + 2, a + n + 1}) {
                    vertice(c, p[v], normais[v], cores[v], gelos[v]);
                }
            }
        }
        // Saia: tampa as frestas entre quadros de tamanhos diferentes.
        int[] borda = new int[4 * n];
        int k = 0;
        for (int i = 0; i < n; i++) {
            borda[k++] = i;
        }
        for (int j = 0; j < n; j++) {
            borda[k++] = j * (n + 1) + n;
        }
        for (int i = n; i > 0; i--) {
            borda[k++] = n * (n + 1) + i;
        }
        for (int j = n; j > 0; j--) {
            borda[k++] = j * (n + 1);
        }
        double saia = Math.max(2.5, no.metros / n * 1.6);
        for (int m = 0; m < borda.length; m++) {
            int de = borda[m];
            int para = borda[(m + 1) % borda.length];
            Vetor3 a = p[de];
            Vetor3 b = p[para];
            Vetor3 abaixoA = afundar(a, no.centro, saia);
            Vetor3 abaixoB = afundar(b, no.centro, saia);
            vertice(c, a, normais[de], cores[de], gelos[de]);
            vertice(c, abaixoA, normais[de], cores[de], gelos[de]);
            vertice(c, b, normais[para], cores[para], gelos[para]);
            vertice(c, b, normais[para], cores[para], gelos[para]);
            vertice(c, abaixoA, normais[de], cores[de], gelos[de]);
            vertice(c, abaixoB, normais[para], cores[para], gelos[para]);
        }
        no.malha = c.construir();
    }

    private static Vetor3 afundar(Vetor3 p, Vetor3 centro, double quanto) {
        Vetor3 mundo = p.copia().somar(centro);
        return mundo.comTamanho(mundo.tamanho() - quanto).subtrair(centro);
    }

    private static void vertice(Construtor c, Vetor3 p, Vetor3 n, Cor cor, float gelo) {
        c.vertice(p.x, p.y, p.z, n.x, n.y, n.z, cor, gelo);
    }

    private void descartar(No no) {
        if (no.filhos != null) {
            for (No f : no.filhos) {
                descartar(f);
            }
            no.filhos = null;
        }
        if (no.malha != null) {
            no.malha.dispose();
            no.malha = null;
        }
    }

    /** Escolhe os quadros a desenhar e constroi os que faltam, dentro do tempo dado (em milissegundos). */
    public void atualizar(Vetor3 camera, double orcamento) {
        quadro++;
        visiveis.clear();
        fila.clear();
        double distancia = camera.tamanho();
        Vetor3 direcao = camera.copia().normalizar();
        double horizonte = Math.acos(Mat.limitar((RAIO - 150) / Math.max(distancia, RAIO - 100), -1, 1))
                + Math.acos((RAIO - 150) / (RAIO + 420));
        for (No r : raizes) {
            visitar(r, camera, direcao, horizonte);
        }
        fila.sort(Comparator.comparingDouble(no -> no.peso));
        long limite = TimeUtils.nanoTime() + (long) (orcamento * 1e6);
        int feitos = 0;
        for (No no : fila) {
            if (feitos > 0 && TimeUtils.nanoTime() > limite) {
                break;
            }
            if (no.malha == null) {
                construir(no);
                feitos++;
            }
        }
        if (quadro % 90 == 0) {
            for (No r : raizes) {
                limpar(r);
            }
        }
    }

    private void visitar(No no, Vetor3 camera, Vetor3 direcao, double horizonte) {
        no.usado = quadro;
        if (no.direcao.angulo(direcao) - no.metros * 0.75 / RAIO > horizonte) {
            return;
        }
        double distancia = Math.max(0, camera.distancia(no.centro) - no.metros * 0.72);
        if (no.nivel < Relevo.NIVEL_MAXIMO && distancia < no.metros * fator) {
            if (no.filhos == null) {
                double t = no.tamanho / 2;
                no.filhos = new No[4];
                for (int i = 0; i < 4; i++) {
                    no.filhos[i] = new No(relevo, no.face, no.nivel + 1, no.u0 + (i % 2) * t, no.v0 + (i / 2) * t);
                }
            }
            boolean pronto = true;
            for (No f : no.filhos) {
                f.usado = quadro;
                if (f.malha == null) {
                    pronto = false;
                    f.peso = camera.distancia(f.centro) / f.metros;
                    fila.add(f);
                }
            }
            if (pronto) {
                for (No f : no.filhos) {
                    visitar(f, camera, direcao, horizonte);
                }
                return;
            }
        }
        visiveis.add(no);
    }

    private void limpar(No no) {
        if (no.filhos == null) {
            return;
        }
        boolean velhos = true;
        for (No f : no.filhos) {
            velhos &= quadro - f.usado > 150;
        }
        for (No f : no.filhos) {
            if (velhos) {
                descartar(f);
            } else {
                limpar(f);
            }
        }
        if (velhos) {
            no.filhos = null;
        }
    }

    /** So as pedras: elas fazem sombra, o terreno apenas recebe. */
    public void desenharPedras(Desenhista d, double tempo) {
        if (pedras != null) {
            d.solido(pedras, centroDasPedras, null, 1, Desenhista.OBJETO, 0, tempo);
        }
    }

    /** Graficos leves dividem o terreno mais perto da camera e economizam triangulos. */
    public void detalhe(boolean alto) {
        fator = alto ? FATOR_ALTO : 1.05;
    }

    public void desenhar(Desenhista d, Vista vista, double tempo) {
        for (No no : visiveis) {
            if (vista.ve(no.centro, no.metros * 0.85 + 200)) {
                d.solido(no.malha, no.centro, null, 1, Desenhista.TERRENO, 0, tempo);
            }
        }
        if (pedras != null && vista.posicao.tamanho() - RAIO < 600) {
            d.solido(pedras, centroDasPedras, null, 1, Desenhista.OBJETO, 0, tempo);
        }
    }

    private static float[] rochaModelo() {
        Construtor c = new Construtor();
        c.esfera(new Vetor3(), 1, 0.8, 1, 4, new Cor(1, 1, 1), 0);
        float[] v = c.vertices();
        // Deforma os vertices (iguais continuam iguais, entao nao abre frestas).
        for (int i = 0; i < v.length; i += Construtor.FLOATS_POR_VERTICE) {
            double f = 0.65 + Ruido.em(v[i] * 2.3, v[i + 1] * 2.3 + 5, v[i + 2] * 2.3) * 0.7;
            v[i] *= (float) f;
            v[i + 1] *= (float) f;
            v[i + 2] *= (float) f;
        }
        return v;
    }

    private static final int CELULAS = 384;
    private static final int LONGE = 20;

    /** Pedras soltas em volta do foco, sempre nos mesmos lugares. */
    public void atualizarPedras(Vetor3 foco) {
        if (foco.tamanho() - RAIO > 700) {
            return;
        }
        Vetor3 d = foco.copia().normalizar();
        int face = Cubo.face(d);
        double[] uv = Cubo.uv(face, d);
        int ci = (int) Math.floor((uv[0] + 1) / 2 * CELULAS);
        int cj = (int) Math.floor((uv[1] + 1) / 2 * CELULAS);
        long chave = ((long) face << 40) | ((long) ci << 20) | cj;
        if (chave == celulaAtual) {
            return;
        }
        celulaAtual = chave;
        centroDasPedras.set(d).escalar(RAIO);
        mapa.pedrasGrandes.clear();
        Construtor c = new Construtor();
        int total = 0;
        for (int j = cj - LONGE; j <= cj + LONGE; j++) {
            for (int i = ci - LONGE; i <= ci + LONGE; i++) {
                boolean pertoDaqui = Math.abs(i - ci) <= 6 && Math.abs(j - cj) <= 6;
                Sorte s = new Sorte(face * 1000003 + i * 7919 + j);
                s.proximo();
                int quantas = (int) Math.floor(Math.pow(s.proximo(), 1.5) * 6);
                for (int k = 0; k < quantas && total < 1100; k++) {
                    Vetor3 cima = Cubo.direcao(face, (i + s.proximo()) / CELULAS * 2 - 1,
                            (j + s.proximo()) / CELULAS * 2 - 1, new Vetor3());
                    double tamanho = s.proximo() < 0.035 ? s.entre(1.4, 3.6) : s.entre(0.1, 0.75);
                    boolean emBase = false;
                    for (Relevo.Sitio sitio : relevo.sitios()) {
                        emBase |= sitio.direcao.angulo(cima) * RAIO < sitio.plano * 0.85;
                    }
                    if (emBase) {
                        if (s.proximo() < 0.8) {
                            continue;
                        }
                        tamanho = Math.min(tamanho, 0.22);
                    }
                    // Longe, so as rochas que ainda se enxergam; o sorteio segue igual para elas nao mudarem.
                    boolean desenha = pertoDaqui || tamanho > 1.1;
                    Vetor3 ponto = cima.copia().escalar(
                            (desenha ? mapa.marte().raioDoChao(cima) : RAIO) + tamanho * 0.12);
                    if (pertoDaqui && tamanho > 1.1) {
                        mapa.pedrasGrandes.add(new Mapa.Rocha(ponto.copia(), tamanho * 0.85, tamanho * 0.7));
                    }
                    Giro giro = Giro.emPe(cima, new Vetor3(s.proximo() - 0.5, s.proximo() - 0.5, s.proximo() - 0.5));
                    Cor tom = Cor.de(0x9c5a3e).vezes(s.entre(0.7, 1.35));
                    if (!desenha) {
                        continue;
                    }
                    float[] copia = rochaModelo.clone();
                    for (int m = 0; m < copia.length; m += Construtor.FLOATS_POR_VERTICE) {
                        copia[m + 6] = tom.r;
                        copia[m + 7] = tom.g;
                        copia[m + 8] = tom.b;
                    }
                    c.copiar(copia, tamanho, giro, ponto.subtrair(centroDasPedras));
                    total++;
                }
            }
        }
        if (pedras != null) {
            pedras.dispose();
            pedras = null;
        }
        if (!c.vazio()) {
            pedras = c.construir();
        }
    }

    @Override
    public void dispose() {
        for (No r : raizes) {
            descartar(r);
        }
        if (pedras != null) {
            pedras.dispose();
        }
    }
}
