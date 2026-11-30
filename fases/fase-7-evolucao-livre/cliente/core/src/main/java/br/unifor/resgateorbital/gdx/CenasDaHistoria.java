package br.unifor.resgateorbital.gdx;

import br.unifor.resgateorbital.domain.historia.Historia;
import br.unifor.resgateorbital.gdx.Animacao.Ator;
import br.unifor.resgateorbital.gdx.Animacao.Cenario;
import br.unifor.resgateorbital.gdx.Animacao.Plano;
import br.unifor.resgateorbital.gdx.Animacao.Quem;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * A encenacao da abertura e dos dois finais. Os textos vem de historia.json, um cartao por plano; aqui ficam a
 * camera, os atores e os efeitos de cada um.
 */
public final class CenasDaHistoria {
    private static final int LARANJA = 0xe0701f;
    private static final int AZUL_ESCURO = 0x2f7fd6;
    private static final int VERDE_MUSGO = 0x35a366;
    private static final int AMARELO = 0xd9c23a;
    private static final int PROFESSOR = 0xc9d4e0;
    private static final int INVASOR = 0x17171d;

    private CenasDaHistoria() {
    }

    public static Animacao abertura(Historia historia) {
        return montar("Prólogo: " + historia.titulo(), historia.prologo(), List.of(CenasDaHistoria::tempestade,
                CenasDaHistoria::convivencia, CenasDaHistoria::emocoes, CenasDaHistoria::invasao,
                CenasDaHistoria::contagio, CenasDaHistoria::hostis, CenasDaHistoria::jangada));
    }

    /** O final da opcao escolhida: "descansar" ou "plantar". */
    public static Animacao fim(Historia historia, String escolha) {
        boolean plantar = "plantar".equals(escolha);
        String rotulo = "";
        for (Historia.Opcao o : historia.escolha().opcoes()) {
            if (o.id().equals(escolha)) {
                rotulo = o.rotulo();
            }
        }
        List<Supplier<Plano>> planos = plantar
                ? List.of(CenasDaHistoria::cura, CenasDaHistoria::canteiros, CenasDaHistoria::colheita)
                : List.of(CenasDaHistoria::desligamento, CenasDaHistoria::ceuLimpo, CenasDaHistoria::memoria);
        return montar("Final: " + rotulo, historia.finais().get(escolha), planos);
    }

    /** Um cartao a mais que os planos desenhados repete o ultimo enquadramento. */
    private static Animacao montar(String acima, List<Historia.Cartao> cartoes, List<Supplier<Plano>> desenhos) {
        List<Plano> planos = new ArrayList<>();
        for (int i = 0; i < cartoes.size(); i++) {
            Plano p = desenhos.get(Math.min(i, desenhos.size() - 1)).get();
            p.titulo = cartoes.get(i).titulo();
            p.legenda = cartoes.get(i).texto();
            planos.add(p);
        }
        return new Animacao(acima, planos);
    }

    private static double[] v(double leste, double altura, double norte) {
        return new double[] {leste, altura, norte};
    }

    // ------------------------------------------------------------ abertura
    private static Plano tempestade() {
        Plano p = new Plano(Cenario.BASE);
        p.camera(v(-16, 17, -34), v(3, 9, -17), v(0, 4, 24), v(0, 2.5, 22)).poeira(0.02, 0.62).noite(0.25, 0.4)
                .ruido("lowFrequency_explosion_000", 3.2, 0.5, 0.7);
        p.pessoa(-3, 2, LARANJA).anda(-2, 20, 0.5, 9);
        p.pessoa(1, -1, AZUL_ESCURO).anda(2, 17, 0.5, 9);
        p.pessoa(4, 5, AMARELO).anda(5, 24, 0.5, 9);
        p.ciborgue(Quem.GEORGE, -8, 10, Animacao.AZUL).olha(2, 6);
        return p;
    }

