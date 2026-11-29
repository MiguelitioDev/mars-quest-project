package br.unifor.resgateorbital.gdx.render;

import br.unifor.resgateorbital.domain.geo.Vetor3;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.FloatArray;

/** Luzes, rastros, poeira e outros efeitos transparentes, desenhados em lote depois dos solidos. */
public final class Brilhos implements Disposable {
    public static final float REDONDO = 0;
    public static final float RASTRO = 1;
    public static final float POEIRA = 2;
    public static final float ANEL = 3;
    public static final float TRACO = 4;
    private static final float SPRITE = 5;

    /* Celulas de efeitos/particulas.png, na ordem de ferramentas/montar_particulas.py. */
    public static final int CHAMA = 0;
    public static final int LINGUA = 3;
    public static final int FUMACA = 4;
    public static final int PEDRISCOS = 7;

    private static final int MAXIMO = 60000;

    private final ShaderProgram programa = Sombreadores.luz();
    private final Mesh mesh = new Mesh(false, MAXIMO, 0,
            new VertexAttribute(Usage.Position, 3, "a_pos"),
            new VertexAttribute(Usage.Generic, 3, "a_forma"),
            new VertexAttribute(Usage.ColorUnpacked, 4, "a_cor"));
    private final FloatArray luzes = new FloatArray();
    private final FloatArray veus = new FloatArray();
    private final Texture sprites = new Texture(Gdx.files.internal("efeitos/particulas.png"), true);
    private Vista vista;

    public Brilhos() {
        sprites.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
    }

    public void comecar(Vista v) {
        vista = v;
        luzes.clear();
        veus.clear();
    }

    private void vertice(FloatArray lote, Vetor3 p, double u, double v, float forma, Cor c, double alfa) {
        lote.add((float) (p.x - vista.posicao.x), (float) (p.y - vista.posicao.y), (float) (p.z - vista.posicao.z));
        lote.add((float) u, (float) v, forma);
        lote.add(c.r, c.g, c.b);
        lote.add((float) alfa);
    }

    private void quadro(FloatArray lote, Vetor3 a, Vetor3 b, Vetor3 c, Vetor3 d, double[][] uv, float forma,
            Cor cor, double alfa) {
        if (lote.size > MAXIMO * 10 - 60) {
            return;
        }
        Vetor3[] p = {a, b, c, a, c, d};
        int[] i = {0, 1, 2, 0, 2, 3};
        for (int k = 0; k < 6; k++) {
            vertice(lote, p[k], uv[i[k]][0], uv[i[k]][1], forma, cor, alfa);
        }
    }

