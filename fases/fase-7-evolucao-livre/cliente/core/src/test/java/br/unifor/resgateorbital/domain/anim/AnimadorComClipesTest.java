package br.unifor.resgateorbital.domain.anim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifor.resgateorbital.domain.geo.Vetor3;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Repete os testes do animador usando os movimentos gravados, e confere o que so existe com eles. */
class AnimadorComClipesTest extends AnimadorTest {
    private static Biblioteca biblioteca() {
        try (InputStream entrada = Files.newInputStream(Path.of("assets", "personagem", "clipes.bin"))) {
            return Biblioteca.ler(entrada);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    Animador criar(Esqueleto e) {
        return new Animador(e, 0, biblioteca());
    }

    /** Os movimentos gravados esticam a perna: o limite e ela ficar reta, e nao o repouso dobrado. */
    @Override
    double joelhoMaisEsticado(Esqueleto e) {
        Vetor3 coxa = e.junta(Osso.COXA_E);
        Vetor3 canela = e.junta(Osso.CANELA_E);
        Vetor3 pe = e.junta(Osso.PE_E);
        double u = Math.atan2(canela.z - coxa.z, coxa.y - canela.y);
        double v = Math.atan2(pe.z - canela.z, canela.y - pe.y);
        return Math.abs(v - u);
    }

    @Test
    void parado_asPernasFicamQuaseEsticadas() {
        rodar(2);
        // Quadril alto: de pe, e nao agachado.
        assertTrue(animador.postura().junta(Osso.QUADRIL).y > 0.725,
                "agachado: " + animador.postura().junta(Osso.QUADRIL).y);
    }

    @Test
    void correndo_oTroncoNaoDeitaDemais() {
        movimento.rapidez = 10;
        rodar(1.5);
        rodar(1, p -> assertTrue(p.junta(Osso.CABECA).z > -0.28, "cabeca muito a frente: " + p.junta(Osso.CABECA).z));
    }

    @Test
    void biblioteca_trazOsMovimentosQueOJogoUsa() {
        Biblioteca b = biblioteca();
        for (String nome : new String[] {"parado", "andar", "trotar", "correr", "no_ar", "pousar", "usar",
            "consertar"}) {
            assertTrue(b.clipe(nome).duracao() > 0.4, nome);
        }
    }

    @Test
    void movimentoGravado_mudaAPosturaAoLongoDoTempo() {
        rodar(1);
        Vetor3 antes = animador.postura().junta(Osso.MAO_E).copia();
        double maior = 0;
        for (int i = 0; i < 150; i++) {
            rodar(1 / 60.0);
            maior = Math.max(maior, animador.postura().junta(Osso.MAO_E).distancia(antes));
        }
        assertTrue(maior > 0.01, "parado como estatua: " + maior);
    }

    @Test
    void parado_asMaosFicamAbaixoDoOmbroEForaDoCorpo() {
        rodar(2);
        Postura p = animador.postura();
        for (Osso mao : new Osso[] {Osso.MAO_E, Osso.MAO_D}) {
            assertTrue(p.junta(mao).y < 1.0, mao + " alta: " + p.junta(mao).y);
            assertTrue(Math.abs(p.junta(mao).x) > 0.25, mao + " dentro do corpo: " + p.junta(mao).x);
        }
        assertTrue(p.junta(Osso.MAO_E).x < 0 && p.junta(Osso.MAO_D).x > 0, "maos cruzadas");
    }

    @Test
    void consertando_ajoelhaSemAtravessarOChao() {
        rodar(1);
        double emPe = animador.postura().junta(Osso.QUADRIL).y;
        movimento.usando = true;
        movimento.consertando = true;
        rodar(2);
        Postura p = animador.postura();
        assertTrue(p.junta(Osso.QUADRIL).y < emPe - 0.2, "nao se abaixou: " + p.junta(Osso.QUADRIL).y);
        for (Osso o : Osso.values()) {
            assertTrue(p.junta(o).y > 0.03, o + " no chao: " + p.junta(o).y);
        }
        movimento.usando = false;
        movimento.consertando = false;
        rodar(1.5);
        assertEquals(emPe, animador.postura().junta(Osso.QUADRIL).y, 0.04);
    }
}
