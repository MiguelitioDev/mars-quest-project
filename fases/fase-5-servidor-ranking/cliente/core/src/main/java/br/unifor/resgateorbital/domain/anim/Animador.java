package br.unifor.resgateorbital.domain.anim;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Mat;
import br.unifor.resgateorbital.domain.geo.Vetor3;

/**
 * Anima o esqueleto. Parado, caminhada, corrida, salto, pouso e consertos vem dos movimentos gravados da
 * {@link Biblioteca}; jato, tombo, perna ferida, aceno e as inclinacoes sao regras somadas por cima. Cada estado tem
 * um peso que muda aos poucos, por isso as trocas nao dao saltos. Sem biblioteca, tudo e feito por regras.
 *
 * <p>Angulos em radianos. Em x, positivo leva a ponta do osso que aponta para baixo para a frente (joelho dobra
 * com valor negativo, cotovelo com positivo); em z, positivo abre o braco direito e fecha o esquerdo.
 */
public final class Animador {
    /** O que o personagem esta fazendo neste quadro. */
    public static final class Movimento {
        public double rapidez;
        public double subida;
        public boolean noAr;
        public boolean jato;
        /** Segundos que faltam para se levantar de um tombo. */
        public double tombo;
        public boolean manco;
        public boolean acenando;
        /** Mexendo em um terminal ou consertando algo. */
        public boolean usando;
        /** O que esta sendo usado esta quebrado e pede os joelhos no chao. */
        public boolean consertando;
        /** Quanto o personagem esta virando, em radianos por segundo; positivo para a esquerda. */
        public double curva;
    }

    private static final double DURACAO_DO_TOMBO = 0.9;
    private static final int X = 0;
    private static final int Y = 1;
    private static final int Z = 2;

    private final double[][] angulos = new double[Osso.values().length][3];
    private final Giro[] locais = new Giro[Osso.values().length];
    private final Postura postura;
    private final Vetor3 desloca = new Vetor3();
    private double tempo;
    private double ciclo;
    private double andando;
    private double correndo;
    private double noAr;
    private double jato;
    private double subida;
    private double manco;
    private double aceno;
    private double queda;
    private double impacto;
    private double desdeOPouso = 10;
    private boolean estavaNoAr;
    private double quedaMaisRapida;
    private int pisada;
    private double usando;
    private double curva;
    private double arranque;
    private double rapidezAnterior;
    private final Biblioteca biblioteca;
    private double conserto;
    private double ritmo;
    private double relogioDeParado;
    private double relogioNoAr;
    private double relogioUsando;
    private final double[] somaDosGiros = new double[Osso.values().length * 4];
    /** Deslocamento do quadril em x e z e altura dos pes no ar, vindos dos clipes. */
    private final double[] extras = new double[3];
    private final Giro[] gravado = new Giro[Osso.values().length];
    private static final Giro REPOUSO = new Giro();

    /**
     * @param defasagem segundos somados ao relogio, para a equipe nao respirar em unissono
     */
    public Animador(Esqueleto esqueleto, double defasagem) {
        this(esqueleto, defasagem, null);
    }

    public Animador(Esqueleto esqueleto, double defasagem, Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        for (int i = 0; i < gravado.length; i++) {
            gravado[i] = new Giro();
        }
        relogioDeParado = defasagem;
        postura = new Postura(esqueleto);
        tempo = defasagem;
        for (int i = 0; i < locais.length; i++) {
            locais[i] = new Giro();
        }
        postura.montar(locais, desloca);
    }

    public Postura postura() {
        return postura;
    }

    /** Numero do ultimo pe que tocou o chao (para alternar sons). */
    public int passada() {
        return pisada;
    }

