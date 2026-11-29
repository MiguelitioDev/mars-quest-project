package br.unifor.resgateorbital.domain.jogo;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EmbarqueTest {
    @Test
    void deveSubirARampaSomenteQuemEstaSeguindoEDepoisEmbarcar() {
        Equipe equipe = new Equipe(new Caminhada(new br.unifor.resgateorbital.domain.mundo.Mapa(), null));
        Tripulante comigo = new Tripulante("a", "Ana", 0, false);
        Tripulante perdido = new Tripulante("b", "Bento", 0, false);
        comigo.estado = Tripulante.Estado.SEGUINDO;
        equipe.adicionar(comigo);
        equipe.adicionar(perdido);
        assertEquals(List.of(comigo), equipe.comecarASubir());
        assertEquals(Tripulante.Estado.SUBINDO, comigo.estado);
        assertEquals(List.of(comigo), equipe.embarcar());
        assertEquals(Tripulante.Estado.EMBARCADO, comigo.estado);
        assertEquals(Tripulante.Estado.ESPERANDO, perdido.estado);
    }
}
