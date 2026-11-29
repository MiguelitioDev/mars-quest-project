package br.unifor.resgateorbital.domain.jogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifor.resgateorbital.domain.anim.Animador;
import br.unifor.resgateorbital.domain.anim.Esqueleto;
import br.unifor.resgateorbital.domain.anim.Osso;
import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.mundo.Local;
import br.unifor.resgateorbital.domain.mundo.Mapa;
import br.unifor.resgateorbital.domain.mundo.Volume;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

/** Defeitos vistos na gravacao de 28/11: cada teste guarda um que nao pode voltar. */
class DefeitosDaGravacaoTest {
    private static final double DT = 1 / 60.0;

    private Mapa mapa;
    private Caminhada caminhada;
    private Local base;
    private Andarilho astronauta;

    @BeforeEach
    void preparar() {
        mapa = new Mapa();
        caminhada = new Caminhada(mapa, null);
        base = mapa.local("ares");
        astronauta = new Andarilho();
        astronauta.posicao.set(base.ponto(0, 0, 0));
    }

    /** Doze triangulos de uma caixa entre dois cantos. */
    private static void caixa(List<float[]> t, double x0, double x1, double y0, double y1, double z0, double z1) {
        double[][] v = new double[8][];
        for (int i = 0; i < 8; i++) {
            v[i] = new double[] {(i & 1) == 0 ? x0 : x1, (i & 2) == 0 ? y0 : y1, (i & 4) == 0 ? z0 : z1};
        }
        int[][] faces = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
        for (int[] f : faces) {
            for (int[] tri : new int[][] {{f[0], f[1], f[2]}, {f[0], f[2], f[3]}}) {
                float[] saida = new float[9];
                for (int i = 0; i < 3; i++) {
                    for (int k = 0; k < 3; k++) {
                        saida[i * 3 + k] = (float) v[tri[i]][k];
                    }
                }
                t.add(saida);
            }
        }
    }

    private static Volume volume(List<float[]> t) {
        float[] v = new float[t.size() * 9];
        for (int i = 0; i < t.size(); i++) {
            System.arraycopy(t.get(i), 0, v, i * 9, 9);
        }
        return new Volume(v);
    }

    /** Um galpao com um tunel de 4 m ao longo de z; o teto tem um buraco entre z = -1 e 1. */
    private Giro galpao(Vetor3 onde) {
        List<float[]> t = new ArrayList<>();
        caixa(t, -6, -2, 0, 4, -5, 5);
        caixa(t, 2, 6, 0, 4, -5, 5);
        caixa(t, -2, 2, 3, 4, -5, -1);
        caixa(t, -2, 2, 3, 4, 1, 5);
        Giro g = base.orientacao(onde, 0);
        mapa.adicionarSolido(onde, g, 6, 5, 4, volume(t));
        return g;
    }

    private Vetor3 noGalpao(Giro g, Vetor3 onde, double x, double y, double z) {
        return g.girar(new Vetor3(x, y, z)).somar(onde);
    }

    private Vetor3 relativoAoGalpao(Giro g, Vetor3 onde) {
        return g.inverso().girar(astronauta.posicao.copia().subtrair(onde));
    }

    private void andar(Vetor3 desejo, double segundos, boolean jato) {
        for (int i = 0; i < segundos / DT; i++) {
            caminhada.mover(astronauta, DT, desejo, jato);
        }
    }

    @Test
    void daParaAtravessarAPassagemDeUmaConstrucao() {
        Vetor3 onde = base.ponto(0, 20, 0);
        Giro g = galpao(onde);
        astronauta.posicao.set(noGalpao(g, onde, 0, 0, 8));
        mapa.marte().colocar(astronauta.posicao, 0);
        Vetor3 frente = g.girar(new Vetor3(0, 0, -1));
        andar(frente.escalar(5), 3.4, false);
        Vetor3 fim = relativoAoGalpao(g, onde);
        assertTrue(fim.z < -6, "parou na entrada, z = " + fim.z);
        assertTrue(Math.abs(fim.x) < 1.6, "saiu do tunel, x = " + fim.x);
        assertTrue(mapa.marte().altura(astronauta.posicao) < 0.6, "subiu no teto");
    }

    @Test
    void asParedesContinuamSolidas() {
        Vetor3 onde = base.ponto(0, 20, 0);
        Giro g = galpao(onde);
        astronauta.posicao.set(noGalpao(g, onde, 4, 0, 8));
        mapa.marte().colocar(astronauta.posicao, 0);
        andar(g.girar(new Vetor3(0, 0, -5)), 3, false);
        assertTrue(relativoAoGalpao(g, onde).z > 4.9, "atravessou a parede, z = " + relativoAoGalpao(g, onde).z);
    }

    @Test
    void dentroDaPassagemOJatoNaoAtravessaOTeto() {
        Vetor3 onde = base.ponto(0, 20, 0);
        Giro g = galpao(onde);
        astronauta.posicao.set(noGalpao(g, onde, 0, 0, 3));
        mapa.marte().colocar(astronauta.posicao, 0);
        for (int i = 0; i < 3 / DT; i++) {
            caminhada.mover(astronauta, DT, new Vetor3(), true);
            double y = relativoAoGalpao(g, onde).y;
            assertTrue(y + 1.8 < 3.35, "a cabeca passou do teto: pes em " + y);
        }
    }

