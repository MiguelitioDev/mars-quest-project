package br.unifor.resgateorbital;

import br.unifor.resgateorbital.application.*;
import br.unifor.resgateorbital.domain.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import static org.junit.jupiter.api.Assertions.*;

class ResgateEPontuacaoTest {
    @ParameterizedTest @EnumSource(TipoMissao.class)
    void quantidadeDePassageirosPorTipo(TipoMissao tipo) {
        int esperado=switch(tipo){case TRANSPORTE->2;case RESGATE->3;case EVACUACAO->5;};
        assertEquals(esperado,Cenarios.nova(Local.BASE_ARES,tipo,Map.of()).visao().passageiros().size());
    }

    @Test void pontuacaoERecompensaUsamResgatadosCombustivelETempo() {
        var s=Cenarios.nova(); var resultado=Cenarios.concluir(s); var v=s.visao();
        int passageiros=100+50+60;
        assertEquals(passageiros+(int)v.nave().combustivel()-(int)(v.tempoDecorrido()/10),resultado.pontuacao());
        assertEquals(150+passageiros/2,resultado.creditos());
        assertEquals(3,resultado.resgatados());
    }

    @Test void objetivosDiferenciamEvacuacaoDeResgateParcial() {
        assertTrue(ObjetivoDeResgate.para(TipoMissao.RESGATE).cumprido(1,3));
        assertFalse(ObjetivoDeResgate.para(TipoMissao.EVACUACAO).cumprido(1,5));
        assertTrue(ObjetivoDeResgate.para(TipoMissao.EVACUACAO).cumprido(5,5));
        assertFalse(ObjetivoDeResgate.para(TipoMissao.TRANSPORTE).cumprido(0,2));
    }

    @Test void resgatadoDeixaDeSerElegivelUmaSegundaVez() {
        var s=Cenarios.nova(); Cenarios.superficie(s);
        for(int i=0;i<10;i++) s.executar(new Acao.Resgatar());
        assertEquals(3,s.visao().passageiros().stream().filter(p->p.situacao()==SituacaoPassageiro.ACOMPANHANDO).count());
        s.executar(new Acao.AlternarNave());
        assertTrue(s.visao().passageiros().stream().allMatch(p->p.situacao()==SituacaoPassageiro.A_BORDO));
    }
}
