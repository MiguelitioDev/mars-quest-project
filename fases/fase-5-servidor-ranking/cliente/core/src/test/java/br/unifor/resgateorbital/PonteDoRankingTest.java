package br.unifor.resgateorbital;

import br.unifor.resgateorbital.application.EntradaRanking;
import br.unifor.resgateorbital.application.PonteDoRanking;
import br.unifor.resgateorbital.domain.Local;
import br.unifor.resgateorbital.domain.TipoMissao;
import br.unifor.resgateorbital.infrastructure.RankingLocalJson;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PonteDoRankingTest {
    @TempDir
    Path pasta;

    @Test
    void deveMapearOsOitoLocaisDaHistoriaParaOContrato() {
        EnumSet<Local> vistos = EnumSet.noneOf(Local.class);
        for (String id : List.of("ares", "hellas", "marineris", "olimpo", "polo", "fobos", "deimos", "estacao")) {
            vistos.add(PonteDoRanking.local(id));
        }
        assertEquals(EnumSet.allOf(Local.class), vistos);
        assertThrows(IllegalArgumentException.class, () -> PonteDoRanking.local("venus"));
    }

    @Test
    void deveMapearOsTresTiposDeMissao() {
        assertEquals(TipoMissao.TRANSPORTE, PonteDoRanking.tipo("Transporte"));
        assertEquals(TipoMissao.RESGATE, PonteDoRanking.tipo("Resgate"));
        assertEquals(TipoMissao.EVACUACAO, PonteDoRanking.tipo("Evacuação"));
    }

    @Test
    void deveNuncaGerarPontuacaoNegativa() {
        assertEquals(0, PonteDoRanking.pontuacao(0, 0, 500));
        assertEquals(60 + 80 - 12, PonteDoRanking.pontuacao(2, 80.9, 125));
    }

    @Test
    void deveRegistrarCapituloNoRankingLocal() {
        PonteDoRanking ponte = new PonteDoRanking(new RankingLocalJson(pasta.resolve("r.json").toFile()));
        EntradaRanking entrada = ponte.registrar("Miguel", "fobos", "Resgate", 1, 50, 100, Instant.EPOCH);
        assertEquals(List.of(entrada), ponte.top(5));
    }

    @Test
    void deveIgnorarArquivoDeRankingCorrompido() throws IOException {
        Path arquivo = pasta.resolve("ruim.json");
        Files.writeString(arquivo, "[{\"jogador\":1}]");
        assertTrue(new PonteDoRanking(new RankingLocalJson(arquivo.toFile())).top(5).isEmpty());
    }
}
