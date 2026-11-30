package br.unifor.resgateorbital.gdx;

import br.unifor.resgateorbital.domain.geo.Mat;

import java.util.ArrayList;
import java.util.List;

/**
 * Uma cena contada: planos em sequencia, cada um com camera, legenda, atores e clima. Aqui so ha dados e
 * tempo; o desenho fica em PalcoView. As posicoes sao metros (leste, altura, norte) a partir da Base Ares ou,
 * nos planos de espaco, no espaco da nave.
 */
public final class Animacao {
    public static final double LETRAS_POR_SEGUNDO = 34;
    /** Quanto a legenda completa fica na tela antes de passar sozinha. */
    private static final double LEITURA = 3.2;

    public enum Quem { GEORGE, MIKE, PESSOA, FAISCA }

    public enum Cenario { BASE, ESPACO }

    public static final int AZUL = 0x59c8ff;
    public static final int VERDE = 0x41ffa0;
    public static final int APAGADO = -1;

    /** Quem aparece em um plano: onde esta, para onde anda, o que faz e a cor dos olhos (ou do traje). */
    public static final class Ator {
        public final Quem quem;
        private final double leste;
        private final double norte;
        private double ateLeste;
        private double ateNorte;
        private double saida;
        private double chegada;
        private double altura;
        private double olhaLeste;
        private double olhaNorte;
        private String clipe = "Idle";
        private double inicioDoClipe;
        private int cor;
        private int corDepois;
        private double trocaDeCor = Double.MAX_VALUE;
        private boolean acenando;
        private boolean trabalhando;

        private Ator(Quem quem, double leste, double norte, int cor) {
            this.quem = quem;
            this.leste = leste;
            this.norte = norte;
            ateLeste = leste;
            ateNorte = norte;
            olhaLeste = leste;
            olhaNorte = norte - 10;
            this.cor = cor;
            corDepois = cor;
        }

        /** Para onde fica virado quando esta parado. */
        public Ator olha(double l, double n) {
            olhaLeste = l;
            olhaNorte = n;
            return this;
        }

        public Ator anda(double l, double n, double de, double ate) {
            ateLeste = l;
            ateNorte = n;
            saida = de;
            chegada = ate;
            return this;
        }

        /** Clipe do ciborgue (Idle, Walk, Hello, Pickup, Death, Punch, Yes), comecando no instante dado. */
        public Ator faz(String nome, double desde) {
            clipe = nome;
            inicioDoClipe = desde;
            return this;
        }

        public Ator muda(int novaCor, double instante) {
            corDepois = novaCor;
            trocaDeCor = instante;
            return this;
        }

        public Ator acena() {
            acenando = true;
            return this;
        }

        public Ator trabalha() {
            trabalhando = true;
            return this;
        }

        public Ator flutua(double metros) {
            altura = metros;
            return this;
        }

        private double fracao(double t) {
            return chegada <= saida ? 0 : Mat.limitar((t - saida) / (chegada - saida), 0, 1);
        }

        public double leste(double t) {
            return Mat.misturar(leste, ateLeste, fracao(t));
        }

        public double norte(double t) {
            return Mat.misturar(norte, ateNorte, fracao(t));
        }

        public double altura() {
            return altura;
        }

        public boolean andando(double t) {
            return t > saida && t < chegada && (leste != ateLeste || norte != ateNorte);
        }

        /** Metros por segundo enquanto anda. */
        public double rapidez(double t) {
            return andando(t) ? Math.hypot(ateLeste - leste, ateNorte - norte) / (chegada - saida) : 0;
        }

        /** Ponto para onde olha: o destino enquanto anda; depois, o ponto pedido. */
        public double[] mira(double t) {
            if (andando(t)) {
                return new double[] {leste(t) + ateLeste - leste, norte(t) + ateNorte - norte};
            }
            return new double[] {olhaLeste, olhaNorte};
        }

        public String clipe(double t) {
            if (andando(t)) {
                return "Walk";
            }
            return t >= inicioDoClipe ? clipe : "Idle";
        }

        public double tempoDoClipe(double t) {
            return andando(t) ? t - saida : t >= inicioDoClipe ? t - inicioDoClipe : t;
        }

        /** Cor dos olhos do ciborgue ou do traje da pessoa; APAGADO desliga os olhos. */
        public int cor(double t) {
            return t >= trocaDeCor ? corDepois : cor;
        }

