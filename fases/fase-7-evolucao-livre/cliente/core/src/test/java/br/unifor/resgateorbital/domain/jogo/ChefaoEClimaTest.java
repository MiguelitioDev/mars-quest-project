package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.mundo.Local;
import br.unifor.resgateorbital.domain.mundo.Mapa;

import java.util.EnumSet;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChefaoEClimaTest {
    private final Mapa mapa = new Mapa();
    private final Local olimpo = mapa.local("olimpo");
    private final Caminhada caminhada = new Caminhada(mapa, null);

    /** Roda o combate com o astronauta parado e devolve o primeiro dano e se houve aviso antes. */
    private double[] lutar(Chefao chefao, Andarilho jogador, double segundos) {
        boolean avisou = false;
        for (double t = 0; t < segundos; t += 0.05) {
            double golpe = chefao.atualizar(0.05, caminhada, jogador, true);
            if (golpe > 0) {
                return new double[] {golpe, avisou ? 1 : 0};
            }
            avisou |= chefao.preparandoGolpe();
        }
        return new double[] {0, avisou ? 1 : 0};
    }

    @Test
    void deveAvisarAntesDeGolpear() {
        Chefao chefao = new Chefao(olimpo.ponto(2, 34, 0));
        Andarilho jogador = new Andarilho();
        jogador.posicao.set(olimpo.ponto(5, 34, 0));
        double[] r = lutar(chefao, jogador, 4);
        assertEquals(Chefao.DANO_DO_GOLPE, r[0], 0.001);
        assertEquals(1, r[1], 0.001);
    }

    @Test
    void deveFicarFuriosoEDepoisCair() {
        Chefao chefao = new Chefao(new Vetor3());
        assertFalse(chefao.atingir(Chefao.VIDA_MAXIMA / 2 + 1) && chefao.vivo());
        assertTrue(chefao.furioso());
        assertTrue(chefao.atingir(Chefao.VIDA_MAXIMA));
        assertFalse(chefao.vivo());
        assertFalse(chefao.podeSerAtingido());
    }

    @Test
    void deveAlternarCalmariaEFenomenos() {
        Clima clima = new Clima(41);
        EnumSet<Clima.Tipo> vistos = EnumSet.noneOf(Clima.Tipo.class);
        for (int i = 0; i < 40000; i++) {
            Clima.Tipo novo = clima.atualizar(0.5, false, false);
            if (novo != null) {
                vistos.add(novo);
            }
        }
        assertEquals(EnumSet.of(Clima.Tipo.REDEMOINHO, Clima.Tipo.METEOROS, Clima.Tipo.RADIACAO), vistos);
    }

    @Test
    void naoDeveVentarNasLuas() {
        Clima clima = new Clima(3);
        for (int i = 0; i < 4000; i++) {
            Clima.Tipo novo = clima.atualizar(0.5, false, true);
            assertTrue(novo == null || novo == Clima.Tipo.METEOROS || novo == Clima.Tipo.RADIACAO);
        }
    }

    @Test
    void meteoroDeveAvisarEDepoisFerirQuemFicaEmBaixo() {
        Fenomenos fenomenos = new Fenomenos(97);
        Vetor3 jogador = new Vetor3(0, 0, 0);
        Vetor3 cima = new Vetor3(0, 1, 0);
        // O ponto cai sempre sobre o astronauta, para o teste não depender de sorte.
        double dano = fenomenos.atualizar(0.1, Clima.Tipo.METEOROS, jogador, cima, true, p -> jogador.copia());
        assertEquals(0, dano, 0.001);
        assertNotNull(fenomenos.impactos().get(0));
        for (int i = 0; i < 16; i++) {
            dano += fenomenos.atualizar(0.1, Clima.Tipo.CALMO, jogador, cima, true, p -> p);
        }
        assertEquals(Fenomenos.DANO_DO_METEORO, dano, 0.001);
    }

    @Test
    void redemoinhoDevePerseguirESumirNaCalmaria() {
        Fenomenos fenomenos = new Fenomenos(5);
        Vetor3 jogador = new Vetor3();
        Vetor3 cima = new Vetor3(0, 1, 0);
        double dano = 0;
        for (int i = 0; i < 200; i++) {
            dano += fenomenos.atualizar(0.1, Clima.Tipo.REDEMOINHO, jogador, cima, true, p -> p);
        }
        assertTrue(dano > 0 && fenomenos.dentroDoRedemoinho());
        fenomenos.atualizar(0.1, Clima.Tipo.CALMO, jogador, cima, true, p -> p);
        assertTrue(fenomenos.redemoinho() == null);
    }
}
