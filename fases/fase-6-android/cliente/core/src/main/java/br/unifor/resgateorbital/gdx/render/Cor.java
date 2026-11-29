package br.unifor.resgateorbital.gdx.render;

/** Cor em espaco linear, usada nos calculos de luz. */
public final class Cor {
    public float r;
    public float g;
    public float b;

    public Cor() {
    }

    public Cor(float r, float g, float b) {
        this.r = r;
        this.g = g;
        this.b = b;
    }

    /** Converte uma cor sRGB hexadecimal (como nos editores de imagem) para linear. */
    public static Cor de(int rgb) {
        return new Cor(linear((rgb >> 16) & 255), linear((rgb >> 8) & 255), linear(rgb & 255));
    }

    private static float linear(int canal) {
        return (float) Math.pow(canal / 255.0, 2.2);
    }

    public Cor copia() {
        return new Cor(r, g, b);
    }

    public Cor set(Cor c) {
        r = c.r;
        g = c.g;
        b = c.b;
        return this;
    }

    public Cor misturar(Cor c, double k) {
        float t = (float) k;
        r += (c.r - r) * t;
        g += (c.g - g) * t;
        b += (c.b - b) * t;
        return this;
    }

    public Cor vezes(double k) {
        r *= (float) k;
        g *= (float) k;
        b *= (float) k;
        return this;
    }
}
