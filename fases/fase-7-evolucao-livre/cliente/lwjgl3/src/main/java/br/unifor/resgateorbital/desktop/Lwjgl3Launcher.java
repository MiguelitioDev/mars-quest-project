package br.unifor.resgateorbital.desktop;

import br.unifor.resgateorbital.gdx.ResgateOrbital;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Graphics;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3WindowAdapter;

/** Abre o jogo no computador. */
public final class Lwjgl3Launcher {
    private static final int LARGURA_DA_JANELA = 1280;
    private static final int ALTURA_DA_JANELA = 760;
    /**
     * A tela cheia e uma janela sem borda um ponto mais alta que o monitor. Do tamanho exato, a placa de video
     * pode trata-la como tela cheia exclusiva, que o compartilhamento de tela nao enxerga.
     */
    private static final int SOBRA = 1;
    private static boolean cheia = true;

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
            DisplayMode monitor = Lwjgl3ApplicationConfiguration.getDisplayMode();
            c.setDecorated(false);
            c.setWindowedMode(monitor.width, monitor.height + SOBRA);
            c.setWindowPosition(0, 0);
            jogo.comTelaCheia(Lwjgl3Launcher::alternarTelaCheia);
        } else {
            c.setWindowedMode(LARGURA_DA_JANELA, ALTURA_DA_JANELA);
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

    /** Alterna entre a tela cheia sem borda e uma janela comum, no monitor em que o jogo esta. */
    private static void alternarTelaCheia() {
        Lwjgl3Graphics graficos = (Lwjgl3Graphics) Gdx.graphics;
        Lwjgl3Graphics.Lwjgl3Monitor monitor = (Lwjgl3Graphics.Lwjgl3Monitor) graficos.getMonitor();
        DisplayMode modo = graficos.getDisplayMode(monitor);
        cheia = !cheia;
        graficos.setUndecorated(cheia);
        int largura = cheia ? modo.width : LARGURA_DA_JANELA;
        int altura = cheia ? modo.height + SOBRA : ALTURA_DA_JANELA;
        graficos.setWindowedMode(largura, altura);
        int x = cheia ? 0 : Math.max(0, (modo.width - largura) / 2);
        int y = cheia ? 0 : Math.max(40, (modo.height - altura) / 2);
        graficos.getWindow().setPosition(monitor.virtualX + x, monitor.virtualY + y);
    }
}
