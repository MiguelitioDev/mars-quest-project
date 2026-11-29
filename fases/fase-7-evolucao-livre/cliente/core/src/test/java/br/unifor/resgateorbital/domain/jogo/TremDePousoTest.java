package br.unifor.resgateorbital.domain.jogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifor.resgateorbital.domain.mundo.Mapa;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TremDePousoTest {
    private static final double DT = 1 / 60.0;

    private Mapa mapa;
    private Nave nave;
    private final Nave.Comando comando = new Nave.Comando();

    @BeforeEach
    void preparar() {
        mapa = new Mapa();
        nave = new Nave(mapa);
        nave.estacionar("ares");
    }

    /** Avanca ate o fim da manobra e devolve o maior salto do trem em um quadro. */
    private double manobrar(Nave.Modo ate) {
        double salto = 0;
        for (int i = 0; i < 20 / DT && nave.modo() != ate; i++) {
            double antes = nave.trem;
            nave.atualizar(DT, comando, true);
            salto = Math.max(salto, Math.abs(nave.trem - antes));
        }
        assertEquals(ate, nave.modo());
        return salto;
    }

    @Test
    void pousadaOTremEstaBaixado() {
        assertEquals(1, nave.trem, 1e-9);
    }

    @Test
    void decolandoRecolheAosPoucos() {
        assertTrue(nave.decolar());
        nave.atualizar(DT, comando, true);
        assertEquals(1, nave.trem, 0.05, "recolheu antes de sair do chao");
        double salto = manobrar(Nave.Modo.VOANDO);
        for (int i = 0; i < 2 / DT; i++) {
            nave.atualizar(DT, comando, true);
        }
        assertEquals(0, nave.trem, 1e-9);
        assertTrue(salto < 0.05, "sumiu de uma vez: " + salto);
    }

    @Test
    void pousandoBaixaAosPoucosEChegaProntoAoChao() {
        nave.posicionar(mapa.local("ares").ponto(0, -150, 70), mapa.local("ares").ponto(0, 0, 0));
        assertEquals(0, nave.trem, 1e-9);
        assertTrue(nave.pousar(nave.destinoDePouso()));
        nave.atualizar(DT, comando, true);
        assertEquals(0, nave.trem, 0.05, "apareceu de uma vez no comeco do pouso");
        double salto = manobrar(Nave.Modo.POUSADA);
        assertEquals(1, nave.trem, 1e-9, "tocou o chao com o trem a meio caminho");
        assertTrue(salto < 0.05, "apareceu de uma vez: " + salto);
    }

    @Test
    void ancorasSaemAosPoucos() {
        nave.estacionar("fobos");
        assertEquals(0, nave.ancoragem, 1e-9);
        assertTrue(nave.ancorar());
        nave.atualizar(DT, comando, true);
        assertTrue(nave.ancoragem > 0 && nave.ancoragem < 0.1, "ancoragem " + nave.ancoragem);
        for (int i = 0; i < 2 / DT; i++) {
            nave.atualizar(DT, comando, true);
        }
        assertEquals(1, nave.ancoragem, 1e-9);
    }
}
