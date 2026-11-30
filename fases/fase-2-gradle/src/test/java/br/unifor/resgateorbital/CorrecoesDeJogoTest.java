package br.unifor.resgateorbital;

import br.unifor.resgateorbital.application.*;
import br.unifor.resgateorbital.domain.*;
import br.unifor.resgateorbital.infrastructure.RankingLocalJson;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/** Falhas de jogo encontradas na revisão: cada teste reproduz uma delas. */
class CorrecoesDeJogoTest {
    private static SessaoDeJogo aPe(Local local) {
        SessaoDeJogo sessao = Cenarios.nova(local, TipoMissao.RESGATE, Map.of());
        Cenarios.superficie(sessao);
        return sessao;
    }

    private static float acimaDoChao(SessaoDeJogo sessao) {
        Vetor3 p = sessao.visao().jogador().posicao();
        return p.y() - sessao.terreno().alturaEm(p.x(), p.z());
    }

    @ParameterizedTest
    @EnumSource(value = Local.class, names = {"BASE_ARES", "FOBOS", "DEIMOS"})
    void puloAlcancaAAlturaDaGravidadeDoLocal(Local local) {
        SessaoDeJogo s = aPe(local);
        float chao = s.visao().jogador().posicao().y();
        s.executar(new Acao.Pular());
        float topo = 0;
        for (int i = 0; i < 600; i++) {
            s.atualizar(.05f);
            topo = Math.max(topo, s.visao().jogador().posicao().y() - chao);
        }
        float esperado = local.velocidadeDePulo() * local.velocidadeDePulo() / (2 * local.gravidade());
        assertEquals(esperado, topo, .35f);
    }

    @Test
    void andarAcompanhaOTerreno() {
        for (float giro : new float[]{0, 90, 180, 270}) {
            SessaoDeJogo s = aPe(Local.OLYMPUS_MONS);
            s.executar(new Acao.Girar(giro));
            s.executar(new Acao.Mover(1, 0));
            for (int i = 0; i < 80; i++) {
                s.atualizar(.05f);
                assertEquals(0, acimaDoChao(s), .05f, "giro " + giro);
            }
        }
    }

    @Test
    void orientacaoPositivaEAntiHoraria() {
        SessaoDeJogo s = aPe(Local.BASE_ARES);
        float x = s.visao().jogador().posicao().x();
        s.executar(new Acao.Girar(90));
        s.executar(new Acao.Mover(1, 0));
        s.atualizar(1);
        assertTrue(s.visao().jogador().posicao().x() - x < -1);
    }

    @Test
    void podeSairDeNovoDepoisDeVoltarParaANave() {
        SessaoDeJogo s = aPe(Local.BASE_ARES);
        s.executar(new Acao.AlternarNave());
        assertEquals(EstadoJogador.NA_NAVE, s.visao().jogador().estado());
        s.executar(new Acao.AlternarNave());
        assertEquals(EstadoJogador.A_PE, s.visao().jogador().estado());
    }

    @Test
    void entrarNaNaveNaoDaOxigenioInstantaneo() {
        SessaoDeJogo s = aPe(Local.BASE_ARES);
        s.atualizar(8);
        float antes = s.visao().jogador().oxigenio();
        s.executar(new Acao.AlternarNave());
        assertEquals(antes, s.visao().jogador().oxigenio(), .001f);
    }

    @Test
    void naveSobeAOitoMetrosPorSegundoENaoAtravessaOChao() {
        SessaoDeJogo s = Cenarios.nova(Local.DEIMOS, TipoMissao.RESGATE, Map.of());
        s.executar(new Acao.DecolarOuPousar());
        float y = s.visao().nave().posicao().y();
        s.executar(new Acao.Mover(1, 0));
        s.atualizar(2);
        assertEquals(16, s.visao().nave().posicao().y() - y, 1.5f);
        s.executar(new Acao.Mover(-1, 0));
        s.atualizar(10);
        Vetor3 p = s.visao().nave().posicao();
        assertTrue(p.y() - s.terreno().alturaEm(p.x(), p.z()) >= 2.9f);
        s.executar(new Acao.Mover(1, 0));
        s.atualizar(30);
        assertTrue(s.visao().nave().posicao().y() <= 120.01f);
    }

    @Test
    void asteroideAtingeANaveMesmoDepoisDeSubir() {
        SessaoDeJogo s = Cenarios.nova(Local.BASE_ARES, TipoMissao.RESGATE, Map.of());
        s.executar(new Acao.DecolarOuPousar());
        s.executar(new Acao.Mover(1, 0));
        s.atualizar(5);
        s.executar(new Acao.Mover(0, 0));
        s.executar(new Acao.Impulso(1));
        Cenarios.ateEtapa(s, EtapaDaMissao.ATERRISSAGEM);
        assertTrue(s.visao().nave().casco() < s.visao().nave().cascoMaximo());
    }

    @Test
    void ataqueAtingeTodosOsAliensAoAlcance() {
        SessaoDeJogo s = SessaoDeJogo.nova(Cenarios.oferta(Local.BASE_ARES, TipoMissao.RESGATE), Dificuldade.DIFICIL,
                Map.of(), 42, false);
        Cenarios.superficie(s);
        for (int i = 0; i < 2000 && aoAlcance(s).size() < 2; i++) s.atualizar(.05f);
        List<AlienVisao> perto = aoAlcance(s);
        assertTrue(perto.size() >= 2, "o cenário precisa de dois aliens ao alcance");
        s.executar(new Acao.Atacar());
        for (AlienVisao antes : perto) {
            AlienVisao depois = s.visao().aliens().stream().filter(a -> a.id() == antes.id()).findFirst().orElseThrow();
            assertEquals(antes.vida() - 15, depois.vida(), "alien " + antes.id());
        }
    }

    private static List<AlienVisao> aoAlcance(SessaoDeJogo s) {
        Vetor3 eu = s.visao().jogador().posicao();
        return s.visao().aliens().stream().filter(a -> a.vivo() && a.posicao().distancia(eu) <= 2.5f)
                .collect(Collectors.toList());
    }

    @Test
    void missaoEmDeimosSempreTemCientista() {
        for (TipoMissao tipo : TipoMissao.values()) {
            SessaoDeJogo s = Cenarios.nova(Local.DEIMOS, tipo, Map.of());
            assertTrue(s.visao().passageiros().stream().anyMatch(p -> p.tipo() == TipoPassageiro.CIENTISTA),
                    tipo.name());
        }
    }

    @Test
    void rankingCorrompidoDevolveListaVazia(@TempDir Path pasta) throws IOException {
        Path arquivo = pasta.resolve("ranking.json");
        Files.write(arquivo, "[ {\"jogador\": 3} ]".getBytes(StandardCharsets.UTF_8));
        assertTrue(new RankingLocalJson(arquivo.toFile()).top(5).isEmpty());
    }
}
