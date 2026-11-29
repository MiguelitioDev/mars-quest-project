package br.unifor.resgateorbital;

import br.unifor.resgateorbital.application.EntradaRanking;
import br.unifor.resgateorbital.application.FalhaDoRanking;
import br.unifor.resgateorbital.application.PosicaoGlobal;
import br.unifor.resgateorbital.domain.Dificuldade;
import br.unifor.resgateorbital.domain.Local;
import br.unifor.resgateorbital.domain.TipoMissao;
import br.unifor.resgateorbital.gdx.TelaEntrada;
import br.unifor.resgateorbital.gdx.TelaRankingGlobal;
import br.unifor.resgateorbital.infrastructure.RankingGlobalHttp;
import br.unifor.resgateorbital.infrastructure.SessaoDeUsuario;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Servidor falso na própria máquina: não depende de rede nem do servidor real. */
class RankingGlobalHttpTest {
    private static final EntradaRanking ENTRADA = new EntradaRanking("ana", 90, Dificuldade.NORMAL,
            Local.FOBOS, TipoMissao.RESGATE, Instant.EPOCH);

    private final List<String> pedidos = new ArrayList<>();
    private final CountDownLatch liberar = new CountDownLatch(1);
    private HttpServer servidor;
    private RankingGlobalHttp cliente;

    @BeforeEach
    void abrir() throws IOException {
        servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        responder("/api/auth/login", 200, "{\"token\":\"ficticio\",\"expiraEmSegundos\":3600}");
        responder("/api/partidas", 201, "{\"id\":7,\"pontuacao\":90,\"registradaEm\":\"2026-12-01T10:00:00Z\"}");
        responder("/api/ranking", 200, "[{\"posicao\":1,\"usuario\":\"ana\",\"pontuacao\":90,"
                + "\"dificuldade\":\"NORMAL\",\"local\":\"FOBOS\",\"tipoMissao\":\"RESGATE\"}]");
        servidor.start();
        cliente = new RankingGlobalHttp(endereco(), new SessaoDeUsuario(() -> 0L), 2000);
    }

    @AfterEach
    void fechar() {
        liberar.countDown();
        cliente.close();
        servidor.stop(0);
    }

    private String endereco() {
        return "http://127.0.0.1:" + servidor.getAddress().getPort();
    }

    private void responder(String rota, int status, String corpo) {
        servidor.createContext(rota, troca -> {
            pedidos.add(troca.getRequestMethod() + " " + troca.getRequestURI() + " "
                    + troca.getRequestHeaders().getFirst("Authorization") + " "
                    + new String(troca.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] bytes = corpo.getBytes(StandardCharsets.UTF_8);
            troca.sendResponseHeaders(status, bytes.length);
            try (OutputStream saida = troca.getResponseBody()) {
                saida.write(bytes);
            }
        });
    }

    private static FalhaDoRanking falha(Runnable chamada) {
        CompletionException erro = assertThrows(CompletionException.class, chamada::run);
        return (FalhaDoRanking) erro.getCause();
    }

    @Test
    void deveEntrarPublicarComTokenELerRanking() {
        cliente.entrar("ana", "senha-ficticia").join();
        assertTrue(cliente.autenticado());
        cliente.registrar(ENTRADA, 2, 0).join();
        List<PosicaoGlobal> top = cliente.top(10).join();
        assertEquals("ana", top.get(0).usuario());
        assertEquals(Local.FOBOS, top.get(0).local());
        assertTrue(pedidos.get(1).startsWith("POST /api/partidas Bearer ficticio "));
        assertTrue(pedidos.get(1).contains("\"duracaoSegundos\":1"));
    }

    @Test
    void deveExigirLoginAntesDePublicar() {
        assertEquals("NAO_AUTENTICADO", falha(() -> cliente.registrar(ENTRADA, 1, 10).join()).codigo());
        assertTrue(pedidos.isEmpty());
    }

    @Test
    void deveMostrarCamposDoErroDeValidacao() {
        responder("/api/auth/registro", 400, "{\"codigo\":\"VALIDACAO\",\"mensagem\":\"Dados inválidos\","
                + "\"campos\":[{\"campo\":\"senha\",\"erro\":\"curta\"}]}");
        FalhaDoRanking erro = falha(() -> cliente.cadastrar("ana", "x").join());
        assertEquals("VALIDACAO", erro.codigo());
        assertEquals("Dados inválidos; senha: curta", erro.getMessage());
    }

    @Test
    void deveInformarUsuarioRepetido() {
        responder("/api/auth/registro", 409, "{\"codigo\":\"CONFLITO\",\"mensagem\":\"Usuário já existe\"}");
        assertEquals("CONFLITO", falha(() -> cliente.cadastrar("ana", "senha-ficticia").join()).codigo());
    }

    @Test
    void deveEncerrarSessaoQuandoTokenForRecusado() {
        cliente.entrar("ana", "senha-ficticia").join();
        servidor.removeContext("/api/partidas");
        responder("/api/partidas", 401, "{\"codigo\":\"NAO_AUTENTICADO\",\"mensagem\":\"Token expirado\"}");
        falha(() -> cliente.registrar(ENTRADA, 1, 10).join());
        assertFalse(cliente.autenticado());
    }

    @Test
    void deveDesistirQuandoServidorDemora() {
        servidor.createContext("/api/saude-lenta", troca -> { });
        servidor.removeContext("/api/ranking");
        servidor.createContext("/api/ranking", troca -> {
            try {
                liberar.await(3, TimeUnit.SECONDS);
            } catch (InterruptedException erro) {
                Thread.currentThread().interrupt();
            }
            troca.close();
        });
        RankingGlobalHttp apressado = new RankingGlobalHttp(endereco(), new SessaoDeUsuario(), 200);
        assertEquals("SEM_CONEXAO", falha(() -> apressado.top(10).join()).codigo());
        apressado.close();
    }

    @Test
    void deveAvisarQuandoServidorEstaForaDoAr() {
        servidor.stop(0);
        assertEquals("SEM_CONEXAO", falha(() -> cliente.top(10).join()).codigo());
    }

    @Test
    void deveRecusarRespostaInesperada() {
        servidor.removeContext("/api/ranking");
        responder("/api/ranking", 200, "<html>");
        assertEquals("RESPOSTA_INVALIDA", falha(() -> cliente.top(10).join()).codigo());
    }

    @Test
    void deveRecusarEnderecoSemProtocolo() {
        assertThrows(FalhaDoRanking.class, () -> new RankingGlobalHttp("localhost", new SessaoDeUsuario(), 100));
    }

    @Test
    void deveEsconderSenhaEApagarComRetrocesso() {
        TelaEntrada tela = new TelaEntrada(endereco(), url -> cliente, Runnable::run);
        tela.focar(TelaEntrada.Campo.SENHA);
        tela.digitar("abcd\b");
        assertEquals("***", tela.valor(TelaEntrada.Campo.SENHA));
        assertEquals("Convidado", tela.jogador());
    }

    @Test
    void deveMostrarRankingNaTela() throws InterruptedException {
        CountDownLatch pronto = new CountDownLatch(1);
        TelaRankingGlobal tela = new TelaRankingGlobal(tarefa -> {
            tarefa.run();
            pronto.countDown();
        });
        tela.atualizar(() -> cliente);
        assertTrue(pronto.await(5, TimeUnit.SECONDS));
        assertEquals(1, tela.posicoes().size());
    }
}
