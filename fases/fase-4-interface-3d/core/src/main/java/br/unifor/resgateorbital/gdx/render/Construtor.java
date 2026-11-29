package br.unifor.resgateorbital.gdx.render;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Vetor3;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.FloatArray;

/** Junta triangulos com cor (e brilho proprio) e gera a malha da placa de video. */
public final class Construtor {
    public static final int FLOATS_POR_VERTICE = 10;

    /** Malha pronta para desenhar. */
    public static final class Malha implements Disposable {
        private final Mesh mesh;
        public final int triangulos;

        private Malha(Mesh mesh, int triangulos) {
            this.mesh = mesh;
            this.triangulos = triangulos;
        }

        void desenhar(ShaderProgram programa) {
            mesh.render(programa, GL20.GL_TRIANGLES);
        }

        @Override
        public void dispose() {
            mesh.dispose();
        }
    }

    private final FloatArray dados = new FloatArray();

    public void vertice(double x, double y, double z, double nx, double ny, double nz, Cor c, float brilho) {
        dados.add((float) x, (float) y, (float) z);
        dados.add((float) nx, (float) ny, (float) nz);
        dados.add(c.r, c.g, c.b);
        dados.add(brilho);
    }

    /** Triangulo de face plana (sentido anti-horario visto de fora). */
    public void triangulo(Vetor3 a, Vetor3 b, Vetor3 c, Cor cor, float brilho) {
        Vetor3 n = b.copia().subtrair(a).vetorial(c.copia().subtrair(a)).normalizar();
        vertice(a.x, a.y, a.z, n.x, n.y, n.z, cor, brilho);
        vertice(b.x, b.y, b.z, n.x, n.y, n.z, cor, brilho);
        vertice(c.x, c.y, c.z, n.x, n.y, n.z, cor, brilho);
    }

    public void quadrilatero(Vetor3 a, Vetor3 b, Vetor3 c, Vetor3 d, Cor cor, float brilho) {
        triangulo(a, b, c, cor, brilho);
        triangulo(a, c, d, cor, brilho);
    }

    /** Caixa com centro, tamanho e rotacao opcional. */
    public void caixa(Vetor3 centro, double largura, double altura, double profundidade, Giro giro, Cor cor,
            float brilho) {
        Vetor3[] v = new Vetor3[8];
        for (int i = 0; i < 8; i++) {
            Vetor3 p = new Vetor3((i & 1) == 0 ? -largura / 2 : largura / 2, (i & 2) == 0 ? -altura / 2 : altura / 2,
                    (i & 4) == 0 ? -profundidade / 2 : profundidade / 2);
            if (giro != null) {
                giro.girar(p);
            }
            v[i] = p.somar(centro);
        }
        quadrilatero(v[4], v[5], v[7], v[6], cor, brilho);
        quadrilatero(v[1], v[0], v[2], v[3], cor, brilho);
        quadrilatero(v[5], v[1], v[3], v[7], cor, brilho);
        quadrilatero(v[0], v[4], v[6], v[2], cor, brilho);
        quadrilatero(v[6], v[7], v[3], v[2], cor, brilho);
        quadrilatero(v[0], v[1], v[5], v[4], cor, brilho);
    }

    /** Cilindro ou tronco de cone em pe, a partir da base. */
    public void cilindro(Vetor3 base, double raioBaixo, double raioAlto, double altura, int lados, Cor cor,
            float brilho) {
        Vetor3 topo = base.copia().somar(0, altura, 0);
        for (int i = 0; i < lados; i++) {
            double a = 2 * Math.PI * i / lados;
            double b = 2 * Math.PI * (i + 1) / lados;
            Vetor3 p0 = base.copia().somar(Math.cos(a) * raioBaixo, 0, -Math.sin(a) * raioBaixo);
            Vetor3 p1 = base.copia().somar(Math.cos(b) * raioBaixo, 0, -Math.sin(b) * raioBaixo);
            Vetor3 q0 = topo.copia().somar(Math.cos(a) * raioAlto, 0, -Math.sin(a) * raioAlto);
            Vetor3 q1 = topo.copia().somar(Math.cos(b) * raioAlto, 0, -Math.sin(b) * raioAlto);
            quadrilatero(p0, p1, q1, q0, cor, brilho);
            triangulo(topo, q0, q1, cor, brilho);
            triangulo(base, p1, p0, cor, brilho);
        }
    }

