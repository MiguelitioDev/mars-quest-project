package br.unifor.resgateorbital.domain.geo;

/** Rotacao em quaternio. Convencao: um objeto olha para -Z, com +Y para cima. */
public final class Giro {
    public double x;
    public double y;
    public double z;
    public double w = 1;

    public Giro() {
    }

    public Giro set(Giro g) {
        x = g.x;
        y = g.y;
        z = g.z;
        w = g.w;
        return this;
    }

    public Giro copia() {
        return new Giro().set(this);
    }

    public Giro identidade() {
        x = 0;
        y = 0;
        z = 0;
        w = 1;
        return this;
    }

    public static Giro eixo(Vetor3 e, double angulo) {
        return new Giro().deEixo(e.x, e.y, e.z, angulo);
    }

    public Giro deEixo(double ex, double ey, double ez, double angulo) {
        double s = Math.sin(angulo / 2);
        x = ex * s;
        y = ey * s;
        z = ez * s;
        w = Math.cos(angulo / 2);
        return this;
    }

    /** this = this * g (g aplicado nos eixos do proprio objeto). */
    public Giro vezes(Giro g) {
        return produto(this, g);
    }

    /** this = g * this (g aplicado nos eixos do mundo). */
    public Giro antes(Giro g) {
        return produto(g, this);
    }

    private Giro produto(Giro a, Giro b) {
        double nx = a.x * b.w + a.w * b.x + a.y * b.z - a.z * b.y;
        double ny = a.y * b.w + a.w * b.y + a.z * b.x - a.x * b.z;
        double nz = a.z * b.w + a.w * b.z + a.x * b.y - a.y * b.x;
        double nw = a.w * b.w - a.x * b.x - a.y * b.y - a.z * b.z;
        x = nx;
        y = ny;
        z = nz;
        w = nw;
        return normalizar();
    }

    private Giro normalizar() {
        double t = Math.sqrt(x * x + y * y + z * z + w * w);
        if (t < 1e-12) {
            return identidade();
        }
        x /= t;
        y /= t;
        z /= t;
        w /= t;
        return this;
    }

    public Giro inverso() {
        Giro g = copia();
        g.x = -g.x;
        g.y = -g.y;
        g.z = -g.z;
        return g;
    }

    /** Gira o vetor (no proprio vetor). */
    public Vetor3 girar(Vetor3 v) {
        double tx = 2 * (y * v.z - z * v.y);
        double ty = 2 * (z * v.x - x * v.z);
        double tz = 2 * (x * v.y - y * v.x);
        return v.set(v.x + w * tx + y * tz - z * ty, v.y + w * ty + z * tx - x * tz, v.z + w * tz + x * ty - y * tx);
    }

    public Vetor3 frente() {
        return girar(new Vetor3(0, 0, -1));
    }

    public Vetor3 cima() {
        return girar(new Vetor3(0, 1, 0));
    }

    public Vetor3 direita() {
        return girar(new Vetor3(1, 0, 0));
    }

    /** Aproxima de outra rotacao pelo caminho mais curto; k vai de 0 a 1. */
    public Giro aproximar(Giro alvo, double k) {
        double bx = alvo.x;
        double by = alvo.y;
        double bz = alvo.z;
        double bw = alvo.w;
        double cos = x * bx + y * by + z * bz + w * bw;
        if (cos < 0) {
            cos = -cos;
            bx = -bx;
            by = -by;
            bz = -bz;
            bw = -bw;
        }
        double a = 1 - k;
        double b = k;
        if (cos < 0.9995) {
            double angulo = Math.acos(cos);
            double s = Math.sin(angulo);
            a = Math.sin((1 - k) * angulo) / s;
            b = Math.sin(k * angulo) / s;
        }
        x = x * a + bx * b;
        y = y * a + by * b;
        z = z * a + bz * b;
        w = w * a + bw * b;
        return normalizar();
    }

    /** Rotacao que leva o vetor unitario "de" ate o vetor unitario "para". */
    public static Giro entre(Vetor3 de, Vetor3 para) {
        Giro g = new Giro();
        double r = de.ponto(para) + 1;
        if (r < 1e-9) {
            if (Math.abs(de.x) > Math.abs(de.z)) {
                g.x = -de.y;
                g.y = de.x;
                g.z = 0;
            } else {
                g.x = 0;
                g.y = -de.z;
                g.z = de.y;
            }
            g.w = 0;
        } else {
            Vetor3 c = de.copia().vetorial(para);
            g.x = c.x;
            g.y = c.y;
            g.z = c.z;
            g.w = r;
        }
        return g.normalizar();
    }

    /** Rotacao formada por tres eixos unitarios e perpendiculares (direita, cima, tras). */
    public static Giro base(Vetor3 ex, Vetor3 ey, Vetor3 ez) {
        Giro g = new Giro();
        double traco = ex.x + ey.y + ez.z;
        if (traco > 0) {
            double s = 0.5 / Math.sqrt(traco + 1);
            g.w = 0.25 / s;
            g.x = (ey.z - ez.y) * s;
            g.y = (ez.x - ex.z) * s;
            g.z = (ex.y - ey.x) * s;
        } else if (ex.x > ey.y && ex.x > ez.z) {
            double s = 2 * Math.sqrt(1 + ex.x - ey.y - ez.z);
            g.w = (ey.z - ez.y) / s;
            g.x = 0.25 * s;
            g.y = (ey.x + ex.y) / s;
            g.z = (ez.x + ex.z) / s;
        } else if (ey.y > ez.z) {
            double s = 2 * Math.sqrt(1 + ey.y - ex.x - ez.z);
            g.w = (ez.x - ex.z) / s;
            g.x = (ey.x + ex.y) / s;
            g.y = 0.25 * s;
            g.z = (ez.y + ey.z) / s;
        } else {
            double s = 2 * Math.sqrt(1 + ez.z - ex.x - ey.y);
            g.w = (ex.y - ey.x) / s;
            g.x = (ez.x + ex.z) / s;
            g.y = (ez.y + ey.z) / s;
            g.z = 0.25 * s;
        }
        return g.normalizar();
    }

    /** Objeto em pe sobre "cima", olhando o mais proximo possivel de "frente". */
    public static Giro emPe(Vetor3 cima, Vetor3 frente) {
        Vetor3 ey = cima.copia().normalizar();
        Vetor3 ez = frente.copia().noPlano(ey).normalizar().escalar(-1);
        if (ez.tamanho2() < 1e-8) {
            ez = new Vetor3(0, 0, 1).noPlano(ey).normalizar();
        }
        Vetor3 ex = ey.copia().vetorial(ez).normalizar();
        return base(ex, ey, ez);
    }

    /** Rotacao de quem esta em "de" olhando para "para". */
    public static Giro olhar(Vetor3 de, Vetor3 para, Vetor3 cima) {
        Vetor3 ez = de.copia().subtrair(para).normalizar();
        Vetor3 ex = cima.copia().vetorial(ez);
        if (ex.tamanho2() < 1e-8) {
            ex = new Vetor3(1, 0, 0).noPlano(ez);
        }
        ex.normalizar();
        Vetor3 ey = ez.copia().vetorial(ex);
        return base(ex, ey, ez);
    }
}
