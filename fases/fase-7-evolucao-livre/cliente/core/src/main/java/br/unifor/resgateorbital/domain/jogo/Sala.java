package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Mat;
import br.unifor.resgateorbital.domain.geo.Vetor3;

import java.util.ArrayList;
import java.util.List;

/**
 * O interior da nave, em coordenadas proprias (piso em y = 0, frente em -z). As medidas sao as mesmas do
 * modelo gerado por interior_nave.py.
 */
public final class Sala {
    public static final Vetor3 ASSENTO = new Vetor3(0, 0, -4.95);
    public static final Vetor3 SAIDA = new Vetor3(0, 0, 4.9);
    public static final Vetor3 PORTA = new Vetor3(0, 0, 5.55);
    public static final Vetor3 MOTOR = new Vetor3(0, 0, 4.7);
    public static final Vetor3[] LUGARES = {new Vetor3(-1.45, 0, 3.7), new Vetor3(1.45, 0, 4.4),
            new Vetor3(-1.45, 0, 4.9), new Vetor3(1.45, 0, -3.3), new Vetor3(-1.45, 0, -3.3)};

    /** Moveis que funcionam: onde o astronauta fica para usar cada um. */
    public enum Ponto {
        MAPA("Mapa holográfico", -0.85, -1.0),
        TRAJES("Trocar a cor do traje", 1.75, -1.1),
        OFICINA("Oficina da nave", -1.25, 1.7),
        CAPSULA("Descansar na cápsula", -1.15, 3.9);

        private static final double ALCANCE = 1.0;
        public final String rotulo;
        public final Vetor3 posicao;

        Ponto(String rotulo, double x, double z) {
            this.rotulo = rotulo;
            this.posicao = new Vetor3(x, 0, z);
        }
    }

    private static final double[] LIMITE = {-2.55, 2.55, -6.65, 5.6};
    private static final double[][] OBSTACULOS = {
            {-0.55, 0.55, -6.5, -5.5}, {-2.45, -1.3, -5.2, -4.2}, {1.3, 2.45, -5.2, -4.2},
            {-3, -1.35, -1.75, -0.25}, {2.3, 3, -2.3, 0.1}, {-3, -1.85, 0.65, 2.75}, {1.85, 3, 1.55, 2.65},
            {-3, -1.95, 3.4, 5.45}, {1.95, 3, 3.4, 5.45},
    };
    private static final double RAIO = 0.38;

    public final Vetor3 posicao = new Vetor3();
    private final Vetor3 velocidade = new Vetor3();
    /** Para onde o astronauta olha, em volta da vertical; 0 olha para a frente da nave. */
    public double angulo;
    public double rapidez;
    /** Posicoes ocupadas por passageiros. */
    public final List<Vetor3> ocupados = new ArrayList<>();

    public void colocar(Vetor3 onde, double olhando) {
        posicao.set(onde);
        velocidade.set(0, 0, 0);
        angulo = olhando;
        rapidez = 0;
    }

    /**
     * Traz a camera para dentro da sala. Acima de 2,35 m as paredes inclinam para dentro, ate 1,9 m do meio no
     * teto (3,4 m).
     */
    public static Vetor3 limitarCamera(Vetor3 p) {
        double y = Mat.limitar(p.y, 0.6, 3.0);
        double parede = y <= 2.35 ? 3 : 3 - (y - 2.35) * 1.1 / 1.05;
        double lado = Math.min(2.6, parede - 0.35);
        return new Vetor3(Mat.limitar(p.x, -lado, lado), y, Mat.limitar(p.z, -7.4, 5.6));
    }

    /** O movel ao alcance do astronauta, ou nulo. */
    public Ponto pontoPerto() {
        for (Ponto p : Ponto.values()) {
            if (posicao.distancia(p.posicao) <= Ponto.ALCANCE) {
                return p;
            }
        }
        return null;
    }

    public boolean livre(double x, double z) {
        for (double[] o : OBSTACULOS) {
            if (x > o[0] - RAIO && x < o[1] + RAIO && z > o[2] - RAIO && z < o[3] + RAIO) {
                return false;
            }
        }
        for (Vetor3 p : ocupados) {
            if (Math.hypot(x - p.x, z - p.z) < 0.7) {
                return false;
            }
        }
        return true;
    }

    public void mover(double dt, Vetor3 desejo) {
        velocidade.misturar(desejo, Mat.suave(9, dt));
        double x = Mat.limitar(posicao.x + velocidade.x * dt, LIMITE[0], LIMITE[1]);
        double z = Mat.limitar(posicao.z + velocidade.z * dt, LIMITE[2], LIMITE[3]);
        // Um eixo de cada vez, para deslizar encostado nos moveis.
        if (livre(x, posicao.z)) {
            posicao.x = x;
        } else {
            velocidade.x = 0;
        }
        if (livre(posicao.x, z)) {
            posicao.z = z;
        } else {
            velocidade.z = 0;
        }
        rapidez = velocidade.tamanho();
        if (rapidez > 0.35) {
            double d = Math.atan2(-velocidade.x, -velocidade.z) - angulo;
            d = Math.atan2(Math.sin(d), Math.cos(d));
            angulo += d * Mat.suave(11, dt);
        }
    }

    /** Caminho pelo corredor central, para as cenas automaticas nao atravessarem os moveis. */
    public static Vetor3[] caminho(Vetor3 de, Vetor3 ate) {
        return new Vetor3[] {de.copia(), new Vetor3(0, 0, de.z), new Vetor3(0, 0, ate.z), ate.copia()};
    }

    public static double comprimento(Vetor3[] caminho) {
        double total = 0;
        for (int i = 1; i < caminho.length; i++) {
            total += caminho[i].distancia(caminho[i - 1]);
        }
        return total;
    }

    /** Ponto do caminho na fracao k, de 0 a 1. */
    public static Vetor3 noCaminho(Vetor3[] caminho, double k) {
        double resta = k * comprimento(caminho);
        for (int i = 1; i < caminho.length; i++) {
            double parte = caminho[i].distancia(caminho[i - 1]);
            if (resta <= parte) {
                return caminho[i - 1].copia().misturar(caminho[i], parte == 0 ? 1 : resta / parte);
            }
            resta -= parte;
        }
        return caminho[caminho.length - 1].copia();
    }
}
