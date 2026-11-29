package br.unifor.resgateorbital.domain.mundo;

import br.unifor.resgateorbital.domain.geo.Vetor3;

/** Uma esfera montada com as seis faces de um cubo. Em todas as faces vale u x v = normal. */
public final class Cubo {
    private static final double QUARTO = Math.PI / 4;
    private static final double[][][] FACES = {
            {{1, 0, 0}, {0, 0, -1}, {0, 1, 0}}, {{-1, 0, 0}, {0, 0, 1}, {0, 1, 0}},
            {{0, 1, 0}, {1, 0, 0}, {0, 0, -1}}, {{0, -1, 0}, {1, 0, 0}, {0, 0, 1}},
            {{0, 0, 1}, {1, 0, 0}, {0, 1, 0}}, {{0, 0, -1}, {-1, 0, 0}, {0, 1, 0}},
    };

    private Cubo() {
    }

    /** Direcao do ponto (u, v), de -1 a 1, de uma face. */
    public static Vetor3 direcao(int face, double u, double v, Vetor3 saida) {
        double[][] f = FACES[face];
        double a = Math.tan(u * QUARTO);
        double b = Math.tan(v * QUARTO);
        return saida.set(f[0][0] + f[1][0] * a + f[2][0] * b, f[0][1] + f[1][1] * a + f[2][1] * b,
                f[0][2] + f[1][2] * a + f[2][2] * b).normalizar();
    }

    public static int face(Vetor3 d) {
        double ax = Math.abs(d.x);
        double ay = Math.abs(d.y);
        double az = Math.abs(d.z);
        if (ax >= ay && ax >= az) {
            return d.x > 0 ? 0 : 1;
        }
        if (ay >= az) {
            return d.y > 0 ? 2 : 3;
        }
        return d.z > 0 ? 4 : 5;
    }

    /** Coordenadas (u, v) de uma direcao dentro da face. */
    public static double[] uv(int face, Vetor3 d) {
        double[][] f = FACES[face];
        double k = d.x * f[0][0] + d.y * f[0][1] + d.z * f[0][2];
        double a = d.x * f[1][0] + d.y * f[1][1] + d.z * f[1][2];
        double b = d.x * f[2][0] + d.y * f[2][1] + d.z * f[2][2];
        return new double[] {Math.atan(a / k) / QUARTO, Math.atan(b / k) / QUARTO};
    }

    /** Altura de uma grade em um vertice. */
    public interface Grade {
        double valor(int i, int j);
    }

    /**
     * Valor dentro de uma celula da grade, seguindo os mesmos dois triangulos usados no desenho. Assim o que
     * esta no chao encosta exatamente no chao que aparece.
     */
    public static double interpolar(Grade grade, double gu, double gv) {
        int i = (int) Math.floor(gu);
        int j = (int) Math.floor(gv);
        double x = gu - i;
        double y = gv - j;
        double b = grade.valor(i + 1, j);
        double c = grade.valor(i, j + 1);
        if (x + y <= 1) {
            double a = grade.valor(i, j);
            return a + (b - a) * x + (c - a) * y;
        }
        double e = grade.valor(i + 1, j + 1);
        return e + (c - e) * (1 - x) + (b - e) * (1 - y);
    }
}