    private static Plano convivencia() {
        Plano p = new Plano(Cenario.BASE);
        p.camera(v(-9, 3.6, -3), v(8, 3.0, -1), v(0, 1.4, 12), v(7, 1.3, 13)).dura(8)
                .ruido("confirmation_001", 1.5, 0.4, 1.1);
        p.ciborgue(Quem.GEORGE, 15, 13.5, Animacao.AZUL).olha(22, 15).faz("Pickup", 0);
        p.ciborgue(Quem.MIKE, -9, 9, Animacao.AZUL).anda(3, 12.5, 0, 8.5);
        p.ciborgue(Quem.GEORGE, -4, 19, Animacao.AZUL).anda(-14, 20, 0, 9);
        p.ciborgue(Quem.MIKE, 9, 19, Animacao.AZUL).olha(5, 8).faz("Hello", 2);
        p.pessoa(5.5, 9.5, LARANJA).olha(0, 0).acena();
        p.pessoa(17.5, 11, VERDE_MUSGO).olha(22, 15).trabalha();
        p.faisca(1.5, 7, 1.7).anda(7, 10, 0, 8).olha(0, 0);
        return p;
    }

    private static Plano emocoes() {
        Plano p = new Plano(Cenario.BASE);
        p.camera(v(2.6, 2.5, 3.6), v(-1.4, 2.1, 4.8), v(0.9, 1.55, 10), v(0.7, 1.5, 10)).lente(44, 38).noite(0.3, 0.45)
                .dura(8.5).onda(-0.2, 10, 2.6, 3.6, 0x9a5a30).onda(-0.2, 10, 4.4, 5.4, 0x8a3f38)
                .ruido("forceField_001", 2.6, 0.35, 1.4);
        p.ciborgue(Quem.MIKE, -0.2, 10, Animacao.AZUL).olha(2.6, 9.2).faz("Hello", 2.4);
        p.pessoa(2.6, 9.3, AMARELO).olha(-0.2, 10).acena();
        return p;
    }

    private static Plano invasao() {
        Plano p = new Plano(Cenario.BASE);
        p.camera(v(-6, 2.9, 4.6), v(-4, 2.4, 7.4), v(0.4, 1.5, 11), v(0.2, 1.8, 11.6)).lente(46, 40).noite(1, 1)
                .poeira(0.05, 0.1).dura(9).console(0, 10)
                .raio(v(0, 1.9, 10), v(0, 2.25, 13.2), 1.8, 6.2, Animacao.VERDE)
                .onda(0, 13.2, 5, 6.8, Animacao.VERDE)
                .ruido("computerNoise_000", 2.4, 0.6, 1.3).ruido("computerNoise_000", 5, 0.8, 0.6);
        p.pessoa(0.15, 8.9, INVASOR).olha(0, 13).trabalha();
        p.ciborgue(Quem.GEORGE, 0, 13.2, Animacao.AZUL).olha(0, 8).muda(Animacao.VERDE, 5).faz("Punch", 6.4);
        return p;
    }

    private static Plano contagio() {
        Plano p = new Plano(Cenario.BASE);
        p.camera(v(-11, 3.4, 3), v(4, 2.6, 1.5), v(-3, 1.6, 14), v(2, 1.6, 14)).noite(1, 1).poeira(0.1, 0.3).dura(8.5);
        double[][] lugares = {{-8, 13}, {-4, 15.5}, {0, 13.5}, {4, 16}, {8, 13}};
        for (int i = 0; i < lugares.length; i++) {
            double quando = 1.3 + i * 1.0;
            Ator a = p.ciborgue(i % 2 == 0 ? Quem.GEORGE : Quem.MIKE, lugares[i][0], lugares[i][1], Animacao.AZUL)
                    .olha(lugares[i][0] * 0.5, 0).muda(Animacao.VERDE, quando);
            if (i % 2 == 0) {
                a.faz("Punch", 6.6);
            }
            p.onda(lugares[i][0], lugares[i][1], quando, quando + 1.2, Animacao.VERDE);
            if (i + 1 < lugares.length) {
                p.raio(v(lugares[i][0], 2, lugares[i][1]), v(lugares[i + 1][0], 2, lugares[i + 1][1]), quando + 0.25,
                        quando + 1.0, Animacao.VERDE);
            }
        }
        p.ruido("computerNoise_000", 1.3, 0.6, 0.8).ruido("computerNoise_000", 3.3, 0.7, 0.65)
                .ruido("computerNoise_000", 5.3, 0.8, 0.5);
        return p;
    }