        public double desdeATroca(double t) {
            return t - trocaDeCor;
        }

        public boolean acenando(double t) {
            return acenando && !andando(t);
        }

        public boolean trabalhando(double t) {
            return trabalhando && !andando(t);
        }
    }

    /** Enfeite de um plano: raio de luz, anel, canteiro, console ou estufa. */
    public static final class Efeito {
        public enum Tipo { RAIO, ONDA, CANTEIRO, CONSOLE, ESTUFA }

        public final Tipo tipo;
        public final double[] de;
        public final double[] ate;
        public final double inicio;
        public final double fim;
        public final int cor;

        private Efeito(Tipo tipo, double[] de, double[] ate, double inicio, double fim, int cor) {
            this.tipo = tipo;
            this.de = de;
            this.ate = ate;
            this.inicio = inicio;
            this.fim = fim;
            this.cor = cor;
        }

        public double fracao(double t) {
            return Mat.limitar((t - inicio) / Math.max(1e-6, fim - inicio), 0, 1);
        }
    }

    public static final class Ruido {
        public final String nome;
        public final double instante;
        public final float volume;
        public final float tom;

        private Ruido(String nome, double instante, float volume, float tom) {
            this.nome = nome;
            this.instante = instante;
            this.volume = volume;
            this.tom = tom;
        }
    }

    /** Um enquadramento com a sua legenda. */
    public static final class Plano {
        public final Cenario cenario;
        public String titulo = "";
        public String legenda = "";
        private double minimo = 7;
        private double[] olhoDe = {0, 10, -20};
        private double[] olhoAte = olhoDe;
        private double[] miraDe = {0, 1, 10};
        private double[] miraAte = miraDe;
        private double campoDe = 55;
        private double campoAte = 55;
        private double poeiraDe;
        private double poeiraAte;
        private double noiteDe;
        private double noiteAte;
        public final List<Ator> atores = new ArrayList<>();
        public final List<Efeito> efeitos = new ArrayList<>();
        public final List<Ruido> ruidos = new ArrayList<>();

        Plano(Cenario cenario) {
            this.cenario = cenario;
        }

        /** Camera: posicao e ponto mirado, no comeco e no fim do plano. */
        Plano camera(double[] olhoDe, double[] olhoAte, double[] miraDe, double[] miraAte) {
            this.olhoDe = olhoDe;
            this.olhoAte = olhoAte;
            this.miraDe = miraDe;
            this.miraAte = miraAte;
            return this;
        }

        Plano lente(double de, double ate) {
            campoDe = de;
            campoAte = ate;
            return this;
        }

        /** Forca da tempestade, de 0 a 1. */
        Plano poeira(double de, double ate) {
            poeiraDe = de;
            poeiraAte = ate;
            return this;
        }

        /** 0 e dia claro, 1 e noite. */
        Plano noite(double de, double ate) {
            noiteDe = de;
            noiteAte = ate;
            return this;
        }

        Plano dura(double segundos) {
            minimo = segundos;
            return this;
        }

        Ator ciborgue(Quem quem, double l, double n, int olhos) {
            Ator a = new Ator(quem, l, n, olhos);
            atores.add(a);
            return a;
        }

        Ator pessoa(double l, double n, int traje) {
            Ator a = new Ator(Quem.PESSOA, l, n, traje);
            atores.add(a);
            return a;
        }

        Ator faisca(double l, double n, double altura) {
            Ator a = new Ator(Quem.FAISCA, l, n, 0).flutua(altura);
            atores.add(a);
            return a;
        }

        /** Raio de energia que sai de um ponto e chega ao outro entre os dois instantes. */
        Plano raio(double[] de, double[] ate, double inicio, double fim, int cor) {
            efeitos.add(new Efeito(Efeito.Tipo.RAIO, de, ate, inicio, fim, cor));
            return this;
        }

        Plano onda(double l, double n, double inicio, double fim, int cor) {
            efeitos.add(new Efeito(Efeito.Tipo.ONDA, new double[] {l, 0.15, n}, null, inicio, fim, cor));
            return this;
        }

        /** Canteiro cujas plantas crescem entre os dois instantes; cor 0 nao da frutos. */
        Plano canteiro(double l, double n, double inicio, double fim, int frutos) {
            efeitos.add(new Efeito(Efeito.Tipo.CANTEIRO, new double[] {l, 0, n}, null, inicio, fim, frutos));
            return this;
        }