    /** Esfera de faces planas, opcionalmente achatada. */
    public void esfera(Vetor3 centro, double rx, double ry, double rz, int divisoes, Cor cor, float brilho) {
        for (int j = 0; j < divisoes; j++) {
            double t0 = Math.PI * j / divisoes - Math.PI / 2;
            double t1 = Math.PI * (j + 1) / divisoes - Math.PI / 2;
            int fatias = divisoes * 2;
            for (int i = 0; i < fatias; i++) {
                double a = 2 * Math.PI * i / fatias;
                double b = 2 * Math.PI * (i + 1) / fatias;
                Vetor3 p00 = naEsfera(centro, rx, ry, rz, t0, a);
                Vetor3 p01 = naEsfera(centro, rx, ry, rz, t0, b);
                Vetor3 p11 = naEsfera(centro, rx, ry, rz, t1, b);
                Vetor3 p10 = naEsfera(centro, rx, ry, rz, t1, a);
                if (j > 0) {
                    triangulo(p00, p01, p11, cor, brilho);
                }
                if (j < divisoes - 1) {
                    triangulo(p00, p11, p10, cor, brilho);
                }
            }
        }
    }

    private static Vetor3 naEsfera(Vetor3 c, double rx, double ry, double rz, double lat, double lon) {
        return new Vetor3(c.x + Math.cos(lat) * Math.cos(lon) * rx, c.y + Math.sin(lat) * ry,
                c.z - Math.cos(lat) * Math.sin(lon) * rz);
    }

    /** Copia uma lista de vertices aplicando escala, rotacao e deslocamento. */
    public void copiar(float[] origem, double escala, Giro giro, Vetor3 deslocamento) {
        Vetor3 p = new Vetor3();
        Vetor3 n = new Vetor3();
        for (int i = 0; i < origem.length; i += FLOATS_POR_VERTICE) {
            p.set(origem[i], origem[i + 1], origem[i + 2]).escalar(escala);
            n.set(origem[i + 3], origem[i + 4], origem[i + 5]);
            if (giro != null) {
                giro.girar(p);
                giro.girar(n);
            }
            p.somar(deslocamento);
            dados.add((float) p.x, (float) p.y, (float) p.z);
            dados.add((float) n.x, (float) n.y, (float) n.z);
            dados.add(origem[i + 6], origem[i + 7], origem[i + 8]);
            dados.add(origem[i + 9]);
        }
    }

    public boolean vazio() {
        return dados.size == 0;
    }

    public float[] vertices() {
        return dados.toArray();
    }

    /** So as posicoes de uma lista de vertices, escaladas e deslocadas, para montar a forma solida. */
    static float[] posicoes(float[] origem, double escala, Vetor3 menos) {
        float[] saida = new float[origem.length / FLOATS_POR_VERTICE * 3];
        for (int i = 0, j = 0; i < origem.length; i += FLOATS_POR_VERTICE, j += 3) {
            saida[j] = (float) (origem[i] * escala - menos.x);
            saida[j + 1] = (float) (origem[i + 1] * escala - menos.y);
            saida[j + 2] = (float) (origem[i + 2] * escala - menos.z);
        }
        return saida;
    }

    public Malha construir() {
        int vertices = dados.size / FLOATS_POR_VERTICE;
        Mesh mesh = new Mesh(true, Math.max(1, vertices), 0,
                new VertexAttribute(Usage.Position, 3, "a_pos"),
                new VertexAttribute(Usage.Normal, 3, "a_nor"),
                new VertexAttribute(Usage.ColorUnpacked, 4, "a_cor"));
        mesh.setVertices(dados.items, 0, dados.size);
        return new Malha(mesh, vertices / 3);
    }
}
