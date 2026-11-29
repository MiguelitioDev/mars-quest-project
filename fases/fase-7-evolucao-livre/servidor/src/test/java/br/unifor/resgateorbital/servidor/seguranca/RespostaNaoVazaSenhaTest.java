package br.unifor.resgateorbital.servidor.seguranca;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.unifor.resgateorbital.servidor.dominio.Usuario;
import br.unifor.resgateorbital.servidor.repository.PartidaRepository;
import br.unifor.resgateorbital.servidor.repository.UsuarioRepository;
import java.util.List;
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

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:auth_test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.jwt.segredo=segredo-ficticio-para-testes-integracao-32bytes"
})
class RespostaNaoVazaSenhaTest {

    private static final Pattern PADRAO_TOKEN = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"");
    private static final String SENHA_TESTE = "SenhaFicticiaSegura987!";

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
    void deveOmitirSenhaEHashEmTodasAsRespostasDaApi() throws Exception {
        String credenciais = "{\"usuario\":\"seguranca_ok\",\"senha\":\"" + SENHA_TESTE + "\"}";

        String respRegistro = mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Usuario salvo = usuarioRepository.findByUsuario("seguranca_ok").orElseThrow();
        String hashBanco = salvo.getSenhaHash();

        String respLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Matcher matcher = PADRAO_TOKEN.matcher(respLogin);
        assertTrue(matcher.find());
        String token = matcher.group(1);

        String partida = """
                {
                  "dificuldade": "NORMAL",
                  "local": "POLO_SUL",
                  "tipoMissao": "RESGATE",
                  "pontuacao": 420,
                  "passageirosResgatados": 3,
                  "duracaoSegundos": 310
                }
                """;

        String respPartida = mockMvc.perform(post("/api/partidas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(partida))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String respMinhas = mockMvc.perform(get("/api/partidas/minhas")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String respRanking = mockMvc.perform(get("/api/ranking"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        for (String corpo : List.of(respRegistro, respLogin, respPartida, respMinhas, respRanking)) {
            assertFalse(corpo.contains(SENHA_TESTE));
            assertFalse(corpo.contains(hashBanco));
            assertFalse(corpo.contains("senhaHash"));
            assertFalse(corpo.contains("$2a$"));
            assertFalse(corpo.contains("$2b$"));
        }
    }
}
