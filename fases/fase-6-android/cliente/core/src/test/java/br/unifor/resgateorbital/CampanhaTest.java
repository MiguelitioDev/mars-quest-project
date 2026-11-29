package br.unifor.resgateorbital;

import br.unifor.resgateorbital.application.*;
import br.unifor.resgateorbital.domain.*;
import br.unifor.resgateorbital.infrastructure.ProgressoLocalJson;
import java.nio.file.Path;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class CampanhaTest {
    @TempDir Path pasta;
    private Campanha nova() { return new Campanha(new ProgressoLocalJson(pasta.resolve("progresso.json").toFile())); }
    private ResultadoDaMissao vitoria(int creditos) { return new ResultadoDaMissao(StatusPartida.VITORIA,200,creditos,3,30); }

    @Test void campanhaComecaComCemCreditosEOfertasDeterministicas() {
        var c=nova();
        assertEquals(100,c.progresso().creditos());
        assertEquals(3,c.ofertas().size());
        assertEquals(c.ofertas(),c.ofertas());
        assertEquals(StatusCampanha.EM_ANDAMENTO,c.status());
    }

    @Test void compraRespeitaCreditoENivelMaximo() {
        var c=nova(); assertFalse(c.comprar(Melhoria.TANQUE));
        c.concluir(c.ofertas().get(0),vitoria(1000));
        assertTrue(c.comprar(Melhoria.TANQUE)); assertEquals(950,c.progresso().creditos());
        assertTrue(c.comprar(Melhoria.TANQUE)); assertEquals(650,c.progresso().creditos());
        assertFalse(c.comprar(Melhoria.TANQUE)); assertEquals(2,c.progresso().melhorias().get(Melhoria.TANQUE));
        assertThrows(UnsupportedOperationException.class,()->c.progresso().melhorias().clear());
    }

    @Test void vitoriaExigeOitoLocais() {
        var c=nova();
        for(int i=0;i<Local.values().length;i++) c.concluir(c.ofertas().get(0),vitoria(100));
        assertEquals(StatusCampanha.VITORIA,c.status());
        assertEquals(Set.of(Local.values()),c.progresso().locaisConcluidos());
        assertTrue(c.ofertas().isEmpty());
    }

    @Test void tresFracassosEncerramEReinicioLimpaProgresso() {
        var c=nova();
        for(int i=0;i<3;i++) c.concluir(c.ofertas().get(0),new ResultadoDaMissao(StatusPartida.DERROTA,0,0,0,10));
        assertEquals(StatusCampanha.DERROTA,c.status()); assertEquals(100,c.progresso().creditos());
        c.reiniciar();
        assertEquals(StatusCampanha.EM_ANDAMENTO,c.status());
        assertEquals(0,c.progresso().missoesFracassadas());
        assertTrue(c.progresso().locaisConcluidos().isEmpty());
    }

    @Test void progressoSobreviveANovaInstanciaDeCampanha() {
        var c=nova(); c.concluir(c.ofertas().get(0),vitoria(255)); c.comprar(Melhoria.CASCO);
        assertEquals(c.progresso(),nova().progresso());
    }
}
