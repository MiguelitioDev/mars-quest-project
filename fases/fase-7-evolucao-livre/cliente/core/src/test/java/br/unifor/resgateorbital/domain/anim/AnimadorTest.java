package br.unifor.resgateorbital.domain.anim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifor.resgateorbital.domain.geo.Vetor3;

import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

class AnimadorTest {
    private static final double DT = 1.0 / 60;

    private final Esqueleto esqueleto = Esqueleto.padrao();
    final Animador animador = criar(esqueleto);
    final Animador.Movimento movimento = new Animador.Movimento();

    /** Os testes de comportamento valem tambem para o animador que toca os clipes. */
    Animador criar(Esqueleto e) {
        return new Animador(e, 0);
    }

    int rodar(double segundos, Consumer<Postura> aCadaQuadro) {
        int passos = 0;
        for (int i = 0; i < Math.round(segundos / DT); i++) {
            if (animador.animar(DT, movimento)) {
                passos++;
            }
            aCadaQuadro.accept(animador.postura());
        }
        return passos;
    }

    int rodar(double segundos) {
        return rodar(segundos, p -> { });
    }

    private double solaMaisBaixa(Postura p) {
        double menor = Double.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            menor = Math.min(menor, p.sola(i).y);
        }
        return menor;
    }

    /** Dobra do joelho em relacao ao repouso; negativa quando a canela vai para tras. */
    private double joelho(Postura p, Osso coxa, Osso canela, Osso pe) {
        return dobra(p.giro(Osso.QUADRIL).inverso(), p.junta(coxa), p.junta(canela), p.junta(pe))
                - dobra(new br.unifor.resgateorbital.domain.geo.Giro(), esqueleto.junta(coxa),
                        esqueleto.junta(canela), esqueleto.junta(pe));
    }

    private double dobra(br.unifor.resgateorbital.domain.geo.Giro paraOQuadril, Vetor3 a, Vetor3 b, Vetor3 c) {
        Vetor3 u = paraOQuadril.girar(b.copia().subtrair(a));
        Vetor3 v = paraOQuadril.girar(c.copia().subtrair(b));
        u.x = 0;
        v.x = 0;
        return Math.atan2(u.copia().vetorial(v).x, u.ponto(v));
    }

    @Test
    void parado_osDoisPesFicamNoChaoENadaAtravessa() {
        rodar(3, p -> {
            assertEquals(0, solaMaisBaixa(p), 0.005);
            assertTrue(p.junta(Osso.CABECA).y > 1.2);
        });
    }

    @Test
    void andando_sempreHaUmPeNoChao() {
        movimento.rapidez = 2.6;
        rodar(1);
        rodar(4, p -> assertEquals(0, solaMaisBaixa(p), 0.01));
    }

    @Test
    void correndo_nuncaAfundaNoChaoETemFaseNoAr() {
        movimento.rapidez = 10;
        rodar(1);
        double[] alto = {0};
        rodar(4, p -> {
            assertTrue(solaMaisBaixa(p) > -0.005, "pe abaixo do chao");
            alto[0] = Math.max(alto[0], solaMaisBaixa(p));
        });
        assertTrue(alto[0] > 0.02 && alto[0] < 0.25, "fase no ar: " + alto[0]);
    }

    @Test
    void andando_asPernasSeAlternam() {
        movimento.rapidez = 5.2;
        rodar(1);
        double[] vantagem = {0, 0};
        rodar(4, p -> {
            // Negativo em z e a frente: quanto o pe esquerdo esta adiante do direito.
            double diferenca = p.junta(Osso.PE_D).z - p.junta(Osso.PE_E).z;
            vantagem[0] = Math.max(vantagem[0], diferenca);
            vantagem[1] = Math.min(vantagem[1], diferenca);
            assertTrue(Math.abs(diferenca) < 1.3, "passada impossivel: " + diferenca);
        });
        assertTrue(vantagem[0] > 0.35, "o esquerdo nunca vai a frente: " + vantagem[0]);
        assertTrue(vantagem[1] < -0.35, "o direito nunca vai a frente: " + vantagem[1]);
    }

    @Test
    void passos_acompanhamAVelocidadeESomemParadoOuNoAr() {
        assertEquals(0, rodar(3));
        movimento.rapidez = 5.2;
        int andando = rodar(5);
        assertTrue(andando >= 12 && andando <= 22, "passos: " + andando);
        movimento.noAr = true;
        rodar(0.5);
        assertEquals(0, rodar(3));
    }

    /** O numero da passada escolhe o arquivo de som: negativo pede um arquivo que nao existe. */
    @Test
    void passada_nuncaFicaNegativaNemSoaAntesDoPeTocarOChao() {
        movimento.rapidez = 5.2;
        int primeiro = -1;
        for (int i = 0; i < 240; i++) {
            if (animador.animar(DT, movimento)) {
                assertTrue(animador.passada() >= 0, "passada " + animador.passada());
                primeiro = primeiro < 0 ? i : primeiro;
            }
        }
        // O calcanhar so encosta depois de um quarto de ciclo, nao no instante em que se comeca a andar.
        assertTrue(primeiro >= 6, "som no quadro " + primeiro);
    }

    @Test
    void joelho_nuncaDobraParaFrenteEmNenhumEstado() {
        Runnable[] estados = {
                () -> movimento.rapidez = 0, () -> movimento.rapidez = 2.5, () -> movimento.rapidez = 10,
                () -> {
                    movimento.noAr = true;
                    movimento.subida = 4;
                },
                () -> movimento.jato = true,
                () -> {
                    movimento.jato = false;
                    movimento.subida = -9;
                },
                () -> {
                    movimento.noAr = false;
                    movimento.subida = 0;
                },
                () -> movimento.manco = true};
        double[] maior = {-9};
        double[] menor = {9};
        for (Runnable estado : estados) {
            estado.run();
            rodar(1.5, p -> {
                for (double k : new double[] {joelho(p, Osso.COXA_E, Osso.CANELA_E, Osso.PE_E),
                        joelho(p, Osso.COXA_D, Osso.CANELA_D, Osso.PE_D)}) {
                    maior[0] = Math.max(maior[0], k);
                    menor[0] = Math.min(menor[0], k);
                }
            });
        }
        assertTrue(maior[0] < joelhoMaisEsticado(esqueleto) + 0.03, "joelho para frente: " + maior[0]);
        assertTrue(menor[0] < -1.0, "joelho quase nao dobra: " + menor[0]);
    }

    /**
     * Ate onde o joelho pode ir para a frente, em relacao ao repouso. As regras partem do repouso (que ja e um pouco
     * dobrado) e so dobram mais.
     */
    double joelhoMaisEsticado(Esqueleto e) {
        return 0;
    }

    @Test
    void trocasDeEstado_naoDaoSaltos() {
        Vetor3[] antes = new Vetor3[Osso.values().length];
        Consumer<Postura> conferir = p -> {
            for (Osso o : Osso.values()) {
                Vetor3 agora = p.junta(o);
                if (antes[o.ordinal()] != null) {
                    double salto = agora.distancia(antes[o.ordinal()]);
                    // Correndo a 10 m/s, o pe vai e volta quase na velocidade do corpo (0,17 m por quadro).
                    double limite = o == Osso.PE_E || o == Osso.PE_D ? 0.2 : 0.16;
                    assertTrue(salto < limite, o + " saltou " + salto);
                }
                antes[o.ordinal()] = agora.copia();
            }
        };
        rodar(0.5, conferir);
        movimento.rapidez = 10;
        rodar(0.7, conferir);
        movimento.noAr = true;
        movimento.jato = true;
        movimento.subida = 5;
        rodar(0.7, conferir);
        movimento.jato = false;
        movimento.subida = -9;
        rodar(0.7, conferir);
        movimento.noAr = false;
        movimento.subida = 0;
        rodar(0.7, conferir);
        movimento.rapidez = 0;
        movimento.acenando = true;
        rodar(0.7, conferir);
        movimento.acenando = false;
        for (double t = 0.9; t > 0; t -= DT) {
            movimento.tombo = t;
            animador.animar(DT, movimento);
            conferir.accept(animador.postura());
        }
        movimento.tombo = 0;
        rodar(0.7, conferir);
    }

    @Test
    void pouso_agachaERecupera() {
        rodar(1);
        double emPe = animador.postura().junta(Osso.QUADRIL).y;
        movimento.noAr = true;
        movimento.subida = -9;
        rodar(1);
        movimento.noAr = false;
        movimento.subida = 0;
        double[] baixo = {9};
        rodar(0.4, p -> baixo[0] = Math.min(baixo[0], p.junta(Osso.QUADRIL).y));
        assertTrue(baixo[0] < emPe - 0.08, "agachou pouco: " + (emPe - baixo[0]));
        rodar(1.5);
        assertEquals(emPe, animador.postura().junta(Osso.QUADRIL).y, 0.03);
    }

    @Test
    void jato_abreOsBracosEDeixaAsPernasSoltas() {
        rodar(1);
        double parado = animador.postura().junta(Osso.MAO_D).x - animador.postura().junta(Osso.MAO_E).x;
        movimento.noAr = true;
        movimento.jato = true;
        movimento.subida = 4;
        rodar(1);
        Postura p = animador.postura();
        assertTrue(p.junta(Osso.MAO_D).x - p.junta(Osso.MAO_E).x > parado + 0.2);
        assertTrue(joelho(p, Osso.COXA_E, Osso.CANELA_E, Osso.PE_E) < -0.15);
    }

    @Test
    void acenando_aMaoDireitaSobeAcimaDoPescoco() {
        movimento.acenando = true;
        rodar(1.5);
        Postura p = animador.postura();
        assertTrue(p.junta(Osso.MAO_D).y > p.junta(Osso.CABECA).y);
        assertTrue(p.junta(Osso.MAO_E).y < p.junta(Osso.CABECA).y - 0.3);
    }

    @Test
    void tombo_cabecaDesceSemAtravessarOChaoEDepoisLevanta() {
        rodar(0.5);
        double[] cabeca = {9};
        for (double t = 0.9; t > 0; t -= DT) {
            movimento.tombo = t;
            animador.animar(DT, movimento);
            Postura p = animador.postura();
            cabeca[0] = Math.min(cabeca[0], p.junta(Osso.CABECA).y);
            for (Osso o : Osso.values()) {
                assertTrue(p.junta(o).y > -0.01, o + " abaixo do chao");
            }
        }
        movimento.tombo = 0;
        rodar(1);
        assertTrue(cabeca[0] < 0.9, "nao caiu: " + cabeca[0]);
        assertTrue(animador.postura().junta(Osso.CABECA).y > 1.2);
    }

    @Test
    void bocaisDoJato_ficamAtrasDasCostas() {
        rodar(0.5);
        for (int lado = 0; lado < 2; lado++) {
            Vetor3 b = animador.postura().bocal(lado);
            assertTrue(b.z > 0.18, "bocal atras: " + b.z);
            assertTrue(b.y > 0.5 && b.y < 0.9);
        }
        assertTrue(animador.postura().bocal(0).x < animador.postura().bocal(1).x);
    }

    @Test
    void quadrosEstranhos_naoQuebramAPostura() {
        movimento.rapidez = 4;
        animador.animar(0, movimento);
        animador.animar(2.5, movimento);
        movimento.rapidez = 400;
        animador.animar(DT, movimento);
        for (Osso o : Osso.values()) {
            Vetor3 p = animador.postura().junta(o);
            assertTrue(Double.isFinite(p.x + p.y + p.z), o.name());
            assertTrue(p.tamanho() < 3, o.name());
        }
    }
}
