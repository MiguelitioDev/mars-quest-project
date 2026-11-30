package br.unifor.resgateorbital;

import br.unifor.resgateorbital.application.*;
import br.unifor.resgateorbital.domain.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MovimentoEGravidadeTest {
    @Test void comandoSoMoveQuandoOTempoAvanca() {
        var s=Cenarios.nova(); Cenarios.superficie(s);
        var antes=s.visao().jogador().posicao();
        s.executar(new Acao.Mover(1,0));
        assertEquals(antes,s.visao().jogador().posicao());
        s.atualizar(.25f);
        assertTrue(s.visao().jogador().posicao().z()<antes.z());
        assertTrue(s.visao().jogador().velocidade().comprimento()<=5.001f);
    }

    @Test void corridaAumentaVelocidadeEDiagonalNaoUltrapassaLimite() {
        var s=Cenarios.nova(); Cenarios.superficie(s);
        s.executar(new Acao.Correr(true)); s.executar(new Acao.Mover(1,1)); s.atualizar(.5f);
        float velocidade=s.visao().jogador().velocidade().comprimento();
        assertTrue(velocidade>5 && velocidade<=8.001f);
        s.executar(new Acao.Mover(0,0)); s.atualizar(.5f);
        assertEquals(0,s.visao().jogador().velocidade().comprimento(),.001f);
    }

    @Test void puloTemImpulsoERetornaAoTerreno() {
        var s=Cenarios.nova(); Cenarios.superficie(s);
        float chao=s.visao().jogador().posicao().y();
        s.executar(new Acao.Pular()); s.atualizar(.05f);
        assertTrue(s.visao().jogador().posicao().y()>chao);
        s.atualizar(3);
        var p=s.visao().jogador().posicao();
        assertEquals(s.terreno().alturaEm(p.x(),p.z()),p.y(),.01f);
    }

    @Test void girarMudaDirecaoSemSairDaFaixa() {
        var s=Cenarios.nova(); Cenarios.superficie(s);
        s.executar(new Acao.Girar(450));
        assertEquals(90,s.visao().jogador().orientacaoGraus());
        s.executar(new Acao.Mover(1,0)); s.atualizar(.3f);
        assertTrue(s.visao().jogador().posicao().x()<0,"90 graus anti-horário aponta para -X");
    }
}
