package br.unifor.resgateorbital.gdx.render;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.jogo.Nave;

/** O fogo dos motores: cada casco tem os bocais onde o modelo os desenha e um jeito proprio de empurrar. */
final class Propulsores {
    /** O desenho do empuxo. */
    private enum Estilo { IONICO, CHAMA, FITA, PULSO, TURBINA }

    private final Estilo estilo;
    /** Posicao de cada bocal no espaco da nave, ja na escala do jogo. */
    private final Vetor3[] bocais;
    /** Tamanho de cada bocal: o central pode ser maior que os das pontas. */
    private final double[] tamanhos;

    private Propulsores(Estilo estilo, float[] carcaca, double[]... onde) {
        this.estilo = estilo;
        bocais = new Vetor3[onde.length];
        tamanhos = new double[onde.length];
        for (int i = 0; i < onde.length; i++) {
            double x = onde[i][0] * Nave.ESCALA;
            double y = onde[i][1] * Nave.ESCALA;
            // A traseira do casco naquele ponto; sem material perto, usa o fim da carcaca.
            double z = -1e9;
            double fim = -1e9;
            for (int k = 0; k < carcaca.length; k += 3) {
                fim = Math.max(fim, carcaca[k + 2]);
                if (Math.abs(carcaca[k] - x) < 1 && Math.abs(carcaca[k + 1] - y) < 1) {
                    z = Math.max(z, carcaca[k + 2]);
                }
            }
            bocais[i] = new Vetor3(x, y, (z > -1e9 ? z : fim) + 0.05);
            tamanhos[i] = onde[i][2];
        }
    }

    /** @param carcaca posicoes dos vertices do casco, ja na escala do jogo */
    static Propulsores de(String casco, float[] carcaca) {
        return switch (casco) {
            // Um motor grande no corpo e dois pequenos nas pontas das asas.
            case "casco_falcao" -> new Propulsores(Estilo.CHAMA, carcaca, new double[] {0, -0.05, 1.7},
                    new double[] {-2.25, 0.02, 0.75}, new double[] {2.25, 0.02, 0.75});
            // Tres fendas largas.
            case "casco_arraia" -> new Propulsores(Estilo.FITA, carcaca, new double[] {0, 0.5, 1.4},
                    new double[] {-1.48, 0.4, 1}, new double[] {1.48, 0.4, 1});
            // Dois aneis nas capsulas laterais e um brilho no meio.
            case "casco_libelula" -> new Propulsores(Estilo.PULSO, carcaca, new double[] {-1.42, 0.17, 1},
                    new double[] {1.42, 0.17, 1}, new double[] {0, 0.2, 0.7});
            // Quatro turbinas redondas.
            case "casco_besouro" -> new Propulsores(Estilo.TURBINA, carcaca, new double[] {-0.5, 1.03, 1},
                    new double[] {0.5, 1.03, 1}, new double[] {-0.46, -0.18, 1}, new double[] {0.46, -0.18, 1});
            default -> new Propulsores(Estilo.IONICO, carcaca, new double[] {-1.29, -0.14, 1},
                    new double[] {-0.43, -0.14, 1}, new double[] {0.43, -0.14, 1}, new double[] {1.29, -0.14, 1});
        };
    }

