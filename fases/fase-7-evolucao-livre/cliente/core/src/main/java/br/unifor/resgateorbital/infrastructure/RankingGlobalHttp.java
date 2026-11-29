package br.unifor.resgateorbital.infrastructure;

import br.unifor.resgateorbital.application.EntradaRanking;
import br.unifor.resgateorbital.application.FalhaDoRanking;
import br.unifor.resgateorbital.application.PosicaoGlobal;
import br.unifor.resgateorbital.application.RankingGlobal;
import br.unifor.resgateorbital.domain.Dificuldade;
import br.unifor.resgateorbital.domain.Local;
import br.unifor.resgateorbital.domain.TipoMissao;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

/** Cliente da API de docs/CONTRATO_API.md com {@link HttpURLConnection}, que também existe no Android. */
public final class RankingGlobalHttp implements RankingGlobal, AutoCloseable {
    private final String base;
    private final SessaoDeUsuario sessao;
    private final int esperaEmMilissegundos;
    private final ExecutorService rede = Executors.newSingleThreadExecutor(tarefa -> {
        Thread thread = new Thread(tarefa, "ranking-global");
        thread.setDaemon(true);
        return thread;
    });

    public RankingGlobalHttp(String urlBase, SessaoDeUsuario sessao, int esperaEmMilissegundos) {
        String limpa = Objects.requireNonNull(urlBase).trim();
        if (!limpa.startsWith("http://") && !limpa.startsWith("https://")) {
            throw new FalhaDoRanking("VALIDACAO", "O endereço do servidor precisa começar com http:// ou https://");
        }
        this.base = limpa.endsWith("/") ? limpa.substring(0, limpa.length() - 1) : limpa;
        this.sessao = Objects.requireNonNull(sessao);
        this.esperaEmMilissegundos = esperaEmMilissegundos;
    }

    @Override
    public CompletableFuture<Void> cadastrar(String usuario, String senha) {
        return agendar(() -> {
            pedir("POST", "/api/auth/registro", credenciais(usuario, senha), null);
            return null;
        });
    }

    @Override
    public CompletableFuture<Void> entrar(String usuario, String senha) {
        return agendar(() -> {
            Object resposta = pedir("POST", "/api/auth/login", credenciais(usuario, senha), null);
            Map<?, ?> corpo = objeto(resposta);
            sessao.abrir(texto(corpo, "token"), numero(corpo, "expiraEmSegundos"));
            return null;
        });
    }

    @Override
    public boolean autenticado() {
        return sessao.token() != null;
    }

    @Override
    public void sair() {
        sessao.fechar();
    }

    @Override
    public CompletableFuture<Void> registrar(EntradaRanking entrada, int passageirosResgatados, int duracaoSegundos) {
        String corpo = "{\"dificuldade\":\"" + entrada.dificuldade() + "\",\"local\":\"" + entrada.local()
                + "\",\"tipoMissao\":\"" + entrada.tipoMissao() + "\",\"pontuacao\":" + entrada.pontuacao()
                + ",\"passageirosResgatados\":" + passageirosResgatados + ",\"duracaoSegundos\":"
                + Math.max(1, duracaoSegundos) + "}";
        return agendar(() -> {
            String token = sessao.token();
            if (token == null) {
                throw new FalhaDoRanking("NAO_AUTENTICADO", "Entre na sua conta para publicar a pontuação.");
            }
            pedir("POST", "/api/partidas", corpo, token);
            return null;
        });
    }

    @Override
    public CompletableFuture<List<PosicaoGlobal>> top(int limite) {
        return agendar(() -> {
            Object resposta = pedir("GET", "/api/ranking?limite=" + limite, null, null);
            if (!(resposta instanceof List<?> lista)) {
                throw invalida();
            }
            List<PosicaoGlobal> posicoes = new ArrayList<>();
            for (Object item : lista) {
                Map<?, ?> linha = objeto(item);
                try {
                    posicoes.add(new PosicaoGlobal((int) numero(linha, "posicao"), texto(linha, "usuario"),
                            (int) numero(linha, "pontuacao"), Dificuldade.valueOf(texto(linha, "dificuldade")),
                            Local.valueOf(texto(linha, "local")), TipoMissao.valueOf(texto(linha, "tipoMissao"))));
                } catch (IllegalArgumentException erro) {
                    throw invalida();
                }
            }
            return List.copyOf(posicoes);
        });
    }

