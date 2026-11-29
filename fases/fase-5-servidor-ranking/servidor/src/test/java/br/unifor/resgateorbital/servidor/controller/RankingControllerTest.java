package br.unifor.resgateorbital.servidor.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.unifor.resgateorbital.servidor.dominio.Dificuldade;
import br.unifor.resgateorbital.servidor.dominio.Local;
import br.unifor.resgateorbital.servidor.dominio.Partida;
import br.unifor.resgateorbital.servidor.dominio.TipoMissao;
import br.unifor.resgateorbital.servidor.dominio.Usuario;
import br.unifor.resgateorbital.servidor.repository.PartidaRepository;
import br.unifor.resgateorbital.servidor.repository.UsuarioRepository;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:auth_test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.jwt.segredo=segredo-ficticio-para-testes-integracao-32bytes"
})
class RankingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PartidaRepository partidaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void limparBanco() {
        partidaRepository.deleteAll();
        usuarioRepository.deleteAll();
    }

    private Usuario criarUsuario(String nome) {
        return usuarioRepository.save(new Usuario(nome, passwordEncoder.encode("senha_ficticia_123")));
    }

    @Test
    void deveOrdenarRankingPorPontuacaoEDesempatarPorData() throws Exception {
        Usuario ana = criarUsuario("ana_marte");
        Usuario carlos = criarUsuario("carlos_dev");
        Usuario lucas = criarUsuario("lucas_qa");

        Instant t1 = Instant.parse("2026-12-01T10:00:00Z");
        Instant t2 = Instant.parse("2026-12-01T10:05:00Z");
        Instant t3 = Instant.parse("2026-12-01T09:50:00Z");

        partidaRepository.save(new Partida(
                carlos, Dificuldade.NORMAL, Local.POLO_SUL, TipoMissao.RESGATE, 500, 3, 250, t2
        ));
        partidaRepository.save(new Partida(
                ana, Dificuldade.NORMAL, Local.FOBOS, TipoMissao.EVACUACAO, 500, 5, 290, t1
        ));
        partidaRepository.save(new Partida(
                lucas, Dificuldade.NORMAL, Local.BASE_ARES, TipoMissao.TRANSPORTE, 320, 2, 180, t3
        ));

        mockMvc.perform(get("/api/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].posicao").value(1))
                .andExpect(jsonPath("$[0].usuario").value("ana_marte"))
                .andExpect(jsonPath("$[0].pontuacao").value(500))
                .andExpect(jsonPath("$[0].local").value("FOBOS"))
                .andExpect(jsonPath("$[0].tipoMissao").value("EVACUACAO"))
                .andExpect(jsonPath("$[1].posicao").value(2))
                .andExpect(jsonPath("$[1].usuario").value("carlos_dev"))
                .andExpect(jsonPath("$[1].pontuacao").value(500))
                .andExpect(jsonPath("$[2].posicao").value(3))
                .andExpect(jsonPath("$[2].usuario").value("lucas_qa"))
                .andExpect(jsonPath("$[2].pontuacao").value(320));
    }

    @Test
    void deveFiltrarRankingPorDificuldadeELimite() throws Exception {
        Usuario ana = criarUsuario("ana_marte");
        Instant base = Instant.parse("2026-12-01T11:00:00Z");

        partidaRepository.save(new Partida(
                ana, Dificuldade.DIFICIL, Local.DEIMOS, TipoMissao.EVACUACAO, 900, 5, 300, base
        ));
        partidaRepository.save(new Partida(
                ana, Dificuldade.NORMAL, Local.POLO_SUL, TipoMissao.RESGATE, 420, 3, 210, base.plusSeconds(10)
        ));
        partidaRepository.save(new Partida(
                ana, Dificuldade.NORMAL, Local.VALLES_MARINERIS, TipoMissao.RESGATE, 610, 3, 240, base.plusSeconds(20)
        ));
        partidaRepository.save(new Partida(
                ana, Dificuldade.NORMAL, Local.PLANICIE_HELLAS, TipoMissao.TRANSPORTE, 200, 2, 150, base.plusSeconds(30)
        ));

        mockMvc.perform(get("/api/ranking")
                        .param("limite", "2")
                        .param("dificuldade", "NORMAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].posicao").value(1))
                .andExpect(jsonPath("$[0].pontuacao").value(610))
                .andExpect(jsonPath("$[0].dificuldade").value("NORMAL"))
                .andExpect(jsonPath("$[1].posicao").value(2))
                .andExpect(jsonPath("$[1].pontuacao").value(420))
                .andExpect(jsonPath("$[1].dificuldade").value("NORMAL"));
    }

    @Test
    void deveLimitarRankingEmNoMaximoCinquentaRegistros() throws Exception {
        Usuario piloto = criarUsuario("piloto_lote");
        Instant base = Instant.parse("2026-12-01T12:00:00Z");

        for (int i = 1; i <= 55; i++) {
            partidaRepository.save(new Partida(
                    piloto,
                    Dificuldade.FACIL,
                    Local.ESTACAO_ORBITAL,
                    TipoMissao.TRANSPORTE,
                    i * 10,
                    2,
                    100,
                    base.plusSeconds(i)
            ));
        }

        mockMvc.perform(get("/api/ranking").param("limite", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(50)))
                .andExpect(jsonPath("$[0].posicao").value(1))
                .andExpect(jsonPath("$[0].pontuacao").value(550))
                .andExpect(jsonPath("$[49].posicao").value(50))
                .andExpect(jsonPath("$[49].pontuacao").value(60));
    }

    @Test
    void deveRetornarValidacaoQuandoParametroDeRankingForInvalido() throws Exception {
        mockMvc.perform(get("/api/ranking").param("dificuldade", "EXTREMO"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"));

        mockMvc.perform(get("/api/ranking").param("limite", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"));
    }
}