    /**
     * @return verdadeiro no quadro em que um pe toca o chao
     */
    public boolean animar(double passou, Movimento m) {
        // Um engasgo longo nao faz a animacao pular.
        double dt = Mat.limitar(passou, 0, 0.05);
        tempo += dt;
        double rapidez = Mat.limitar(m.rapidez, 0, 14);
        andando = aproximar(andando, Math.min(1, rapidez / 2.4), 9, dt);
        correndo = aproximar(correndo, Mat.rampa(3.4, 8.5, rapidez), 6, dt);
        noAr = aproximar(noAr, m.noAr ? 1 : 0, 11, dt);
        jato = aproximar(jato, m.jato ? 1 : 0, 8, dt);
        subida = aproximar(subida, m.subida, 7, dt);
        manco = aproximar(manco, m.manco ? 1 : 0, 5, dt);
        aceno = aproximar(aceno, m.acenando ? 1 : 0, 6, dt);
        usando = aproximar(usando, m.usando ? 1 : 0, 7, dt);
        conserto = aproximar(conserto, m.consertando ? 1 : 0, 5, dt);
        ritmo = aproximar(ritmo, rapidez, 4, dt);
        relogioDeParado += dt;
        relogioNoAr = noAr < 0.02 ? 0 : relogioNoAr + dt;
        relogioUsando = usando < 0.02 ? 0 : relogioUsando + dt;
        curva = aproximar(curva, Mat.limitar(m.curva, -5, 5), 6, dt);
        double aceleracao = dt > 0 ? Mat.limitar((rapidez - rapidezAnterior) / dt, -18, 18) : 0;
        arranque = aproximar(arranque, aceleracao, 6, dt);
        rapidezAnterior = rapidez;
        // Cai depressa e se levanta no mesmo ritmo.
        double k = m.tombo > 0 ? Math.sin(Math.min(1, m.tombo / DURACAO_DO_TOMBO) * Math.PI) : 0;
        queda = aproximar(queda, k, 18, dt);

        if (m.noAr) {
            quedaMaisRapida = Math.min(quedaMaisRapida, m.subida);
        } else if (estavaNoAr && quedaMaisRapida < -2) {
            impacto = Math.min(1, -quedaMaisRapida / 8);
            desdeOPouso = 0;
        }
        if (!m.noAr) {
            quedaMaisRapida = 0;
        }
        estavaNoAr = m.noAr;
        desdeOPouso += dt;

        // A passada cresce com a velocidade, para o pe escorregar pouco.
        // Os movimentos gravados tem passadas mais largas na disparada; mais cadencia que isso vira tremedeira.
        double comprimento = Mat.limitar(0.9 + 0.42 * rapidez, 1.3, biblioteca == null ? 4.4 : 5.2);
        if (!m.noAr) {
            ciclo += dt * 2 * Math.PI * rapidez / comprimento;
        }

        for (double[] a : angulos) {
            a[X] = 0;
            a[Y] = 0;
            a[Z] = 0;
        }
        double chao = (1 - noAr);
        if (biblioteca == null) {
            parado(chao * (1 - andando));
            passos(chao * andando);
            ar(noAr * (1 - jato));
            agachar();
        } else {
            gravados(chao);
        }
        voando(noAr * jato, rapidez);
        mancar(chao);
        inclinar(chao);
        if (biblioteca == null) {
            usar();
        }
        acenar();
        cair();
        montar(chao);

        // Zero ate o primeiro calcanhar encostar; depois cresce a cada meio ciclo (nunca fica negativo).
        int toque = (int) Math.floor((ciclo + Math.PI / 2) / Math.PI);
        if (!m.noAr && m.tombo <= 0 && andando > 0.35 && toque != pisada) {
            pisada = toque;
            return true;
        }
        return false;
    }

    private static double aproximar(double de, double para, double taxa, double dt) {
        return Mat.misturar(de, para, Mat.suave(taxa, dt));
    }

    private void somar(Osso o, int eixo, double valor, double peso) {
        angulos[o.ordinal()][eixo] += valor * peso;
    }

    /** Soma o mesmo giro nos dois lados; z e y trocam de sinal na esquerda. */
    private void dosDois(Osso esquerdo, Osso direito, int eixo, double valor, double peso) {
        somar(direito, eixo, valor, peso);
        somar(esquerdo, eixo, eixo == X ? valor : -valor, peso);
    }