    @Override
    public void close() {
        rede.shutdownNow();
    }

    private <T> CompletableFuture<T> agendar(Supplier<T> chamada) {
        return CompletableFuture.supplyAsync(chamada, rede);
    }

    private static String credenciais(String usuario, String senha) {
        return "{\"usuario\":" + Json.texto(usuario) + ",\"senha\":" + Json.texto(senha) + "}";
    }

    private Object pedir(String metodo, String rota, String corpo, String token) {
        HttpURLConnection conexao = null;
        try {
            conexao = (HttpURLConnection) URI.create(base + rota).toURL().openConnection();
            conexao.setRequestMethod(metodo);
            conexao.setConnectTimeout(esperaEmMilissegundos);
            conexao.setReadTimeout(esperaEmMilissegundos);
            conexao.setInstanceFollowRedirects(false);
            conexao.setRequestProperty("Accept", "application/json");
            if (token != null) {
                conexao.setRequestProperty("Authorization", "Bearer " + token);
            }
            if (corpo != null) {
                byte[] bytes = corpo.getBytes(StandardCharsets.UTF_8);
                conexao.setDoOutput(true);
                conexao.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conexao.setFixedLengthStreamingMode(bytes.length);
                try (OutputStream saida = conexao.getOutputStream()) {
                    saida.write(bytes);
                }
            }
            int status = conexao.getResponseCode();
            String resposta = ler(status >= 400 ? conexao.getErrorStream() : conexao.getInputStream());
            if (status >= 200 && status < 300) {
                return resposta.trim().isEmpty() ? null : interpretar(resposta);
            }
            if (status == 401) {
                sessao.fechar();
            }
            throw erroDaApi(status, resposta);
        } catch (IOException | IllegalStateException erro) {
            throw new FalhaDoRanking("SEM_CONEXAO", "Servidor indisponível. O ranking local continua funcionando.");
        } catch (IllegalArgumentException erro) {
            throw new FalhaDoRanking("VALIDACAO", "Endereço do servidor inválido.");
        } finally {
            if (conexao != null) {
                conexao.disconnect();
            }
        }
    }

    private static String ler(InputStream entrada) throws IOException {
        if (entrada == null) {
            return "";
        }
        // Sem InputStream.readNBytes, que nao existe nas versoes antigas do Android.
        try (entrada) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] bloco = new byte[4096];
            int lidos;
            while ((lidos = entrada.read(bloco)) > 0 && bytes.size() < 1_000_000) {
                bytes.write(bloco, 0, lidos);
            }
            return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static Object interpretar(String resposta) {
        try {
            return Json.ler(resposta);
        } catch (IllegalArgumentException erro) {
            throw invalida();
        }
    }

    /** Formato único de erro: {codigo, mensagem, campos[{campo, erro}]}. */
    private static FalhaDoRanking erroDaApi(int status, String resposta) {
        try {
            Map<?, ?> corpo = objeto(Json.ler(resposta));
            StringBuilder mensagem = new StringBuilder(texto(corpo, "mensagem"));
            if (corpo.get("campos") instanceof List<?> campos) {
                for (Object item : campos) {
                    Map<?, ?> campo = objeto(item);
                    mensagem.append("; ").append(texto(campo, "campo")).append(": ").append(texto(campo, "erro"));
                }
            }
            return new FalhaDoRanking(texto(corpo, "codigo"), mensagem.toString());
        } catch (IllegalArgumentException | FalhaDoRanking erro) {
            return new FalhaDoRanking("RESPOSTA_INVALIDA", "O servidor respondeu com o erro " + status + ".");
        }
    }

    private static FalhaDoRanking invalida() {
        return new FalhaDoRanking("RESPOSTA_INVALIDA", "Resposta inesperada do servidor.");
    }

    private static Map<?, ?> objeto(Object valor) {
        if (valor instanceof Map<?, ?> mapa) {
            return mapa;
        }
        throw invalida();
    }

    private static String texto(Map<?, ?> mapa, String campo) {
        if (mapa.get(campo) instanceof String valor) {
            return valor;
        }
        throw invalida();
    }

    private static long numero(Map<?, ?> mapa, String campo) {
        if (mapa.get(campo) instanceof Double valor) {
            return valor.longValue();
        }
        throw invalida();
    }
}
