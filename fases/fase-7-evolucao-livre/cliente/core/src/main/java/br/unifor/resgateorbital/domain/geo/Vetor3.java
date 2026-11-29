package br.unifor.resgateorbital.domain.geo;

/** Vetor 3D em precisao dupla. As operacoes mudam o proprio vetor e o devolvem, para encadear. */
public final class Vetor3 {
    public double x;
    public double y;
    public double z;

    public Vetor3() {
    }

    public Vetor3(double x, double y, double z) {
        set(x, y, z);
    }

    public Vetor3 set(double nx, double ny, double nz) {
        x = nx;
        y = ny;
        z = nz;
        return this;
    }

    public Vetor3 set(Vetor3 v) {
        return set(v.x, v.y, v.z);
    }

    public Vetor3 copia() {
        return new Vetor3(x, y, z);
    }

    public Vetor3 somar(Vetor3 v) {
        return set(x + v.x, y + v.y, z + v.z);
    }

    public Vetor3 somar(Vetor3 v, double s) {
        return set(x + v.x * s, y + v.y * s, z + v.z * s);
    }

    public Vetor3 somar(double dx, double dy, double dz) {
        return set(x + dx, y + dy, z + dz);
    }

    public Vetor3 subtrair(Vetor3 v) {
        return set(x - v.x, y - v.y, z - v.z);
    }

    public Vetor3 escalar(double s) {
        return set(x * s, y * s, z * s);
    }

    public double tamanho() {
        return Math.sqrt(x * x + y * y + z * z);
    }

    public double tamanho2() {
        return x * x + y * y + z * z;
    }

    /** Vira um vetor de tamanho 1. O vetor nulo continua nulo. */
    public Vetor3 normalizar() {
        double t = tamanho();
        return t < 1e-12 ? this : escalar(1 / t);
    }

    public Vetor3 comTamanho(double t) {
        return normalizar().escalar(t);
    }

    public double ponto(Vetor3 v) {
        return x * v.x + y * v.y + z * v.z;
    }

    /** this = this x v */
    public Vetor3 vetorial(Vetor3 v) {
        return set(y * v.z - z * v.y, z * v.x - x * v.z, x * v.y - y * v.x);
    }

    public double distancia(Vetor3 v) {
        return Math.sqrt(distancia2(v));
    }

    public double distancia2(Vetor3 v) {
        double a = x - v.x;
        double b = y - v.y;
        double c = z - v.z;
        return a * a + b * b + c * c;
    }

    public Vetor3 misturar(Vetor3 alvo, double k) {
        return set(x + (alvo.x - x) * k, y + (alvo.y - y) * k, z + (alvo.z - z) * k);
    }

    /** Remove a parte do vetor que aponta na direcao da normal (que deve ter tamanho 1). */
    public Vetor3 noPlano(Vetor3 normal) {
        return somar(normal, -ponto(normal));
    }

    public double angulo(Vetor3 v) {
        double d = Math.sqrt(tamanho2() * v.tamanho2());
        return d < 1e-12 ? 0 : Math.acos(Mat.limitar(ponto(v) / d, -1, 1));
    }

    @Override
    public String toString() {
        return String.format("(%.2f, %.2f, %.2f)", x, y, z);
    }
}
