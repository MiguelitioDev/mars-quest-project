package br.unifor.resgateorbital.gdx;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * Aplicação libGDX: cria os recursos compartilhados em create(), troca de tela e libera tudo em dispose().
 */
public final class ResgateOrbital extends Game {
    private final Navegacao navegacao = new Navegacao();
    private SpriteBatch lote;
    private BitmapFont fonte;

    @Override
    public void create() {
        lote = new SpriteBatch();
        fonte = new BitmapFont();
        mostrar();
    }

    SpriteBatch lote() {
        return lote;
    }

    BitmapFont fonte() {
        return fonte;
    }

    void abrir(Navegacao.Tela tela) {
        navegacao.abrir(tela);
        mostrar();
    }

    void voltar() {
        navegacao.voltar();
        mostrar();
    }

    /** A tela nova entra no próximo quadro; a antiga é liberada. */
    private void mostrar() {
        Screen antiga = getScreen();
        setScreen(switch (navegacao.atual()) {
            case MENU -> new TelaMenu(this);
            case NAVE -> new TelaNave(this);
            case TUTORIAL -> new TelaTutorial(this);
        });
        if (antiga != null) {
            antiga.dispose();
        }
    }

    @Override
    public void dispose() {
        Screen tela = getScreen();
        super.dispose();
        if (tela != null) {
            tela.dispose();
        }
        lote.dispose();
        fonte.dispose();
    }
}
