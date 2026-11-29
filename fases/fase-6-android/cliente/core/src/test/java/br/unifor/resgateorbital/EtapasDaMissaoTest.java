package br.unifor.resgateorbital;

import br.unifor.resgateorbital.application.*;
import br.unifor.resgateorbital.domain.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import static org.junit.jupiter.api.Assertions.*;

class EtapasDaMissaoTest {
    @ParameterizedTest @EnumSource(TipoMissao.class)
    void missaoPercorreAsCincoEtapasEConclui(TipoMissao tipo) {
        var s=Cenarios.nova(Local.BASE_ARES,tipo,Map.of());
        var etapas=new ArrayList<EtapaDaMissao>(); etapas.add(s.visao().etapa());
        s.aoEvento(e->{if(e instanceof EventoJogo.EtapaMudou mudou) etapas.add(mudou.etapa());});
        var resultado=Cenarios.concluir(s);
        assertEquals(StatusPartida.VITORIA,resultado.status());
        assertEquals(List.of(EtapaDaMissao.values()),etapas);
        assertTrue(resultado.resgatados()>0);
    }

    @Test void semPassageiroNaoPermiteIniciarRetorno() {
        var s=Cenarios.nova(); Cenarios.viajar(s); s.executar(new Acao.DecolarOuPousar());
        s.executar(new Acao.DecolarOuPousar());
        assertEquals(EtapaDaMissao.EMBARQUE,s.visao().etapa());
    }

    @Test void resultadoAntesDoFimNaoEstaDisponivel() {
        assertThrows(IllegalStateException.class,()->Cenarios.nova().resultado());
    }

    @Test void tempoInvalidoNaoAvancaSimulacao() {
        var s=Cenarios.nova(); var antes=s.visao();
        for(float delta:new float[]{0,-1,Float.NaN,Float.POSITIVE_INFINITY}) s.atualizar(delta);
        assertEquals(antes,s.visao());
    }
}