    private static Plano hostis() {
        Plano p = new Plano(Cenario.BASE);
        p.camera(v(-1, 1.9, -1.5), v(0.8, 2.7, -4.5), v(0, 1.7, 11), v(0, 1.3, 6)).noite(0.55, 0.72).poeira(0.45, 0.72)
                .dura(8.5).ruido("explosionCrunch_000", 1.8, 0.55, 0.8)
                .ruido("lowFrequency_explosion_000", 4.5, 0.6, 0.6);
        p.ciborgue(Quem.GEORGE, -2.6, 13, Animacao.VERDE).anda(-1.8, 4.2, 0, 8.5);
        p.ciborgue(Quem.MIKE, 0.4, 16, Animacao.VERDE).anda(0.5, 7, 0.4, 8.5);
        p.ciborgue(Quem.GEORGE, 3, 12.5, Animacao.VERDE).anda(2.2, 4.4, 0.8, 8.5);
        p.ciborgue(Quem.MIKE, -5.5, 16, Animacao.VERDE).anda(-4.4, 9, 0.2, 8.5);
        p.ciborgue(Quem.MIKE, 5.8, 15, Animacao.VERDE).anda(4.8, 8.5, 0.6, 8.5);
        // As pessoas cruzam a frente dos ciborgues, correndo.
        p.pessoa(1.6, 7.5, LARANJA).anda(9.5, 3.5, 0.8, 5.2);
        p.pessoa(-1.2, 6, AZUL_ESCURO).anda(-8.5, 1.5, 1.4, 6.4);
        return p;
    }

    private static Plano jangada() {
        Plano p = new Plano(Cenario.ESPACO);
        p.camera(v(17, 7, 30), v(-8, 5, 25), v(0, 0, -14), v(0, 1, -30)).lente(60, 56).dura(9)
                .ruido("thrusterFire_000", 0.2, 0.5, 0.8);
        return p;
    }

    // ------------------------------------------------------------ final: podem descansar
    private static Plano desligamento() {
        Plano p = new Plano(Cenario.BASE);
        p.camera(v(-3, 4, -4), v(2, 7, -10), v(0, 1.4, 14), v(0, 0.8, 13)).noite(0.85, 0.65).poeira(0.55, 0.35)
                .dura(9).onda(0, 14, 0.8, 4.5, 0xcfe8ff).ruido("forceField_000", 0.8, 0.7, 0.7);
        double[][] lugares = {{-7.5, 13}, {-4.5, 17}, {-1.5, 12.5}, {1.8, 16.5}, {4.8, 12}, {7.8, 15.5}};
        for (int i = 0; i < lugares.length; i++) {
            double quando = 2 + i * 0.75;
            p.ciborgue(i % 2 == 0 ? Quem.MIKE : Quem.GEORGE, lugares[i][0], lugares[i][1], Animacao.VERDE)
                    .olha(0, -4).faz("Death", quando).muda(Animacao.APAGADO, quando + 0.8);
            p.ruido("impactPlate_light_001", quando + 0.7, 0.5, 0.75);
        }
        return p;
    }

    private static Plano ceuLimpo() {
        Plano p = new Plano(Cenario.BASE);
        p.camera(v(-12, 7, -8), v(-4, 4, -1), v(2, 2, 28), v(0, 1.5, 17)).poeira(0.55, 0).noite(0.55, 0).dura(9)
                .ruido("confirmation_001", 4, 0.5, 0.9);
        p.pessoa(-3, 30, LARANJA).anda(-3.5, 12, 0.5, 8).olha(-4, 0).acena();
        p.pessoa(0.5, 32, AZUL_ESCURO).anda(0, 13.5, 0.8, 8.5).olha(-4, 0).acena();
        p.pessoa(3.5, 29, VERDE_MUSGO).anda(3, 11.5, 1, 8).olha(-4, 0).acena();
        p.pessoa(6.5, 33, AMARELO).anda(6, 15, 0.5, 8.8).olha(-4, 0);
        p.ciborgue(Quem.GEORGE, -10, 12, Animacao.APAGADO).olha(-2, 4).faz("Death", -20);
        p.ciborgue(Quem.MIKE, 11, 17, Animacao.APAGADO).olha(2, 4).faz("Death", -20);
        p.faisca(-6, 8, 1.6).olha(0, 20);
        return p;
    }

