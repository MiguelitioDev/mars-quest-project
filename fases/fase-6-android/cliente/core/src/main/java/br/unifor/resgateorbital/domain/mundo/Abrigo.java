package br.unifor.resgateorbital.domain.mundo;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Mat;
import br.unifor.resgateorbital.domain.geo.Vetor3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Um modulo pressurizado em que da para entrar: porta que abre sozinha, estacao de oxigenio, bancada e um armario
 * com pecas ou registros. No espaco do abrigo, x e a largura, y a altura e a porta fica em +z.
 */
public final class Abrigo {
    /** Metade do vao interno. */
    public static final double MEIA_LARGURA = 4;
    public static final double MEIA_PROFUNDIDADE = 3.5;
    /** Do piso ao teto. */
    public static final double ALTURA = 3.5;
    public static final double PAREDE = 0.35;
    public static final double MEIO_VAO = 1.2;
    public static final double ALTO_DO_VAO = 2.6;
    private static final double PISO = 0.1;
    /** Distancia da porta a que ela percebe alguem. */
    private static final double ALCANCE_DA_PORTA = 4.5;
    private static final double TEMPO_DA_PORTA = 0.8;
    /** A partir desta abertura da para passar. */
    static final double PASSAGEM = 0.7;

    /** Onde ficam as coisas que se usam la dentro. */
    public enum Ponto {
        OXIGENIO(-2.8, -2.1), BANCADA(2.8, -2.1), ARMARIO(0, -2.4);

        public final double x;
        public final double z;

        Ponto(double x, double z) {
            this.x = x;
            this.z = z;
        }
    }

    /** Do que um bloco e feito (escolhe a cor no desenho). */
    public enum Parte { PISO, PAREDE, TETO, MOLDURA }

    /** Uma caixa da construcao, no espaco do abrigo. */
    public static final class Bloco {
        public final Parte parte;
        public final double x;
        public final double y;
        public final double z;
        public final double largura;
        public final double altura;
        public final double profundidade;

        private Bloco(Parte parte, double x, double y, double z, double largura, double altura, double profundidade) {
            this.parte = parte;
            this.x = x;
            this.y = y;
            this.z = z;
            this.largura = largura;
            this.altura = altura;
            this.profundidade = profundidade;
        }
    }

    private static final List<Bloco> ESTRUTURA = montar();

    private static List<Bloco> montar() {
        List<Bloco> b = new ArrayList<>();
        double w = MEIA_LARGURA;
        double d = MEIA_PROFUNDIDADE;
        double p = PAREDE;
        b.add(new Bloco(Parte.PISO, 0, PISO / 2, 0, 2 * w + 2 * p, PISO, 2 * d + 2 * p));
        b.add(new Bloco(Parte.PAREDE, 0, ALTURA / 2, -d - p / 2, 2 * w + 2 * p, ALTURA, p));
        for (int lado = -1; lado <= 1; lado += 2) {
            b.add(new Bloco(Parte.PAREDE, lado * (w + p / 2), ALTURA / 2, 0, p, ALTURA, 2 * d));
            double largura = w + p - MEIO_VAO;
            b.add(new Bloco(Parte.PAREDE, lado * (MEIO_VAO + largura / 2), ALTURA / 2, d + p / 2, largura, ALTURA, p));
        }
        b.add(new Bloco(Parte.MOLDURA, 0, (ALTO_DO_VAO + ALTURA) / 2, d + p / 2, 2 * MEIO_VAO,
                ALTURA - ALTO_DO_VAO, p));
        b.add(new Bloco(Parte.TETO, 0, ALTURA + p / 2, 0, 2 * w + 2 * p, p, 2 * d + 2 * p));
        return Collections.unmodifiableList(b);
    }

    /** Paredes, piso e teto, iguais em todos os abrigos. */
    public static List<Bloco> estrutura() {
        return ESTRUTURA;
    }

    public final String id;
    public final Vetor3 posicao;
    public final Giro giro;
    private final Giro inverso;
    private double abertura;

    Abrigo(String id, Vetor3 posicao, Giro giro) {
        this.id = id;
        this.posicao = posicao;
        this.giro = giro;
        this.inverso = giro.inverso();
    }

    static Volume formaDasParedes() {
        float[] t = new float[ESTRUTURA.size() * 108];
        int i = 0;
        for (Bloco b : ESTRUTURA) {
            i = caixa(t, i, b.x, b.y, b.z, b.largura, b.altura, b.profundidade);
        }
        return new Volume(t);
    }

