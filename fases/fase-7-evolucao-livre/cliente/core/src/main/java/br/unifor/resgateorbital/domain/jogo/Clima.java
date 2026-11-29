package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Sorte;

/**
 * Fenômenos do céu além da tempestade de poeira. Alterna calmaria e um evento; a escolha usa sorte com
 * semente, e o tempo entra por parâmetro.
 */
public final class Clima {
    public enum Tipo {
        CALMO("Céu calmo", ""),
        REDEMOINHO("Redemoinho de poeira", "Redemoinho à vista: não fique no caminho"),
        METEOROS("Chuva de meteoros", "Chuva de meteoros: saia dos círculos vermelhos"),
        RADIACAO("Tempestade solar", "Tempestade solar: a energia cai fora de abrigo"),
        NEVE("Neve de gás carbônico", "Neve de CO2: o frio gasta a energia");

        public final String nome;
        public final String aviso;

        Tipo(String nome, String aviso) {
            this.nome = nome;
            this.aviso = aviso;
        }
    }

    public static final double DURACAO = 24;
    public static final double CALMARIA = 40;

    private final Sorte sorte;
    private Tipo atual = Tipo.CALMO;
    private double resta = CALMARIA;

    public Clima(int semente) {
        this.sorte = new Sorte(semente);
    }

    public Tipo atual() {
        return atual;
    }

    /**
     * @param gelo verdadeiro no Polo Sul, onde neva
     * @param semAtmosfera verdadeiro nas luas, onde não há vento nem neve
     * @return o fenômeno que acabou de começar, ou nulo
     */
    public Tipo atualizar(double dt, boolean gelo, boolean semAtmosfera) {
        resta -= dt;
        if (resta > 0) {
            return null;
        }
        if (atual != Tipo.CALMO) {
            atual = Tipo.CALMO;
            resta = CALMARIA;
            return null;
        }
        Tipo[] opcoes = semAtmosfera ? new Tipo[] {Tipo.METEOROS, Tipo.RADIACAO}
                : gelo ? new Tipo[] {Tipo.NEVE, Tipo.METEOROS, Tipo.RADIACAO}
                : new Tipo[] {Tipo.REDEMOINHO, Tipo.METEOROS, Tipo.RADIACAO};
        return comecar(opcoes[Math.min(opcoes.length - 1, (int) (sorte.proximo() * opcoes.length))]);
    }

    /** Começa um fenômeno na hora (missão ou demonstração). */
    public Tipo comecar(Tipo tipo) {
        atual = tipo;
        resta = tipo == Tipo.CALMO ? CALMARIA : DURACAO;
        return tipo;
    }

    /** Passa para o fenômeno seguinte da lista. */
    public Tipo proximo() {
        return comecar(Tipo.values()[(atual.ordinal() + 1) % Tipo.values().length]);
    }

    /** Energia do traje perdida por segundo, ao ar livre. */
    public double energiaPorSegundo() {
        return atual == Tipo.RADIACAO ? 1.2 : atual == Tipo.NEVE ? 0.5 : 0;
    }
}
