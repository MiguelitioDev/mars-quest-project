package br.unifor.resgateorbital.servidor.controller;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.unifor.resgateorbital.servidor.repository.PartidaRepository;
import br.unifor.resgateorbital.servidor.repository.UsuarioRepository;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:auth_test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.jwt.segredo=segredo-ficticio-para-testes-integracao-32bytes"
})
class PartidaControllerTest {

    private static final Pattern PADRAO_TOKEN = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PartidaRepository partidaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @BeforeEach
    void limparBanco() {
        partidaRepository.deleteAll();
        usuarioRepository.deleteAll();
    }

    private String autenticar(String usuario, String senha) throws Exception {
        String credenciais = "{\"usuario\":\"" + usuario + "\",\"senha\":\"" + senha + "\"}";
        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais))
                .andExpect(status().isCreated());
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais))
                .andExpect(status().isOk())
                .andReturn();
        Matcher matcher = PADRAO_TOKEN.matcher(result.getResponse().getContentAsString());
        assertTrue(matcher.find());
        return matcher.group(1);
    }

    @Test
    void deveRegistrarPartidaQuandoUsuarioAutenticadoEDadosValidos() throws Exception {
        String token = autenticar("ana_marte", "senha_ficticia_123");
        String corpo = """
                {
                  "dificuldade": "NORMAL",
                  "local": "POLO_SUL",
                  "tipoMissao": "RESGATE",
                  "pontuacao": 420,
                  "passageirosResgatados": 3,
                  "duracaoSegundos": 310
                }
                """;

        mockMvc.perform(post("/api/partidas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", greaterThan(0)))
                .andExpect(jsonPath("$.pontuacao").value(420))
                .andExpect(jsonPath("$.registradaEm").isNotEmpty());
    }

    @Test
    void deveRejeitarRegistroDePartidaQuandoSemToken() throws Exception {
        String corpo = """
                {
                  "dificuldade": "NORMAL",
                  "local": "POLO_SUL",
                  "tipoMissao": "RESGATE",
                  "pontuacao": 420,
                  "passageirosResgatados": 3,
                  "duracaoSegundos": 310
                }
                """;

        mockMvc.perform(post("/api/partidas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("NAO_AUTENTICADO"));
    }

    @Test
    void deveRetornarValidacaoQuandoCamposDaPartidaForemInvalidos() throws Exception {
        String token = autenticar("carlos_dev", "senha_ficticia_123");
        String corpo = """
                {
                  "dificuldade": "NORMAL",
                  "local": "BASE_ARES",
                  "tipoMissao": "TRANSPORTE",
                  "pontuacao": -10,
                  "passageirosResgatados": -1,
                  "duracaoSegundos": 0
                }
                """;

        mockMvc.perform(post("/api/partidas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"))
                .andExpect(jsonPath("$.campos[*].campo", hasItem("pontuacao")))
                .andExpect(jsonPath("$.campos[*].campo", hasItem("passageirosResgatados")))
                .andExpect(jsonPath("$.campos[*].campo", hasItem("duracaoSegundos")));
    }

    @Test
    void deveRetornarValidacaoQuandoEnumDaPartidaForInvalido() throws Exception {
        String token = autenticar("lucas_qa", "senha_ficticia_123");
        String corpo = """
                {
                  "dificuldade": "IMPOSSIVEL",
                  "local": "FOBOS",
                  "tipoMissao": "EVACUACAO",
                  "pontuacao": 150,
                  "passageirosResgatados": 2,
                  "duracaoSegundos": 120
                }
                """;

        mockMvc.perform(post("/api/partidas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"));
    }

    @Test
    void deveListarApenasPartidasDoJogadorAutenticado() throws Exception {
        String tokenAna = autenticar("ana_marte", "senha_ficticia_123");
        String tokenMiguel = autenticar("miguel_3d", "senha_ficticia_456");

        String partidaAna = """
                {
                  "dificuldade": "DIFICIL",
                  "local": "DEIMOS",
                  "tipoMissao": "EVACUACAO",
                  "pontuacao": 680,
                  "passageirosResgatados": 5,
                  "duracaoSegundos": 420
                }
                """;
        String partidaMiguel = """
                {
                  "dificuldade": "FACIL",
                  "local": "OLYMPUS_MONS",
                  "tipoMissao": "TRANSPORTE",
                  "pontuacao": 250,
                  "passageirosResgatados": 2,
                  "duracaoSegundos": 180
                }
                """;

        mockMvc.perform(post("/api/partidas")
                        .header("Authorization", "Bearer " + tokenAna)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(partidaAna))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/partidas")
                        .header("Authorization", "Bearer " + tokenMiguel)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(partidaMiguel))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/partidas/minhas")
                        .header("Authorization", "Bearer " + tokenAna))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].dificuldade").value("DIFICIL"))
                .andExpect(jsonPath("$[0].local").value("DEIMOS"))
                .andExpect(jsonPath("$[0].tipoMissao").value("EVACUACAO"))
                .andExpect(jsonPath("$[0].pontuacao").value(680))
                .andExpect(jsonPath("$[0].passageirosResgatados").value(5))
                .andExpect(jsonPath("$[0].duracaoSegundos").value(420))
                .andExpect(jsonPath("$[0].registradaEm").isNotEmpty());
    }
}
