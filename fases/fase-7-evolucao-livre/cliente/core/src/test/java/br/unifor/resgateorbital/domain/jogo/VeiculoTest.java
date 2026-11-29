package br.unifor.resgateorbital.domain.jogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.mundo.Local;
import br.unifor.resgateorbital.domain.mundo.Mapa;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VeiculoTest {
    private static final double DT = 1 / 60.0;

    private Mapa mapa;
    private Local base;
    private Veiculo carro;

    @BeforeEach
    void preparar() {
        mapa = new Mapa();
        base = mapa.local("ares");
        carro = new Veiculo(mapa);
        carro.estacionar(base.ponto(40, -40, 0), base.norte);
    }

    private void dirigir(double segundos, double acelerar, double volante, boolean turbo) {
        for (int i = 0; i < segundos / DT; i++) {
            carro.mover(DT, acelerar, volante, turbo);
        }
    }

    private double altura() {
        return mapa.marte().altura(carro.posicao);
    }

    @Test
    void aceleraAteBemMaisRapidoQueCorrer() {
        dirigir(4, 1, 0, false);
        assertTrue(carro.velocidade() > 17 && carro.velocidade() <= Veiculo.VELOCIDADE + 0.1,
                "velocidade " + carro.velocidade());
        dirigir(3, 1, 0, true);
        assertTrue(carro.velocidade() > Veiculo.VELOCIDADE + 3, "turbo " + carro.velocidade());
    }

    @Test
    void semAcelerarEleParaEDeReVoltaDevagar() {
        dirigir(3, 1, 0, false);
        dirigir(6, 0, 0, false);
        assertEquals(0, carro.velocidade(), 0.05);
        dirigir(3, -1, 0, false);
        assertTrue(carro.velocidade() < -2 && carro.velocidade() > -9, "re " + carro.velocidade());
    }

    @Test
    void ficaSempreNoChao() {
        for (int i = 0; i < 12 / DT; i++) {
            carro.mover(DT, 1, Math.sin(i * 0.01), true);
            assertEquals(0, altura(), 0.05);
        }
    }

    @Test
    void viraParaOLadoDoVolante() {
        Vetor3 antes = carro.rumo.copia();
        dirigir(2, 1, 0, false);
        Vetor3 direita = antes.copia().vetorial(base.cima).normalizar();
        assertTrue(Math.abs(carro.rumo.ponto(direita)) < 0.05, "virou sozinho");
        dirigir(1, 1, 1, false);
        assertTrue(carro.rumo.ponto(direita) > 0.3, "nao virou para a direita");
    }

    @Test
    void paradoNaoGiraNoProprioEixo() {
        Vetor3 antes = carro.rumo.copia();
        dirigir(2, 0, 1, false);
        assertTrue(carro.rumo.ponto(antes) > 0.999);
    }

    @Test
    void naoAtravessaParede() {
        Vetor3 parede = base.ponto(40, -15, 0);
        mapa.adicionarSolido(parede, base.orientacao(parede, 0), 20, 1.5, 6);
        dirigir(6, 1, 0, true);
        double avancou = carro.posicao.copia().subtrair(base.origem).ponto(base.norte);
        assertTrue(avancou < -16, "atravessou, chegou a " + avancou);
        assertTrue(carro.velocidade() < 5, "continuou embalado contra a parede");
    }

    @Test
    void recusaPartidaDentroDeConstrucaoEAchaLugarLivre() {
        Vetor3 bloco = base.ponto(60, -60, 0);
        mapa.adicionarSolido(bloco, base.orientacao(bloco, 0), 5, 5, 6);
        assertTrue(carro.chamar(bloco, base.norte));
        assertFalse(mapa.dentroDeSolido(carro.posicao.copia().somar(base.cima, 1), 1.5));
        assertTrue(carro.posicao.distancia(bloco) < 25);
    }

    @Test
    void naoAtravessaANavePousada() {
        Nave nave = new Nave(mapa);
        nave.estacionar("ares");
        // Casco de teste: um bloco de 10 x 6 x 10 m em volta do centro da nave.
        float[] v = {-5, -3, -5, 5, -3, -5, 5, 3, -5, -5, -3, -5, 5, 3, -5, -5, 3, -5,
            -5, -3, 5, 5, -3, 5, 5, 3, 5, -5, -3, 5, 5, 3, 5, -5, 3, 5};
        nave.definirCasco(new br.unifor.resgateorbital.domain.mundo.Volume(v));
        Vetor3 centro = nave.posicao.copia();
        Vetor3 partida = nave.paraMundo(0, 0, 30);
        carro = new Veiculo(mapa, nave);
        carro.estacionar(partida, centro.copia().subtrair(partida));
        for (int i = 0; i < 6 / DT; i++) {
            carro.mover(DT, 1, 0, true);
            assertTrue(nave.paraLocal(carro.posicao).z > 5, "entrou na nave: " + nave.paraLocal(carro.posicao).z);
        }
    }

    @Test
    void quemEstaAPeNaoAtravessaOCarroParado() {
        // Chassi de teste: bloco de 4 x 2 x 5 m, a 0,9 m do chao, como o rover.
        java.util.List<Float> f = new java.util.ArrayList<>();
        for (double x : new double[] {-2, 2}) {
            for (float v : new float[] {(float) x, 0.9f, -2.5f, (float) x, 0.9f, 2.5f, (float) x, 2.9f, 2.5f,
                (float) x, 0.9f, -2.5f, (float) x, 2.9f, 2.5f, (float) x, 2.9f, -2.5f}) {
                f.add(v);
            }
        }
        float[] t = new float[f.size()];
        for (int i = 0; i < t.length; i++) {
            t[i] = f.get(i);
        }
        carro.definirForma(new br.unifor.resgateorbital.domain.mundo.Volume(t));
        Caminhada caminhada = new Caminhada(mapa, null);
        caminhada.incluir(carro);
        Andarilho a = new Andarilho();
        Vetor3 direita = carro.rumo.copia().vetorial(base.cima).normalizar();
        a.posicao.set(carro.posicao).somar(direita, 7);
        mapa.marte().colocar(a.posicao, 0);
        for (int i = 0; i < 4 / DT; i++) {
            caminhada.mover(a, DT, direita.copia().escalar(-5), false);
        }
        double lado = a.posicao.copia().subtrair(carro.posicao).ponto(direita);
        assertTrue(lado > 2.2, "atravessou o carro, ficou a " + lado);
    }

    /** Procura no relevo um trecho de subida entre as duas inclinacoes e deixa o carro virado para cima. */
    private void estacionarNumaSubida(double minima, double maxima) {
        for (int l = -4000; l <= 4000; l += 40) {
            for (int n = -4000; n <= 4000; n += 40) {
                Vetor3 p = base.ponto(l, n, 0);
                for (Vetor3 direcao : new Vetor3[] {base.norte, base.leste}) {
                    boolean constante = true;
                    for (int d = 0; d < 40 && constante; d += 2) {
                        Vetor3 a = p.copia().somar(direcao, d);
                        mapa.marte().colocar(a, 0);
                        double subida = -mapa.marte().altura(a.copia().somar(direcao, 1.6)) / 1.6;
                        constante = subida > minima && subida < maxima
                                && !mapa.dentroDeSolido(a.copia().somar(base.cima, 1), 3);
                    }
                    if (constante) {
                        carro.estacionar(p, direcao);
                        return;
                    }
                }
            }
        }
        org.junit.jupiter.api.Assumptions.assumeTrue(false, "relevo sem subida desse tipo perto da base");
    }

    @Test
    void sobeLadeiraEmAltaVelocidadeSemParedeInvisivel() {
        estacionarNumaSubida(0.35, 0.8);
        for (int i = 0; i < 24; i++) {
            assertFalse(carro.mover(0.05, 1, 0, true), "bateu em parede invisivel no passo " + i);
        }
        assertTrue(carro.velocidade() > 3, "velocidade " + carro.velocidade());
    }

    @Test
    void rodasGiramComOCarroEBorramEmAltaVelocidade() {
        carro.mover(DT, 1, 1, false);
        assertFalse(carro.rodasBorradas());
        assertTrue(carro.estercamento() > 0);
        double antes = carro.giroDasRodas();
        dirigir(0.2, 1, 0, false);
        assertTrue(carro.giroDasRodas() != antes);
        dirigir(3, 1, 0, true);
        assertTrue(carro.rodasBorradas());
    }

    @Test
    void quadroLongoNaoFazOCarroPular() {
        dirigir(3, 1, 0, true);
        Vetor3 antes = carro.posicao.copia();
        carro.mover(2.0, 1, 0, true);
        assertTrue(carro.posicao.distancia(antes) < 2.5);
    }
}
