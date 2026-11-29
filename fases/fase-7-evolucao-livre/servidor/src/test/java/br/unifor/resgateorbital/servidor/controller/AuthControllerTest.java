package br.unifor.resgateorbital.servidor.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.unifor.resgateorbital.servidor.dominio.Usuario;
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
class AuthControllerTest {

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

    @Test
    void deveRetornarSaudeOkQuandoConsultarApiSaude() throws Exception {
        mockMvc.perform(get("/api/saude"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void deveRegistrarUsuarioComSenhaEmHashQuandoDadosValidos() throws Exception {
        String corpo = """
                {"usuario":"ana_marte","senha":"senha_ficticia_123"}
                """;

        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", greaterThan(0)))
                .andExpect(jsonPath("$.usuario").value("ana_marte"))
                .andExpect(content().string(not(containsString("senha_ficticia_123"))))
                .andExpect(content().string(not(containsString("senhaHash"))));

        Usuario salvo = usuarioRepository.findByUsuario("ana_marte").orElseThrow();
        assertNotEquals("senha_ficticia_123", salvo.getSenhaHash());
        assertTrue(salvo.getSenhaHash().startsWith("$2"));
    }

    @Test
    void deveRetornarConflitoQuandoUsuarioJaExiste() throws Exception {
        String corpo = """
                {"usuario":"carlos_dev","senha":"senha_ficticia_123"}
                """;

        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("CONFLITO"))
                .andExpect(jsonPath("$.campos").isArray());
    }

    @Test
    void deveRetornarValidacaoQuandoSenhaCurtaOuUsuarioInvalido() throws Exception {
        String corpo = """
                {"usuario":"a!","senha":"123"}
                """;

        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"))
                .andExpect(jsonPath("$.campos[*].campo", hasItem("usuario")))
                .andExpect(jsonPath("$.campos[*].campo", hasItem("senha")));
    }

    @Test
    void deveEmitirTokenQuandoLoginComCredenciaisValidas() throws Exception {
        String corpo = """
                {"usuario":"lucas_qa","senha":"senha_ficticia_456"}
                """;

        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.expiraEmSegundos").value(3600));
    }

    @Test
    void deveRetornarNaoAutenticadoQuandoCredenciaisInvalidas() throws Exception {
        String registro = """
                {"usuario":"miguel_3d","senha":"senha_ficticia_789"}
                """;
        String loginErrado = """
                {"usuario":"miguel_3d","senha":"outra_senha_errada"}
                """;

        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registro))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginErrado))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("NAO_AUTENTICADO"));
    }

    @Test
    void deveBloquearRotaProtegidaQuandoSemTokenOuTokenInvalido() throws Exception {
        mockMvc.perform(get("/api/partidas/minhas"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("NAO_AUTENTICADO"));

        mockMvc.perform(get("/api/partidas/minhas")
                        .header("Authorization", "Bearer token-ficticio-invalido"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("NAO_AUTENTICADO"));
    }

    @Test
    void deveAutorizarRotaProtegidaQuandoTokenValido() throws Exception {
        String corpo = """
                {"usuario":"piloto_01","senha":"senha_ficticia_999"}
                """;

        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated());

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isOk())
                .andReturn();

        Matcher matcher = PADRAO_TOKEN.matcher(loginResult.getResponse().getContentAsString());
        assertTrue(matcher.find());
        String token = matcher.group(1);

        mockMvc.perform(get("/api/partidas/minhas")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
