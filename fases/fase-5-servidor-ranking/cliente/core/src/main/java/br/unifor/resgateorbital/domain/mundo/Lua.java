package br.unifor.resgateorbital.domain.mundo;

import br.unifor.resgateorbital.domain.geo.Mat;
import br.unifor.resgateorbital.domain.geo.Ruido;
import br.unifor.resgateorbital.domain.geo.Sorte;
import br.unifor.resgateorbital.domain.geo.Vetor3;

import java.util.ArrayList;
import java.util.List;

/** Lua irregular, com crateras e uma area plana onde fica a pista. */
public final class Lua implements Corpo {
    public static final int RESOLUCAO = 44;

    private final String id;
    private final String nome;
    private final double gravidade;
    private final Vetor3 centro;
    private final double raio;
    private final int semente;
    private final Vetor3 direcaoDaPista;
    private final List<Vetor3> crateras = new ArrayList<>();
    private final List<Double> raiosDasCrateras = new ArrayList<>();
    private final double alturaDaPista;
    private final double[][] grade = new double[6][(RESOLUCAO + 2) * (RESOLUCAO + 2)];
    private final boolean[][] calculada = new boolean[6][(RESOLUCAO + 2) * (RESOLUCAO + 2)];
    private final Vetor3 relativo = new Vetor3();
    private final Vetor3 temporario = new Vetor3();

    public Lua(String id, String nome, double gravidade, Vetor3 centro, double raio, int semente,
            Vetor3 direcaoDaPista) {
        this.id = id;
        this.nome = nome;
        this.gravidade = gravidade;
        this.centro = centro;
        this.raio = raio;
        this.semente = semente;
        this.direcaoDaPista = direcaoDaPista;
        Sorte sorte = new Sorte(semente);
        while (crateras.size() < 26) {
            Vetor3 d = sorte.direcao();
            double r = sorte.entre(0.08, 0.34);
            if (d.angulo(direcaoDaPista) > r + 0.28) {
                crateras.add(d);
                raiosDasCrateras.add(r);
            }
        }
        alturaDaPista = bruto(direcaoDaPista);
    }

    private double bruto(Vetor3 d) {
        double h = (Ruido.em(d.x * 2.1 + semente, d.y * 2.1, d.z * 2.1) - 0.5) * raio * 0.26;
        h += (Ruido.em(d.x * 6, d.y * 6 + semente, d.z * 6) - 0.5) * raio * 0.07;
        h += (Ruido.em(d.x * 19, d.y * 19, d.z * 19 + semente) - 0.5) * raio * 0.016;
        for (int i = 0; i < crateras.size(); i++) {
            double r = raiosDasCrateras.get(i);
            double q = d.angulo(crateras.get(i)) / r;
            if (q < 1) {
                h -= (1 - q * q) * r * raio * 0.16;
            }
            h += Math.max(0, 1 - Math.abs(q - 1.05) * 3) * r * raio * 0.05;
        }
        return h;
    }

    /** Altura do relevo em uma direcao, ja com a area da pista aplanada. */
    public double relevo(Vetor3 d) {
        double plano = 62 / raio;
        return Mat.misturar(bruto(d), alturaDaPista, Mat.rampa(plano * 1.9, plano, d.angulo(direcaoDaPista)));
    }

    private double naGrade(int face, int i, int j) {
        int k = j * (RESOLUCAO + 2) + i;
        if (!calculada[face][k]) {
            Cubo.direcao(face, (double) i / RESOLUCAO * 2 - 1, (double) j / RESOLUCAO * 2 - 1, temporario);
            grade[face][k] = relevo(temporario);
            calculada[face][k] = true;
        }
        return grade[face][k];
    }

    private double raioEm(Vetor3 d) {
        int face = Cubo.face(d);
        double[] uv = Cubo.uv(face, d);
        double gu = Mat.limitar((uv[0] + 1) / 2 * RESOLUCAO, 0, RESOLUCAO - 1e-4);
        double gv = Mat.limitar((uv[1] + 1) / 2 * RESOLUCAO, 0, RESOLUCAO - 1e-4);
        return raio + Cubo.interpolar((i, j) -> naGrade(face, i, j), gu, gv);
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public String nome() {
        return nome;
    }

    @Override
    public double gravidade() {
        return gravidade;
    }

    @Override
    public boolean precisaAncorar() {
        return true;
    }

    @Override
    public Vetor3 cima(Vetor3 p, Vetor3 saida) {
        return saida.set(p).subtrair(centro).normalizar();
    }

    @Override
    public double altura(Vetor3 p) {
        relativo.set(p).subtrair(centro);
        double r = relativo.tamanho();
        return r - raioEm(relativo.normalizar());
    }

    @Override
    public Vetor3 colocar(Vetor3 p, double altura) {
        relativo.set(p).subtrair(centro).normalizar();
        double r = raioEm(relativo) + altura;
        return p.set(centro).somar(relativo, r);
    }

    @Override
    public boolean contem(Vetor3 p) {
        return p.distancia(centro) < raio + 210;
    }

    public Vetor3 centro() {
        return centro;
    }

    public double raio() {
        return raio;
    }

    public int semente() {
        return semente;
    }

    public Vetor3 direcaoDaPista() {
        return direcaoDaPista;
    }
}
