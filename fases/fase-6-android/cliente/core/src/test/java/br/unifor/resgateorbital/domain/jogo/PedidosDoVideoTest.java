package br.unifor.resgateorbital.domain.jogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifor.resgateorbital.domain.anim.Animador;
import br.unifor.resgateorbital.domain.anim.Esqueleto;
import br.unifor.resgateorbital.domain.anim.Osso;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.mundo.Mapa;

import org.junit.jupiter.api.Test;

/** Pedidos feitos no video: jato mais leve, motor na oficina, energia ate 100 e gestos do astronauta. */
class PedidosDoVideoTest {
    private static final double DT = 1 / 60.0;

    @Test
    void aEnergiaVaiAteCem() {
        Recursos r = new Recursos(m -> 0);
        assertEquals(100, r.energia(), 1e-9);
        r.recarregar();
        assertEquals(Recursos.ENERGIA_MAXIMA, r.energia(), 1e-9);
        assertEquals(100, Recursos.ENERGIA_MAXIMA, 1e-9);
    }

    @Test
    void oJatoLevantaDepressaEDuraMais() {
        Mapa mapa = new Mapa();
        Caminhada caminhada = new Caminhada(mapa, null);
        Andarilho a = new Andarilho();
        a.posicao.set(mapa.local("ares").ponto(0, 0, 0));
        for (int i = 0; i < 0.6 / DT; i++) {
            caminhada.mover(a, DT, new Vetor3(), true);
        }
        double altura = mapa.marte().altura(a.posicao);
        assertTrue(altura > 2.4, "subiu so " + altura);
        assertTrue(a.jato > 0.7, "gastou depressa demais: " + a.jato);
    }

    @Test
    void oMotorMelhoradoVoaMaisRapido() {
        double comum = velocidadeCom(1);
        double melhor = velocidadeCom(1.4);
        assertTrue(melhor > comum * 1.3, comum + " contra " + melhor);
    }

    private static double velocidadeCom(double motor) {
        Mapa mapa = new Mapa();
        Nave nave = new Nave(mapa);
        Vetor3 alto = mapa.local("ares").ponto(0, 0, 0);
        alto.comTamanho(alto.tamanho() + 1500);
        nave.posicionar(alto, alto.copia().somar(mapa.local("ares").norte, 100));
        nave.motor = motor;
        Nave.Comando c = new Nave.Comando();
        c.acelerar = 1;
        for (int i = 0; i < 4 / DT; i++) {
            nave.atualizar(DT, c, false);
        }
        return nave.velocidade();
    }

    private static double frenteDaMao(Animador a) {
        // Negativo em z e a frente.
        return a.postura().junta(Osso.QUADRIL).z - a.postura().junta(Osso.MAO_D).z;
    }

    @Test
    void usandoUmTerminal_asMaosVaoAFrente() {
        Animador a = new Animador(Esqueleto.padrao(), 0);
        Animador.Movimento m = new Animador.Movimento();
        for (int i = 0; i < 60; i++) {
            a.animar(DT, m);
        }
        double parado = frenteDaMao(a);
        m.usando = true;
        for (int i = 0; i < 60; i++) {
            a.animar(DT, m);
        }
        assertTrue(frenteDaMao(a) > parado + 0.2, parado + " contra " + frenteDaMao(a));
    }

    @Test
    void arrancandoEVirando_oCorpoSeInclina() {
        double reto = inclinacao(0, 0)[0];
        double[] curva = inclinacao(0, 3);
        Animador a = new Animador(Esqueleto.padrao(), 0);
        Animador.Movimento m = new Animador.Movimento();
        double maisAFrente = 0;
        double firme = 0;
        for (int i = 0; i < 150; i++) {
            m.rapidez = Math.min(6, i * 0.25);
            a.animar(DT, m);
            double frente = -(a.postura().junta(Osso.CABECA).z - a.postura().junta(Osso.QUADRIL).z);
            if (i < 40) {
                maisAFrente = Math.max(maisAFrente, frente);
            }
            firme = frente;
        }
        assertTrue(maisAFrente > firme + 0.01, "nao se inclina ao arrancar: " + maisAFrente + " / " + firme);
        // Virando para a esquerda (curva positiva) a cabeca vai para a esquerda (x negativo).
        assertTrue(curva[1] < inclinacao(0, 0)[1] - 0.03, "nao deita na curva");
        assertTrue(reto == reto);
    }

    /** Devolve a frente e o lado da cabeca, em media, correndo com a curva dada. */
    private static double[] inclinacao(double acel, double curva) {
        Animador a = new Animador(Esqueleto.padrao(), 0);
        Animador.Movimento m = new Animador.Movimento();
        m.rapidez = 6;
        m.curva = curva;
        double frente = 0;
        double lado = 0;
        for (int i = 0; i < 240; i++) {
            a.animar(DT, m);
            if (i >= 120) {
                frente += -(a.postura().junta(Osso.CABECA).z - a.postura().junta(Osso.QUADRIL).z);
                lado += a.postura().junta(Osso.CABECA).x - a.postura().junta(Osso.QUADRIL).x;
            }
        }
        return new double[] {frente / 120, lado / 120};
    }
}
