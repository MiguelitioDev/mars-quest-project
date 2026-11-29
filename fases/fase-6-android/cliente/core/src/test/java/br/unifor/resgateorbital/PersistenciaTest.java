package br.unifor.resgateorbital;

import br.unifor.resgateorbital.application.*;
import br.unifor.resgateorbital.domain.*;
import br.unifor.resgateorbital.infrastructure.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class PersistenciaTest {
    @TempDir Path pasta;

    @Test void progressoVaiEVemSemPerdaDeDados() {
        var arquivo=pasta.resolve("dados/subpasta/progresso.json").toFile();
        var repo=new ProgressoLocalJson(arquivo);
        assertEquals(100,repo.carregar().creditos());
        var progresso=new ProgressoDaCampanha(456,Map.of(Melhoria.TANQUE,2,Melhoria.AQUECEDOR,1),Set.of(Local.BASE_ARES,Local.FOBOS),1);
        repo.salvar(progresso);
        assertEquals(progresso,new ProgressoLocalJson(arquivo).carregar());
    }

    @Test void arquivoInvalidoNaoEhSobrescritoSilenciosamente() throws Exception {
        var arquivo=pasta.resolve("progresso.json"); Files.writeString(arquivo,"{invalido}");
        var repo=new ProgressoLocalJson(arquivo.toFile());
        assertThrows(IllegalStateException.class,repo::carregar);
        assertEquals("{invalido}",Files.readString(arquivo));
    }

    @Test void rankingOrdenaLimitaEPreservaTextoComEscape() {
        var arquivo=pasta.resolve("ranking.json").toFile();
        var ranking=new RankingLocalJson(arquivo);
        assertTrue(ranking.top(10).isEmpty());
        String nome="Lucas \"Bandeira\"\nTeste";
        ranking.registrar(new EntradaRanking("Outro",50,Dificuldade.FACIL,Local.BASE_ARES,TipoMissao.RESGATE,Instant.EPOCH));
        var melhor=new EntradaRanking(nome,250,Dificuldade.NORMAL,Local.FOBOS,TipoMissao.EVACUACAO,Instant.EPOCH.plusSeconds(1));
        ranking.registrar(melhor);
        assertEquals(List.of(melhor),new RankingLocalJson(arquivo).top(1));
        assertEquals(2,ranking.top(10).size());
        assertTrue(ranking.top(0).isEmpty());
    }

    @Test void snapshotsCopiamColecoesNaConstrucao() {
        var mapa=new EnumMap<Melhoria,Integer>(Melhoria.class); mapa.put(Melhoria.TANQUE,1);
        var locais=EnumSet.of(Local.BASE_ARES);
        var progresso=new ProgressoDaCampanha(100,mapa,locais,0); mapa.clear(); locais.clear();
        assertEquals(1,progresso.melhorias().size()); assertEquals(Set.of(Local.BASE_ARES),progresso.locaisConcluidos());
    }
}
