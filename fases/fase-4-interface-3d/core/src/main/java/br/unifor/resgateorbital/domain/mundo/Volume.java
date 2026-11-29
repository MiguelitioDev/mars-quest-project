package br.unifor.resgateorbital.domain.mundo;

import br.unifor.resgateorbital.domain.geo.Vetor3;

import java.util.BitSet;

/**
 * A forma solida de uma construcao ou da nave, tirada dos triangulos do proprio modelo: o chao em volta e
 * dividido em colunas, e cada coluna guarda em que alturas ha materia. Assim passagens ficam abertas, telhados
 * sustentam quem sobe neles e nao existe parede invisivel onde nada e desenhado.
 */
public final class Volume {
    private static final double LADO = 0.3;
    private static final double FATIA = 0.1;
    /** Obstaculo ate esta altura se sobe andando. */
    public static final double DEGRAU = 0.5;
    /** Altura do astronauta. */
    public static final double ALTURA = 1.8;
    /** Acima disto o obstaculo e teto, e nao parede. */
    private static final double OMBROS = 1.45;

    /** O que o volume faz com um personagem. */
    public static final class Contato {
        /** O personagem foi empurrado para fora de uma parede. */
        public boolean empurrou;
        /** Altura (no espaco do volume) do apoio sob os pes, ou NaN. */
        public double piso = Double.NaN;
        /** Altura do teto sobre a cabeca, ou infinito. */
        public double teto = Double.POSITIVE_INFINITY;
    }

    private final double x0;
    private final double y0;
    private final double z0;
    private final int colunasX;
    private final int colunasZ;
    private final BitSet[] colunas;
    private final double raio;

    /** A partir de uma lista de vertices em que cada um ocupa "passo" numeros, comecando pela posicao. */
    public Volume(float[] vertices, int passo) {
        this(posicoes(vertices, passo));
    }

    private static float[] posicoes(float[] vertices, int passo) {
        float[] saida = new float[vertices.length / passo * 3];
        for (int i = 0, j = 0; i < vertices.length; i += passo, j += 3) {
            System.arraycopy(vertices, i, saida, j, 3);
        }
        return saida;
    }

    /** @param triangulos nove numeros por triangulo, no espaco do proprio objeto */
    public Volume(float[] triangulos) {
        double[] menor = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
        double[] maior = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
        for (int i = 0; i < triangulos.length; i++) {
            menor[i % 3] = Math.min(menor[i % 3], triangulos[i]);
            maior[i % 3] = Math.max(maior[i % 3], triangulos[i]);
        }
        x0 = menor[0] - LADO;
        y0 = menor[1] - FATIA;
        z0 = menor[2] - LADO;
        colunasX = (int) Math.ceil((maior[0] - x0) / LADO) + 1;
        colunasZ = (int) Math.ceil((maior[2] - z0) / LADO) + 1;
        colunas = new BitSet[colunasX * colunasZ];
        raio = Math.hypot(Math.max(Math.abs(menor[0]), Math.abs(maior[0])),
                Math.max(Math.abs(menor[2]), Math.abs(maior[2])));
        for (int i = 0; i + 9 <= triangulos.length; i += 9) {
            preencher(triangulos, i);
        }
    }

    /** Marca as colunas cobertas por um triangulo, amostrando pontos bem juntos sobre ele. */
    private void preencher(float[] t, int i) {
        double ax = t[i];
        double ay = t[i + 1];
        double az = t[i + 2];
        double ux = t[i + 3] - ax;
        double uy = t[i + 4] - ay;
        double uz = t[i + 5] - az;
        double vx = t[i + 6] - ax;
        double vy = t[i + 7] - ay;
        double vz = t[i + 8] - az;
        double maiorLado = Math.max(Math.sqrt(ux * ux + uy * uy + uz * uz), Math.max(
                Math.sqrt(vx * vx + vy * vy + vz * vz),
                Math.sqrt((ux - vx) * (ux - vx) + (uy - vy) * (uy - vy) + (uz - vz) * (uz - vz))));
        int n = Math.max(1, (int) Math.ceil(maiorLado / (FATIA * 0.9)));
        for (int a = 0; a <= n; a++) {
            for (int b = 0; a + b <= n; b++) {
                double p = (double) a / n;
                double q = (double) b / n;
                int cx = (int) ((ax + ux * p + vx * q - x0) / LADO);
                int cz = (int) ((az + uz * p + vz * q - z0) / LADO);
                // Um fio abaixo, para uma face plana no limite de uma fatia nao subir de nivel.
                int cy = Math.max(0, (int) ((ay + uy * p + vy * q - y0 - 1e-4) / FATIA));
                int k = cz * colunasX + cx;
                if (colunas[k] == null) {
                    colunas[k] = new BitSet();
                }
                colunas[k].set(cy);
            }
        }
    }

    /** Distancia maxima, no plano do chao, entre a origem e a materia. */
    public double alcance() {
        return raio;
    }