    private void parado(double w) {
        double respira = Math.sin(tempo * 1.7);
        double balanca = Math.sin(tempo * 0.55);
        somar(Osso.TRONCO, X, 0.022 * respira, w);
        somar(Osso.TRONCO, Z, 0.012 * balanca, w);
        somar(Osso.CABECA, Y, 0.32 * Math.sin(tempo * 0.27) * Math.sin(tempo * 0.11 + 1), w);
        somar(Osso.CABECA, X, -0.025 * respira, w);
        dosDois(Osso.BRACO_E, Osso.BRACO_D, Z, 0.05 + 0.025 * respira, w);
        somar(Osso.BRACO_E, X, 0.03 * balanca, w);
        somar(Osso.BRACO_D, X, -0.03 * balanca, w);
        dosDois(Osso.ANTEBRACO_E, Osso.ANTEBRACO_D, X, 0.13 + 0.04 * respira, w);
        dosDois(Osso.COXA_E, Osso.COXA_D, X, 0.02, w);
        dosDois(Osso.CANELA_E, Osso.CANELA_D, X, -0.045 - 0.012 * respira, w);
    }

    private void passos(double w) {
        double c = correndo;
        double perna = Mat.misturar(0.5, 0.88, c);
        for (int lado = 0; lado < 2; lado++) {
            double f = ciclo + lado * Math.PI;
            Osso coxa = lado == 0 ? Osso.COXA_E : Osso.COXA_D;
            Osso canela = lado == 0 ? Osso.CANELA_E : Osso.CANELA_D;
            Osso pe = lado == 0 ? Osso.PE_E : Osso.PE_D;
            double balanco = Math.sin(f) * perna + 0.12 * c;
            // O joelho dobra na volta da perna, quando o pe passa pelo ar.
            double volta = Math.max(0, Math.cos(f));
            double dobra = -(Mat.misturar(0.07, 0.22, c) + Mat.misturar(0.95, 1.7, c) * volta * volta);
            somar(coxa, X, balanco, w);
            somar(canela, X, dobra, w);
            // O pe se mantem quase paralelo ao chao e rola da ponta para o calcanhar.
            somar(pe, X, -(balanco + dobra) * 0.72 + 0.16 * Math.sin(f) * Math.max(0, -Math.cos(f)), w);

            Osso braco = lado == 0 ? Osso.BRACO_E : Osso.BRACO_D;
            Osso antebraco = lado == 0 ? Osso.ANTEBRACO_E : Osso.ANTEBRACO_D;
            somar(braco, X, -Math.sin(f) * Mat.misturar(0.42, 0.85, c), w);
            somar(antebraco, X, Mat.misturar(0.28, 1.35, c) + 0.22 * Math.max(0, -Math.sin(f)), w);
        }
        dosDois(Osso.BRACO_E, Osso.BRACO_D, Z, Mat.misturar(0.07, 0.14, c), w);
        somar(Osso.QUADRIL, Y, 0.09 * Math.sin(ciclo), w);
        somar(Osso.QUADRIL, Z, 0.035 * Math.cos(ciclo), w);
        somar(Osso.TRONCO, Y, -0.17 * Math.sin(ciclo), w);
        somar(Osso.TRONCO, X, -Mat.misturar(0.07, 0.27, c) - 0.025 * Math.cos(2 * ciclo), w);
        somar(Osso.TRONCO, Z, -0.035 * Math.cos(ciclo), w);
        somar(Osso.CABECA, Y, 0.08 * Math.sin(ciclo), w);
        somar(Osso.CABECA, X, Mat.misturar(0.05, 0.19, c), w);
    }

