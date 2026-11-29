package br.unifor.resgateorbital.gdx.render;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.jogo.Servico;
import br.unifor.resgateorbital.domain.mundo.Local;
import br.unifor.resgateorbital.domain.mundo.Mapa;
import br.unifor.resgateorbital.domain.mundo.Relevo;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Quaternion;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.FloatArray;

import java.util.ArrayList;
import java.util.List;

/**
 * Modelos de poligonos que parecem feitos de luz: arestas acesas, faces quase transparentes e linhas de varredura. Os
 * pedidos sao acumulados durante o quadro e desenhados juntos, depois de tudo o que e solido.
 */
public final class Hologramas implements Disposable {
    private static final Cor CIANO = Cor.de(0x1fc4ff);
    private static final Cor AMBAR = Cor.de(0xffa62b);
    private static final Cor VERDE = Cor.de(0x17e57c);
    private static final Cor BRANCO = Cor.de(0xbfe4ff);
    private static final Cor MARTE = Cor.de(0xff7440);

    /** Um holograma a desenhar neste quadro. */
    private static final class Pedido {
        Mesh malha;
        final Matrix4 matriz = new Matrix4();
        final Cor cor = new Cor();
        float forca;
        float linhas;
    }

    /** O que a mesa holografica precisa mostrar. */
    public static final class Mapeado {
        /** Local do objetivo da missao, ou nulo. */
        public String objetivo;
        /** Posicao da nave no mundo. */
        public final Vetor3 nave = new Vetor3();
        /** Cor do traje escolhido, ou nulo para o laranja da textura. */
        public Cor traje;
        /** Maior que zero enquanto o astronauta descansa na capsula. */
        public double descanso;
    }

    private final ShaderProgram programa = Sombreadores.holograma();
    private final Mapa mapa;
    private final List<Pedido> pedidos = new ArrayList<>();
    private int usados;
    private Vista vista;

    private final Mesh planeta;
    private final Mesh nave;
    private final Mesh astronauta;
    private final Mesh marca;
    private final Mesh anel;
    private final Mesh cruz;
    private final Mesh engrenagem;
    private final Mesh antena;
    private final Mesh oxigenio;
    private final Mesh bateria;
    /** Escala que deixa o casco da nave com um metro de comprimento. */
    private final double escalaDaNave;

    public Hologramas(Mapa mapa, Modelos modelos, ModeloDoAstronauta corpo) {
        this.mapa = mapa;
        planeta = montarPlaneta(mapa);
        float[] casco = modelos.carregar("nave_casco").vertices;
        nave = malha(casco, Construtor.FLOATS_POR_VERTICE);
        double comprimento = 0;
        for (int i = 0; i < casco.length; i += Construtor.FLOATS_POR_VERTICE) {
            comprimento = Math.max(comprimento, Math.abs(casco[i + 2]) * 2);
        }
        escalaDaNave = 1 / comprimento;
        astronauta = montarAstronauta(corpo);
        Cor c = new Cor(1, 1, 1);
        Construtor m = new Construtor();
        m.esfera(new Vetor3(), 1, 1.4, 1, 3, c, 0);
        marca = malha(m);
        anel = montarAnel(1, 0.07, 28);
        m = new Construtor();
        m.caixa(new Vetor3(), 0.9, 0.28, 0.18, null, c, 0);
        m.caixa(new Vetor3(), 0.28, 0.9, 0.18, null, c, 0);
        cruz = malha(m);
        engrenagem = montarEngrenagem();
        m = new Construtor();
        // Prato inclinado, haste e receptor.
        Giro inclinado = new Giro().deEixo(1, 0, 0, 0.9);
        for (int i = 0; i < 14; i++) {
            double a = 2 * Math.PI * i / 14;
            double b = 2 * Math.PI * (i + 1) / 14;
            m.triangulo(inclinado.girar(new Vetor3(0, -0.15, 0)),
                    inclinado.girar(new Vetor3(Math.cos(a) * 0.55, 0.12, -Math.sin(a) * 0.55)),
                    inclinado.girar(new Vetor3(Math.cos(b) * 0.55, 0.12, -Math.sin(b) * 0.55)), c, 0);
        }
        m.cilindro(new Vetor3(0, -0.62, 0), 0.2, 0.05, 0.5, 6, c, 0);
        m.esfera(inclinado.girar(new Vetor3(0, 0.4, 0)), 0.09, 0.09, 0.09, 3, c, 0);
        antena = malha(m);
        m = new Construtor();
        m.esfera(new Vetor3(-0.26, 0, 0), 0.34, 0.34, 0.34, 5, c, 0);
        m.esfera(new Vetor3(0.26, 0, 0), 0.34, 0.34, 0.34, 5, c, 0);
        oxigenio = malha(m);
        m = new Construtor();
        m.cilindro(new Vetor3(0, -0.5, 0), 0.32, 0.32, 0.9, 10, c, 0);
        m.cilindro(new Vetor3(0, 0.4, 0), 0.13, 0.13, 0.13, 8, c, 0);
        bateria = malha(m);
    }