    private static final Cor PRETO = new Cor(0, 0, 0);
    private static final double[][] CENTRADO = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};

    /** Mancha de luz sempre virada para a camera. */
    public void luz(Vetor3 centro, double largura, double altura, Cor cor, double alfa, float forma) {
        if (alfa <= 0.003) {
            return;
        }
        Vetor3 x = vista.direita().copia().escalar(largura / 2);
        Vetor3 y = vista.topo().copia().escalar(altura / 2);
        quadro(forma == POEIRA ? veus : luzes, centro.copia().subtrair(x).subtrair(y),
                centro.copia().somar(x).subtrair(y), centro.copia().somar(x).somar(y),
                centro.copia().subtrair(x).somar(y), CENTRADO, forma, cor, alfa);
    }

    /** Anel deitado no chao. */
    public void anel(Vetor3 centro, Vetor3 cima, double raio, Cor cor, double alfa) {
        deitado(centro, cima, raio, cor, alfa, ANEL);
    }

    /** Mancha ou anel de luz deitado no chao. */
    public void deitado(Vetor3 centro, Vetor3 cima, double raio, Cor cor, double alfa, float forma) {
        Vetor3 x = new Vetor3(1, 0, 0).noPlano(cima).comTamanho(raio);
        Vetor3 y = cima.copia().vetorial(x);
        quadro(luzes, centro.copia().subtrair(x).subtrair(y), centro.copia().somar(x).subtrair(y),
                centro.copia().somar(x).somar(y), centro.copia().subtrair(x).somar(y), CENTRADO, forma, cor, alfa);
    }

    /** Mancha escura e macia no chao (sombra barata dos graficos leves). */
    public void mancha(Vetor3 centro, Vetor3 cima, double raio, double alfa) {
        Vetor3 x = new Vetor3(1, 0, 0).noPlano(cima).comTamanho(raio);
        Vetor3 y = cima.copia().vetorial(x);
        quadro(veus, centro.copia().subtrair(x).subtrair(y), centro.copia().somar(x).subtrair(y),
                centro.copia().somar(x).somar(y), centro.copia().subtrair(x).somar(y), CENTRADO, POEIRA, PRETO, alfa);
    }

    /** Sprite opaco (fumaca, poeira) virado para a camera e girado em torno do proprio centro. */
    public void nuvem(Vetor3 centro, double tamanho, double giro, int celula, Cor cor, double alfa) {
        if (alfa <= 0.003) {
            return;
        }
        double c = Math.cos(giro) * tamanho / 2;
        double s = Math.sin(giro) * tamanho / 2;
        Vetor3 x = vista.direita().copia().escalar(c).somar(vista.topo(), s);
        Vetor3 y = vista.topo().copia().escalar(c).somar(vista.direita(), -s);
        quadro(veus, centro.copia().subtrair(x).subtrair(y), centro.copia().somar(x).subtrair(y),
                centro.copia().somar(x).somar(y), centro.copia().subtrair(x).somar(y), recorte(celula, false), SPRITE,
                cor, alfa);
    }

    /** Sprite de luz esticado de um ponto a outro; a parte de baixo da imagem fica em "de". */
    public void chama(Vetor3 de, Vetor3 ate, double largura, int celula, boolean espelhar, Cor cor, double alfa) {
        if (alfa <= 0.003 || largura <= 0.001) {
            return;
        }
        Vetor3 olho = de.copia().subtrair(vista.posicao);
        Vetor3 lado = ate.copia().subtrair(de).vetorial(olho).normalizar().escalar(largura / 2);
        quadro(luzes, de.copia().subtrair(lado), de.copia().somar(lado), ate.copia().somar(lado),
                ate.copia().subtrair(lado), recorte(celula, espelhar), SPRITE, cor, alfa);
    }

    /** Coordenadas da celula: inferior esquerdo, inferior direito, superior direito, superior esquerdo. */
    private static double[][] recorte(int celula, boolean espelhar) {
        double margem = 0.5 / 512;
        double u0 = (celula % 4) * 0.25 + margem;
        double u1 = u0 + 0.25 - 2 * margem;
        double v0 = (celula / 4) * 0.25 + margem;
        double v1 = v0 + 0.25 - 2 * margem;
        double a = espelhar ? u1 : u0;
        double b = espelhar ? u0 : u1;
        return new double[][] {{a, v1}, {b, v1}, {b, v0}, {a, v0}};
    }

    /** Faixa entre dois pontos, virada para a camera. */
    public void faixa(Vetor3 de, Vetor3 ate, double larguraDe, double larguraAte, Cor cor, double alfa, float forma) {
        Vetor3 eixo = ate.copia().subtrair(de);
        Vetor3 olho = de.copia().subtrair(vista.posicao);
        Vetor3 lado = eixo.copia().vetorial(olho).normalizar();
        double[][] uv = {{-1, 0}, {1, 0}, {1, 1}, {-1, 1}};
        quadro(luzes, de.copia().somar(lado, -larguraDe / 2), de.copia().somar(lado, larguraDe / 2),
                ate.copia().somar(lado, larguraAte / 2), ate.copia().somar(lado, -larguraAte / 2), uv, forma, cor,
                alfa);
    }

    public void desenhar() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glDisable(GL20.GL_CULL_FACE);
        Gdx.gl.glDepthMask(false);
        programa.bind();
        programa.setUniformMatrix("u_projVista", vista.projVista);
        sprites.bind(0);
        programa.setUniformi("u_sprites", 0);
        enviar(veus, GL20.GL_ONE_MINUS_SRC_ALPHA);
        enviar(luzes, GL20.GL_ONE);
        Gdx.gl.glDepthMask(true);
        Gdx.gl.glDisable(GL20.GL_BLEND);
        Gdx.gl.glEnable(GL20.GL_CULL_FACE);
    }

    private void enviar(FloatArray lote, int destino) {
        if (lote.size == 0) {
            return;
        }
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, destino);
        mesh.setVertices(lote.items, 0, lote.size);
        mesh.render(programa, GL20.GL_TRIANGLES, 0, lote.size / 10);
    }

    @Override
    public void dispose() {
        programa.dispose();
        mesh.dispose();
        sprites.dispose();
    }
}
