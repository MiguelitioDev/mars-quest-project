package br.unifor.resgateorbital;

import br.unifor.resgateorbital.application.*;
import br.unifor.resgateorbital.domain.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import static org.junit.jupiter.api.Assertions.*;

class AliensTest {
    @ParameterizedTest @EnumSource(Dificuldade.class)
    void quantidadeDependeDaDificuldade(Dificuldade dificuldade) {
        int quantidade=switch(dificuldade){case FACIL->3;case NORMAL->5;case DIFICIL->8;};
        var s=SessaoDeJogo.nova(Cenarios.oferta(Local.BASE_ARES,TipoMissao.RESGATE),dificuldade,Map.of(),42,false);
        assertEquals(quantidade,s.visao().aliens().size());
        assertTrue(s.visao().aliens().stream().allMatch(a->a.vida()==30));
    }

    @Test void estacaoNaoPossuiAliens() {
        assertTrue(Cenarios.nova(Local.ESTACAO_ORBITAL,TipoMissao.RESGATE,Map.of()).visao().aliens().isEmpty());
    }

    @Test void contatoEAtaqueRespeitamRecargas() {
        var random=new Random(){@Override public float nextFloat(){return .5f;}};
        var s=new SessaoDeJogo(Cenarios.oferta(Local.BASE_ARES,TipoMissao.RESGATE),Dificuldade.FACIL,Map.of(),42,random);
        Cenarios.superficie(s);
        s.atualizar(.05f);
        assertEquals(90,s.visao().jogador().vida());
        s.executar(new Acao.Atacar()); s.executar(new Acao.Atacar());
        assertEquals(15,s.visao().aliens().get(0).vida());
        s.atualizar(.65f); s.executar(new Acao.Atacar());
        assertFalse(s.visao().aliens().get(0).vivo());
        assertTrue(s.visao().aliens().stream().noneMatch(a->a.vivo()),"o golpe atinge todos ao alcance");
        assertEquals(30,s.visao().pontuacao());
        assertEquals(90,s.visao().jogador().vida());
    }
}
