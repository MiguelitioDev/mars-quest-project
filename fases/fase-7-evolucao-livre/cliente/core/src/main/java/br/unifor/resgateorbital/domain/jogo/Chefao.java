package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Vetor3;

/**
 * O chefão de Olympus Mons: persegue o astronauta a pé, avisa um segundo antes de golpear e fica mais rápido
 * abaixo da metade da vida.
 */
public final class Chefao extends Andarilho implements Alvo {
    public static final int VIDA_MAXIMA = 90;
    public static final double ALCANCE_DE_VISAO = 55;
    public static final double ALCANCE_DO_GOLPE = 7.5;
    public static final double AVISO = 1;
    public static final double DANO_DO_GOLPE = 28;
    private static final double INICIO_DO_GOLPE = 6.5;

    private final Vetor3 posto = new Vetor3();
    private int vida = VIDA_MAXIMA;
    private double preparo;
    private double descanso;

    public Chefao(Vetor3 posto) {
        this.posto.set(posto);
        this.posicao.set(posto);
    }

    /**
     * Avança um quadro.
     *
     * @return o dano que o golpe causou agora, ou zero
     */
    public double atualizar(double dt, Caminhada caminhada, Andarilho jogador, boolean jogadorFora) {
        if (!vivo()) {
            return 0;
        }
        descanso = Math.max(0, descanso - dt);
        double distancia = posicao.distancia(jogador.posicao);
        Vetor3 desejo = new Vetor3();
        double golpe = 0;
        if (preparo > 0) {
            preparo -= dt;
            if (preparo <= 0) {
                preparo = 0;
                descanso = furioso() ? 1.2 : 2.2;
                golpe = jogadorFora && distancia <= ALCANCE_DO_GOLPE ? DANO_DO_GOLPE : 0;
            }
        } else if (jogadorFora && distancia < ALCANCE_DE_VISAO) {
            if (distancia > INICIO_DO_GOLPE - 0.8) {
                desejo.set(jogador.posicao).subtrair(posicao).noPlano(cima).comTamanho(furioso() ? 4.4 : 2.9);
            }
            if (distancia <= INICIO_DO_GOLPE && descanso == 0) {
                preparo = AVISO;
            }
        } else if (posicao.distancia(posto) > 2) {
            desejo.set(posto).subtrair(posicao).noPlano(cima).comTamanho(2);
        }
        caminhada.mover(this, dt, desejo, false);
        if (jogadorFora && distancia < ALCANCE_DE_VISAO) {
            caminhada.orientar(this, dt, jogador.posicao.copia().subtrair(posicao));
        }
        return golpe;
    }

    public boolean preparandoGolpe() {
        return preparo > 0;
    }

    public boolean furioso() {
        return vida * 2 < VIDA_MAXIMA;
    }

    public int vida() {
        return vida;
    }

    public boolean vivo() {
        return vida > 0;
    }

    @Override
    public Vetor3 centro() {
        return posicao.copia().somar(cima, 2.2);
    }

    @Override
    public double raio() {
        return 1.5;
    }

    @Override
    public boolean podeSerAtingido() {
        return vivo();
    }

    @Override
    public boolean atingir(int pontos) {
        if (!vivo() || pontos <= 0) {
            return false;
        }
        vida = Math.max(0, vida - pontos);
        return vida == 0;
    }

    @Override
    public double fracaoDeVida() {
        return (double) vida / VIDA_MAXIMA;
    }
}
