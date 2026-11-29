package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Vetor3;

/** Um jardineiro antigo: patrulha, vai atras de quem tem bateria e desliga por um tempo com o pulso. */
public final class Zelador extends Andarilho implements Alvo {
    public static final double ALCANCE_DE_VISAO = 14;
    public static final double ALCANCE_DE_DRENAGEM = 2.3;
    public static final double TEMPO_DESLIGADO = 9;

    private final Vetor3 posto = new Vetor3();
    /** Guardioes nao perseguem ninguem. */
    private final boolean guarda;
    public boolean acordado = true;
    public boolean aliado;
    public double desligado;
    private double ronda;

    /** Dano de arma que o desliga. */
    public static final int RESISTENCIA = 8;

    @Override
    public Vetor3 centro() {
        return posicao.copia().somar(cima, 0.8);
    }

    @Override
    public double raio() {
        return 0.75;
    }

    @Override
    public boolean podeSerAtingido() {
        return acordado && !aliado && !guarda && desligado == 0;
    }

    @Override
    public double fracaoDeVida() {
        return desligado > 0 ? 0 : 1 - (double) dano / RESISTENCIA;
    }
    private int dano;

    public boolean guarda() {
        return guarda;
    }

    /** Tiro de arma. Devolve verdadeiro quando o dano acumulado acaba de desligar o alienigena. */
    @Override
    public boolean atingir(int pontos) {
        if (!acordado || aliado || desligado > 0) {
            return false;
        }
        dano += pontos;
        if (dano < RESISTENCIA) {
            return false;
        }
        dano = 0;
        return desativar();
    }

    public Zelador(Vetor3 posto, boolean guarda) {
        this.posto.set(posto);
        this.posicao.set(posto);
        this.guarda = guarda;
    }

    /** Avanca um quadro. Devolve verdadeiro se esta drenando a energia do jogador. */
    public boolean atualizar(double dt, Caminhada caminhada, Andarilho jogador, boolean jogadorFora) {
        desligado = Math.max(0, desligado - dt);
        Vetor3 desejo = new Vetor3();
        boolean drenando = false;
        if (acordado && desligado == 0) {
            double distancia = posicao.distancia(jogador.posicao);
            if (!aliado && !guarda && jogadorFora && distancia < ALCANCE_DE_VISAO) {
                if (distancia > 1.6) {
                    desejo.set(jogador.posicao).subtrair(posicao).noPlano(cima).comTamanho(3.5);
                }
                drenando = distancia < ALCANCE_DE_DRENAGEM;
            } else {
                // Ronda curta em volta do posto.
                ronda += dt * 0.35;
                Vetor3 alvo = posto.copia().somar(new Vetor3(Math.cos(ronda), 0, Math.sin(ronda)).noPlano(cima),
                        guarda ? 0.2 : 5);
                desejo.set(alvo).subtrair(posicao).noPlano(cima);
                desejo.comTamanho(Math.min(1.3, desejo.tamanho()));
            }
        }
        caminhada.mover(this, dt, desejo, false);
        if (drenando) {
            caminhada.orientar(this, dt, jogador.posicao.copia().subtrair(posicao));
        }
        return drenando;
    }

    /**
     * Pulso de reparo. Devolve verdadeiro quando o robo estava ligado e acaba de desligar, para a missao
     * contar mesmo que ele ja tenha caido antes (senao o passo poderia ficar impossivel).
     */
    public boolean desativar() {
        if (!acordado || aliado) {
            return false;
        }
        boolean estavaLigado = desligado == 0;
        desligado = TEMPO_DESLIGADO;
        return estavaLigado;
    }
}
