package br.unifor.resgateorbital.domain.jogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.mundo.Abrigo;
import br.unifor.resgateorbital.domain.mundo.Mapa;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AbrigoTest {
    private static final double DT = 1 / 60.0;

    private Mapa mapa;
    private Abrigo abrigo;
    private Caminhada caminhada;
    private final Andarilho a = new Andarilho();

    @BeforeEach
    void preparar() {
        mapa = new Mapa();
        abrigo = mapa.abrigo("hellas");
        caminhada = new Caminhada(mapa, null);
    }

    private void colocar(double x, double z) {
        a.parar();
        a.posicao.set(abrigo.paraMundo(x, 0, z));
        mapa.marte().colocar(a.posicao, 0);
        a.noChao = true;
    }

    /** Anda na direcao do ponto (no espaco do abrigo), com as portas reagindo a quem chega. */
    private void andar(double x, double z, double segundos) {
        for (int i = 0; i < segundos / DT; i++) {
            Vetor3 alvo = abrigo.paraMundo(x, 0, z);
            Vetor3 rumo = alvo.subtrair(a.posicao);
            Vetor3 passo = rumo.tamanho() < 0.15 ? new Vetor3() : rumo.noPlano(a.cima).comTamanho(5);
            mapa.atualizarAbrigos(DT, a.posicao);
            caminhada.mover(a, DT, passo, false);
        }
    }

    private Vetor3 local() {
        return abrigo.paraLocal(a.posicao);
    }

    @Test
    void cadaLocalDeMarteComBaseTemUmAbrigoEmChaoPlanoELivre() {
        for (Abrigo b : mapa.abrigos()) {
            double menor = 1e9;
            double maior = -1e9;
            for (double x = -Abrigo.MEIA_LARGURA; x <= Abrigo.MEIA_LARGURA; x += 1) {
                for (double z = -Abrigo.MEIA_PROFUNDIDADE; z <= Abrigo.MEIA_PROFUNDIDADE + 2; z += 1) {
                    double h = -mapa.marte().altura(b.paraMundo(x, 0, z));
                    menor = Math.min(menor, h);
                    maior = Math.max(maior, h);
                }
            }
            assertTrue(maior - menor < 0.3, b.id + " em terreno torto: " + (maior - menor));
        }
        assertEquals(5, mapa.abrigos().size());
    }

    @Test
    void portaAbreQuandoAlguemChegaEFechaQuandoSai() {
        Vetor3 longe = abrigo.paraMundo(0, 0, 30);
        for (int i = 0; i < 60; i++) {
            mapa.atualizarAbrigos(DT, longe);
        }
        assertEquals(0, abrigo.abertura(), 1e-9);
        Vetor3 perto = abrigo.paraMundo(0, 0, Abrigo.MEIA_PROFUNDIDADE + 2.5);
        mapa.atualizarAbrigos(DT, perto);
        assertTrue(abrigo.abertura() > 0 && abrigo.abertura() < 0.1, "abriu de uma vez: " + abrigo.abertura());
        for (int i = 0; i < 90; i++) {
            mapa.atualizarAbrigos(DT, perto);
        }
        assertEquals(1, abrigo.abertura(), 1e-9);
        for (int i = 0; i < 120; i++) {
            mapa.atualizarAbrigos(DT, longe);
        }
        assertEquals(0, abrigo.abertura(), 1e-9);
    }

    @Test
    void entraPelaPortaEAndaLaDentro() {
        colocar(0, Abrigo.MEIA_PROFUNDIDADE + 6);
        andar(0, 0, 4);
        assertTrue(abrigo.dentro(a.posicao), "ficou em " + local().x + " " + local().z);
        assertEquals(0, mapa.marte().altura(a.posicao), 0.25);
    }

    @Test
    void paredesNaoDeixamPassar() {
        colocar(Abrigo.MEIA_LARGURA + 5, 0);
        andar(0, 0, 4);
        assertTrue(local().x > Abrigo.MEIA_LARGURA, "atravessou o lado: " + local().x);
        colocar(0, -Abrigo.MEIA_PROFUNDIDADE - 5);
        andar(0, 0, 4);
        assertTrue(local().z < -Abrigo.MEIA_PROFUNDIDADE, "atravessou o fundo: " + local().z);
        colocar(0, 0);
        andar(-20, -1, 3);
        assertTrue(local().x > -Abrigo.MEIA_LARGURA, "saiu pela parede: " + local().x);
    }

    @Test
    void portaFechadaSegura() {
        colocar(0, Abrigo.MEIA_PROFUNDIDADE + 3);
        for (int i = 0; i < 3 / DT; i++) {
            // Sem atualizar os abrigos a porta fica fechada.
            caminhada.mover(a, DT, abrigo.paraMundo(0, 0, 0).subtrair(a.posicao).noPlano(a.cima).comTamanho(5), false);
        }
        assertTrue(local().z > Abrigo.MEIA_PROFUNDIDADE - 0.2, "atravessou a porta: " + local().z);
    }

    @Test
    void oJatoBateNoTetoLaDentro() {
        colocar(0, 0);
        double alto = 0;
        for (int i = 0; i < 3 / DT; i++) {
            mapa.atualizarAbrigos(DT, a.posicao);
            caminhada.mover(a, DT, new Vetor3(), true);
            alto = Math.max(alto, local().y);
        }
        assertTrue(alto + 1.7 < Abrigo.ALTURA + 0.15, "passou do teto: " + alto);
        assertTrue(abrigo.dentro(a.posicao));
    }

    @Test
    void daParaPousarNoTelhado() {
        colocar(0, 0);
        a.posicao.set(abrigo.paraMundo(0, Abrigo.ALTURA + 3, 0));
        a.noChao = false;
        andar(0, 0, 3);
        assertTrue(local().y > Abrigo.ALTURA - 0.2, "caiu para dentro: " + local().y);
    }

    @Test
    void aCameraNaoSaiDoAbrigo() {
        Vetor3 fora = abrigo.paraMundo(9, 7, -12);
        Vetor3 presa = abrigo.paraLocal(abrigo.limitarCamera(fora));
        assertTrue(Math.abs(presa.x) < Abrigo.MEIA_LARGURA - 0.4 && Math.abs(presa.z) < Abrigo.MEIA_PROFUNDIDADE - 0.4
                && presa.y < Abrigo.ALTURA - 0.2, presa.x + " " + presa.y + " " + presa.z);
    }

    @Test
    void aBancadaDevolveOCascoInteiroSemMexerNoResto() {
        Recursos r = new Recursos(m -> 0);
        r.danificar(40);
        r.ferir(30);
        double combustivel = r.combustivel();
        r.consertarCasco();
        assertEquals(r.cascoMaximo(), r.casco(), 1e-9);
        assertEquals(70, r.oxigenio(), 1e-9);
        assertEquals(combustivel, r.combustivel(), 1e-9);
    }

    @Test
    void soEncobreOQueFicaEntreACameraEOInterior() {
        Vetor3 atras = abrigo.paraMundo(0.3, 2.2, -Abrigo.MEIA_PROFUNDIDADE - 2);
        for (Abrigo.Lado lado : Abrigo.Lado.values()) {
            assertEquals(lado == Abrigo.Lado.FUNDO, abrigo.encobre(lado, atras), lado.name());
        }
        Vetor3 porCima = abrigo.paraMundo(Abrigo.MEIA_LARGURA + 1, Abrigo.ALTURA + 0.4, 0);
        assertTrue(abrigo.encobre(Abrigo.Lado.TETO, porCima));
        assertTrue(abrigo.encobre(Abrigo.Lado.DIREITA, porCima));
        assertTrue(!abrigo.encobre(Abrigo.Lado.ESQUERDA, porCima));
        for (Abrigo.Lado lado : Abrigo.Lado.values()) {
            assertTrue(!abrigo.encobre(lado, abrigo.paraMundo(0, 2, 0)), lado + " escondido de dentro");
        }
    }

    @Test
    void aPortaTambemAbreParaQuemSegueOJogador() {
        Vetor3 longe = abrigo.paraMundo(0, 0, 30);
        Vetor3 seguidor = abrigo.paraMundo(0, 0, 1);
        for (int i = 0; i < 90; i++) {
            mapa.atualizarAbrigos(DT, longe, seguidor);
        }
        assertEquals(1, abrigo.abertura(), 1e-9);
    }

    @Test
    void osPontosDeUsoFicamDentroELivres() {
        for (Abrigo b : mapa.abrigos()) {
            for (Abrigo.Ponto p : Abrigo.Ponto.values()) {
                Vetor3 q = b.ponto(p);
                assertTrue(b.dentro(q), b.id + " " + p);
                assertTrue(!mapa.dentroDeSolido(q.copia().somar(mapa.marte().cima(q, new Vetor3()), 0.9), 0.35),
                        b.id + " " + p + " preso na parede");
            }
        }
    }
}