    /** Mistura os movimentos gravados conforme o que o personagem esta fazendo. */
    private void gravados(double chao) {
        java.util.Arrays.fill(somaDosGiros, 0);
        java.util.Arrays.fill(extras, 0);
        double de_pe = 1 - queda;
        double pouso = Math.min(1, forcaDoPouso() * 1.3);
        double nasMaos = usando * chao * (1 - pouso);
        double solto = chao * (1 - pouso) * (1 - usando) * de_pe;
        double devagar = 1 - Mat.rampa(2.4, 4.2, ritmo);
        double disparado = Mat.rampa(6, 9, ritmo);
        double fase = ciclo / (2 * Math.PI);
        tocar("parado", relogioDeParado, solto * (1 - andando));
        double indo = solto * andando;
        tocarFase("andar", fase, indo * devagar);
        tocarFase("trotar", fase, indo * Math.max(0, 1 - devagar - disparado));
        tocarFase("correr", fase, indo * disparado);
        tocar("usar", relogioUsando, nasMaos * (1 - conserto) * de_pe);
        // O conserto comeca ja ajoelhado: os primeiros segundos do clipe sao a descida.
        tocar("consertar", relogioUsando + 1.4, nasMaos * conserto * de_pe);
        tocarFase("pousar", desdeOPouso * 1.5 / biblioteca.clipe("pousar").duracao(), chao * pouso * de_pe);
        tocar("no_ar", relogioNoAr, noAr * (1 - jato) * de_pe);
        // Jato e tombo partem do repouso: as regras desenham a pose por cima.
        double parado = noAr * jato * de_pe + queda;
        for (Osso o : Osso.values()) {
            Clipe.Giros.somar(somaDosGiros, o.ordinal(), 0, 0, 0, 1, parado);
            Clipe.Giros.media(somaDosGiros, o.ordinal(), gravado[o.ordinal()]);
        }
        // Gestos feitos por regras tomam o lugar do que foi gravado naqueles ossos.
        soltar(Osso.BRACO_D, aceno);
        soltar(Osso.ANTEBRACO_D, aceno);
        soltar(Osso.MAO_D, aceno);
        soltar(Osso.CANELA_E, 0.75 * manco * chao);
        soltar(Osso.COXA_E, 0.5 * manco * chao);
        // Os movimentos gravados chegam a esticar o joelho alem do reto: um pouco de dobra evita o estalo.
        dosDois(Osso.CANELA_E, Osso.CANELA_D, X, -0.09, chao);
        // O traje e largo: os bracos se afastam um pouco para nao entrar no tronco.
        dosDois(Osso.BRACO_E, Osso.BRACO_D, Z, 0.13, chao * (1 - aceno) * (1 - conserto * usando));
    }

    private void tocar(String nome, double segundos, double peso) {
        if (peso > 1e-4) {
            Clipe c = biblioteca.clipe(nome);
            c.somar(segundos / c.duracao(), peso, somaDosGiros, extras);
        }
    }

    private void tocarFase(String nome, double fase, double peso) {
        if (peso > 1e-4) {
            biblioteca.clipe(nome).somar(fase, peso, somaDosGiros, extras);
        }
    }

    private void soltar(Osso o, double quanto) {
        if (quanto > 1e-3) {
            gravado[o.ordinal()].aproximar(REPOUSO, Math.min(1, quanto));
        }
    }

    /** Sobe em um instante ao tocar o chao e volta aos poucos. */
    private double forcaDoPouso() {
        double subir = 0.09;
        return impacto * (desdeOPouso < subir ? desdeOPouso / subir : Math.exp(-(desdeOPouso - subir) * 5));
    }

    /** Salto e queda: encolhe subindo, estica as pernas e abre os bracos descendo. */
    private void ar(double w) {
        double sobe = Mat.rampa(-4, 3, subida);
        double vento = Math.sin(tempo * 9) * (1 - sobe);
        somar(Osso.TRONCO, X, Mat.misturar(0.07, -0.12, sobe), w);
        somar(Osso.CABECA, X, Mat.misturar(-0.12, 0.08, sobe), w);
        somar(Osso.COXA_E, X, Mat.misturar(0.28, 0.85, sobe), w);
        somar(Osso.COXA_D, X, Mat.misturar(0.12, 0.35, sobe), w);
        somar(Osso.CANELA_E, X, Mat.misturar(-0.42, -1.35, sobe), w);
        somar(Osso.CANELA_D, X, Mat.misturar(-0.3, -0.8, sobe), w);
        dosDois(Osso.PE_E, Osso.PE_D, X, Mat.misturar(0.12, 0.3, sobe), w);
        // Bracos a frente e pouco abertos: abertos demais pareciam um boneco travado em cruz.
        dosDois(Osso.BRACO_E, Osso.BRACO_D, Z, Mat.misturar(0.48, 0.36, sobe) + 0.06 * vento, w);
        dosDois(Osso.BRACO_E, Osso.BRACO_D, X, Mat.misturar(0.62, 0.55, sobe) + 0.08 * vento, w);
        dosDois(Osso.ANTEBRACO_E, Osso.ANTEBRACO_D, X, Mat.misturar(0.9, 0.75, sobe), w);
    }

