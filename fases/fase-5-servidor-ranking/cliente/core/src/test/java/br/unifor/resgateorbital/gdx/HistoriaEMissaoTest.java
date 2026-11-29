package br.unifor.resgateorbital.gdx;

import br.unifor.resgateorbital.domain.historia.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifor.resgateorbital.domain.mundo.Mapa;
import br.unifor.resgateorbital.gdx.LeitorDeHistoria;

import com.badlogic.gdx.files.FileHandle;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Garante que nenhum capitulo fica impossivel de terminar por um erro nos dados. */
class HistoriaEMissaoTest {
    private static Historia historia;
    private static Mapa mapa;

    @BeforeAll
    static void ler() {
        historia = LeitorDeHistoria.ler(new FileHandle(new File("assets/historia.json")));
        mapa = new Mapa();
    }

    @Test
    void deveTerOitoCapitulosUmEmCadaLocal() {
        assertEquals(8, historia.capitulos().size());
        assertEquals(8, historia.capitulos().stream().map(Historia.Capitulo::local).distinct().count());
        assertEquals(8, historia.segredos().stream().map(Historia.Segredo::local).distinct().count());
    }

    @Test
    void deveCitarSomenteQuemEOQueExiste() {
        for (Historia.Capitulo c : historia.capitulos()) {
            assertNotNull(mapa.local(c.local()));
            Set<String> objetos = new HashSet<>(List.of("sensores", "vazamento"));
            c.objetos().forEach(o -> objetos.add(o.id()));
            Set<String> pessoas = new HashSet<>();
            c.npcs().forEach(n -> pessoas.add(n.id()));
            List<Historia.Fala> falas = new ArrayList<>(c.epilogo());
            for (Historia.Passo p : c.passos()) {
                falas.addAll(p.falas());
                assertTrue(objetos.containsAll(p.objetos()), c.id() + " objetos " + p.objetos());
                assertTrue(pessoas.containsAll(p.npcs()), c.id() + " pessoas " + p.npcs());
                if (p.tipo() == Historia.TipoPasso.PULSAR) {
                    assertTrue(p.quantidade() <= c.zeladores().size(), c.id() + " pede robos demais");
                }
                if (p.local() != null) {
                    assertNotNull(mapa.local(p.local()));
                }
            }
            for (Historia.Fala f : falas) {
                assertTrue(historia.personagens().containsKey(f.quem()), "sem retrato: " + f.quem());
            }
        }
    }

    @Test
    void deveAncorarAntesDeDescerOndeAGravidadeEFraca() {
        for (Historia.Capitulo c : historia.capitulos()) {
            boolean precisa = mapa.local(c.local()).corpo.precisaAncorar();
            boolean tem = c.passos().stream().anyMatch(p -> p.tipo() == Historia.TipoPasso.ANCORAR);
            assertEquals(precisa, tem, c.id());
        }
    }

    @Test
    void deveAvancarPassoAPassoAteConcluir() {
        Historia.Capitulo c = historia.capitulo("c1");
        Missao missao = new Missao(c);
        Missao.Mundo tudoFeito = new Missao.Mundo() {
            public boolean pousadaEm(String local) {
                return true;
            }

            public boolean ancorada() {
                return true;
            }

            public boolean aPe() {
                return true;
            }

            public boolean encontrado(String npc) {
                return true;
            }

            public boolean embarcado(String npc) {
                return true;
            }

            public boolean aBordo() {
                return true;
            }

            public boolean emOrbita() {
                return true;
            }
        };
        Missao.Aviso aviso = Missao.Aviso.NADA;
        for (int i = 0; i < 60 && aviso != Missao.Aviso.CONCLUIDA; i++) {
            missao.passo().objetos().forEach(missao::usar);
            missao.roboDesativado();
            missao.escolher();
            aviso = missao.atualizar(0.1, tudoFeito);
        }
        assertEquals(Missao.Aviso.CONCLUIDA, aviso);
    }

    @Test
    void deveFracassarQuandoOTempoAcaba() {
        Historia.Capitulo c = historia.capitulo("c6");
        Missao missao = new Missao(c);
        Missao.Mundo parado = new Missao.Mundo() {
            public boolean pousadaEm(String local) {
                return missao.indice() == 0;
            }

            public boolean ancorada() {
                return true;
            }

            public boolean aPe() {
                return true;
            }

            public boolean encontrado(String npc) {
                return false;
            }

            public boolean embarcado(String npc) {
                return false;
            }

            public boolean aBordo() {
                return false;
            }

            public boolean emOrbita() {
                return false;
            }
        };
        Missao.Aviso aviso = Missao.Aviso.NADA;
        for (int i = 0; i < 3000 && aviso != Missao.Aviso.TEMPO_ESGOTADO; i++) {
            aviso = missao.atualizar(0.1, parado);
        }
        assertEquals(Missao.Aviso.TEMPO_ESGOTADO, aviso);
    }
}
