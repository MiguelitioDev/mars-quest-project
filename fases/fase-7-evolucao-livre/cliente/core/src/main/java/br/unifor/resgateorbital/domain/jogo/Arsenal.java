package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Vetor3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * As armas de energia do astronauta. Elas desligam os alienígenas por um tempo; guardiões e aliados não são
 * alvo. Tempo entra por parâmetro, sem relógio real.
 */
public final class Arsenal {
    /** Alcance em metros, intervalo em segundos, dano, meio ângulo em graus, carga gasta e raio da explosão. */
    public enum Arma {
        PISTOLA("Pistola de pulso", 26, 0.3, 1, 9, 6, 0),
        ESPALHADOR("Espalhador", 11, 0.75, 2, 32, 16, 0),
        CANHAO("Canhão de íons", 34, 1.4, 4, 6, 34, 5);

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

    /** O que um disparo fez: onde o feixe termina, quem foi atingido e quantos acabaram de desligar. */
    public record Disparo(Arma arma, Vetor3 fim, List<Zelador> atingidos, int desligados) {
    }

    public static final double CARGA_MAXIMA = 100;
    private static final double RECARGA_POR_SEGUNDO = 14;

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
     * Atira para a frente.
     *
     * @param direcao para onde mirar, de qualquer tamanho
     * @return nulo enquanto a arma recarrega ou sem carga
     */
    public Disparo disparar(Vetor3 origem, Vetor3 direcao, Vetor3 cima, List<Zelador> alvos) {
        if (espera > 0 || carga < atual.carga) {
            return null;
        }
        espera = atual.intervalo;
        carga -= atual.carga;
        Vetor3 mira = direcao.copia().noPlano(cima).normalizar();
        double limite = Math.cos(Math.toRadians(atual.abertura));
        List<Zelador> naMira = new ArrayList<>(alvos.stream().filter(z -> podeAtingir(z)
                && z.posicao.distancia(origem) <= atual.alcance && alinhamento(z, origem, mira, cima) >= limite)
                .sorted(Comparator.comparingDouble((Zelador z) -> z.posicao.distancia(origem))).toList());
        List<Zelador> atingidos = new ArrayList<>();
        if (atual == Arma.ESPALHADOR) {
            atingidos.addAll(naMira);
        } else if (!naMira.isEmpty()) {
            Zelador primeiro = naMira.get(0);
            atingidos.add(primeiro);
            if (atual.explosao > 0) {
                for (Zelador z : alvos) {
                    if (z != primeiro && podeAtingir(z) && z.posicao.distancia(primeiro.posicao) <= atual.explosao) {
                        atingidos.add(z);
                    }
                }
            }
        }
        Vetor3 fim = atingidos.isEmpty() ? origem.copia().somar(mira, atual.alcance)
                : atingidos.get(0).posicao.copia().somar(cima, 0.7);
        int desligados = 0;
        for (Zelador z : atingidos) {
            if (z.atingir(atual.dano)) {
                desligados++;
            }
        }
        return new Disparo(atual, fim, List.copyOf(atingidos), desligados);
    }

    private static boolean podeAtingir(Zelador z) {
        return z.acordado && !z.aliado && !z.guarda() && z.desligado == 0;
    }

    private static double alinhamento(Zelador z, Vetor3 origem, Vetor3 mira, Vetor3 cima) {
        Vetor3 ate = z.posicao.copia().subtrair(origem).noPlano(cima);
        return ate.tamanho() < 0.5 ? 1 : ate.normalizar().ponto(mira);
    }
}
