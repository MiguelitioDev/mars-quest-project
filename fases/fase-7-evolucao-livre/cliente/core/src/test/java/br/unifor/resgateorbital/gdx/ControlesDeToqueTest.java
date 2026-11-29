package br.unifor.resgateorbital.gdx;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ControlesDeToqueTest {
    private final List<String> recebidos = new ArrayList<>();
    private boolean emJogo = true;
    private ControlesDeToque controles;

    @BeforeEach
    void preparar() {
        controles = new ControlesDeToque(new InputAdapter() {
            @Override
            public boolean keyDown(int tecla) {
                recebidos.add("+" + tecla);
                return true;
            }

            @Override
            public boolean keyUp(int tecla) {
                recebidos.add("-" + tecla);
                return true;
            }

            @Override
            public boolean touchDown(int x, int y, int dedo, int botao) {
                recebidos.add("toque");
                return true;
            }
        }, () -> emJogo);
        controles.redimensionar(1600, 900);
    }

    private void tocar(float x, float y, int dedo) {
        controles.touchDown((int) x, (int) y, dedo, 0);
    }

    @Test
    void deveAndarParaFrenteQuandoAlavancaSobe() {
        float raio = controles.raioDaAlavanca();
        tocar(controles.alavancaX(), controles.alavancaY(), 0);
        controles.touchDragged((int) controles.alavancaX(), (int) (controles.alavancaY() - raio), 0);
        controles.touchUp(0, 0, 0, 0);
        assertEquals(List.of("+" + Keys.UP, "-" + Keys.UP), recebidos);
    }

    @Test
    void deveIgnorarMovimentoPequeno() {
        tocar(controles.alavancaX() + 2, controles.alavancaY() - 2, 0);
        assertTrue(recebidos.isEmpty());
    }

    @Test
    void deveSegurarBotaoESoltarComOMesmoDedo() {
        ControlesDeToque.Botao jato = controles.botoes().get(0);
        tocar(jato.x(), jato.y(), 1);
        controles.touchUp(0, 0, 1, 0);
        assertEquals(List.of("+" + Keys.SPACE, "-" + Keys.SPACE), recebidos);
    }

    @Test
    void deveEncaminharToqueForaDosControles() {
        tocar(800, 100, 0);
        assertEquals(List.of("toque"), recebidos);
    }

    @Test
    void deveDesligarControlesForaDaPartida() {
        emJogo = false;
        tocar(controles.alavancaX(), controles.alavancaY(), 0);
        assertEquals(List.of("toque"), recebidos);
    }

    @Test
    void deveGirarCameraComMouseSemCliqueQuandoCursorEstaPreso() {
        Entrada entrada = new Entrada();
        entrada.capturar(true);
        entrada.mouseMoved(500, 500);
        entrada.mouseMoved(530, 480);
        assertEquals(30, entrada.arrasto()[0], 0.001);
        entrada.touchDown(10, 10, 0, 0);
        assertTrue(entrada.cliques().isEmpty());
        entrada.capturar(false);
        entrada.mouseMoved(900, 900);
        assertEquals(0, entrada.arrasto()[0], 0.001);
    }

    @Test
    void deveSoltarTudoAoRedimensionar() {
        ControlesDeToque.Botao turbo = controles.botoes().get(1);
        tocar(turbo.x(), turbo.y(), 2);
        controles.redimensionar(900, 1600);
        assertEquals(List.of("+" + Keys.SHIFT_LEFT, "-" + Keys.SHIFT_LEFT), recebidos);
    }
}
