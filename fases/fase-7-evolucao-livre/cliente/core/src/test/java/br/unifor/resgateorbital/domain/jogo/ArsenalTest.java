package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Vetor3;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArsenalTest {
    /** O astronauta está na origem; a câmera, atrás, acima e um pouco à direita. */
    private static final Vetor3 ORIGEM = new Vetor3(0, 1.2, 0);
    private static final Vetor3 OLHO = new Vetor3(0.75, 3, 5);

    private final Arsenal arsenal = new Arsenal();

    private static Zelador em(double x, double z) {
        return new Zelador(new Vetor3(x, 0, z), false);
    }

    private Arsenal.Disparo mirando(Vetor3 ponto, Alvo... alvos) {
        return arsenal.disparar(ORIGEM, OLHO, ponto.copia().subtrair(OLHO), List.of(alvos), p -> p.y < 0);
    }

    @Test
    void deveAcertarOQueEstaSobACruzMesmoDeLado() {
        Zelador alvo = em(9, -8);
        Arsenal.Disparo disparo = mirando(alvo.centro(), alvo);
        assertEquals(List.of(alvo), disparo.atingidos());
        assertTrue(disparo.fim().distancia(alvo.centro()) < 0.001);
    }

    @Test
    void deveIrAteOPontoMiradoNoChaoQuandoNaoHaAlvo() {
        Vetor3 ponto = new Vetor3(-6, 0, -9);
        Arsenal.Disparo disparo = mirando(ponto);
        assertTrue(disparo.fim().distancia(ponto) < 0.8, "terminou em " + disparo.fim().x + " " + disparo.fim().z);
    }

    @Test
    void deveSubirOFeixeQuandoAMiraAponta() {
        assertTrue(mirando(new Vetor3(0, 15, -20)).fim().y > 8);
    }

    @Test
    void naoDeveAtingirQuemEstaForaDaCruz() {
        Zelador alvo = em(8, -10);
        assertTrue(mirando(new Vetor3(-4, 0.8, -10), alvo).atingidos().isEmpty());
    }

    @Test
    void deveDesligarDepoisDeOitoTirosDePistola() {
        Zelador alvo = em(0, -10);
        int neutralizados = 0;
        for (int i = 0; i < Zelador.RESISTENCIA; i++) {
            neutralizados += mirando(alvo.centro(), alvo).neutralizados().size();
            arsenal.atualizar(0.4);
        }
        assertEquals(1, neutralizados);
        assertTrue(alvo.desligado > 0);
    }

    @Test
    void naoDeveAtirarDuranteOIntervaloNemSemCarga() {
        assertNotNull(mirando(new Vetor3(0, 1, -10)));
        assertNull(mirando(new Vetor3(0, 1, -10)));
        arsenal.escolher(Arsenal.Arma.CANHAO);
        int tiros = 0;
        for (int i = 0; i < 12; i++) {
            arsenal.atualizar(1.4);
            tiros += mirando(new Vetor3(0, 1, -10)) != null ? 1 : 0;
        }
        assertTrue(tiros < 12 && arsenal.carga() < Arsenal.Arma.CANHAO.carga);
    }

    @Test
    void canhaoDeveAtingirOsVizinhosNaExplosao() {
        arsenal.escolher(Arsenal.Arma.CANHAO);
        Zelador primeiro = em(0, -15);
        assertEquals(2, mirando(primeiro.centro(), primeiro, em(3, -16)).atingidos().size());
    }

    @Test
    void espalhadorDeveAtingirVarios() {
        arsenal.escolher(Arsenal.Arma.ESPALHADOR);
        assertEquals(2, mirando(new Vetor3(0, 0.8, -7), em(-1.5, -7), em(1.5, -7)).atingidos().size());
    }

    @Test
    void naoDeveAtingirGuardiaoNemAliado() {
        Zelador aliado = em(0, -6);
        aliado.aliado = true;
        Zelador guarda = new Zelador(new Vetor3(0, 0, -4), true);
        assertTrue(mirando(aliado.centro(), guarda, aliado).atingidos().isEmpty());
    }
}
