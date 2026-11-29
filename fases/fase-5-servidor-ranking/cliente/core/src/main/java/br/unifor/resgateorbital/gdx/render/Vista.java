package br.unifor.resgateorbital.gdx.render;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Vetor3;

import com.badlogic.gdx.math.Matrix4;

/**
 * A camera. Tudo e desenhado em relacao a ela: assim o chao nao treme mesmo a quilometros do centro do
 * planeta, onde a precisao dos numeros da placa de video nao basta.
 */
public final class Vista {
    public final Vetor3 posicao = new Vetor3();
    public final Giro giro = new Giro();
    public double campoDeVisao = 62;
    public double perto = 0.5;
    public double longe = 40000;
    public int largura = 1;
    public int altura = 1;
    public final Matrix4 projVista = new Matrix4();
    private final Matrix4 projecao = new Matrix4();
    private final Matrix4 vista = new Matrix4();
    private final Vetor3 frente = new Vetor3();
    private final Vetor3 direita = new Vetor3();
    private final Vetor3 topo = new Vetor3();

    public void atualizar() {
        frente.set(giro.frente());
        direita.set(giro.direita());
        topo.set(giro.cima());
        projecao.setToProjection((float) perto, (float) longe, (float) campoDeVisao, (float) largura / altura);
        float[] v = vista.idt().val;
        v[Matrix4.M00] = (float) direita.x;
        v[Matrix4.M01] = (float) direita.y;
        v[Matrix4.M02] = (float) direita.z;
        v[Matrix4.M10] = (float) topo.x;
        v[Matrix4.M11] = (float) topo.y;
        v[Matrix4.M12] = (float) topo.z;
        v[Matrix4.M20] = (float) -frente.x;
        v[Matrix4.M21] = (float) -frente.y;
        v[Matrix4.M22] = (float) -frente.z;
        projVista.set(projecao).mul(vista);
    }

    public Vetor3 frente() {
        return frente;
    }

    public Vetor3 direita() {
        return direita;
    }

    public Vetor3 topo() {
        return topo;
    }

    public double meiaAltura() {
        return Math.tan(Math.toRadians(campoDeVisao) / 2);
    }

    /**
     * Posicao de um ponto na tela.
     *
     * @return {x, y a partir de cima, profundidade}; profundidade negativa quer dizer atras da camera
     */
    public double[] projetar(Vetor3 mundo) {
        Vetor3 r = mundo.copia().subtrair(posicao);
        double z = r.ponto(frente);
        double t = meiaAltura();
        double divisor = Math.max(Math.abs(z), 1e-3);
        double x = r.ponto(direita) / divisor / (t * largura / altura);
        double y = r.ponto(topo) / divisor / t;
        return new double[] {(x * 0.5 + 0.5) * largura, (0.5 - y * 0.5) * altura, z};
    }

    /** Uma esfera aparece (ainda que em parte) na tela? */
    public boolean ve(Vetor3 centro, double raio) {
        Vetor3 r = centro.copia().subtrair(posicao);
        double z = r.ponto(frente);
        if (z < -raio) {
            return false;
        }
        double ty = meiaAltura();
        double tx = ty * largura / altura;
        double x = Math.abs(r.ponto(direita));
        double y = Math.abs(r.ponto(topo));
        return x - Math.max(z, 0) * tx <= raio * Math.sqrt(1 + tx * tx)
                && y - Math.max(z, 0) * ty <= raio * Math.sqrt(1 + ty * ty);
    }
}
