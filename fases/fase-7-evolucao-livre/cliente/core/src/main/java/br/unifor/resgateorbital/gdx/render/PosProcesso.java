package br.unifor.resgateorbital.gdx.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.Disposable;

/** Halo em volta das luzes fortes, vinheta, poeira, geada e clarao de dano sobre a imagem pronta. */
public final class PosProcesso implements Disposable {
    /** Efeitos de tela do quadro atual. */
    public static final class Efeitos {
        public double poeira;
        public final Cor corDaPoeira = new Cor(0.8f, 0.45f, 0.28f);
        public double frio;
        public double dano;
        public double escurecer;
        /** Graficos altos: sem serrilhado e com realce de cor. */
        public boolean altos;
    }

    private final ShaderProgram claro = Sombreadores.claro();
    private final ShaderProgram borrao = Sombreadores.borrao();
    private final ShaderProgram composicao = Sombreadores.composicao();
    private FrameBuffer cena;
    private FrameBuffer a;
    private FrameBuffer b;

    public void redimensionar(int largura, int altura) {
        liberar();
        cena = new FrameBuffer(Pixmap.Format.RGBA8888, largura, altura, true);
        a = new FrameBuffer(Pixmap.Format.RGBA8888, Math.max(1, largura / 4), Math.max(1, altura / 4), false);
        b = new FrameBuffer(Pixmap.Format.RGBA8888, a.getWidth(), a.getHeight(), false);
        for (FrameBuffer f : new FrameBuffer[] {cena, a, b}) {
            f.getColorBufferTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }
    }

    public void comecar() {
        cena.begin();
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
    }

    public void terminar(Desenhista d, Efeitos e, double tempo) {
        cena.end();
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glDisable(GL20.GL_CULL_FACE);
        Gdx.gl.glDisable(GL20.GL_BLEND);
        passar(d, a, claro, cena.getColorBufferTexture(), 1f / cena.getWidth(), 1f / cena.getHeight());
        for (int i = 0; i < 2; i++) {
            passar(d, b, borrao, a.getColorBufferTexture(), (i + 1f) / a.getWidth(), 0);
            passar(d, a, borrao, b.getColorBufferTexture(), 0, (i + 1f) / a.getHeight());
        }
        a.getColorBufferTexture().bind(1);
        cena.getColorBufferTexture().bind(0);
        composicao.bind();
        composicao.setUniformi("u_imagem", 0);
        composicao.setUniformi("u_brilho", 1);
        composicao.setUniformf("u_forca", 0.85f);
        composicao.setUniformf("u_tempo", (float) tempo);
        composicao.setUniformf("u_po", (float) e.poeira);
        composicao.setUniformf("u_poeira", e.corDaPoeira.r, e.corDaPoeira.g, e.corDaPoeira.b);
        composicao.setUniformf("u_frio", (float) e.frio);
        composicao.setUniformf("u_dano", (float) e.dano);
        composicao.setUniformf("u_escuro", (float) e.escurecer);
        composicao.setUniformf("u_alto", e.altos ? 1 : 0);
        composicao.setUniformf("u_passo", 1f / cena.getWidth(), 1f / cena.getHeight());
        d.cobrirTela(composicao);
    }

    private void passar(Desenhista d, FrameBuffer destino, ShaderProgram p, Texture origem, float px, float py) {
        destino.begin();
        origem.bind(0);
        p.bind();
        p.setUniformi("u_imagem", 0);
        p.setUniformf("u_passo", px, py);
        d.cobrirTela(p);
        destino.end();
    }

    private void liberar() {
        if (cena != null) {
            cena.dispose();
            a.dispose();
            b.dispose();
        }
    }

    @Override
    public void dispose() {
        liberar();
        claro.dispose();
        borrao.dispose();
        composicao.dispose();
    }
}
