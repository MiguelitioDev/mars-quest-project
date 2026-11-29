package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.mundo.Local;
import br.unifor.resgateorbital.domain.mundo.Mapa;
import br.unifor.resgateorbital.domain.mundo.PontoDaOficina;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PontoDaOficinaTest {
    @Test
    void deveFicarPertoDaPistaEmTodosOsLocaisDeMissao() {
        Mapa mapa = new Mapa();
        for (String id : List.of("ares", "hellas", "marineris", "olimpo", "polo", "fobos", "deimos", "estacao")) {
            Local local = mapa.local(id);
            Vetor3 ponto = PontoDaOficina.em(mapa, local);
            double distancia = ponto.distancia(local.pista().posicao);
            assertTrue(distancia > 16 && distancia < 24, id + " a " + distancia + " m da pista");
        }
    }
}
