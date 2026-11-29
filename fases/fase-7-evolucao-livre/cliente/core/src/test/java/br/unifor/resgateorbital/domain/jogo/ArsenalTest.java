package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Vetor3;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArsenalTest {
    private static final Vetor3 ORIGEM = new Vetor3(0, 0, 0);
    private static final Vetor3 FRENTE = new Vetor3(0, 0, -1);
    private static final Vetor3 CIMA = new Vetor3(0, 1, 0);

    private static Zelador em(double x, double z) {
        return new Zelador(new Vetor3(x, 0, z), false);
    }

    private final Arsenal arsenal = new Arsenal();

    private Arsenal.Disparo atirar(Zelador... alvos) {
        return arsenal.disparar(ORIGEM, FRENTE, CIMA, List.of(alvos));
    }

    @Test
    void deveDesligarDepoisDeQuatroTirosDePistola() {
        Zelador alvo = em(0, -10);
        int desligados = 0;
        for (int i = 0; i < 4; i++) {
            desligados += atirar(alvo).desligados();
            arsenal.atualizar(0.4);
        }
        assertEquals(1, desligados);
        assertTrue(alvo.desligado > 0);
    }

    @Test
    void naoDeveAtingirQuemEstaForaDaMiraOuDoAlcance() {
        assertTrue(atirar(em(10, -2), em(0, -40), em(0, 10)).atingidos().isEmpty());
    }

    @Test
    void naoDeveAtirarDuranteOIntervaloNemSemCarga() {
        assertNotNull(atirar());
        assertNull(atirar());
        arsenal.escolher(Arsenal.Arma.CANHAO);
        int tiros = 0;
        for (int i = 0; i < 10; i++) {
            arsenal.atualizar(1.4);
            tiros += atirar() != null ? 1 : 0;
        }
        assertTrue(tiros < 10 && arsenal.carga() < Arsenal.Arma.CANHAO.carga);
    }

    @Test
    void espalhadorDeveAtingirVariosEPistolaSoOPrimeiro() {
        assertEquals(1, atirar(em(0, -5), em(0, -8)).atingidos().size());
        arsenal.atualizar(2);
        arsenal.escolher(Arsenal.Arma.ESPALHADOR);
        assertEquals(2, atirar(em(-1.5, -6), em(1.5, -6)).atingidos().size());
    }

    @Test
    void canhaoDeveDesligarOsVizinhosNaExplosao() {
        arsenal.escolher(Arsenal.Arma.CANHAO);
        assertEquals(2, atirar(em(0, -20), em(3, -21)).desligados());
    }

    @Test
    void naoDeveAtingirGuardiaoNemAliado() {
        Zelador aliado = em(0, -6);
        aliado.aliado = true;
        assertTrue(atirar(new Zelador(new Vetor3(0, 0, -4), true), aliado).atingidos().isEmpty());
    }
}