    private static Mesh malha(Construtor c) {
        return malha(c.vertices(), Construtor.FLOATS_POR_VERTICE);
    }

    /** Cada triangulo ganha coordenadas baricentricas, que o sombreador usa para acender as arestas. */
    private static Mesh malha(float[] origem, int passo) {
        int n = origem.length / passo;
        float[] v = new float[n * 6];
        for (int i = 0; i < n; i++) {
            System.arraycopy(origem, i * passo, v, i * 6, 3);
            v[i * 6 + 3 + i % 3] = 1;
        }
        Mesh mesh = new Mesh(true, n, 0, new VertexAttribute(Usage.Position, 3, "a_pos"),
                new VertexAttribute(Usage.Generic, 3, "a_bar"));
        mesh.setVertices(v);
        return mesh;
    }

    /** Marte em miniatura, com o relevo de verdade exagerado para aparecer. */
    private static Mesh montarPlaneta(Mapa mapa) {
        double t = (1 + Math.sqrt(5)) / 2;
        double[][] p = {{-1, t, 0}, {1, t, 0}, {-1, -t, 0}, {1, -t, 0}, {0, -1, t}, {0, 1, t}, {0, -1, -t},
            {0, 1, -t}, {t, 0, -1}, {t, 0, 1}, {-t, 0, -1}, {-t, 0, 1}};
        int[][] faces = {{0, 11, 5}, {0, 5, 1}, {0, 1, 7}, {0, 7, 10}, {0, 10, 11}, {1, 5, 9}, {5, 11, 4},
            {11, 10, 2}, {10, 7, 6}, {7, 1, 8}, {3, 9, 4}, {3, 4, 2}, {3, 2, 6}, {3, 6, 8}, {3, 8, 9},
            {4, 9, 5}, {2, 4, 11}, {6, 2, 10}, {8, 6, 7}, {9, 8, 1}};
        FloatArray saida = new FloatArray();
        for (int[] f : faces) {
            Vetor3[] canto = new Vetor3[3];
            for (int i = 0; i < 3; i++) {
                canto[i] = new Vetor3(p[f[i]][0], p[f[i]][1], p[f[i]][2]).normalizar();
            }
            dividir(mapa, saida, canto[0], canto[1], canto[2], 3);
        }
        return malha(saida.toArray(), 3);
    }

    private static void dividir(Mapa mapa, FloatArray saida, Vetor3 a, Vetor3 b, Vetor3 c, int vezes) {
        if (vezes == 0) {
            for (Vetor3 d : new Vetor3[] {a, b, c}) {
                double raio = mapa.marte().raioDoChao(d) / Relevo.RAIO;
                double r = 1 + (raio - 1) * 4;
                saida.add((float) (d.x * r), (float) (d.y * r), (float) (d.z * r));
            }
            return;
        }
        Vetor3 ab = a.copia().somar(b).normalizar();
        Vetor3 bc = b.copia().somar(c).normalizar();
        Vetor3 ca = c.copia().somar(a).normalizar();
        dividir(mapa, saida, a, ab, ca, vezes - 1);
        dividir(mapa, saida, ab, b, bc, vezes - 1);
        dividir(mapa, saida, ca, bc, c, vezes - 1);
        dividir(mapa, saida, ab, bc, ca, vezes - 1);
    }

    /** A versao leve do astronauta, na pose de repouso e com os pes na origem. */
    private static Mesh montarAstronauta(ModeloDoAstronauta corpo) {
        int nivel = corpo.vertices.length - 1;
        short[] indices = corpo.indices[nivel];
        float[] v = new float[indices.length * 3];
        for (int i = 0; i < indices.length; i++) {
            System.arraycopy(corpo.vertices[nivel], indices[i] * ModeloDoAstronauta.FLOATS_POR_VERTICE, v, i * 3, 3);
        }
        return malha(v, 3);
    }

    private static Mesh montarAnel(double raio, double largura, int lados) {
        Construtor c = new Construtor();
        Cor branco = new Cor(1, 1, 1);
        for (int i = 0; i < lados; i++) {
            double a = 2 * Math.PI * i / lados;
            double b = 2 * Math.PI * (i + 1) / lados;
            c.quadrilatero(new Vetor3(Math.cos(a) * raio, 0, -Math.sin(a) * raio),
                    new Vetor3(Math.cos(a) * (raio + largura), 0, -Math.sin(a) * (raio + largura)),
                    new Vetor3(Math.cos(b) * (raio + largura), 0, -Math.sin(b) * (raio + largura)),
                    new Vetor3(Math.cos(b) * raio, 0, -Math.sin(b) * raio), branco, 0);
        }
        return malha(c);
    }