    private interface Visita {
        void coluna(BitSet c);
    }

    /** Passa pelas colunas que um circulo toca. */
    private void emVolta(double x, double z, double r, Visita visita) {
        int ix0 = Math.max(0, (int) Math.floor((x - r - x0) / LADO));
        int ix1 = Math.min(colunasX - 1, (int) Math.floor((x + r - x0) / LADO));
        int iz0 = Math.max(0, (int) Math.floor((z - r - z0) / LADO));
        int iz1 = Math.min(colunasZ - 1, (int) Math.floor((z + r - z0) / LADO));
        for (int iz = iz0; iz <= iz1; iz++) {
            for (int ix = ix0; ix <= ix1; ix++) {
                BitSet c = colunas[iz * colunasX + ix];
                if (c == null) {
                    continue;
                }
                // So conta a coluna cujo quadrado encosta no circulo.
                double dx = Math.max(0, Math.max(x0 + ix * LADO - x, x - x0 - (ix + 1) * LADO));
                double dz = Math.max(0, Math.max(z0 + iz * LADO - z, z - z0 - (iz + 1) * LADO));
                if (dx * dx + dz * dz <= r * r) {
                    visita.coluna(c);
                }
            }
        }
    }

    /** Ha materia no cilindro de raio r em volta de (x, z), entre as duas alturas? */
    public boolean ocupa(double x, double z, double r, double de, double ate) {
        int a = Math.max(0, (int) Math.floor((de - y0) / FATIA));
        int b = (int) Math.floor((ate - y0) / FATIA);
        boolean[] achou = {false};
        if (b >= a) {
            emVolta(x, z, r, c -> {
                int i = c.nextSetBit(a);
                achou[0] |= i >= 0 && i <= b;
            });
        }
        return achou[0];
    }

    /** Topo mais alto sob o circulo que nao passe do limite, ou NaN. */
    public double piso(double x, double z, double r, double limite) {
        int b = (int) Math.floor((limite - y0) / FATIA) - 1;
        int[] topo = {-1};
        if (b >= 0) {
            emVolta(x, z, r, c -> topo[0] = Math.max(topo[0], c.previousSetBit(b)));
        }
        return topo[0] < 0 ? Double.NaN : y0 + (topo[0] + 1) * FATIA;
    }

    /** Base mais baixa sobre o circulo, a partir do limite; infinito quando nao ha nada acima. */
    public double teto(double x, double z, double r, double limite) {
        int a = Math.max(0, (int) Math.ceil((limite - y0) / FATIA));
        int[] base = {Integer.MAX_VALUE};
        emVolta(x, z, r, c -> {
            int i = c.nextSetBit(a);
            if (i >= 0) {
                base[0] = Math.min(base[0], i);
            }
        });
        return base[0] == Integer.MAX_VALUE ? Double.POSITIVE_INFINITY : y0 + base[0] * FATIA;
    }

    /**
     * Resolve o encontro de um personagem com o volume: tira-o das paredes (mexendo so em x e z) e informa o
     * apoio e o teto.
     *
     * @param local posicao dos pes no espaco do volume
     */
    public Contato apoiar(Vetor3 local, double corpo) {
        Contato contato = new Contato();
        double de = local.y + DEGRAU;
        double ate = local.y + OMBROS;
        if (ocupa(local.x, local.z, corpo, de, ate)) {
            contato.empurrou = sair(local, corpo, de, ate);
        }
        contato.piso = piso(local.x, local.z, corpo * 0.5, local.y + DEGRAU);
        contato.teto = teto(local.x, local.z, corpo * 0.6, local.y + OMBROS);
        return contato;
    }

    /** Vai para o ponto livre mais proximo, na direcao media das saidas encontradas naquela distancia. */
    private boolean sair(Vetor3 local, double corpo, double de, double ate) {
        for (double d = 0.05; d <= 3; d += 0.05) {
            double somaX = 0;
            double somaZ = 0;
            double primeiroX = 0;
            double primeiroZ = 0;
            int livres = 0;
            for (int k = 0; k < 24; k++) {
                double a = 2 * Math.PI * k / 24;
                double dx = Math.cos(a) * d;
                double dz = Math.sin(a) * d;
                if (!ocupa(local.x + dx, local.z + dz, corpo, de, ate)) {
                    if (livres == 0) {
                        primeiroX = dx;
                        primeiroZ = dz;
                    }
                    somaX += dx;
                    somaZ += dz;
                    livres++;
                }
            }
            if (livres > 0) {
                double tamanho = Math.hypot(somaX, somaZ);
                double mx = tamanho < 1e-6 ? primeiroX : somaX / tamanho * d;
                double mz = tamanho < 1e-6 ? primeiroZ : somaZ / tamanho * d;
                if (ocupa(local.x + mx, local.z + mz, corpo, de, ate)) {
                    mx = primeiroX;
                    mz = primeiroZ;
                }
                local.x += mx;
                local.z += mz;
                return true;
            }
        }
        return false;
    }
}
