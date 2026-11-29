package br.unifor.resgateorbital.domain.anim;

import br.unifor.resgateorbital.domain.geo.Giro;

/** Um movimento gravado: a cada quadro, o giro de cada osso em relacao ao pai. */
public final class Clipe {
    private final double duracao;
    private final boolean repete;
    private final float[][] quadros;
    private static final int POR_OSSO = 4;
    private static final int OSSOS = Osso.values().length;
    /** Depois dos giros: deslocamento do quadril em x e z e altura dos pes no ar. */
    static final int FLOATS_POR_QUADRO = OSSOS * POR_OSSO + 3;

    Clipe(double duracao, boolean repete, float[][] quadros) {
        this.duracao = duracao;
        this.repete = repete;
        this.quadros = quadros;
    }

    /** Segundos. */
    public double duracao() {
        return duracao;
    }

    /** Quadro anterior, quadro seguinte e quanto ja se andou de um para o outro. */
    private double[] posicao(double fase) {
        int n = quadros.length;
        double f = repete ? (fase - Math.floor(fase)) * n : Math.max(0, Math.min(1, fase)) * (n - 1);
        int a = Math.min(n - 1, (int) f);
        int b = repete ? (a + 1) % n : Math.min(n - 1, a + 1);
        return new double[] {a, b, f - a};
    }

    /**
     * Soma, com um peso, a pose de uma fracao do movimento (0 = comeco, 1 = fim).
     *
     * @param soma quatro numeros por osso
     * @param extras deslocamento do quadril em x e z e altura dos pes no ar
     */
    void somar(double fase, double peso, double[] soma, double[] extras) {
        double[] p = posicao(fase);
        float[] a = quadros[(int) p[0]];
        float[] b = quadros[(int) p[1]];
        for (int o = 0; o < OSSOS; o++) {
            int i = o * POR_OSSO;
            double sinal = a[i] * b[i] + a[i + 1] * b[i + 1] + a[i + 2] * b[i + 2] + a[i + 3] * b[i + 3] < 0 ? -1 : 1;
            double x = a[i] + (sinal * b[i] - a[i]) * p[2];
            double y = a[i + 1] + (sinal * b[i + 1] - a[i + 1]) * p[2];
            double z = a[i + 2] + (sinal * b[i + 2] - a[i + 2]) * p[2];
            double w = a[i + 3] + (sinal * b[i + 3] - a[i + 3]) * p[2];
            Giros.somar(soma, o, x, y, z, w, peso);
        }
        for (int k = 0; k < 3; k++) {
            int i = OSSOS * POR_OSSO + k;
            extras[k] += (a[i] + (b[i] - a[i]) * p[2]) * peso;
        }
    }

    /** Operacoes sobre uma lista de giros acumulados. */
    static final class Giros {
        private Giros() {
        }

        /** Acrescenta um giro a media; o sinal e acertado para os dois apontarem para o mesmo lado. */
        static void somar(double[] soma, int osso, double x, double y, double z, double w, double peso) {
            int i = osso * 4;
            double sinal = soma[i] * x + soma[i + 1] * y + soma[i + 2] * z + soma[i + 3] * w < 0 ? -peso : peso;
            soma[i] += x * sinal;
            soma[i + 1] += y * sinal;
            soma[i + 2] += z * sinal;
            soma[i + 3] += w * sinal;
        }

        /** A media vira um giro; sem nada somado, fica o repouso. */
        static Giro media(double[] soma, int osso, Giro saida) {
            int i = osso * 4;
            double n = Math.sqrt(soma[i] * soma[i] + soma[i + 1] * soma[i + 1] + soma[i + 2] * soma[i + 2]
                    + soma[i + 3] * soma[i + 3]);
            if (n < 1e-6) {
                saida.x = 0;
                saida.y = 0;
                saida.z = 0;
                saida.w = 1;
            } else {
                saida.x = soma[i] / n;
                saida.y = soma[i + 1] / n;
                saida.z = soma[i + 2] / n;
                saida.w = soma[i + 3] / n;
            }
            return saida;
        }
    }
}
