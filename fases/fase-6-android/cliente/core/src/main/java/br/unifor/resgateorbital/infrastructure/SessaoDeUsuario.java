package br.unifor.resgateorbital.infrastructure;

import java.util.function.LongSupplier;

/** Token do jogador, só na memória: nunca vai para arquivo nem para o registro. */
public final class SessaoDeUsuario {
    private final LongSupplier relogio;
    private String token;
    private long expiraEm;

    public SessaoDeUsuario() {
        this(System::currentTimeMillis);
    }

    public SessaoDeUsuario(LongSupplier relogioEmMilissegundos) {
        this.relogio = relogioEmMilissegundos;
    }

    synchronized void abrir(String novoToken, long expiraEmSegundos) {
        token = novoToken;
        expiraEm = relogio.getAsLong() + expiraEmSegundos * 1000;
    }

    synchronized void fechar() {
        token = null;
    }

    /** O token, ou nulo se não há sessão ou ela venceu. */
    synchronized String token() {
        if (token != null && relogio.getAsLong() >= expiraEm) {
            token = null;
        }
        return token;
    }
}
