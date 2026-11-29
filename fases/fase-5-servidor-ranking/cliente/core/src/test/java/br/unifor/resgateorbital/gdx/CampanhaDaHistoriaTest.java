package br.unifor.resgateorbital.gdx;

import br.unifor.resgateorbital.domain.historia.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifor.resgateorbital.domain.jogo.Melhoria;
import br.unifor.resgateorbital.gdx.LeitorDeHistoria;

import com.badlogic.gdx.files.FileHandle;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CampanhaDaHistoriaTest {
    private static final class Memoria implements ProgressoRepository {
        private final Map<String, String> dados = new HashMap<>();

        @Override
        public Map<String, String> carregar() {
            return new HashMap<>(dados);
        }

        @Override
        public void salvar(Map<String, String> novos) {
            dados.clear();
            dados.putAll(novos);
        }
    }

    private static Historia historia;
    private Memoria memoria;
    private Campanha campanha;

    @BeforeEach
    void preparar() {
        if (historia == null) {
            historia = LeitorDeHistoria.ler(new FileHandle(new File("assets/historia.json")));
        }
        memoria = new Memoria();
        campanha = new Campanha(historia, memoria);
        campanha.novaCampanha();
    }

    @Test
    void deveLiberarCapitulosNaOrdemDaHistoria() {
        assertTrue(campanha.disponivel(historia.capitulo("c1")));
        assertFalse(campanha.disponivel(historia.capitulo("c2")));
        campanha.concluir(historia.capitulo("c1"));
        assertTrue(campanha.disponivel(historia.capitulo("c4")));
        assertFalse(campanha.disponivel(historia.capitulo("c8")));
    }

    @Test
    void deveVencerQuandoOsOitoCapitulosForemConcluidos() {
        historia.capitulos().forEach(campanha::concluir);
        assertTrue(campanha.vitoria());
    }

    @Test
    void naoDevePagarDuasVezesQuandoRepeteUmCapitulo() {
        assertEquals(150, campanha.concluir(historia.capitulo("c1")));
        assertEquals(0, campanha.concluir(historia.capitulo("c1")));
        assertEquals(250, campanha.creditos());
    }

    @Test
    void devePerderComTresFracassos() {
        campanha.fracassar();
        campanha.fracassar();
        assertFalse(campanha.derrota());
        campanha.fracassar();
        assertTrue(campanha.derrota());
    }

    @Test
    void deveManterOProgressoQuandoOJogoEReaberto() {
        campanha.concluir(historia.capitulo("c1"));
        campanha.coletar("s_ares");
        assertTrue(campanha.comprar(Melhoria.CASCO));
        Campanha reaberta = new Campanha(historia, memoria);
        assertTrue(reaberta.temSalvamento());
        assertTrue(reaberta.concluido("c1"));
        assertTrue(reaberta.temSegredo("s_ares"));
        assertEquals(1, reaberta.nivel(Melhoria.CASCO));
        assertEquals(campanha.creditos(), reaberta.creditos());
    }

    @Test
    void naoDeveQuebrarQuandoOSalvamentoEstaCorrompido() {
        memoria.dados.put("creditos", "abc");
        memoria.dados.put("casco", "99");
        Campanha reaberta = new Campanha(historia, memoria);
        assertEquals(Campanha.CREDITOS_INICIAIS, reaberta.creditos());
        assertEquals(Melhoria.NIVEL_MAXIMO, reaberta.nivel(Melhoria.CASCO));
    }

    @Test
    void naoDeveGravarPorCimaNoModoApresentacao() {
        campanha.concluir(historia.capitulo("c1"));
        campanha.modoApresentacao();
        historia.capitulos().forEach(campanha::concluir);
        campanha.continuar();
        assertTrue(campanha.concluido("c1"));
        assertFalse(campanha.concluido("c2"));
    }
}