    private static Mesh montarEngrenagem() {
        Construtor c = new Construtor();
        Cor branco = new Cor(1, 1, 1);
        Giro dePe = new Giro().deEixo(1, 0, 0, Math.PI / 2);
        for (int i = 0; i < 24; i++) {
            double a = 2 * Math.PI * i / 24;
            double b = 2 * Math.PI * (i + 1) / 24;
            double fora = i % 3 == 2 ? 0.42 : 0.56;
            c.quadrilatero(dePe.girar(new Vetor3(Math.cos(a) * 0.2, 0, -Math.sin(a) * 0.2)),
                    dePe.girar(new Vetor3(Math.cos(a) * fora, 0, -Math.sin(a) * fora)),
                    dePe.girar(new Vetor3(Math.cos(b) * fora, 0, -Math.sin(b) * fora)),
                    dePe.girar(new Vetor3(Math.cos(b) * 0.2, 0, -Math.sin(b) * 0.2)), branco, 0);
        }
        return malha(c);
    }

    public void comecar(Vista v) {
        vista = v;
        usados = 0;
    }

    private void pedir(Mesh malha, Vetor3 posicao, Giro giro, double escala, Cor cor, double forca, double linhas) {
        if (usados == pedidos.size()) {
            pedidos.add(new Pedido());
        }
        Pedido p = pedidos.get(usados++);
        p.malha = malha;
        p.matriz.idt().translate((float) (posicao.x - vista.posicao.x), (float) (posicao.y - vista.posicao.y),
                (float) (posicao.z - vista.posicao.z));
        p.matriz.rotate(new Quaternion((float) giro.x, (float) giro.y, (float) giro.z, (float) giro.w));
        p.matriz.scale((float) escala, (float) escala, (float) escala);
        p.cor.set(cor);
        p.forca = (float) forca;
        p.linhas = (float) linhas;
    }

    /**
     * Os quatro hologramas de dentro da nave.
     *
     * @param origem ponto do piso no centro da sala
     * @param giro orientacao da nave
     */
    public void sala(Brilhos brilhos, Vetor3 origem, Giro giro, Mapeado m, double t) {
        mesa(brilhos, origem, giro, m, t);

        // Oficina: a propria nave girando sobre a carga.
        Vetor3 p = noMundo(origem, giro, -2.3, 2.35 + Math.sin(t * 1.3) * 0.04, 1.7);
        pedir(nave, p, giro.copia().vezes(new Giro().deEixo(0, 1, 0, t * 0.6)), escalaDaNave * 1.1, CIANO, 0.9, 140);
        cone(brilhos, noMundo(origem, giro, -2.3, 1.7, 1.7), p, 0.18, 0.8, CIANO);

        // Armarios: o traje escolhido.
        Cor traje = m.traje == null ? AMBAR : m.traje;
        Vetor3 base = noMundo(origem, giro, 2.35, 2.24, -1.1);
        pedir(astronauta, base, giro.copia().vezes(new Giro().deEixo(0, 1, 0, t * 0.8)), 0.45, traje, 1.0, 110);
        pedir(anel, base, giro, 0.3, traje, 0.8, 0);

        // Capsula medica: aneis que sobem e a cruz.
        boolean usando = m.descanso > 0;
        for (int i = 0; i < 3; i++) {
            double k = (t * (usando ? 1.5 : 0.35) + i / 3.0) % 1;
            pedir(anel, noMundo(origem, giro, -2.45, 0.75 + k * 0.9, 4.4), giro, 0.38, VERDE,
                    (1 - k) * (usando ? 1.2 : 0.6), 0);
        }
        pedir(cruz, noMundo(origem, giro, -2.45, 1.95, 4.4),
                giro.copia().vezes(new Giro().deEixo(0, 1, 0, t)), 0.3, VERDE, usando ? 1.4 : 0.8, 90);
    }

