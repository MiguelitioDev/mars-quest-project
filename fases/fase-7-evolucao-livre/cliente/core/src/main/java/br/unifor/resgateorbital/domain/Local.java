package br.unifor.resgateorbital.domain;

public enum Local {
    BASE_ARES("Base Ares", TipoDeLocal.REGIAO_MARTE, 3.7f, 4.5f, 1f, .8f, 300, false, true, 5),
    OLYMPUS_MONS("Olympus Mons", TipoDeLocal.REGIAO_MARTE, 3.7f, 4.5f, 1f, .8f, 600, false, true, 18),
    VALLES_MARINERIS("Valles Marineris", TipoDeLocal.REGIAO_MARTE, 3.7f, 4.5f, 1f, .8f, 600, false, true, 14),
    POLO_SUL("Polo Sul", TipoDeLocal.REGIAO_MARTE, 3.7f, 4.5f, .35f, .8f, 700, false, true, 6),
    PLANICIE_HELLAS("Planície de Hellas", TipoDeLocal.REGIAO_MARTE, 3.7f, 4.5f, 1f, .8f, 600, false, true, 4),
    FOBOS("Fobos", TipoDeLocal.LUA, 1f, 2.8f, .8f, .1f, 900, true, false, 8),
    DEIMOS("Deimos", TipoDeLocal.LUA, .7f, 2.4f, .8f, .1f, 1500, true, false, 6),
    ESTACAO_ORBITAL("Estação Orbital Marte I", TipoDeLocal.ESTACAO, .5f, 2f, .9f, .05f, 750, true, false, 0);

    private final String nomeExibicao;
    private final TipoDeLocal tipo;
    private final float gravidade, velocidadeDePulo, atrito, arrastoDaNave, distanciaDeViagem;
    private final boolean exigeAncoragem, oxigenioIlimitadoDosResgatados;
    private final float relevoMaximo;

    Local(String nomeExibicao, TipoDeLocal tipo, float gravidade, float velocidadeDePulo,
          float atrito, float arrastoDaNave, float distanciaDeViagem, boolean exigeAncoragem,
          boolean oxigenioIlimitadoDosResgatados, float relevoMaximo) {
        this.nomeExibicao = nomeExibicao; this.tipo = tipo; this.gravidade = gravidade;
        this.velocidadeDePulo = velocidadeDePulo; this.atrito = atrito; this.arrastoDaNave = arrastoDaNave;
        this.distanciaDeViagem = distanciaDeViagem; this.exigeAncoragem = exigeAncoragem;
        this.oxigenioIlimitadoDosResgatados = oxigenioIlimitadoDosResgatados; this.relevoMaximo = relevoMaximo;
    }

    public TipoDeLocal tipo() { return tipo; }
    public String nomeExibicao() { return nomeExibicao; }
    public float gravidade() { return gravidade; }
    public float velocidadeDePulo() { return velocidadeDePulo; }
    public float atrito() { return atrito; }
    public float arrastoDaNave() { return arrastoDaNave; }
    public float distanciaDeViagem() { return distanciaDeViagem; }
    public boolean exigeAncoragem() { return exigeAncoragem; }
    public boolean oxigenioIlimitadoDosResgatados() { return oxigenioIlimitadoDosResgatados; }
    float relevoMaximo() { return relevoMaximo; }
}
