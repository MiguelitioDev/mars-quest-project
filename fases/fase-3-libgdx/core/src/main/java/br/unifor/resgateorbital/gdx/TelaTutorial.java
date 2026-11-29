package br.unifor.resgateorbital.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;

/** Aba de tutorial. */
final class TelaTutorial extends TelaDeTexto {
    TelaTutorial(ResgateOrbital jogo) {
        super(jogo);
    }

    @Override
    public void render(float delta) {
        escrever("Tutorial", "Andar: W e S. Virar: A e D, ou as setas.",
                "Chegue perto do mapa holográfico e aperte E para ver as missões.",
                "A missão tem cinco etapas: decolagem, deslocamento, aterrissagem, embarque e retorno.",
                "Cuide do combustível, do oxigênio, da energia e do casco.", "", "[Esc] Voltar");
        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            jogo.voltar();
        }
    }
}
