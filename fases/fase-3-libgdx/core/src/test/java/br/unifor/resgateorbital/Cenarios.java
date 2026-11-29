package br.unifor.resgateorbital;

import br.unifor.resgateorbital.application.*;
import br.unifor.resgateorbital.domain.*;
import java.util.Map;
import java.util.Random;

final class Cenarios {
    static SessaoDeJogo nova() { return nova(Local.BASE_ARES, TipoMissao.RESGATE, Map.of()); }

    static SessaoDeJogo nova(Local local, TipoMissao tipo, Map<Melhoria,Integer> melhorias) {
        return SessaoDeJogo.nova(oferta(local, tipo), Dificuldade.NORMAL, melhorias, 42, false);
    }

    static OfertaDeMissao oferta(Local local, TipoMissao tipo) {
        int creditos = switch(tipo) { case TRANSPORTE -> 100; case RESGATE -> 150; case EVACUACAO -> 200; };
        return new OfertaDeMissao(1, tipo, local, creditos, "missao.teste");
    }

    static void viajar(SessaoDeJogo sessao) {
        sessao.executar(new Acao.DecolarOuPousar());
        sessao.executar(new Acao.Impulso(1));
        ateEtapa(sessao, EtapaDaMissao.ATERRISSAGEM);
    }

    static void ateEtapa(SessaoDeJogo sessao, EtapaDaMissao etapa) {
        for(int i=0; i<100_000 && sessao.visao().etapa()!=etapa
                && sessao.visao().status()==StatusPartida.EM_ANDAMENTO; i++) sessao.atualizar(.05f);
        if(sessao.visao().etapa()!=etapa) throw new AssertionError("Não chegou à etapa "+etapa+": "+sessao.visao().status());
    }

    static void superficie(SessaoDeJogo sessao) {
        viajar(sessao);
        sessao.executar(new Acao.DecolarOuPousar());
        sessao.executar(new Acao.Ancorar());
        sessao.executar(new Acao.AlternarNave());
    }

    static void resgatarTodos(SessaoDeJogo sessao) {
        for(int i=0;i<sessao.visao().passageiros().size();i++) sessao.executar(new Acao.Resgatar());
        sessao.executar(new Acao.AlternarNave());
    }

    static ResultadoDaMissao concluir(SessaoDeJogo sessao) {
        superficie(sessao);
        resgatarTodos(sessao);
        sessao.executar(new Acao.DecolarOuPousar());
        sessao.executar(new Acao.Impulso(1));
        for(int i=0;i<100_000 && sessao.visao().status()==StatusPartida.EM_ANDAMENTO;i++) sessao.atualizar(.05f);
        return sessao.resultado();
    }

    static final class SorteioControlado extends Random {
        boolean sortear;
        int indice;
        float valor;
        @Override public float nextFloat() { return sortear ? valor : .99f; }
        @Override public int nextInt(int limite) { return Math.floorMod(indice,limite); }
    }

    private Cenarios() {}
}