    @Test
    void sobreOVaoDoTetoNaoExisteChaoNoAr() {
        Vetor3 onde = base.ponto(0, 20, 0);
        Giro g = galpao(onde);
        astronauta.posicao.set(noGalpao(g, onde, 0, 6, 0));
        astronauta.noChao = false;
        andar(new Vetor3(), 4, false);
        assertTrue(mapa.marte().altura(astronauta.posicao) < 0.6,
                "ficou parado no ar a " + mapa.marte().altura(astronauta.posicao) + " m");
    }

    @Test
    void emCimaDoTetoOAstronautaFicaDePeERecarregaOJato() {
        Vetor3 onde = base.ponto(0, 20, 0);
        Giro g = galpao(onde);
        astronauta.posicao.set(noGalpao(g, onde, -4, 6, 0));
        astronauta.noChao = false;
        astronauta.jato = 0.2;
        andar(new Vetor3(), 3, false);
        assertTrue(astronauta.noChao);
        assertEquals(4, relativoAoGalpao(g, onde).y, 0.3);
        assertTrue(astronauta.jato > 0.6, "jato nao recarregou: " + astronauta.jato);
    }

    @Test
    void emCimaDaNaveOAstronautaFicaDePeNoCasco() {
        Nave nave = new Nave(mapa);
        nave.estacionar("ares");
        List<float[]> t = new ArrayList<>();
        // Casco: um bloco de 14 x 3 x 16 m, e uma asa baixa que passa da antiga caixa de colisao.
        caixa(t, -7, 7, -0.5, 2.5, -9, 9);
        caixa(t, 7, 9, -0.5, 0.2, -1, 1);
        nave.definirCasco(volume(t));
        caminhada = new Caminhada(mapa, nave);
        for (double x : new double[] {0, 8}) {
            astronauta.posicao.set(nave.paraMundo(x, 7, 0));
            astronauta.noChao = false;
            astronauta.subida = 0;
            astronauta.jato = 0.1;
            andar(new Vetor3(), 4, false);
            double topo = x == 0 ? 2.5 : 0.2;
            assertTrue(astronauta.noChao, "ficou caindo sobre o casco em x = " + x);
            assertEquals(topo, nave.paraLocal(astronauta.posicao).y, 0.35);
            assertEquals(x, nave.paraLocal(astronauta.posicao).x, 0.3, "foi jogado para o lado");
            assertTrue(astronauta.jato > 0.6);
        }
    }

    @Test
    void aCameraDeDentroNuncaPassaPorForaDasParedes() {
        for (double x = -5; x <= 5; x += 0.25) {
            for (double y = 0; y <= 5; y += 0.25) {
                for (double z = -10; z <= 9; z += 0.5) {
                    Vetor3 p = Sala.limitarCamera(new Vetor3(x, y, z));
                    // A parede inclina para dentro acima de 2,35 m e chega a 1,9 m do meio no teto (3,4 m).
                    double parede = p.y <= 2.35 ? 3 : 3 - (p.y - 2.35) * 1.1 / 1.05;
                    assertTrue(Math.abs(p.x) <= parede - 0.3, "camera na parede em " + p);
                    assertTrue(p.y <= 3.1 && p.y >= 0.5);
                    assertTrue(p.z >= -7.5 && p.z <= 5.7);
                }
            }
        }
    }

    @Test
    void oOxigenioAvisaDuasVezesAntesDeAcabar() {
        Recursos r = new Recursos(m -> 0);
        Recursos.Situacao fora = new Recursos.Situacao();
        fora.foraDaNave = true;
        List<Recursos.AvisoDeAr> avisos = new ArrayList<>();
        while (r.oxigenio() > 0) {
            r.atualizar(0.5, fora);
            Recursos.AvisoDeAr a = r.avisoDeAr();
            if (a != null) {
                avisos.add(a);
            }
        }
        assertEquals(List.of(Recursos.AvisoDeAr.BAIXO, Recursos.AvisoDeAr.CRITICO), avisos);
        r.encherOxigenio();
        r.ferir(75);
        assertEquals(Recursos.AvisoDeAr.BAIXO, r.avisoDeAr());
    }

    @Test
    void caindoOsBracosNaoFicamAbertosEmCruz() {
        Animador animador = new Animador(Esqueleto.padrao(), 0);
        Animador.Movimento m = new Animador.Movimento();
        m.noAr = true;
        m.subida = -8;
        for (int i = 0; i < 90; i++) {
            animador.animar(DT, m);
        }
        double envergadura = animador.postura().junta(Osso.MAO_D).x - animador.postura().junta(Osso.MAO_E).x;
        assertTrue(envergadura < 1.4, "bracos em cruz: " + envergadura + " m");
        assertTrue(envergadura > 0.8);
    }
}
