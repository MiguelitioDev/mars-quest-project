package br.unifor.resgateorbital;

import br.unifor.resgateorbital.application.*;
import br.unifor.resgateorbital.domain.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RecursosTest {
    @Test void oxigenioGastaForaERecuperaDentroDaNave() {
        var s=Cenarios.nova(); Cenarios.superficie(s); s.atualizar(2);
        assertEquals(99,s.visao().jogador().oxigenio(),.01f);
        s.executar(new Acao.AlternarNave()); s.atualizar(1);
        assertEquals(100,s.visao().jogador().oxigenio());
    }

    @Test void noiteEDiaDisparamEventosDeCiclo() {
        var s=Cenarios.nova(); var eventos=new ArrayList<EventoJogo>(); s.aoEvento(eventos::add);
        s.atualizar(151);
        assertTrue(s.visao().noite()); assertTrue(eventos.contains(new EventoJogo.Anoiteceu()));
        s.atualizar(90);
        assertFalse(s.visao().noite()); assertTrue(eventos.contains(new EventoJogo.Amanheceu()));
    }

    @Test void passageirosEmMarteTemOxigenioIlimitadoENaLuaLimitado() {
        var marte=Cenarios.nova(); marte.atualizar(181);
        assertTrue(marte.visao().passageiros().stream().allMatch(p->p.oxigenio()==-1));
        var lua=Cenarios.nova(Local.FOBOS,TipoMissao.RESGATE,Map.of()); lua.atualizar(181);
        assertTrue(lua.visao().passageiros().stream().allMatch(p->p.condicao()==CondicaoPassageiro.SEM_OXIGENIO));
    }

    @Test void evacuacaoFalhaQuandoPassageiroFicaPerdido() {
        var s=Cenarios.nova(Local.FOBOS,TipoMissao.EVACUACAO,Map.of());
        s.atualizar(242);
        assertEquals(StatusPartida.DERROTA,s.visao().status());
        assertTrue(s.visao().passageiros().stream().anyMatch(p->p.situacao()==SituacaoPassageiro.PERDIDO));
    }

    @Test void haTresGeradoresEUmRover() {
        var objetos=Cenarios.nova().visao().objetos();
        assertEquals(3,objetos.stream().filter(o->o.tipo()==TipoDeObjeto.GERADOR_CO2).count());
        assertEquals(1,objetos.stream().filter(o->o.tipo()==TipoDeObjeto.ROVER).count());
    }

    @Test void geradoresReabastecemSemUltrapassarMaximoERoverRevelaMapa() {
        var random=new Random(){@Override public float nextFloat(){return .5f;}};
        var s=new SessaoDeJogo(Cenarios.oferta(Local.BASE_ARES,TipoMissao.RESGATE),Dificuldade.NORMAL,Map.of(),42,random);
        var eventos=new ArrayList<EventoJogo>(); s.aoEvento(eventos::add);
        Cenarios.superficie(s);
        assertTrue(s.visao().nave().combustivel()<100);
        s.executar(new Acao.Interagir());
        assertEquals(100,s.visao().nave().combustivel());
        for(int i=0;i<4;i++) s.executar(new Acao.Interagir());
        assertTrue(s.visao().mapaRevelado());
        assertEquals(1,eventos.stream().filter(e->e instanceof EventoJogo.DadosColetados).count());
    }

    @Test void aquecedorReduzPelaMetadeOGastoDeEnergia() {
        var sem=Cenarios.nova();
        var com=Cenarios.nova(Local.BASE_ARES,TipoMissao.RESGATE,Map.of(Melhoria.AQUECEDOR,1));
        for(var s:List.of(sem,com)) { s.atualizar(151); Cenarios.superficie(s); s.atualizar(2); }
        float gasto=100-sem.visao().nave().energia();
        assertTrue(gasto>0);
        assertEquals(gasto/2,100-com.visao().nave().energia(),.005f);
    }
}
