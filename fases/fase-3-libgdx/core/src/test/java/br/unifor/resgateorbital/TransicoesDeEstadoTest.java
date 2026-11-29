package br.unifor.resgateorbital;

import br.unifor.resgateorbital.application.*;
import br.unifor.resgateorbital.domain.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransicoesDeEstadoTest {
    @Test void acoesInvalidasNaoAlteramEstadoInicial() {
        var s=Cenarios.nova(); var antes=s.visao();
        for(Acao acao:List.of(new Acao.Pular(),new Acao.Resgatar(),new Acao.Atacar(),new Acao.Ancorar(),new Acao.AlternarNave()))
            assertDoesNotThrow(()->s.executar(acao));
        assertEquals(antes,s.visao());
    }

    @Test void entradaNaNaveEmbarcaAcompanhantesEEmiteEventos() {
        var s=Cenarios.nova(); var eventos=new ArrayList<EventoJogo>(); s.aoEvento(eventos::add);
        Cenarios.superficie(s); s.executar(new Acao.Resgatar()); s.executar(new Acao.AlternarNave());
        assertEquals(EstadoJogador.NA_NAVE,s.visao().jogador().estado());
        assertEquals(1,s.visao().passageiros().stream().filter(p->p.situacao()==SituacaoPassageiro.A_BORDO).count());
        assertTrue(eventos.contains(new EventoJogo.EstadoMudou(EstadoJogador.A_PE,EstadoJogador.NA_NAVE)));
    }

    @Test void luaNaoPermiteSairSemAncora() {
        var s=Cenarios.nova(Local.FOBOS,TipoMissao.RESGATE,Map.of());
        var eventos=new ArrayList<EventoJogo>(); s.aoEvento(eventos::add);
        Cenarios.viajar(s); s.executar(new Acao.DecolarOuPousar()); s.executar(new Acao.AlternarNave());
        assertEquals(EstadoJogador.POUSADO,s.visao().jogador().estado());
        assertTrue(eventos.contains(new EventoJogo.NaveNaoAncorada()));
        s.executar(new Acao.Ancorar()); s.executar(new Acao.AlternarNave());
        assertEquals(EstadoJogador.A_PE,s.visao().jogador().estado());
    }

    @Test void partidaAbortadaFicaImutavel() {
        var s=Cenarios.nova(); s.abortar(); var antes=s.visao();
        s.executar(new Acao.DecolarOuPousar()); s.atualizar(10);
        assertEquals(antes,s.visao());
        assertEquals(StatusPartida.ABORTADA,s.resultado().status());
    }

    @Test void snapshotNaoPermiteAlteracaoNemMudaComSessao() {
        var s=Cenarios.nova(); var antes=s.visao();
        assertThrows(UnsupportedOperationException.class,()->antes.passageiros().clear());
        assertThrows(UnsupportedOperationException.class,()->antes.imprevistos().add(Imprevisto.FRIO_EXTREMO));
        s.executar(new Acao.DecolarOuPousar()); s.atualizar(1);
        assertEquals(0,antes.tempoDecorrido());
        assertEquals(EtapaDaMissao.DECOLAGEM,antes.etapa());
    }
}
