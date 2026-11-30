package br.unifor.resgateorbital;

import br.unifor.resgateorbital.application.*;
import br.unifor.resgateorbital.domain.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NaveEVooTest {
    @Test void decolagemConsomeCombustivelConformeGravidadeEPeso() {
        var s=Cenarios.nova();
        s.executar(new Acao.DecolarOuPousar());
        assertEquals(100-(10+.5f)*3.7f*.2f,s.visao().nave().combustivel(),.001f);
        assertEquals(EstadoJogador.PILOTANDO,s.visao().jogador().estado());
    }

    @Test void impulsoReduzDistanciaECombustivelSemUltrapassarVelocidadeMaxima() {
        var s=Cenarios.nova(); s.executar(new Acao.DecolarOuPousar());
        float combustivel=s.visao().nave().combustivel();
        s.executar(new Acao.Impulso(1)); s.atualizar(2);
        assertTrue(s.visao().nave().distanciaRestante()<Local.BASE_ARES.distanciaDeViagem());
        assertEquals(combustivel-2,s.visao().nave().combustivel(),.01f);
        assertTrue(s.visao().nave().velocidade().comprimento()<=25.001f);
    }

    @Test void arrastoReduzVelocidadeAoSoltarImpulso() {
        var s=Cenarios.nova(); s.executar(new Acao.DecolarOuPousar());
        s.executar(new Acao.Impulso(1)); s.atualizar(1);
        s.executar(new Acao.Impulso(0));
        float antes=s.visao().nave().velocidade().comprimento(); s.atualizar(1);
        assertTrue(s.visao().nave().velocidade().comprimento()<antes);
    }

    @Test void melhoriasAumentamCapacidadesNaCriacao() {
        var s=Cenarios.nova(Local.BASE_ARES,TipoMissao.RESGATE,Map.of(Melhoria.TANQUE,2,Melhoria.CASCO,1));
        assertEquals(150,s.visao().nave().combustivelMaximo());
        assertEquals(125,s.visao().nave().cascoMaximo());
    }

    @Test void pousoFortePodeZerarCascoEEncerrarPartida() {
        var s=Cenarios.nova(Local.POLO_SUL,TipoMissao.RESGATE,Map.of());
        var eventos=new ArrayList<EventoJogo>(); s.aoEvento(eventos::add);
        Cenarios.viajar(s);
        s.executar(new Acao.Mover(-1,0)); s.atualizar(4);
        s.executar(new Acao.Impulso(1)); s.atualizar(2);
        s.executar(new Acao.DecolarOuPousar());
        assertEquals(0,s.visao().nave().casco());
        assertEquals(StatusPartida.DERROTA,s.visao().status());
        assertTrue(eventos.contains(new EventoJogo.MissaoFalhou("casco")));
    }
}
