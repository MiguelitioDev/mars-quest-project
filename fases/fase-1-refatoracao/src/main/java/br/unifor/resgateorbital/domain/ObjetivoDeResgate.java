package br.unifor.resgateorbital.domain;

public enum ObjetivoDeResgate {
    AO_MENOS_UM {
        @Override public boolean cumprido(long aBordo, int total) { return aBordo > 0; }
    },
    TODOS {
        @Override public boolean cumprido(long aBordo, int total) { return aBordo > 0 && aBordo == total; }
    };

    public abstract boolean cumprido(long aBordo, int total);

    public static ObjetivoDeResgate para(TipoMissao tipo) {
        return tipo == TipoMissao.EVACUACAO ? TODOS : AO_MENOS_UM;
    }
}