    private static Plano memoria() {
        Plano p = new Plano(Cenario.BASE);
        p.camera(v(6.5, 2.8, 2), v(11, 7.5, -6), v(-0.5, 1.5, 13), v(-1, 1, 14)).lente(50, 56).noite(0.4, 0.62)
                .dura(10);
        for (int i = 0; i < 6; i++) {
            p.ciborgue(i % 2 == 0 ? Quem.GEORGE : Quem.MIKE, -8 + i * 3.1, 14.5, Animacao.APAGADO)
                    .olha(-8 + i * 3.1, 0);
        }
        p.pessoa(0, 5, PROFESSOR).anda(-0.5, 10.5, 0.5, 4.5).olha(-0.5, 14.5);
        p.faisca(1.4, 10, 1.4).olha(-0.5, 14.5);
        return p;
    }

    // ------------------------------------------------------------ final: plantem conosco
    private static Plano cura() {
        Plano p = new Plano(Cenario.BASE);
        p.camera(v(-9, 3.4, 1), v(5, 2.8, 2), v(-2, 1.6, 13.5), v(1, 1.6, 13.5)).noite(0.75, 0.2).poeira(0.5, 0.1)
                .dura(9).onda(0, 13.5, 0.8, 4.8, Animacao.AZUL).ruido("forceField_000", 0.8, 0.7, 1.1);
        double[][] lugares = {{-8, 13}, {-4, 15.5}, {0, 13}, {4, 15.5}, {8, 13}};
        for (int i = 0; i < lugares.length; i++) {
            double quando = 2.2 + i * 0.7;
            p.ciborgue(i % 2 == 0 ? Quem.GEORGE : Quem.MIKE, lugares[i][0], lugares[i][1], Animacao.VERDE)
                    .olha(lugares[i][0] * 0.5, 0).muda(Animacao.AZUL, quando).faz("Yes", quando + 0.6);
            p.onda(lugares[i][0], lugares[i][1], quando, quando + 1.1, Animacao.AZUL);
        }
        p.ruido("confirmation_001", 5.8, 0.6, 1);
        return p;
    }

    private static Plano canteiros() {
        Plano p = new Plano(Cenario.BASE);
        p.camera(v(-10, 5.5, -1), v(7, 4.2, 1), v(-1, 0.9, 12), v(1, 0.9, 12)).dura(9.5).estufa(0, 12)
                .canteiro(-5, 10, 1, 8, 0).canteiro(0, 10, 1.6, 8.5, 0).canteiro(5, 10, 2.2, 9, 0)
                .canteiro(-2.5, 14.5, 2.8, 9.2, 0).canteiro(2.5, 14.5, 3.4, 9.5, 0)
                .ruido("confirmation_001", 2, 0.35, 1.3);
        p.ciborgue(Quem.GEORGE, -5, 7.8, Animacao.AZUL).olha(-5, 10).faz("Pickup", 0);
        p.ciborgue(Quem.MIKE, 5.2, 7.9, Animacao.AZUL).olha(5, 10).faz("Pickup", 0.6);
        p.ciborgue(Quem.GEORGE, 8, 16, Animacao.AZUL).anda(2, 17.5, 0, 7).olha(2.5, 14.5).faz("Pickup", 7);
        p.pessoa(0.2, 8.2, LARANJA).olha(0, 10).trabalha();
        p.pessoa(-2.7, 16.6, VERDE_MUSGO).olha(-2.5, 14.5).trabalha();
        return p;
    }

    private static Plano colheita() {
        Plano p = new Plano(Cenario.BASE);
        p.camera(v(1.6, 2.3, 4.8), v(-0.5, 1.65, 6.6), v(0, 1.1, 10), v(0, 0.95, 10)).lente(48, 40).dura(10)
                .estufa(0, 12).canteiro(0, 10, -1, 3.5, 0xe3402a).canteiro(-5, 12, -9, -8, 0xe3402a)
                .canteiro(5, 12, -9, -8, 0xe3402a).ruido("confirmation_001", 3.5, 0.6, 1.2);
        p.faisca(1.15, 9.5, 1.25).olha(0, 10);
        p.ciborgue(Quem.MIKE, -2.4, 11.2, Animacao.AZUL).olha(0, 9).faz("Yes", 3.6);
        p.pessoa(2.7, 11.4, AMARELO).olha(0, 8).acena();
        p.ciborgue(Quem.GEORGE, 5.6, 16, Animacao.AZUL).olha(0, 6).faz("Hello", 4.5);
        return p;
    }
}
