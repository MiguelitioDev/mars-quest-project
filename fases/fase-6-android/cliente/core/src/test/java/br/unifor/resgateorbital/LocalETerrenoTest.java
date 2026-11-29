package br.unifor.resgateorbital;

import br.unifor.resgateorbital.domain.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import static org.junit.jupiter.api.Assertions.*;

class LocalETerrenoTest {
    @ParameterizedTest @EnumSource(Local.class)
    void terrenoEhDeterministicoELimitado(Local local) {
        var a=new TerrenoPorSemente(42,local);
        var b=new TerrenoPorSemente(42,local);
        float[] maximos={5,18,14,6,4,8,6,0};
        assertEquals(200,a.tamanho());
        for(int x=-100;x<=100;x+=10) for(int z=-100;z<=100;z+=10) {
            assertEquals(a.alturaEm(x,z),b.alturaEm(x,z));
            assertTrue(a.alturaEm(x,z)>=0 && a.alturaEm(x,z)<=maximos[local.ordinal()]);
        }
    }

    @Test void sementeMudaRelevoEEstacaoEhPlana() {
        assertNotEquals(new TerrenoPorSemente(1,Local.BASE_ARES).alturaEm(0,0),
                new TerrenoPorSemente(2,Local.BASE_ARES).alturaEm(0,0));
        assertEquals(0,new TerrenoPorSemente(42,Local.ESTACAO_ORBITAL).alturaEm(87,-33));
    }

    @Test void parametrosFisicosELuasExigemAncoragem() {
        float[] gravidades={3.7f,3.7f,3.7f,3.7f,3.7f,1,.7f,.5f};
        float[] distancias={300,600,600,700,600,900,1500,750};
        for(Local local:Local.values()) {
            assertEquals(gravidades[local.ordinal()],local.gravidade());
            assertEquals(distancias[local.ordinal()],local.distanciaDeViagem());
            assertEquals(local.tipo()!=TipoDeLocal.REGIAO_MARTE,local.exigeAncoragem());
            assertEquals(local.tipo()==TipoDeLocal.REGIAO_MARTE,local.oxigenioIlimitadoDosResgatados());
            assertFalse(local.nomeExibicao().isBlank());
        }
    }

    @Test void vetoresNaoAlteramOrigem() {
        var v=new Vetor3(3,0,4);
        assertEquals(5,v.comprimento());
        assertEquals(new Vetor3(6,0,8),v.vezes(2));
        assertEquals(Vetor3.ZERO,v.menos(v));
        assertEquals(new Vetor3(3,0,4),Vetor3.ZERO.mais(v));
    }
}