    /** Marte girando, com os locais, as luas, a estacao e a nave. */
    private void mesa(Brilhos brilhos, Vetor3 origem, Giro giro, Mapeado m, double t) {
        double raio = 0.38;
        Vetor3 centro = noMundo(origem, giro, -2.05, 1.52, -1.0);
        Giro gira = giro.copia().vezes(new Giro().deEixo(0, 1, 0, t * 0.22));
        pedir(planeta, centro, gira, raio, MARTE, 0.75, 120);
        pedir(anel, centro, giro.copia().vezes(new Giro().deEixo(0, 0, 1, 0.22)), raio * 1.42, CIANO, 0.35, 0);
        cone(brilhos, noMundo(origem, giro, -2.05, 0.96, -1.0), centro, 0.45, raio * 1.7, CIANO);
        for (Local l : mapa.locais()) {
            boolean objetivo = l.id.equals(m.objetivo);
            // Luas e estacao ficam afastadas; o resto toca a superficie.
            double altura = l.origem.tamanho() / Relevo.RAIO > 1.2 ? 1.5 : 1.07;
            Vetor3 p = l.origem.copia().comTamanho(raio * altura);
            gira.girar(p).somar(centro);
            double pulso = objetivo ? 1 + 0.35 * Math.sin(t * 6) : 1;
            pedir(marca, p, gira, (objetivo ? 0.032 : 0.018) * pulso, objetivo ? AMBAR : CIANO, objetivo ? 1.8 : 1, 0);
            if (objetivo) {
                pedir(anel, p, giro, 0.065 * pulso, AMBAR, 1, 0);
            }
        }
        double longe = Math.min(1.55, Math.max(1.12, m.nave.tamanho() / Relevo.RAIO));
        Vetor3 n = m.nave.copia().comTamanho(raio * longe);
        gira.girar(n).somar(centro);
        pedir(marca, n, gira, 0.022 + 0.004 * Math.sin(t * 9), BRANCO, 1.5, 0);
    }

    /** O icone que flutua sobre um terminal de base. */
    public void servico(Brilhos brilhos, Servico servico, Vetor3 posicao, Giro giro, boolean disponivel, double t) {
        Mesh icone = switch (servico) {
            case OFICINA -> engrenagem;
            case ANTENA -> antena;
            case OXIGENIO -> oxigenio;
            case ENERGIA -> bateria;
        };
        Cor cor = switch (servico) {
            case OFICINA -> AMBAR;
            case ANTENA -> CIANO;
            case OXIGENIO -> BRANCO;
            case ENERGIA -> VERDE;
        };
        double forca = disponivel ? 1 : 0.25;
        Vetor3 cima = giro.cima();
        Vetor3 p = posicao.copia().somar(cima, 2.15 + Math.sin(t * 1.6) * 0.08);
        pedir(icone, p, giro.copia().vezes(new Giro().deEixo(0, 1, 0, t * 0.9)), 0.8, cor, forca, 60);
        for (int i = 0; i < 2; i++) {
            double k = (t * 0.45 + i * 0.5) % 1;
            pedir(anel, posicao.copia().somar(cima, 1.0 + k * 0.7), giro, 0.45 - k * 0.12, cor, forca * (1 - k) * 0.7, 0);
        }
        cone(brilhos, posicao.copia().somar(cima, 0.9), p, 0.4, 1.0, cor.copia().vezes(forca));
    }

    private static void cone(Brilhos b, Vetor3 de, Vetor3 ate, double larguraDe, double larguraAte, Cor cor) {
        b.faixa(de, ate, larguraDe, larguraAte, cor, 0.07, Brilhos.TRACO);
    }

    private static Vetor3 noMundo(Vetor3 origem, Giro giro, double x, double y, double z) {
        return giro.girar(new Vetor3(x, y, z)).somar(origem);
    }

    /** Desenha os pedidos do quadro por cima dos solidos. */
    public int desenhar(double tempo) {
        if (usados == 0) {
            return 0;
        }
        Gdx.gl.glEnable(GL20.GL_BLEND);
        // Mistura comum, e nao soma de luz: sobre fundo claro a soma ficava branca.
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        Gdx.gl.glDisable(GL20.GL_CULL_FACE);
        Gdx.gl.glDepthMask(false);
        programa.bind();
        programa.setUniformMatrix("u_projVista", vista.projVista);
        programa.setUniformf("u_tempo", (float) tempo);
        for (int i = 0; i < usados; i++) {
            Pedido p = pedidos.get(i);
            programa.setUniformMatrix("u_modelo", p.matriz);
            programa.setUniformf("u_cor", p.cor.r, p.cor.g, p.cor.b);
            programa.setUniformf("u_forca", p.forca);
            programa.setUniformf("u_linhas", p.linhas);
            p.malha.render(programa, GL20.GL_TRIANGLES);
        }
        Gdx.gl.glDepthMask(true);
        Gdx.gl.glDisable(GL20.GL_BLEND);
        Gdx.gl.glEnable(GL20.GL_CULL_FACE);
        return usados;
    }

    @Override
    public void dispose() {
        programa.dispose();
        for (Mesh m : new Mesh[] {planeta, nave, astronauta, marca, anel, cruz, engrenagem, antena, oxigenio,
            bateria}) {
            m.dispose();
        }
    }
}
