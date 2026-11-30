package br.unifor.resgateorbital.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.historia.Historia;
import br.unifor.resgateorbital.gdx.render.Ciborgue;

import com.badlogic.gdx.files.FileHandle;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class AnimacaoTest {
    private static Historia historia;

    @BeforeAll
    static void ler() {
        historia = LeitorDeHistoria.ler(new FileHandle(new File("assets/historia.json")));
    }

    @Test
    void deveTerUmPlanoParaCadaCartaoDaHistoria() {
        assertEquals(7, CenasDaHistoria.abertura(historia).planos().size());
        assertEquals(7, historia.prologo().size());
        for (Historia.Opcao o : historia.escolha().opcoes()) {
            Animacao fim = CenasDaHistoria.fim(historia, o.id());
            assertEquals("Final: " + o.rotulo(), fim.acima);
            assertEquals(3, fim.planos().size());
            assertEquals(3, historia.finais().get(o.id()).size());
        }
    }

    @Test
    void deveMostrarEncenacoesDiferentesQuandoAEscolhaMuda() {
        Animacao descansar = CenasDaHistoria.fim(historia, "descansar");
        Animacao plantar = CenasDaHistoria.fim(historia, "plantar");
        assertEquals(Animacao.APAGADO, descansar.plano().atores.get(0).cor(60));
        assertEquals(Animacao.AZUL, plantar.plano().atores.get(0).cor(60));
    }

    @Test
    void deveDeixarOsOlhosVerdesQuandoOVirusSeEspalha() {
        Animacao abertura = CenasDaHistoria.abertura(historia);
        abertura.irAoPlano(4);
        for (Animacao.Ator a : abertura.plano().atores) {
            assertEquals(Animacao.AZUL, a.cor(0));
            assertEquals(Animacao.VERDE, a.cor(abertura.plano().duracao()));
        }
    }

    @Test
    void deveCompletarALegendaAntesDePassarDePlano() {
        Animacao a = CenasDaHistoria.abertura(historia);
        assertTrue(a.letras() < a.plano().legenda.length());
        assertTrue(a.avancar());
        assertEquals(0, a.indice());
        assertEquals(a.plano().legenda.length(), a.letras());
        assertTrue(a.avancar());
        assertEquals(1, a.indice());
        assertEquals(0, a.tempo(), 1e-9);
    }

    @Test
    void devePassarSozinhaPorTodosOsPlanosAteTerminar() {
        Animacao a = CenasDaHistoria.abertura(historia);
        double total = 0;
        while (a.passar(0.05)) {
            total += 0.05;
            assertTrue(total < 120, "a abertura nao terminou");
        }
        assertTrue(a.ultimo());
        assertTrue(total > 40 && total < 80, "duracao da abertura: " + total);
        assertFalse(a.avancar() && a.avancar());
    }

    @Test
    void deveDarTempoDeLerCadaLegenda() {
        for (Animacao a : new Animacao[] {CenasDaHistoria.abertura(historia),
                CenasDaHistoria.fim(historia, "descansar"), CenasDaHistoria.fim(historia, "plantar")}) {
            for (Animacao.Plano p : a.planos()) {
                assertTrue(p.duracao() >= p.legenda.length() / Animacao.LETRAS_POR_SEGUNDO + 3, p.titulo);
            }
        }
    }

    @Test
    void deveTerNoArquivoDosCiborguesTodosOsClipesUsados() throws IOException {
        for (String nome : new String[] {"george", "mike", "stan"}) {
            Ciborgue c;
            try (InputStream entrada = new FileInputStream("assets/ciborgues/" + nome + ".bin")) {
                c = Ciborgue.ler(entrada);
            }
            assertTrue(c.quantidadeDeOlhos() > 0, nome);
            Giro[] giros = new Giro[c.quantidadeDePecas()];
            Vetor3[] desvios = new Vetor3[c.quantidadeDePecas()];
            for (String clipe : new String[] {"Idle", "Walk", "Hello", "Pickup", "Death", "Punch", "Yes"}) {
                assertTrue(c.temClipe(clipe), nome + " sem " + clipe);
                c.pose(clipe, c.duracao(clipe) * 0.5, true, giros, desvios);
                for (Vetor3 olho : c.olhos(giros, desvios)) {
                    assertTrue(olho.y > 0 && olho.y < 3, nome + " " + clipe + " olho em " + olho.y);
                }
            }
        }
    }
}
