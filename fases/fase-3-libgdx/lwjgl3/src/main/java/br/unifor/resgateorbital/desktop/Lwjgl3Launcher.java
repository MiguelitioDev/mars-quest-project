package br.unifor.resgateorbital.desktop;

import br.unifor.resgateorbital.gdx.ResgateOrbital;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

/** Abre o jogo no computador. */
public final class Lwjgl3Launcher {
    private Lwjgl3Launcher() {
    }

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration configuracao = new Lwjgl3ApplicationConfiguration();
        configuracao.setTitle("Resgate Orbital - Fase 3");
        configuracao.setWindowedMode(1280, 760);
        configuracao.setBackBufferConfig(8, 8, 8, 8, 24, 0, 4);
        new Lwjgl3Application(new ResgateOrbital(), configuracao);
    }
}