        Plano console(double l, double n) {
            efeitos.add(new Efeito(Efeito.Tipo.CONSOLE, new double[] {l, 0, n}, null, 0, 0, VERDE));
            return this;
        }

        Plano estufa(double l, double n) {
            efeitos.add(new Efeito(Efeito.Tipo.ESTUFA, new double[] {l, 0, n}, null, 0, 0, 0));
            return this;
        }

        Plano ruido(String nome, double instante, double volume, double tom) {
            ruidos.add(new Ruido(nome, instante, (float) volume, (float) tom));
            return this;
        }

        public double duracao() {
            return Math.max(minimo, legenda.length() / LETRAS_POR_SEGUNDO + LEITURA);
        }

        /** Passo suave de 0 a 1 ao longo do plano, usado pela camera e pelo clima. */
        private double andamento(double t) {
            double k = Mat.limitar(t / duracao(), 0, 1);
            return k * k * (3 - 2 * k) * 0.5 + k * 0.5;
        }

        public double[] olho(double t) {
            return entre(olhoDe, olhoAte, andamento(t));
        }

        public double[] mira(double t) {
            return entre(miraDe, miraAte, andamento(t));
        }

        public double campo(double t) {
            return Mat.misturar(campoDe, campoAte, andamento(t));
        }

        public double poeira(double t) {
            return Mat.misturar(poeiraDe, poeiraAte, andamento(t));
        }

        public double noite(double t) {
            return Mat.misturar(noiteDe, noiteAte, andamento(t));
        }

        private static double[] entre(double[] a, double[] b, double k) {
            return new double[] {Mat.misturar(a[0], b[0], k), Mat.misturar(a[1], b[1], k),
                    Mat.misturar(a[2], b[2], k)};
        }
    }

    /** Linha pequena acima do titulo de cada plano. */
    public final String acima;
    private final List<Plano> planos;
    private int indice;
    private double tempo;
    private boolean completa;
    private int ruidoTocado;

    Animacao(String acima, List<Plano> planos) {
        if (planos.isEmpty()) {
            throw new IllegalArgumentException("animacao sem planos");
        }
        this.acima = acima;
        this.planos = planos;
    }

    public Plano plano() {
        return planos.get(indice);
    }

    public List<Plano> planos() {
        return planos;
    }

    public int indice() {
        return indice;
    }

    public double tempo() {
        return tempo;
    }

    public boolean ultimo() {
        return indice == planos.size() - 1;
    }

    /** Quantas letras da legenda ja aparecem. */
    public int letras() {
        int total = plano().legenda.length();
        return completa ? total : (int) Math.min(total, tempo * LETRAS_POR_SEGUNDO);
    }

    /** Escurece a tela na entrada e na saida de cada plano; 1 e preto. */
    public double escuro() {
        double entrada = 1 - tempo / 0.8;
        double saida = (tempo - (plano().duracao() - 0.5)) / 0.5;
        return Mat.limitar(Math.max(entrada, saida), 0, 1);
    }

    /**
     * Passa o tempo.
     *
     * @return falso quando o ultimo plano termina
     */
    boolean passar(double dt) {
        tempo += dt;
        // Quem completou a legenda no botao ainda tem o tempo de leitura a partir dali.
        return tempo < plano().duracao() || seguinte();
    }

    /**
     * O botao de avancar: completa a legenda ou vai para o plano seguinte.
     *
     * @return falso quando nao ha mais planos
     */
    boolean avancar() {
        if (letras() < plano().legenda.length()) {
            completa = true;
            return true;
        }
        return seguinte();
    }

    private boolean seguinte() {
        if (ultimo()) {
            return false;
        }
        irAoPlano(indice + 1);
        return true;
    }

    /** Recomeca a partir de um plano; usado na passagem normal e nos testes automaticos. */
    void irAoPlano(int qual) {
        indice = Math.max(0, Math.min(planos.size() - 1, qual));
        tempo = 0;
        completa = false;
        ruidoTocado = 0;
    }

    /** O proximo ruido cuja hora chegou, ou nulo. Os ruidos de um plano sao declarados em ordem. */
    Ruido ruido() {
        List<Ruido> lista = plano().ruidos;
        if (ruidoTocado < lista.size() && lista.get(ruidoTocado).instante <= tempo) {
            return lista.get(ruidoTocado++);
        }
        return null;
    }
}