    /**
     * @param forca de 0 (apagado) a 1
     * @param rapido velocidade da nave, de 0 a 1
     * @param pulso tremor do motor, em volta de 1
     */
    void desenhar(Brilhos b, Vetor3 posicao, Giro g, double forca, double rapido, double pulso, double tempo) {
        Vetor3 atras = g.girar(new Vetor3(0, 0, 1));
        Vetor3 lado = g.girar(new Vetor3(1, 0, 0));
        Vetor3 alto = g.girar(new Vetor3(0, 1, 0));
        double alfa = Math.min(1, forca) * pulso;
        for (int i = 0; i < bocais.length; i++) {
            Vetor3 bocal = g.girar(bocais[i].copia()).somar(posicao);
            double t = tamanhos[i];
            switch (estilo) {
                case IONICO -> {
                    double comp = 26 * (0.12 + rapido * 1.1);
                    b.faixa(bocal, ponto(bocal, atras, comp), 1.3 * t, 0.35, Cor.de(0x2f7fff), alfa, Brilhos.RASTRO);
                    b.luz(bocal, 4.2 * t, 2.6 * t, Cor.de(0x3d8bff), 0.65 * alfa, Brilhos.REDONDO);
                    b.faixa(ponto(bocal, lado, -3), ponto(bocal, lado, 3), 0.25, 0.25, Cor.de(0x4a98ff), 0.35 * pulso,
                            Brilhos.TRACO);
                }
                case CHAMA -> {
                    double comp = t * (2.6 + rapido * 9);
                    // Tres linguas que tremem fora de compasso.
                    for (int k = 0; k < 3; k++) {
                        double treme = 0.8 + 0.2 * Math.sin(tempo * (31 + k * 11) + i * 2.1 + k);
                        b.chama(ponto(bocal, atras, -0.25), ponto(bocal, atras, comp * treme * (1 - k * 0.22)),
                                t * (1.7 - k * 0.4), k == 2 ? Brilhos.LINGUA : Brilhos.CHAMA + k, (i + k) % 2 == 0,
                                Cor.de(k == 0 ? 0xff4a12 : k == 1 ? 0xff9a24 : 0xfff1c4), alfa * (0.7 + k * 0.15));
                    }
                    b.faixa(bocal, ponto(bocal, atras, comp * 2.4), t * 0.9, 0.1, Cor.de(0xff6a1e), alfa * 0.5,
                            Brilhos.RASTRO);
                    b.luz(bocal, 3.8 * t, 3.8 * t, Cor.de(0xff8a30), 0.6 * alfa, Brilhos.REDONDO);
                }
                case FITA -> {
                    double comp = 6 + rapido * 30;
                    for (int k = -2; k <= 2; k++) {
                        double onda = Math.sin(tempo * 9 + k * 1.3 + i) * 0.45;
                        Vetor3 de = ponto(bocal, lado, k * 0.42 * t);
                        Vetor3 ate = ponto(ponto(de, atras, comp * (1 - Math.abs(k) * 0.16)), alto, onda);
                        b.faixa(de, ate, 0.55 * t, 0.05, Cor.de(k % 2 == 0 ? 0xd24bff : 0x7a4bff), alfa * 0.85,
                                Brilhos.RASTRO);
                    }
                    b.faixa(ponto(bocal, lado, -1.4 * t), ponto(bocal, lado, 1.4 * t), 0.7 * t, 0.7 * t,
                            Cor.de(0xf0b8ff), 0.7 * alfa, Brilhos.TRACO);
                    b.luz(bocal, 5 * t, 2.2 * t, Cor.de(0xb050ff), 0.5 * alfa, Brilhos.REDONDO);
                }
                case PULSO -> {
                    double comp = 5 + rapido * 22;
                    b.faixa(bocal, ponto(bocal, atras, comp * 0.8), 0.45 * t, 0.08, Cor.de(0x3dffb0), alfa * 0.8,
                            Brilhos.RASTRO);
                    for (int k = 0; k < 6; k++) {
                        double fase = (tempo * (1.4 + rapido) + k / 6.0) % 1;
                        b.deitado(ponto(bocal, atras, fase * comp), atras, t * (0.65 + fase * 1.5), Cor.de(0x56ffd0),
                                alfa * (1 - fase), Brilhos.ANEL);
                    }
                    b.luz(bocal, 3.2 * t, 3.2 * t, Cor.de(0x9dffe0), 0.75 * alfa, Brilhos.REDONDO);
                }
                case TURBINA -> {
                    double comp = 3.5 + rapido * 16;
                    b.faixa(bocal, ponto(bocal, atras, comp), 1.7 * t, 0.6, Cor.de(0xffb31a), alfa * 0.75,
                            Brilhos.RASTRO);
                    b.faixa(bocal, ponto(bocal, atras, comp * 0.45), 0.8 * t, 0.2, Cor.de(0xfff7d8), alfa,
                            Brilhos.RASTRO);
                    b.deitado(ponto(bocal, atras, 0.1), atras, 0.95 * t, Cor.de(0xffd35a), alfa, Brilhos.ANEL);
                    // Fagulhas que se soltam e giram.
                    for (int k = 0; k < 5; k++) {
                        double fase = (tempo * 2.3 + k * 0.2 + i * 0.37) % 1;
                        double giro = k * 2.4 + tempo * 6;
                        Vetor3 p = ponto(ponto(ponto(bocal, atras, fase * comp * 1.5), lado,
                                Math.cos(giro) * fase * 1.2), alto, Math.sin(giro) * fase * 1.2);
                        b.faixa(p, ponto(p, atras, 0.7), 0.16, 0.02, Cor.de(0xffe08a), alfa * (1 - fase),
                                Brilhos.TRACO);
                    }
                    b.luz(bocal, 3.4 * t, 3.4 * t, Cor.de(0xffc040), 0.6 * alfa, Brilhos.REDONDO);
                }
            }
        }
    }

    private static Vetor3 ponto(Vetor3 de, Vetor3 direcao, double distancia) {
        return de.copia().somar(direcao, distancia);
    }
}
