package br.unifor.resgateorbital;

import br.unifor.resgateorbital.application.*;
import br.unifor.resgateorbital.domain.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;

class ImprevistosTest {
    private record EventoPreparado(SessaoDeJogo sessao, Cenarios.SorteioControlado random, List<EventoJogo> eventos) {}

    private EventoPreparado ativar(Imprevisto imprevisto) {
        var random=new Cenarios.SorteioControlado();
        Local local=imprevisto==Imprevisto.FRIO_EXTREMO ? Local.POLO_SUL : Local.BASE_ARES;
        var s=new SessaoDeJogo(Cenarios.oferta(local,TipoMissao.RESGATE),Dificuldade.NORMAL,Map.of(),42,random);
        var eventos=new ArrayList<EventoJogo>(); s.aoEvento(eventos::add);
        switch(imprevisto) {
            case TEMPESTADE_DE_POEIRA, CHUVA_DE_ASTEROIDES, VAZAMENTO_DE_COMBUSTIVEL -> {
                random.indice=switch(imprevisto){case CHUVA_DE_ASTEROIDES->1;case VAZAMENTO_DE_COMBUSTIVEL->2;default->0;};
                random.sortear=true; s.executar(new Acao.DecolarOuPousar());
            }
            case FALHA_NO_MOTOR, FRIO_EXTREMO -> {
                Cenarios.superficie(s); Cenarios.resgatarTodos(s);
                if(imprevisto==Imprevisto.FRIO_EXTREMO) s.atualizar(151-s.visao().tempoDecorrido());
                random.indice=imprevisto==Imprevisto.FRIO_EXTREMO ? 5 : 0;
                random.sortear=true; s.executar(new Acao.DecolarOuPousar());
            }
            default -> {
                Cenarios.viajar(s);
                random.indice=switch(imprevisto) {
                    case POEIRA_NOS_SENSORES->1; case QUEDA_DE_ROCHAS->4;
                    case DESLIZAMENTO->5; case PERDA_DE_COMUNICACAO->6; case PASSAGEIRO_FERIDO->7;
                    default->throw new IllegalArgumentException();
                };
                random.sortear=true; s.executar(new Acao.DecolarOuPousar());
            }
        }
        random.sortear=false;
        return new EventoPreparado(s,random,eventos);
    }

    @ParameterizedTest @EnumSource(Imprevisto.class)
    void osDezEventosPodemSerSorteadosEmEtapaPermitida(Imprevisto imprevisto) {
        var evento=ativar(imprevisto);
        assertTrue(evento.sessao().visao().imprevistos().contains(imprevisto),imprevisto.name());
        assertTrue(evento.eventos().contains(new EventoJogo.ImprevistoIniciado(imprevisto)));
    }

    @ParameterizedTest
    @CsvSource({"FALHA_NO_MOTOR,8","CHUVA_DE_ASTEROIDES,15","TEMPESTADE_DE_POEIRA,15","PERDA_DE_COMUNICACAO,20","FRIO_EXTREMO,20"})
    void eventosTemporariosEncerramComTempoSimulado(Imprevisto imprevisto,float segundos) {
        var evento=ativar(imprevisto); evento.sessao().atualizar(segundos+.1f);
        assertFalse(evento.sessao().visao().imprevistos().contains(imprevisto));
        assertTrue(evento.eventos().contains(new EventoJogo.ImprevistoEncerrado(imprevisto)));
    }

    @ParameterizedTest
    @CsvSource({"FACIL,0.19,true","FACIL,0.20,false","NORMAL,0.34,true","NORMAL,0.35,false","DIFICIL,0.49,true","DIFICIL,0.50,false"})
    void chanceRespeitaDificuldade(Dificuldade dificuldade,float valor,boolean esperado) {
        var random=new Cenarios.SorteioControlado();
        var s=new SessaoDeJogo(Cenarios.oferta(Local.BASE_ARES,TipoMissao.RESGATE),dificuldade,Map.of(),42,random);
        random.valor=valor; random.sortear=true; s.executar(new Acao.DecolarOuPousar());
        assertEquals(esperado,!s.visao().imprevistos().isEmpty());
    }

    @Test void vazamentoConsomeUmPorSegundoEPodeSerConsertado() {
        var s=ativar(Imprevisto.VAZAMENTO_DE_COMBUSTIVEL).sessao();
        float antes=s.visao().nave().combustivel(); s.atualizar(2);
        assertEquals(antes-2,s.visao().nave().combustivel(),.01f);
        s.executar(new Acao.Impulso(1)); Cenarios.ateEtapa(s,EtapaDaMissao.ATERRISSAGEM);
        s.executar(new Acao.DecolarOuPousar()); s.executar(new Acao.AlternarNave());
        s.executar(new Acao.AlternarNave()); s.executar(new Acao.Interagir());
        assertFalse(s.visao().imprevistos().contains(Imprevisto.VAZAMENTO_DE_COMBUSTIVEL));
    }

    @Test void rochasDanificamNaveEPassageiroFeridoMudaCondicao() {
        var rochas=ativar(Imprevisto.QUEDA_DE_ROCHAS).sessao();
        assertTrue(rochas.visao().nave().casco()<100);
        var ferido=ativar(Imprevisto.PASSAGEIRO_FERIDO).sessao();
        assertTrue(ferido.visao().passageiros().stream().anyMatch(p->p.condicao()==CondicaoPassageiro.FERIDO));
    }

    @Test void parametrosSemImprevistosMantemRoteiroDeterministico() {
        var a=Cenarios.nova(); var b=Cenarios.nova();
        assertEquals(Cenarios.concluir(a),Cenarios.concluir(b));
        assertTrue(a.visao().imprevistos().isEmpty());
        assertEquals(a.visao(),b.visao());
    }
}
