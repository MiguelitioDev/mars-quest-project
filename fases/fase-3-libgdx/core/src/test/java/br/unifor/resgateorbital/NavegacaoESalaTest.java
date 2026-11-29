package br.unifor.resgateorbital;

import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.jogo.Sala;
import br.unifor.resgateorbital.gdx.Navegacao;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NavegacaoESalaTest {
    @Test
    void deveVoltarDoTutorialParaATelaDeOrigem() {
        Navegacao navegacao = new Navegacao();
        navegacao.abrir(Navegacao.Tela.NAVE);
        navegacao.abrir(Navegacao.Tela.TUTORIAL);
        navegacao.voltar();
        assertEquals(Navegacao.Tela.NAVE, navegacao.atual());
        navegacao.voltar();
        assertEquals(Navegacao.Tela.MENU, navegacao.atual());
    }

    @Test
    void deveContinuarNoMenuAoVoltar() {
        Navegacao navegacao = new Navegacao();
        navegacao.voltar();
        assertEquals(Navegacao.Tela.MENU, navegacao.atual());
    }

    @Test
    void naoDeveAtravessarAsParedesDaNave() {
        Sala sala = new Sala();
        sala.colocar(Sala.SAIDA.copia(), 0);
        for (int i = 0; i < 400; i++) {
            sala.mover(0.05, new Vetor3(5, 0, 5));
        }
        assertTrue(sala.posicao.x <= 2.55 && sala.posicao.z <= 5.6);
    }

    @Test
    void deveEncontrarOPainelDeMissoesDePerto() {
        Sala sala = new Sala();
        sala.colocar(Sala.Ponto.MAPA.posicao.copia(), 0);
        assertEquals(Sala.Ponto.MAPA, sala.pontoPerto());
    }
}
