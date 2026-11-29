package br.unifor.resgateorbital.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.ScreenUtils;

/** Base das telas só com texto: título e linhas. */
abstract class TelaDeTexto extends ScreenAdapter {
    protected final ResgateOrbital jogo;
    private final Matrix4 projecao = new Matrix4();

    TelaDeTexto(ResgateOrbital jogo) {
        this.jogo = jogo;
    }

    @Override
    public void resize(int largura, int altura) {
        projecao.setToOrtho2D(0, 0, largura, altura);
    }

    protected void escrever(String titulo, String... linhas) {
        ScreenUtils.clear(0.02f, 0.04f, 0.09f, 1);
        int altura = Gdx.graphics.getHeight();
        BitmapFont fonte = jogo.fonte();
        jogo.lote().setProjectionMatrix(projecao);
        jogo.lote().begin();
        fonte.getData().setScale(3);
        fonte.draw(jogo.lote(), titulo, 70, altura - 70);
        fonte.getData().setScale(1.5f);
        float y = altura - 160;
        for (String linha : linhas) {
            fonte.draw(jogo.lote(), linha, 70, y);
            y -= 36;
        }
        fonte.getData().setScale(1);
        jogo.lote().end();
    }
}