    private void voando(double w, double rapidez) {
        double a = Math.sin(tempo * 4.3);
        double b = Math.sin(tempo * 3.1 + 1.4);
        double frente = Math.min(1, rapidez / 8);
        somar(Osso.TRONCO, X, -0.08 - 0.28 * frente, w);
        somar(Osso.CABECA, X, 0.1 + 0.2 * frente, w);
        somar(Osso.COXA_E, X, -0.08 - 0.18 * frente + 0.09 * a, w);
        somar(Osso.COXA_D, X, 0.16 - 0.18 * frente + 0.09 * b, w);
        somar(Osso.CANELA_E, X, -0.42 - 0.25 * frente + 0.12 * b, w);
        somar(Osso.CANELA_D, X, -0.72 - 0.2 * frente + 0.12 * a, w);
        dosDois(Osso.PE_E, Osso.PE_D, X, -0.25, w);
        dosDois(Osso.BRACO_E, Osso.BRACO_D, Z, 0.62 + 0.06 * a, w);
        dosDois(Osso.BRACO_E, Osso.BRACO_D, X, -0.28 - 0.22 * frente, w);
        dosDois(Osso.ANTEBRACO_E, Osso.ANTEBRACO_D, X, 0.45 + 0.07 * b, w);
    }

    /** Flexao ao tocar o chao: desce em um instante e volta aos poucos. */
    private void agachar() {
        double subir = 0.09;
        double k = impacto * (desdeOPouso < subir ? desdeOPouso / subir : Math.exp(-(desdeOPouso - subir) * 6.5));
        if (k < 0.002) {
            return;
        }
        dosDois(Osso.COXA_E, Osso.COXA_D, X, 0.8, k);
        dosDois(Osso.CANELA_E, Osso.CANELA_D, X, -1.45, k);
        dosDois(Osso.PE_E, Osso.PE_D, X, 0.62, k);
        somar(Osso.TRONCO, X, -0.34, k);
        somar(Osso.CABECA, X, 0.16, k);
        dosDois(Osso.BRACO_E, Osso.BRACO_D, X, 0.5, k);
        dosDois(Osso.BRACO_E, Osso.BRACO_D, Z, 0.25, k);
    }

    /** Perna esquerda ferida: nao dobra, e o corpo pende para o outro lado. */
    private void mancar(double chao) {
        double w = manco * chao;
        if (w < 0.002) {
            return;
        }
        angulos[Osso.CANELA_E.ordinal()][X] *= 1 - 0.75 * w;
        angulos[Osso.CANELA_E.ordinal()][X] -= 0.06 * w;
        angulos[Osso.COXA_E.ordinal()][X] *= 1 - 0.5 * w;
        double peso = Math.max(0, Math.sin(ciclo)) * andando;
        somar(Osso.TRONCO, Z, -0.12 - 0.18 * peso, w);
        somar(Osso.TRONCO, X, -0.14, w);
        somar(Osso.CABECA, X, -0.1, w);
        somar(Osso.BRACO_E, X, 0.35, w);
        somar(Osso.ANTEBRACO_E, X, 0.9, w);
    }

    /** O peso do corpo: deita para a frente ao arrancar, para tras ao frear e para dentro nas curvas. */
    private void inclinar(double chao) {
        somar(Osso.TRONCO, X, -arranque * 0.014, chao);
        somar(Osso.CABECA, X, arranque * 0.008, chao);
        double deitar = curva * 0.04 * andando;
        somar(Osso.QUADRIL, Z, deitar, chao);
        somar(Osso.CABECA, Z, -deitar * 0.5, chao);
    }