    static Volume formaDaPorta() {
        float[] t = new float[108];
        caixa(t, 0, 0, ALTO_DO_VAO / 2, MEIA_PROFUNDIDADE + PAREDE / 2, 2 * MEIO_VAO, ALTO_DO_VAO, PAREDE * 0.6);
        return new Volume(t);
    }

    /** Escreve os doze triangulos de uma caixa e devolve a proxima posicao livre. */
    private static int caixa(float[] t, int i, double x, double y, double z, double lx, double ly, double lz) {
        // Cantos numerados pelos bits: 1 = +x, 2 = +y, 4 = +z.
        int[][] faces = {{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 2, 6, 4}, {1, 5, 7, 3}, {0, 4, 5, 1}, {2, 3, 7, 6}};
        for (int[] f : faces) {
            for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                int c = f[k];
                t[i++] = (float) (x + ((c & 1) == 0 ? -lx : lx) / 2);
                t[i++] = (float) (y + ((c & 2) == 0 ? -ly : ly) / 2);
                t[i++] = (float) (z + ((c & 4) == 0 ? -lz : lz) / 2);
            }
        }
        return i;
    }

    /** Fechada em 0, escancarada em 1. */
    public double abertura() {
        return abertura;
    }

    /** @param quem posicoes de todos para quem a porta deve abrir */
    void atualizar(double dt, Vetor3... quem) {
        boolean perto = false;
        for (Vetor3 alguem : quem) {
            if (alguem.distancia2(posicao) < 400) {
                Vetor3 l = paraLocal(alguem);
                perto |= l.y < ALTURA + 1 && Math.hypot(l.x, l.z - MEIA_PROFUNDIDADE) < ALCANCE_DA_PORTA;
            }
        }
        abertura = Mat.limitar(abertura + (perto ? dt : -dt) / TEMPO_DA_PORTA, 0, 1);
    }

    public Vetor3 paraLocal(Vetor3 mundo) {
        return inverso.girar(mundo.copia().subtrair(posicao));
    }

    public Vetor3 paraMundo(double x, double y, double z) {
        return giro.girar(new Vetor3(x, y, z)).somar(posicao);
    }

    /** O ponto esta no vao interno? */
    public boolean dentro(Vetor3 mundo) {
        if (mundo.distancia2(posicao) > 100) {
            return false;
        }
        Vetor3 l = paraLocal(mundo);
        return Math.abs(l.x) < MEIA_LARGURA && Math.abs(l.z) < MEIA_PROFUNDIDADE && l.y > -0.5 && l.y < ALTURA;
    }

    /** Posicao, no chao do abrigo, de uma das coisas que se usam. */
    public Vetor3 ponto(Ponto p) {
        return paraMundo(p.x, PISO, p.z);
    }

    /** Ponto na frente da porta, a "distancia" metros dela, do lado de fora. */
    public Vetor3 frenteDaPorta(double distancia) {
        return paraMundo(0, 0, MEIA_PROFUNDIDADE + PAREDE + distancia);
    }

    /** Os lados que podem sair do desenho para a camera enxergar o interior. */
    public enum Lado { FUNDO, FRENTE, ESQUERDA, DIREITA, TETO }

    /** Este lado fica entre a camera e o interior? */
    public boolean encobre(Lado lado, Vetor3 camera) {
        Vetor3 c = paraLocal(camera);
        // Um pouco antes da face de dentro, para a parede nao aparecer cortada ao meio.
        double folga = 0.2;
        return switch (lado) {
            case FUNDO -> c.z < -MEIA_PROFUNDIDADE + folga;
            case FRENTE -> c.z > MEIA_PROFUNDIDADE - folga;
            case ESQUERDA -> c.x < -MEIA_LARGURA + folga;
            case DIREITA -> c.x > MEIA_LARGURA - folga;
            case TETO -> c.y > ALTURA - folga;
        };
    }

    /** Traz um ponto para dentro das paredes e abaixo do teto. */
    public Vetor3 limitarCamera(Vetor3 mundo) {
        Vetor3 l = paraLocal(mundo);
        l.x = Mat.limitar(l.x, -MEIA_LARGURA + 0.55, MEIA_LARGURA - 0.55);
        l.y = Mat.limitar(l.y, 0.5, ALTURA - 0.35);
        l.z = Mat.limitar(l.z, -MEIA_PROFUNDIDADE + 0.55, MEIA_PROFUNDIDADE - 0.55);
        return paraMundo(l.x, l.y, l.z);
    }
}
