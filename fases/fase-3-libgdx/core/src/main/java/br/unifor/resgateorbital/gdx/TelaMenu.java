package br.unifor.resgateorbital.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;

/** Menu inicial. */
final class TelaMenu extends TelaDeTexto {
    TelaMenu(ResgateOrbital jogo) {
        super(jogo);
    }

    @Override
    public void render(float delta) {
        escrever("Resgate Orbital", "Marte, 2087. Uma tempestade isolou as equipes.", "",
                "[Enter] Entrar na nave", "[T] Tutorial", "[Esc] Sair");
        if (Gdx.input.isKeyJustPressed(Keys.ENTER)) {
            jogo.abrir(Navegacao.Tela.NAVE);
        } else if (Gdx.input.isKeyJustPressed(Keys.T)) {
            jogo.abrir(Navegacao.Tela.TUTORIAL);
        } else if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            Gdx.app.exit();
        }
    }
}
