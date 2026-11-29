package br.unifor.resgateorbital.desktop;

import br.unifor.resgateorbital.gdx.ResgateOrbital;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3WindowAdapter;

/** Abre o jogo no computador. */
public final class Lwjgl3Launcher {
    private Lwjgl3Launcher() {
    }

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        String roteiro = System.getProperty("roteiro");
        ResgateOrbital jogo = new ResgateOrbital(FontesDoSistema.gerar(), roteiro);
        Lwjgl3ApplicationConfiguration c = new Lwjgl3ApplicationConfiguration();
        c.setTitle("Resgate Orbital (Java + libGDX)");
        // O jogo abre em tela cheia, sem borda nem barra de titulo; F11 alterna para janela.
        if (roteiro == null) {
            c.setFullscreenMode(Lwjgl3ApplicationConfiguration.getDisplayMode());
        } else {
            c.setWindowedMode(1280, 760);
        }
        c.setWindowSizeLimits(900, 560, -1, -1);
        c.useVsync(roteiro == null);
        c.setForegroundFPS(roteiro == null ? 75 : 0);
        c.setBackBufferConfig(8, 8, 8, 8, 24, 0, 4);
        if (roteiro == null) {
            c.setWindowListener(new Lwjgl3WindowAdapter() {
                @Override
                public void focusLost() {
                    jogo.perderFoco();
                }
            });
        }
        new Lwjgl3Application(jogo, c);
    }
}
