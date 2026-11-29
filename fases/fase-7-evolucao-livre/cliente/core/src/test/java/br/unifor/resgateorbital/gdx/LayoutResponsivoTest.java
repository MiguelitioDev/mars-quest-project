package br.unifor.resgateorbital.gdx;

import br.unifor.resgateorbital.gdx.render.AdaptadorDeSombreador;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LayoutResponsivoTest {
    @Test
    void deveManterEscalaUmNaJanelaPadraoDoComputador() {
        assertEquals(1f, LayoutResponsivo.escala(1280, 760, false), 0.001f);
    }

    @Test
    void deveAumentarAlvosNoCelular() {
        assertTrue(LayoutResponsivo.escala(2400, 1080, true) > LayoutResponsivo.escala(2400, 1080, false));
    }

    @Test
    void deveRespeitarLimites() {
        assertEquals(0.9f, LayoutResponsivo.escala(320, 240, true), 0.001f);
        assertEquals(3f, LayoutResponsivo.escala(8000, 4000, true), 0.001f);
    }

    @Test
    void deveTrocarCabecalhoDoSombreadorNoCelular() {
        String celular = AdaptadorDeSombreador.paraCelular("#version 120\nvoid main() {}");
        assertTrue(celular.startsWith("#version 100\nprecision highp float;"));
        assertTrue(celular.endsWith("void main() {}"));
    }
}
