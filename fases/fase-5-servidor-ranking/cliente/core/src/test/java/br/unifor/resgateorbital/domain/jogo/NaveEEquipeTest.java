package br.unifor.resgateorbital.domain.jogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.mundo.Local;
import br.unifor.resgateorbital.domain.mundo.Mapa;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NaveEEquipeTest {
    private static final double DT = 1 / 60.0;

    private Mapa mapa;
    private Nave nave;
    private Caminhada caminhada;

    @BeforeEach
    void preparar() {
        mapa = new Mapa();
        nave = new Nave(mapa);
        caminhada = new Caminhada(mapa, nave);
    }

    private void voar(double segundos) {
        for (int i = 0; i < segundos / DT; i++) {
            nave.atualizar(DT, new Nave.Comando(), false);
        }
    }

    @Test
    void devePousarNaPistaQuandoEstaPertoDela() {
        Local.Pista pista = mapa.local("ares").pista();
        Vetor3 de = pista.posicao.copia().somar(pista.cima, 90).somar(pista.frente, -60);
        nave.posicionar(de, pista.posicao);
        Nave.Destino destino = nave.destinoDePouso();
        assertEquals("ares", destino.local);
        assertTrue(nave.pousar(destino));
        voar(10);
        assertEquals(Nave.Modo.POUSADA, nave.modo());
        assertEquals("ares", nave.local());
    }

    @Test
    void deveRecusarOPousoQuandoHaConstrucaoEmbaixo() {
        Vetor3 longe = mapa.local("ares").ponto(900, -700, 0);
        mapa.adicionarSolido(longe, mapa.local("ares").orientacao(longe, 0), 60, 60, 10);
        Vetor3 de = longe.copia().comTamanho(longe.tamanho() + 60);
        nave.posicionar(de, de.copia().somar(mapa.local("ares").norte, 100));
        nave.definirVelocidade(0, 0);
        assertNotNull(nave.destinoDePouso().recusa);
    }

    @Test
    void devePermitirDecolarSoComARampaFechada() {
        nave.estacionar("ares");
        nave.rampa = 1;
        assertFalse(nave.decolar());
        nave.rampa = 0;
        assertTrue(nave.decolar());
    }

    @Test
    void deveExigirAncoragemSomenteOndeAGravidadeEFraca() {
        nave.estacionar("ares");
        assertFalse(nave.faltaAncorar());
        nave.estacionar("fobos");
        assertTrue(nave.faltaAncorar());
        assertTrue(nave.ancorar());
        assertFalse(nave.faltaAncorar());
    }

    @Test
    void naoDeveAtravessarOChaoQuandoMergulha() {
        Local base = mapa.local("ares");
        Vetor3 de = base.ponto(600, 600, 200);
        nave.posicionar(de, base.ponto(700, 700, -50));
        Nave.Comando c = new Nave.Comando();
        c.turbo = true;
        c.y = -1;
        for (int i = 0; i < 12 / DT; i++) {
            nave.atualizar(DT, c, false);
            assertTrue(mapa.marte().altura(nave.posicao) > 3, "altura " + mapa.marte().altura(nave.posicao));
        }
    }

    @Test
    void deveTrazerQuemFicouLongeEEmbarcarTodos() {
        Local base = mapa.local("ares");
        Equipe equipe = new Equipe(caminhada);
        Andarilho jogador = new Andarilho();
        jogador.posicao.set(base.ponto(0, 0, 0));
        Tripulante t = new Tripulante("a", "Ana", 0, false);
        t.posicao.set(base.ponto(3, 0, 0));
        equipe.adicionar(t);
        assertEquals(1, equipe.atualizar(DT, jogador, true).size());
        t.posicao.set(base.ponto(300, 200, 0));
        equipe.atualizar(DT, jogador, true);
        assertTrue(t.posicao.distancia(jogador.posicao) < 12);
        assertEquals(1, equipe.embarcar().size());
        assertEquals(Tripulante.Estado.EMBARCADO, t.estado);
    }

    @Test
    void deveContarOZeladorMesmoQueJaTenhaSidoDesligadoAntes() {
        Zelador z = new Zelador(mapa.local("ares").ponto(0, 0, 0), false);
        assertTrue(z.desativar());
        assertFalse(z.desativar(), "enquanto esta caido nao conta duas vezes");
        z.desligado = 0;
        assertTrue(z.desativar());
    }
}
