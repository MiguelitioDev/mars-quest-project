package br.unifor.resgateorbital.gdx.render;

import br.unifor.resgateorbital.domain.geo.Mat;
import br.unifor.resgateorbital.domain.geo.Sorte;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.mundo.Mapa;
import br.unifor.resgateorbital.domain.mundo.Relevo;

/** Luz, ceu, nevoa e tempestade. Tudo muda aos poucos conforme a altitude, sem telas de carregamento. */
public final class Ambiente {
    private static final Cor DIA_HORIZONTE = Cor.de(0xd69a70);
    private static final Cor DIA_ALTO = Cor.de(0x7e5140);
    private static final Cor NOITE_HORIZONTE = Cor.de(0x140f19);
    private static final Cor NOITE_ALTO = Cor.de(0x03050c);
    private static final Cor PO_HORIZONTE = Cor.de(0x8a4522);
    private static final Cor PO_ALTO = Cor.de(0x3c1b0e);
    private static final Cor PO_NOITE = Cor.de(0x1d0d08);

    public final Vetor3 sol = Mapa.SOL_DE_DIA.copia();
    public final Vetor3 cima = new Vetor3(0, 1, 0);
    public final Vetor3 tempestade;
    /** Quanto a camera esta dentro da atmosfera, de 0 a 1. */
    public double atm;
    public double dia = 1;
    /** Forca da tempestade ao redor da camera, de 0 a 1. */
    public double po;
    public double raio;
    public double escuro;
    /** Tempestade pedida por uma missao ou pelo jogador. */
    public boolean forcada;
    /** Quando uma cena contada dirige o clima, a forca exata da poeira; negativo no jogo normal. */
    public double poDaCena = -1;
    public boolean calma;
    public final Cor horizonte = new Cor();
    public final Cor alto = new Cor();
    public final Cor nevoa = new Cor();
    public double densidade;
    public double limbo = 1;
    public double exposicao = 1;
    public final Cor solCor = new Cor();
    public final Cor ceuCor = new Cor();
    public final Cor chaoCor = new Cor();
    public final Vetor3[] lampadas = {new Vetor3(), new Vetor3(), new Vetor3(), new Vetor3()};
    public final Cor[] lampadasCor = {new Cor(), new Cor(), new Cor(), new Cor()};
    public final Vetor3 farolDirecao = new Vetor3(0, 0, -1);
    public double farol;

    private final Sorte sorte = new Sorte(41);
    private double proximoRaio = 4;

    public Ambiente(Vetor3 direcaoDaTempestade) {
        this.tempestade = direcaoDaTempestade;
    }

    /**
     * @param camera posicao da camera
     * @param foco ponto de interesse, de onde se mede a luz
     * @param aoRelampago chamado quando cai um raio
     */
    public void atualizar(double dt, double t, Vetor3 camera, Vetor3 foco, Runnable aoRelampago) {
        double alt = camera.tamanho() - Relevo.RAIO;
        cima.set(camera).normalizar();
        atm = Mat.rampa(950, 130, alt);
        dia = Mat.rampa(-0.14, 0.26, cima.ponto(sol));
        double angulo = cima.angulo(tempestade);
        double local = Mat.rampa(0.168, 0.077, angulo) * Mat.rampa(430, 190, alt);
        double querer = Math.max(local, forcada ? Mat.rampa(900, 300, alt) : 0);
        po = poDaCena >= 0 ? poDaCena : Mat.misturar(po, querer, Mat.suave(0.9, dt));
        if (po > 0.5) {
            proximoRaio -= dt;
            if (proximoRaio < 0) {
                proximoRaio = 4.5 + sorte.proximo() * 5;
                if (!calma) {
                    raio = 1;
                }
                aoRelampago.run();
            }
        }
        raio = Math.max(0, raio - dt * 3.2);
        double clarao = raio * (0.5 + 0.5 * Math.sin(t * 90));

        horizonte.set(NOITE_HORIZONTE).misturar(DIA_HORIZONTE, dia);
        alto.set(NOITE_ALTO).misturar(DIA_ALTO, dia);
        horizonte.misturar(PO_NOITE.copia().misturar(PO_HORIZONTE, dia), po);
        alto.misturar(PO_NOITE.copia().misturar(PO_ALTO, dia * 0.85), po);
        atm = Math.max(atm, po * 0.97);
        nevoa.r = 0;
        nevoa.g = 0;
        nevoa.b = 0;
        nevoa.misturar(horizonte, atm);
        densidade = atm * atm * Mat.misturar(0.00095, 0.023 * (1 + Math.sin(t * 0.9) * 0.16), po);
        limbo = 1 - atm;

        double alturaFoco = foco.tamanho() - Relevo.RAIO;
        double noChao = Mat.rampa(950, 200, alturaFoco);
        double diaFoco = Mat.rampa(-0.1, 0.22, foco.copia().normalizar().ponto(sol));
        solCor.set(Cor.de(0xcfe4ff)).misturar(Cor.de(0xffe2c4), noChao)
                .vezes((Mat.misturar(1.25, 0.86, noChao) * Mat.misturar(1, diaFoco, noChao) * (1 - po * 0.75))
                        + clarao * 1.6);
        ceuCor.set(Cor.de(0x2c5580).vezes(1.6)).misturar(Cor.de(0xe8b896)
                .vezes(Mat.misturar(0.1, 0.52, diaFoco) * (1 - po * 0.3)), noChao).vezes(1 + clarao * 2);
        chaoCor.set(Cor.de(0x03060c).vezes(2)).misturar(Cor.de(0x84401f)
                .vezes(Mat.misturar(0.32, 1.05, diaFoco)), noChao);
        escuro = Math.max(1 - diaFoco, po) * noChao;
        exposicao = Mat.misturar(1.05, Mat.misturar(1.2, 0.94, diaFoco), noChao);
    }

    public void apagarLampadas() {
        for (Cor c : lampadasCor) {
            c.r = 0;
            c.g = 0;
            c.b = 0;
        }
        farol = 0;
    }
}
