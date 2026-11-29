package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Vetor3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * As armas de energia do astronauta. O tiro vai para onde a mira aponta: a linha que sai do olho (a câmera)
 * e passa pelo centro da tela decide o ponto; o feixe sai do astronauta até ele. Tempo entra por parâmetro.
 */
public final class Arsenal {
    /** Alcance em metros, intervalo em segundos, dano, meio ângulo em graus, carga gasta e raio da explosão. */
    public enum Arma {
        PISTOLA("Pistola de pulso", 34, 0.28, 1, 0, 5, 0),
        ESPALHADOR("Espalhador", 14, 0.75, 2, 20, 15, 0),
        CANHAO("Canhão de íons", 45, 1.4, 6, 0, 32, 5);

        public final String nome;
        public final double alcance;
        public final double intervalo;
        public final int dano;
        public final double abertura;
        public final double carga;
        public final double explosao;

        Arma(String nome, double alcance, double intervalo, int dano, double abertura, double carga,
                double explosao) {
            this.nome = nome;
            this.alcance = alcance;
            this.intervalo = intervalo;
            this.dano = dano;
            this.abertura = abertura;
            this.carga = carga;
            this.explosao = explosao;
        }
    }

    /** O que um disparo fez: onde o feixe termina, quem foi atingido e quem acabou de ser neutralizado. */
    public record Disparo(Arma arma, Vetor3 fim, List<Alvo> atingidos, List<Alvo> neutralizados) {
    }

    public static final double CARGA_MAXIMA = 100;
    private static final double RECARGA_POR_SEGUNDO = 16;
    /** Folga da mira, que cresce um pouco com a distância para acertar o que parece estar sob a cruz. */
    private static final double FOLGA = 0.25;
    private static final double FOLGA_POR_METRO = 0.012;

    private Arma atual = Arma.PISTOLA;
    private double carga = CARGA_MAXIMA;
    private double espera;

    public Arma atual() {
        return atual;
    }

    public double carga() {
        return carga;
    }

    public void escolher(Arma arma) {
        atual = arma;
    }

    public void atualizar(double dt) {
        espera = Math.max(0, espera - dt);
        carga = Math.min(CARGA_MAXIMA, carga + RECARGA_POR_SEGUNDO * dt);
    }

    /**
     * @param origem de onde sai o feixe, junto ao astronauta
     * @param olho posição da câmera
     * @param olhar para onde a câmera aponta (o centro da tela)
     * @param solido verdadeiro nos pontos que param o tiro, como o chão
     * @return nulo enquanto a arma recarrega ou sem carga
     */
    public Disparo disparar(Vetor3 origem, Vetor3 olho, Vetor3 olhar, List<? extends Alvo> alvos,
            Predicate<Vetor3> solido) {
        if (espera > 0 || carga < atual.carga) {
            return null;
        }
        espera = atual.intervalo;
        carga -= atual.carga;
        Vetor3 mira = olhar.copia().normalizar();
        // O que fica entre a câmera e o astronauta não conta.
        double inicio = Math.max(0, origem.copia().subtrair(olho).ponto(mira));
        Alvo mirado = null;
        double maisPerto = Double.MAX_VALUE;
        for (Alvo alvo : alvos) {
            if (!alvo.podeSerAtingido() || alvo.centro().distancia(origem) > atual.alcance + alvo.raio()) {
                continue;
            }
            Vetor3 ate = alvo.centro().subtrair(olho);
            double ao = ate.ponto(mira);
            double fora = ate.somar(mira, -ao).tamanho();
            if (ao > inicio && ao < maisPerto && fora <= alvo.raio() + FOLGA + ao * FOLGA_POR_METRO) {
                mirado = alvo;
                maisPerto = ao;
            }
        }
        Vetor3 fim = mirado != null ? mirado.centro() : pontoDaMira(origem, olho, mira, inicio, solido);
        List<Alvo> atingidos = new ArrayList<>();
        if (atual == Arma.ESPALHADOR) {
            Vetor3 rumo = fim.copia().subtrair(origem).normalizar();
            double limite = Math.cos(Math.toRadians(atual.abertura));
            for (Alvo alvo : alvos) {
                Vetor3 ate = alvo.centro().subtrair(origem);
                if (alvo.podeSerAtingido() && ate.tamanho() <= atual.alcance + alvo.raio()
                        && (alvo == mirado || ate.normalizar().ponto(rumo) >= limite)) {
                    atingidos.add(alvo);
                }
            }
        } else {
            if (mirado != null) {
                atingidos.add(mirado);
            }
            if (atual.explosao > 0) {
                for (Alvo alvo : alvos) {
                    if (alvo != mirado && alvo.podeSerAtingido()
                            && alvo.centro().distancia(fim) <= atual.explosao + alvo.raio()) {
                        atingidos.add(alvo);
                    }
                }
            }
        }
        List<Alvo> neutralizados = new ArrayList<>();
        for (Alvo alvo : atingidos) {
            if (alvo.atingir(atual.dano)) {
                neutralizados.add(alvo);
            }
        }
        return new Disparo(atual, fim, List.copyOf(atingidos), List.copyOf(neutralizados));
    }

    /** Segue a linha da mira até o chão ou até o alcance da arma. */
    private Vetor3 pontoDaMira(Vetor3 origem, Vetor3 olho, Vetor3 mira, double inicio, Predicate<Vetor3> solido) {
        Vetor3 ponto = olho.copia().somar(mira, inicio + 0.5);
        for (double d = inicio + 0.5; d < inicio + atual.alcance + 2; d += 0.4) {
            ponto = olho.copia().somar(mira, d);
            if (ponto.distancia(origem) >= atual.alcance || solido.test(ponto)) {
                break;
            }
        }
        return ponto;
    }
}
