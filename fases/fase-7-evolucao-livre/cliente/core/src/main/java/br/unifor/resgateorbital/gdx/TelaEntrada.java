package br.unifor.resgateorbital.gdx;

import br.unifor.resgateorbital.application.EntradaRanking;
import br.unifor.resgateorbital.application.FalhaDoRanking;
import br.unifor.resgateorbital.application.RankingGlobal;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Estado da tela de conta: campos digitados, cadastro, login e envio da partida. Não desenha nada; os
 * resultados da rede voltam pela thread da interface.
 */
public final class TelaEntrada {
    public enum Campo { SERVIDOR, USUARIO, SENHA }

    private static final int LIMITE = 80;

    private final Function<String, RankingGlobal> fabrica;
    private final Executor naInterface;
    private final Map<Campo, StringBuilder> valores = new EnumMap<>(Campo.class);
    private Campo foco = Campo.USUARIO;
    private RankingGlobal conexao;
    private String enderecoDaConexao = "";
    private String jogador = "";
    private String aviso = "Entre para publicar no ranking global ou jogue como convidado.";
    private boolean ocupado;

    public TelaEntrada(String servidor, Function<String, RankingGlobal> fabrica, Executor naInterface) {
        this.fabrica = fabrica;
        this.naInterface = naInterface;
        for (Campo campo : Campo.values()) {
            valores.put(campo, new StringBuilder());
        }
        valores.get(Campo.SERVIDOR).append(servidor);
    }

    public String valor(Campo campo) {
        String texto = valores.get(campo).toString();
        return campo == Campo.SENHA ? new String(new char[texto.length()]).replace((char) 0, (char) 42) : texto;
    }

    public Campo foco() {
        return foco;
    }

    public void focar(Campo campo) {
        foco = campo;
    }

    public void proximoCampo() {
        foco = Campo.values()[(foco.ordinal() + 1) % Campo.values().length];
    }

    /** Texto vindo do teclado; o retrocesso apaga e outros caracteres de controle são ignorados. */
    public void digitar(CharSequence texto) {
        StringBuilder campo = valores.get(foco);
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c == '\b') {
                if (campo.length() > 0) {
                    campo.setLength(campo.length() - 1);
                }
            } else if (c >= 32 && c != 127 && campo.length() < LIMITE) {
                campo.append(c);
            }
        }
    }

    public String aviso() {
        return aviso;
    }

    public boolean ocupado() {
        return ocupado;
    }

    public boolean conectado() {
        return conexao != null && conexao.autenticado();
    }

    /** Nome usado no ranking local. */
    public String jogador() {
        return conectado() ? jogador : "Convidado";
    }

    /** Conexão do endereço digitado; trocar o endereço encerra a sessão anterior. */
    public RankingGlobal conexao() {
        String endereco = valores.get(Campo.SERVIDOR).toString().trim();
        if (conexao == null || !endereco.equals(enderecoDaConexao)) {
            conexao = fabrica.apply(endereco);
            enderecoDaConexao = endereco;
        }
        return conexao;
    }

    public void cadastrar() {
        String usuario = valores.get(Campo.USUARIO).toString().trim();
        String senha = valores.get(Campo.SENHA).toString();
        iniciar("Criando a conta...", c -> c.cadastrar(usuario, senha).thenCompose(v -> c.entrar(usuario, senha)),
                usuario);
    }

    public void entrar() {
        String usuario = valores.get(Campo.USUARIO).toString().trim();
        String senha = valores.get(Campo.SENHA).toString();
        iniciar("Entrando...", c -> c.entrar(usuario, senha), usuario);
    }

    public void sairDaConta() {
        if (conexao != null) {
            conexao.sair();
        }
        aviso = "Você está jogando como convidado.";
    }

    /** Publica a partida se houver sessão; o ranking local já foi gravado antes. */
    public void publicar(EntradaRanking entrada, int passageiros, int segundos, Consumer<String> avisar) {
        if (!conectado()) {
            return;
        }
        conexao.registrar(entrada, passageiros, segundos).whenComplete((v, erro) -> naInterface.execute(
                () -> avisar.accept(erro == null ? "Pontuação publicada no ranking global" : mensagem(erro))));
    }

    private void iniciar(String andamento, Function<RankingGlobal, CompletableFuture<Void>> chamada, String usuario) {
        if (ocupado) {
            return;
        }
        if (usuario.isEmpty() || valores.get(Campo.SENHA).length() == 0) {
            aviso = "Preencha usuário e senha.";
            return;
        }
        CompletableFuture<Void> resposta;
        try {
            resposta = chamada.apply(conexao());
        } catch (FalhaDoRanking falha) {
            aviso = falha.getMessage();
            return;
        }
        ocupado = true;
        aviso = andamento;
        resposta.whenComplete((v, erro) -> naInterface.execute(() -> {
            ocupado = false;
            if (erro == null) {
                jogador = usuario;
                valores.get(Campo.SENHA).setLength(0);
                aviso = "Conectado como " + usuario + ".";
            } else {
                aviso = mensagem(erro);
            }
        }));
    }

    static String mensagem(Throwable erro) {
        Throwable causa = erro instanceof CompletionException && erro.getCause() != null ? erro.getCause() : erro;
        return causa instanceof FalhaDoRanking ? causa.getMessage() : "Não foi possível falar com o servidor.";
    }
}
