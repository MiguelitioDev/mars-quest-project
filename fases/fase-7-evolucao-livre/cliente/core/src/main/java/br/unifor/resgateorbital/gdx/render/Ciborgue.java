package br.unifor.resgateorbital.gdx.render;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Vetor3;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Um modelo de ciborgue lido do arquivo .bin: pecas rigidas (tronco, cabeca, bracos, pernas) e os clipes de
 * animacao, que dizem onde cada peca esta em cada quadro. Os pes ficam na origem e a frente aponta para -Z.
 */
public final class Ciborgue {
    /** Floats por triangulo: tres vertices, a cor e a marca de olho. */
    static final int FLOATS_POR_TRIANGULO = 13;
    private static final String CABECA = "Head";

    private static final class Clipe {
        private final float quadrosPorSegundo;
        private final int quadros;
        /** Sete numeros por peca e por quadro: giro (x, y, z, w) e deslocamento (x, y, z). */
        private final float[] poses;

        private Clipe(float quadrosPorSegundo, int quadros, float[] poses) {
            this.quadrosPorSegundo = quadrosPorSegundo;
            this.quadros = quadros;
            this.poses = poses;
        }
    }

    private final String[] nomes;
    private final float[][] pecas;
    private final Map<String, Clipe> clipes = new LinkedHashMap<>();
    private final int cabeca;
    private final Vetor3[] olhos;

    private Ciborgue(String[] nomes, float[][] pecas) {
        this.nomes = nomes;
        this.pecas = pecas;
        int achada = -1;
        for (int i = 0; i < nomes.length; i++) {
            if (nomes[i].equals(CABECA)) {
                achada = i;
            }
        }
        if (achada < 0) {
            throw new IllegalStateException("ciborgue sem cabeca");
        }
        cabeca = achada;
        olhos = centrosDosOlhos(pecas[cabeca]);
    }

    public static Ciborgue ler(InputStream entrada) throws IOException {
        DataInputStream d = new DataInputStream(entrada);
        byte[] marca = new byte[4];
        d.readFully(marca);
        if (!"CIB1".equals(new String(marca, "UTF-8"))) {
            throw new IOException("arquivo de ciborgue desconhecido");
        }
        int total = d.readInt();
        String[] nomes = new String[total];
        float[][] pecas = new float[total][];
        for (int i = 0; i < total; i++) {
            nomes[i] = d.readUTF();
            float[] t = new float[d.readInt() * FLOATS_POR_TRIANGULO];
            for (int j = 0; j < t.length; j += FLOATS_POR_TRIANGULO) {
                for (int k = 0; k < 12; k++) {
                    t[j + k] = d.readFloat();
                }
                t[j + 12] = d.readByte();
            }
            pecas[i] = t;
        }
        Ciborgue c = new Ciborgue(nomes, pecas);
        int quantos = d.readInt();
        for (int i = 0; i < quantos; i++) {
            String nome = d.readUTF();
            float fps = d.readFloat();
            int quadros = d.readInt();
            float[] poses = new float[quadros * total * 7];
            for (int k = 0; k < poses.length; k++) {
                poses[k] = d.readFloat();
            }
            c.clipes.put(nome, new Clipe(fps, quadros, poses));
        }
        return c;
    }

    /** Um ponto por olho: a media dos triangulos marcados de cada lado do rosto. */
    private static Vetor3[] centrosDosOlhos(float[] t) {
        Vetor3[] soma = {new Vetor3(), new Vetor3()};
        int[] quantos = new int[2];
        double meio = 0;
        int marcados = 0;
        for (int j = 0; j < t.length; j += FLOATS_POR_TRIANGULO) {
            if (t[j + 12] != 0) {
                meio += (t[j] + t[j + 3] + t[j + 6]) / 3.0;
                marcados++;
            }
        }
        meio /= Math.max(1, marcados);
        for (int j = 0; j < t.length; j += FLOATS_POR_TRIANGULO) {
            if (t[j + 12] != 0) {
                int lado = (t[j] + t[j + 3] + t[j + 6]) / 3.0 < meio ? 0 : 1;
                for (int v = 0; v < 9; v += 3) {
                    soma[lado].somar(t[j + v], t[j + v + 1], t[j + v + 2]);
                }
                quantos[lado] += 3;
            }
        }
        List<Vetor3> saida = new ArrayList<>();
        for (int lado = 0; lado < 2; lado++) {
            if (quantos[lado] > 0) {
                saida.add(soma[lado].escalar(1.0 / quantos[lado]));
            }
        }
        return saida.toArray(new Vetor3[0]);
    }

    public int quantidadeDePecas() {
        return nomes.length;
    }

    public int cabeca() {
        return cabeca;
    }

    float[] triangulos(int peca) {
        return pecas[peca];
    }

    public int quantidadeDeOlhos() {
        return olhos.length;
    }

    public boolean temClipe(String nome) {
        return clipes.containsKey(nome);
    }

    public double duracao(String nome) {
        Clipe c = clipe(nome);
        return (c.quadros - 1) / c.quadrosPorSegundo;
    }

    private Clipe clipe(String nome) {
        Clipe c = clipes.get(nome);
        if (c == null) {
            throw new IllegalArgumentException("clipe desconhecido: " + nome);
        }
        return c;
    }

    /**
     * Onde cada peca esta no instante dado, misturando os dois quadros vizinhos.
     *
     * @param repetir recomeca ao terminar; sem repetir, o ultimo quadro fica parado
     * @param giros recebe a rotacao de cada peca
     * @param desvios recebe o deslocamento de cada peca
     */
    public void pose(String nome, double tempo, boolean repetir, Giro[] giros, Vetor3[] desvios) {
        Clipe c = clipe(nome);
        int ultimo = c.quadros - 1;
        double quadro = Math.max(0, tempo) * c.quadrosPorSegundo;
        quadro = repetir ? quadro % ultimo : Math.min(quadro, ultimo);
        int antes = (int) quadro;
        int depois = Math.min(ultimo, antes + 1);
        double k = quadro - antes;
        Giro seguinte = new Giro();
        for (int p = 0; p < nomes.length; p++) {
            int a = (antes * nomes.length + p) * 7;
            int b = (depois * nomes.length + p) * 7;
            float[] q = c.poses;
            giros[p] = giro(q, a, new Giro()).aproximar(giro(q, b, seguinte), k);
            desvios[p] = new Vetor3(q[a + 4] + (q[b + 4] - q[a + 4]) * k, q[a + 5] + (q[b + 5] - q[a + 5]) * k,
                    q[a + 6] + (q[b + 6] - q[a + 6]) * k);
        }
    }

    private static Giro giro(float[] q, int i, Giro saida) {
        saida.x = q[i];
        saida.y = q[i + 1];
        saida.z = q[i + 2];
        saida.w = q[i + 3];
        return saida;
    }

    /** Onde os olhos estao, no espaco do modelo, para a pose dada. */
    public Vetor3[] olhos(Giro[] giros, Vetor3[] desvios) {
        Vetor3[] saida = new Vetor3[olhos.length];
        for (int i = 0; i < olhos.length; i++) {
            saida[i] = giros[cabeca].girar(olhos[i].copia()).somar(desvios[cabeca]);
        }
        return saida;
    }
}