    /** As duas maos trabalhando a frente do peito. */
    private void usar() {
        if (usando < 0.002) {
            return;
        }
        double mexe = Math.sin(tempo * 11);
        for (int lado = 0; lado < 2; lado++) {
            double[] braco = angulos[(lado == 0 ? Osso.BRACO_E : Osso.BRACO_D).ordinal()];
            double[] antebraco = angulos[(lado == 0 ? Osso.ANTEBRACO_E : Osso.ANTEBRACO_D).ordinal()];
            double alterna = lado == 0 ? mexe : -mexe;
            braco[X] = Mat.misturar(braco[X], 0.85 + 0.08 * alterna, usando);
            braco[Z] = Mat.misturar(braco[Z], lado == 0 ? 0.12 : -0.12, usando);
            antebraco[X] = Mat.misturar(antebraco[X], 0.75 + 0.2 * alterna, usando);
        }
        somar(Osso.TRONCO, X, -0.14, usando);
        somar(Osso.CABECA, X, -0.18, usando);
    }

    private void acenar() {
        if (aceno < 0.002) {
            return;
        }
        double[] braco = angulos[Osso.BRACO_D.ordinal()];
        double[] antebraco = angulos[Osso.ANTEBRACO_D.ordinal()];
        braco[X] = Mat.misturar(braco[X], 0.15, aceno);
        braco[Z] = Mat.misturar(braco[Z], 2.35, aceno);
        antebraco[X] = Mat.misturar(antebraco[X], 0.15, aceno);
        antebraco[Z] = Mat.misturar(antebraco[Z], 0.35 + 0.45 * Math.sin(tempo * 7.5), aceno);
        somar(Osso.TRONCO, Z, -0.06, aceno);
    }

    /** Tombo para a frente, com as maos amortecendo. */
    private void cair() {
        if (queda < 0.002) {
            return;
        }
        somar(Osso.QUADRIL, X, -1.2, queda);
        somar(Osso.CABECA, X, 0.45, queda);
        dosDois(Osso.BRACO_E, Osso.BRACO_D, X, 1.5, queda);
        dosDois(Osso.BRACO_E, Osso.BRACO_D, Z, 0.35, queda);
        dosDois(Osso.ANTEBRACO_E, Osso.ANTEBRACO_D, X, 0.5, queda);
        dosDois(Osso.COXA_E, Osso.COXA_D, X, 0.75, queda);
        dosDois(Osso.CANELA_E, Osso.CANELA_D, X, -1.4, queda);
    }

    private void montar(double chao) {
        for (int i = 0; i < locais.length; i++) {
            // O joelho nunca passa do reto.
            if (i == Osso.CANELA_E.ordinal() || i == Osso.CANELA_D.ordinal()) {
                angulos[i][X] = Math.min(0, angulos[i][X]);
            }
            Giro regra = new Giro().deEixo(0, 0, 1, angulos[i][Z])
                    .vezes(new Giro().deEixo(1, 0, 0, angulos[i][X]))
                    .vezes(new Giro().deEixo(0, 1, 0, angulos[i][Y]));
            locais[i].set(gravado[i]).vezes(regra);
        }
        postura.montar(locais, desloca.set(extras[0], 0, extras[1]));

        // No chao, o corpo desce ou sobe ate o ponto mais baixo encostar.
        double sola = Double.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            sola = Math.min(sola, postura.sola(i).y);
        }
        double erguer = -sola * chao;
        // Na corrida ha um instante com os dois pes no ar.
        if (biblioteca == null) {
            double voo = Math.max(0, Math.abs(Math.cos(ciclo)) - 0.35);
            erguer += 0.13 * voo * correndo * andando * chao;
        } else {
            erguer += extras[2] * chao;
            // Ajoelhado, o joelho e a canela tambem apoiam no piso.
            double ajoelhado = conserto * usando * chao;
            if (ajoelhado > 0.002) {
                for (Osso o : Osso.values()) {
                    erguer = Math.max(erguer, 0.11 * ajoelhado - postura.junta(o).y);
                }
            }
        }
        // Caido, nenhuma junta pode atravessar o piso (a cabeca e o capacete sao grossos).
        if (queda > 0.002) {
            for (Osso o : Osso.values()) {
                double folga = o == Osso.CABECA ? 0.2 : 0.1;
                erguer = Math.max(erguer, folga * queda - postura.junta(o).y);
            }
        }
        postura.erguer(erguer);
    }
}
