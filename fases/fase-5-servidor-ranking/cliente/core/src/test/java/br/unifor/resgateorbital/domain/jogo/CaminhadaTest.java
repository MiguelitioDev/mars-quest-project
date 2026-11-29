package br.unifor.resgateorbital.domain.jogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.mundo.Local;
import br.unifor.resgateorbital.domain.mundo.Mapa;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Cada teste guarda um defeito que nao pode voltar. */
class CaminhadaTest {
    private static final double DT = 1 / 60.0;

    private Mapa mapa;
    private Caminhada caminhada;
    private Local base;
    private Andarilho astronauta;

    @BeforeEach
    void preparar() {
        mapa = new Mapa();
        caminhada = new Caminhada(mapa, null);
        base = mapa.local("ares");
        astronauta = new Andarilho();
        astronauta.posicao.set(base.ponto(0, 0, 0));
    }

    private double altura() {
        return mapa.marte().altura(astronauta.posicao);
    }

    private void simular(double segundos, Vetor3 desejo, boolean jato) {
        for (int i = 0; i < segundos / DT; i++) {
            caminhada.mover(astronauta, DT, desejo, jato);
        }
    }

    @Test
    void deveRespeitarOTetoQuandoOJatoFicaApertado() {
        double maior = 0;
        for (int i = 0; i < 20 / DT; i++) {
            caminhada.mover(astronauta, DT, new Vetor3(), true);
            maior = Math.max(maior, altura());
        }
        assertTrue(maior > 4, "o jato precisa levantar o astronauta");
        assertTrue(maior <= Caminhada.tetoDoJato(mapa.marte()) + 0.5, "subiu " + maior + " m");
    }

    @Test
    void devePousarEFicarNoChaoQuandoOBotaoContinuaApertado() {
        simular(8, new Vetor3(), true);
        double maior = 0;
        for (int i = 0; i < 10 / DT; i++) {
            caminhada.mover(astronauta, DT, new Vetor3(), true);
            maior = Math.max(maior, altura());
        }
        assertEquals(0, maior, 0.05);
        assertTrue(astronauta.noChao);
    }

    @Test
    void deveLigarDeNovoQuandoOBotaoESoltoEApertado() {
        simular(8, new Vetor3(), true);
        simular(2, new Vetor3(), false);
        simular(1, new Vetor3(), true);
        assertTrue(altura() > 2);
    }

    @Test
    void naoDeveRecarregarOJatoNoAr() {
        simular(0.6, new Vetor3(), true);
        double carga = astronauta.jato;
        simular(0.3, new Vetor3(), false);
        assertFalse(astronauta.noChao);
        assertEquals(carga, astronauta.jato, 1e-9);
    }

    @Test
    void naoDeveAtravessarConstrucaoQuandoCaminhaContraEla() {
        Vetor3 parede = base.ponto(0, 12, 0);
        Giro giro = base.orientacao(parede, 0);
        mapa.adicionarSolido(parede, giro, 4, 1, 6);
        simular(8, base.norte.copia().escalar(5), false);
        double avancou = astronauta.posicao.copia().subtrair(base.origem).ponto(base.norte);
        assertTrue(avancou < 11, "parou antes da parede, andou " + avancou);
    }

    @Test
    void deveVirarDeFrenteQuandoPassaAAndarNoSentidoContrario() {
        Vetor3 ida = base.norte.copia().escalar(5);
        simular(5, ida, false);
        simular(0.6, ida.copia().escalar(-1), false);
        double alinhado = astronauta.rumo.ponto(base.norte.copia().escalar(-1));
        assertTrue(alinhado > 0.95, "continua de costas, alinhamento " + alinhado);
    }

    @Test
    void naoDeveFicarAbaixoDoChaoQuandoCaiDeAlto() {
        mapa.marte().colocar(astronauta.posicao, 40);
        astronauta.noChao = false;
        boolean tombou = false;
        for (int i = 0; i < 12 / DT; i++) {
            tombou |= caminhada.mover(astronauta, DT, new Vetor3(), false);
            assertTrue(altura() > -0.05);
        }
        assertTrue(tombou, "queda de 40 m derruba");
        assertTrue(astronauta.noChao);
    }
}
