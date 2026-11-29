package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Mat;

import java.util.function.ToIntFunction;

/** Combustivel, casco, oxigenio e energia. */
public final class Recursos {
    /** O que esta acontecendo neste quadro. */
    public static final class Situacao {
        public boolean voando;
        public boolean turbo;
        public boolean foraDaNave;
        public boolean escuro;
        public boolean frio;
        public boolean vazamento;
        public boolean drenado;
        /** Energia por segundo que o clima tira de quem esta ao ar livre. */
        public double gastoDoClima;
    }

    public static final double VIDA_MAXIMA = 100;
    private double vida = VIDA_MAXIMA;

    public double vida() {
        return vida;
    }

    /** Dano no corpo: golpes, quedas, meteoros e redemoinhos. */
    public void machucar(double dano) {
        vida = Math.max(0, vida - dano);
    }

    private final ToIntFunction<Melhoria> nivel;
    private double combustivel = 82;
    private double casco = 100;
    private double oxigenio = 100;
    public static final double ENERGIA_MAXIMA = 100;
    private double energia = ENERGIA_MAXIMA;
    /** Nivel de alerta de ar ja anunciado: 0 nenhum, 1 baixo, 2 critico. */
    private int avisado;

    public Recursos(ToIntFunction<Melhoria> nivel) {
        this.nivel = nivel;
    }

    public double combustivelMaximo() {
        return 100 + 25 * nivel.applyAsInt(Melhoria.TANQUE);
    }

    public double cascoMaximo() {
        return 100 + 25 * nivel.applyAsInt(Melhoria.CASCO);
    }

    public void atualizar(double dt, Situacao s) {
        double gasto = 0;
        if (s.voando) {
            gasto = s.turbo ? 0.35 : 0.08;
        }
        if (s.vazamento) {
            gasto += 1;
        }
        combustivel = Mat.limitar(combustivel - dt * gasto, 0, combustivelMaximo());
        double ar = s.foraDaNave ? -0.45 : 8;
        if (s.foraDaNave && energia <= 0) {
            ar -= 0.8;
        }
        if (s.drenado) {
            ar -= 3;
        }
        oxigenio = Mat.limitar(oxigenio + dt * ar, 0, 100);
        double carga = s.escuro ? s.foraDaNave ? -0.5 : 0 : 0.9;
        if (s.frio && s.foraDaNave) {
            carga -= 1.2 * (1 - 0.25 * nivel.applyAsInt(Melhoria.AQUECEDOR));
        }
        if (s.drenado) {
            carga -= 7;
        }
        if (s.foraDaNave) {
            carga -= s.gastoDoClima;
        }
        energia = Mat.limitar(energia + dt * carga, 0, ENERGIA_MAXIMA);
        // Dentro da nave ou de um abrigo o corpo se recupera; um alien grudado machuca.
        vida = Mat.limitar(vida + dt * (s.drenado ? -4 : s.foraDaNave ? 0.6 : 8), 0, VIDA_MAXIMA);
    }

    /** Dano no casco por impacto ou rocha, ja descontando o trem de pouso reforcado. */
    public void danificar(double dano) {
        casco = Math.max(0, casco - dano * (1 - 0.2 * nivel.applyAsInt(Melhoria.TREM)));
    }

    public void ferir(double oxigenioPerdido) {
        oxigenio = Math.max(0, oxigenio - oxigenioPerdido);
    }

    public void abastecer(double quanto) {
        combustivel = Math.min(combustivelMaximo(), combustivel + quanto);
    }

    /** Servico da base: tanque cheio, casco inteiro e energia carregada. */
    public void manutencao() {
        combustivel = combustivelMaximo();
        casco = cascoMaximo();
        energia = ENERGIA_MAXIMA;
        vida = VIDA_MAXIMA;
        encherOxigenio();
    }

    /** Alerta que acabou de acontecer, para anunciar uma vez so. */
    public enum AvisoDeAr { BAIXO, CRITICO }

    public static final double AR_BAIXO = 30;
    private static final double AR_CRITICO = 10;

    public AvisoDeAr avisoDeAr() {
        int nivel = oxigenio <= AR_CRITICO ? 2 : oxigenio <= AR_BAIXO ? 1 : 0;
        boolean novo = nivel > avisado;
        avisado = nivel;
        if (!novo) {
            return null;
        }
        return nivel == 2 ? AvisoDeAr.CRITICO : AvisoDeAr.BAIXO;
    }

    /** Bancada de um abrigo: remenda o casco da nave com as pecas guardadas ali. */
    public void consertarCasco() {
        casco = cascoMaximo();
    }

    /** Cilindros novos numa estacao de oxigenio. */
    public void encherOxigenio() {
        oxigenio = 100;
        avisado = 0;
    }

    /** Bateria do traje carregada num gerador. */
    public void recarregar() {
        energia = ENERGIA_MAXIMA;
    }

    /** Descanso na capsula: cuida do astronauta, nao da nave. */
    public void descansar() {
        vida = VIDA_MAXIMA;
        encherOxigenio();
        recarregar();
    }

    /** Estado seguro para tentar de novo depois de um fracasso. */
    public void recuperar() {
        manutencao();
    }

    public double combustivel() {
        return combustivel;
    }

    public double casco() {
        return casco;
    }

    public double oxigenio() {
        return oxigenio;
    }

    public double energia() {
        return energia;
    }
}
