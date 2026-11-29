package br.unifor.resgateorbital.gdx.render;

import br.unifor.resgateorbital.domain.geo.Vetor3;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Disposable;

/**
 * Mapa de sombras do sol em volta do ponto de interesse: guarda a distancia ate o que esta mais perto do sol e
 * os solidos comparam com a propria distancia.
 */
public final class Sombras implements Disposable {
    static final int LADO = 2048;
    private static final double DISTANCIA_DO_SOL = 140;

    private final FrameBuffer mapa = new FrameBuffer(Pixmap.Format.RGBA8888, LADO, LADO, true);
    private final Matrix4 vistaDaLuz = new Matrix4();
    /** Transforma posicoes relativas a camera em coordenadas do mapa. */
    final Matrix4 matriz = new Matrix4();
    private boolean prontas;

    public Sombras() {
        mapa.getColorBufferTexture().setFilter(TextureFilter.Nearest, TextureFilter.Nearest);
    }

    /**
     * Passa a gravar os solidos vistos pelo sol.
     *
     * @param camera posicao da camera do jogo
     * @param foco centro da area com sombra
     * @param alcance metade do lado da area, em metros
     * @param sol direcao do sol
     */
    void comecar(Vetor3 camera, Vetor3 foco, double alcance, Vetor3 sol) {
        Vetor3 direita = new Vetor3(0, 1, 0).vetorial(sol);
        if (direita.tamanho2() < 1e-6) {
            direita.set(1, 0, 0);
        }
        direita.normalizar();
        Vetor3 cima = sol.copia().vetorial(direita).normalizar();
        // O centro anda em passos do tamanho de um ponto do mapa, para a borda da sombra nao tremer.
        double ponto = 2 * alcance / LADO;
        double a = foco.ponto(direita);
        double b = foco.ponto(cima);
        Vetor3 centro = foco.copia().somar(direita, Math.round(a / ponto) * ponto - a)
                .somar(cima, Math.round(b / ponto) * ponto - b).subtrair(camera);
        Vetor3 olho = centro.copia().somar(sol, DISTANCIA_DO_SOL);
        vistaDaLuz.setToLookAt(
                new com.badlogic.gdx.math.Vector3((float) olho.x, (float) olho.y, (float) olho.z),
                new com.badlogic.gdx.math.Vector3((float) centro.x, (float) centro.y, (float) centro.z),
                new com.badlogic.gdx.math.Vector3((float) cima.x, (float) cima.y, (float) cima.z));
        float s = (float) alcance;
        matriz.setToOrtho(-s, s, -s, s, 1, (float) (DISTANCIA_DO_SOL * 2)).mul(vistaDaLuz);
        mapa.begin();
        Gdx.gl.glClearColor(1, 1, 1, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glDepthFunc(GL20.GL_LEQUAL);
        Gdx.gl.glDisable(GL20.GL_BLEND);
        Gdx.gl.glDisable(GL20.GL_CULL_FACE);
        prontas = false;
    }

    void terminar() {
        mapa.end();
        Gdx.gl.glClearColor(0, 0, 0, 1);
        prontas = true;
    }

    void desligar() {
        prontas = false;
    }

    boolean prontas() {
        return prontas;
    }

    void ligar(int unidade) {
        mapa.getColorBufferTexture().bind(unidade);
        Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);
    }

    @Override
    public void dispose() {
        mapa.dispose();
    }
}
