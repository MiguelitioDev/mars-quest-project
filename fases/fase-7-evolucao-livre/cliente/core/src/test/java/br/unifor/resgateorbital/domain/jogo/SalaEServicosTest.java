package br.unifor.resgateorbital.domain.jogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifor.resgateorbital.domain.geo.Vetor3;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/** Os moveis que funcionam dentro da nave e os servicos das bases. */
class SalaEServicosTest {
    private static final double PASSO = 0.1;

    /** Posicoes alcancaveis andando a partir da porta. */
    private static Set<Long> alcancaveis(Sala sala) {
        Set<Long> vistos = new HashSet<>();
        Deque<int[]> fila = new ArrayDeque<>();
        fila.add(new int[] {0, (int) Math.round(Sala.SAIDA.z / PASSO)});
        while (!fila.isEmpty()) {
            int[] c = fila.poll();
            if (Math.abs(c[0] * PASSO) > 2.55 || c[1] * PASSO < -6.65 || c[1] * PASSO > 5.6
                    || !vistos.add(chave(c[0], c[1])) || !sala.livre(c[0] * PASSO, c[1] * PASSO)) {
                continue;
            }
            fila.add(new int[] {c[0] + 1, c[1]});
            fila.add(new int[] {c[0] - 1, c[1]});
            fila.add(new int[] {c[0], c[1] + 1});
            fila.add(new int[] {c[0], c[1] - 1});
        }
        return vistos;
    }

    private static long chave(int x, int z) {
        return (x + 1000L) * 10000 + z + 1000;
    }

    @Test
    void cadaPontoDeUso_podeSerAlcancadoMesmoComANaveCheia() {
        Sala sala = new Sala();
        for (Vetor3 lugar : Sala.LUGARES) {
            sala.ocupados.add(lugar);
        }
        Set<Long> chao = alcancaveis(sala);
        for (Sala.Ponto ponto : Sala.Ponto.values()) {
            boolean chega = false;
            for (int x = -26; x <= 26 && !chega; x++) {
                for (int z = -67; z <= 57 && !chega; z++) {
                    if (chao.contains(chave(x, z)) && sala.livre(x * PASSO, z * PASSO)) {
                        sala.colocar(new Vetor3(x * PASSO, 0, z * PASSO), 0);
                        chega = sala.pontoPerto() == ponto;
                    }
                }
            }
            assertTrue(chega, "nao da para chegar em " + ponto);
        }
    }

    @Test
    void pontosDeUso_naoSeMisturamComAPortaOAssentoENemOMotor() {
        Sala sala = new Sala();
        for (Vetor3 lugar : new Vetor3[] {Sala.SAIDA, Sala.ASSENTO, Sala.MOTOR}) {
            sala.colocar(lugar, 0);
            assertNull(sala.pontoPerto(), "ponto de uso em cima de " + lugar);
        }
        for (Sala.Ponto a : Sala.Ponto.values()) {
            sala.colocar(a.posicao, 0);
            assertEquals(a, sala.pontoPerto());
            assertNotNull(a.rotulo);
        }
    }

    @Test
    void servicos_enchemSoOQuePrometem() {
        Recursos r = new Recursos(m -> 0);
        r.ferir(60);
        Recursos.Situacao escuro = new Recursos.Situacao();
        escuro.escuro = true;
        escuro.foraDaNave = true;
        r.atualizar(40, escuro);
        double energia = r.energia();
        Servico.OXIGENIO.usar(r);
        assertEquals(100, r.oxigenio(), 1e-9);
        assertEquals(energia, r.energia(), 1e-9);
        Servico.ENERGIA.usar(r);
        assertEquals(100, r.energia(), 1e-9);
    }

    @Test
    void capsula_recuperaOAstronautaSemMexerNaNave() {
        Recursos r = new Recursos(m -> 0);
        r.ferir(50);
        r.danificar(30);
        double casco = r.casco();
        double combustivel = r.combustivel();
        r.descansar();
        assertEquals(100, r.oxigenio(), 1e-9);
        assertEquals(100, r.energia(), 1e-9);
        assertEquals(casco, r.casco(), 1e-9);
        assertEquals(combustivel, r.combustivel(), 1e-9);
    }
}
