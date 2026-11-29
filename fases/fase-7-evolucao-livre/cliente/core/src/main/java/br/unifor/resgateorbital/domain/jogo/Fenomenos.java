package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Sorte;
import br.unifor.resgateorbital.domain.geo.Vetor3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.UnaryOperator;

/** O que o clima põe no chão: o redemoinho que anda e os meteoros que caem. */
public final class Fenomenos {
    /** Um meteoro marcado no chão: cai quando "resta" chega a zero e ainda brilha um instante. */
    public static final class Impacto {
        public final Vetor3 posicao;
        private double resta = AVISO_DO_METEORO;

        private Impacto(Vetor3 posicao) {
            this.posicao = posicao;
        }

        /** Segundos até cair; negativo depois da queda. */
        public double resta() {
            return resta;
        }
    }

    public static final double AVISO_DO_METEORO = 1.5;
    public static final double RAIO_DO_METEORO = 4;
    public static final double DANO_DO_METEORO = 18;
    public static final double RAIO_DO_REDEMOINHO = 4;
    private static final double DANO_DO_REDEMOINHO = 7;

    private final Sorte sorte;
    private final List<Impacto> impactos = new ArrayList<>();
    private Vetor3 redemoinho;
    private boolean dentroDoRedemoinho;
    private boolean caiuAgora;
    private double proximoMeteoro;

    public Fenomenos(int semente) {
        this.sorte = new Sorte(semente);
    }

    public List<Impacto> impactos() {
        return impactos;
    }

    /** Centro do redemoinho, ou nulo. */
    public Vetor3 redemoinho() {
        return redemoinho;
    }

    public boolean dentroDoRedemoinho() {
        return dentroDoRedemoinho;
    }

    /** Um meteoro tocou o chão neste quadro. */
    public boolean caiuAgora() {
        return caiuAgora;
    }

    public void limpar() {
        impactos.clear();
        redemoinho = null;
        dentroDoRedemoinho = false;
        caiuAgora = false;
        proximoMeteoro = 0;
    }

    /**
     * @param chao leva um ponto até o chão
     * @param exposto verdadeiro quando o astronauta está ao ar livre
     * @return o dano que o astronauta sofreu neste quadro
     */
    public double atualizar(double dt, Clima.Tipo clima, Vetor3 jogador, Vetor3 cima, boolean exposto,
            UnaryOperator<Vetor3> chao) {
        double dano = 0;
        dentroDoRedemoinho = false;
        caiuAgora = false;
        if (clima == Clima.Tipo.REDEMOINHO) {
            if (redemoinho == null) {
                redemoinho = chao.apply(perto(jogador, cima, 18, 26));
            }
            Vetor3 passo = jogador.copia().subtrair(redemoinho).noPlano(cima);
            if (passo.tamanho() > 0.5) {
                redemoinho = chao.apply(redemoinho.copia().somar(passo.comTamanho(2.4 * dt), 1));
            }
            if (exposto && jogador.distancia(redemoinho) < RAIO_DO_REDEMOINHO) {
                dentroDoRedemoinho = true;
                dano += DANO_DO_REDEMOINHO * dt;
            }
        } else {
            redemoinho = null;
        }
        if (clima == Clima.Tipo.METEOROS) {
            proximoMeteoro -= dt;
            if (proximoMeteoro <= 0) {
                proximoMeteoro = 0.9;
                impactos.add(new Impacto(chao.apply(perto(jogador, cima, 0, 14))));
            }
        }
        for (Iterator<Impacto> i = impactos.iterator(); i.hasNext();) {
            Impacto meteoro = i.next();
            boolean antes = meteoro.resta > 0;
            meteoro.resta -= dt;
            if (antes && meteoro.resta <= 0) {
                caiuAgora = true;
                if (exposto && jogador.distancia(meteoro.posicao) < RAIO_DO_METEORO) {
                    dano += DANO_DO_METEORO;
                }
            }
            if (meteoro.resta < -0.4) {
                i.remove();
            }
        }
        return dano;
    }

    /** Um ponto em volta, entre as duas distâncias, no plano do chão. */
    private Vetor3 perto(Vetor3 centro, Vetor3 cima, double minimo, double maximo) {
        Vetor3 lado = sorte.direcao().noPlano(cima).normalizar();
        return centro.copia().somar(lado, sorte.entre(minimo, maximo));
    }
}
