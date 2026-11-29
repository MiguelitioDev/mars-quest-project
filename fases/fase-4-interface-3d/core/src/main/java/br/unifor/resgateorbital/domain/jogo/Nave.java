package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Mat;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.mundo.Corpo;
import br.unifor.resgateorbital.domain.mundo.Estacao;
import br.unifor.resgateorbital.domain.mundo.Local;
import br.unifor.resgateorbital.domain.mundo.Mapa;
import br.unifor.resgateorbital.domain.mundo.Volume;
import br.unifor.resgateorbital.domain.mundo.Relevo;

import java.util.ArrayList;
import java.util.List;

/** A Jangada: voo livre, pouso, decolagem, ancoragem e o formato solido quando pousada. */
public final class Nave {
    public static final double ESCALA = 2.9;
    /** Distancia do centro da nave ate a base do trem de pouso. */
    public static final double PE = 1.15 * ESCALA;
    public static final double ROCHA_DANO = 8;

    private static final double RAMPA_Y = -1.36;
    private static final double RAMPA_Z = 1.4;
    private static final double RAMPA_COMPRIMENTO = 5.2;
    private static final double RAMPA_ANGULO = Math.asin((PE + RAMPA_Y) / RAMPA_COMPRIMENTO);
    private static final double INICIO = 1.7;
    private static final double FIM = RAMPA_Z + Math.cos(RAMPA_ANGULO) * RAMPA_COMPRIMENTO;
    private static final double FORA = FIM + 11;
    /** Fracao do caminho da rampa em que se chega ao chao. */
    public static final double PE_DA_RAMPA = (FIM + 0.8 - INICIO) / (FORA - INICIO);

    public enum Modo { VOANDO, POUSANDO, POUSADA, DECOLANDO }

    /** Comandos do piloto, cada um de -1 a 1. */
    public static final class Comando {
        public double x;
        public double y;
        public double rolar;
        public double acelerar;
        public boolean turbo;
    }

    public enum Evento { POUSANDO, POUSOU, DECOLANDO, DECOLOU, IMPACTO, ANCOROU, LIMITE }

    /** Onde pousar. Quando "recusa" nao e nula, o pouso nao e permitido ali. */
    public static final class Destino {
        public final Vetor3 ponto;
        public final Vetor3 cima;
        public final Vetor3 frente;
        public final String local;
        public final String recusa;

        private Destino(Vetor3 ponto, Vetor3 cima, Vetor3 frente, String local, String recusa) {
            this.ponto = ponto;
            this.cima = cima;
            this.frente = frente;
            this.local = local;
            this.recusa = recusa;
        }

        private static Destino negado(String motivo) {
            return new Destino(null, null, null, null, motivo);
        }
    }

    private static final class Manobra {
        private double t;
        private double duracao;
        private Vetor3 de;
        private Vetor3 meio;
        private Vetor3 para;
        private Giro giroDe;
        private Giro giroPara;
    }

    private final Mapa mapa;
    public final Vetor3 posicao = new Vetor3();
    public final Giro giro = new Giro();
    /** Rochas e destrocos soltos no espaco, que batem no casco. */
    public final List<Mapa.Rocha> rochas = new ArrayList<>();
    public final List<Evento> eventos = new ArrayList<>();
    private Modo modo = Modo.VOANDO;
    private Manobra manobra;
    private double velocidade = 40;
    private double potencia = 0.32;
    /** Quanto o motor melhorado aumenta a velocidade maxima (1 = de fabrica). */
    public double motor = 1;
    private double altura = 3000;
    private double invulneravel;
    private double avisoLimite;
    private String local;
    private boolean ancorada;
    public double falhaDoMotor;
    public boolean semCombustivel;
    /** Abertura da rampa e da porta, de 0 a 1. */
    public double rampa;
    public double porta;
    /** Trem de pouso, de 0 (guardado no casco) a 1 (baixado). */
    public double trem;
    /** Cabos de ancoragem, de 0 a 1 (presos no chao). */
    public double ancoragem;
    /** Segundos para o trem sair ou entrar por inteiro. */
    private static final double TEMPO_DO_TREM = 1.5;
    private static final double TEMPO_DAS_ANCORAS = 0.8;

    public Nave(Mapa mapa) {
        this.mapa = mapa;
    }

    private static double velocidadeMaxima(double alturaUtil) {
        return Mat.limitar(30 + Math.max(0, alturaUtil) * 0.2, 30, 300);
    }

    private double alturaSobre(Corpo corpo) {
        if (!(corpo instanceof Estacao)) {
            return corpo.altura(posicao);
        }
        double fora = ((Estacao) corpo).distanciaDoMeio(posicao) - Estacao.RAIO_DO_CONVES;
        return fora < 14 ? corpo.altura(posicao) : Math.max(60, fora);
    }

    public double altitudeSobreMarte() {
        return posicao.tamanho() - Relevo.RAIO;
    }

    private void girarLocal(double ex, double ey, double ez, double angulo) {
        giro.vezes(new Giro().deEixo(ex, ey, ez, angulo));
    }

    private void voar(double dt, Comando c, boolean pairar) {
        Corpo corpo = mapa.corpoDe(posicao);
        boolean emMarte = corpo.id().equals("marte");
        Vetor3 antes = corpo.cima(posicao, new Vetor3());
        double alt = alturaSobre(corpo);
        double altMarte = altitudeSobreMarte();
        boolean turbo = c.turbo && !pairar && !semCombustivel;
        boolean noEspaco = emMarte ? altMarte > 900 : alt > 150;
        if (pairar) {
            potencia = Mat.misturar(potencia, noEspaco ? 0.12 : 0, Mat.suave(0.8, dt));
        } else {
            potencia = Mat.limitar(potencia + c.acelerar * dt * 0.75, 0, 1);
        }
        double maxima = velocidadeMaxima(alt) * motor;
        double alvo = turbo ? maxima * 2.4 : potencia * maxima;
        if (falhaDoMotor > 0) {
            alvo *= 0.5;
        }
        // Tanque vazio: sobra a reserva, o bastante para chegar a um lugar seguro.
        if (semCombustivel) {
            alvo = Math.min(alvo, maxima * 0.55);
        }
        velocidade = Mat.misturar(velocidade, alvo, Mat.suave(alvo < velocidade ? 1.9 : 1.1, dt));
        if (!pairar) {
            girarLocal(1, 0, 0, c.y * 1.1 * dt);
            girarLocal(0, 1, 0, -c.x * 0.95 * dt);
            girarLocal(0, 0, 1, -c.rolar * 1.5 * dt);
        }
        // Perto de um astro a nave se endireita sozinha em relacao ao chao.
        double k;
        if (emMarte) {
            k = Mat.rampa(950, 250, altMarte);
        } else if (corpo instanceof Estacao) {
            k = Mat.rampa(130, 45, posicao.distancia(((Estacao) corpo).centro()));
        } else {
            k = Mat.rampa(190, 60, alt);
        }
        if (k > 0) {
            double r = giro.direita().ponto(antes);
            double u = giro.cima().ponto(antes);
            if (c.rolar == 0 || pairar) {
                girarLocal(0, 0, 1, -Math.atan2(r, u) * Math.hypot(r, u) * Mat.suave(2.4 * k, dt));
            }
            if (pairar || Math.abs(c.y) < 0.05) {
                double forca = pairar ? 1.2 : Mat.rampa(160, 40, alt) * 0.9;
                girarLocal(1, 0, 0, -Math.asin(Mat.limitar(giro.frente().ponto(antes), -1, 1))
                        * Mat.suave(forca * k, dt));
            }
        }
        posicao.somar(giro.frente(), velocidade * dt);

        // Acompanha a curva do astro.
        Vetor3 cima = corpo.cima(posicao, new Vetor3());
        if (k > 0) {
            giro.antes(new Giro().aproximar(Giro.entre(antes, cima), k));
        }
        // Piso de voo: acima do chao e das construcoes.
        boolean naEstacao = corpo instanceof Estacao;
        if (!naEstacao || ((Estacao) corpo).distanciaDoMeio(posicao) < Estacao.RAIO_DO_CONVES + 8) {
            double piso = Math.max(11, mapa.telhadoPerto(posicao, 9) + 6.5);
            double h = corpo.altura(posicao);
            if (naEstacao && h < -8) {
                if (h > -26) {
                    corpo.colocar(posicao, -26);
                }
            } else if (h < piso) {
                // Nunca mais de 5 m abaixo do piso, nem num mergulho com turbo; o resto sobe suave.
                double novo = Math.max(Mat.misturar(h, piso, Mat.suave(9, dt)), piso - 5);
                corpo.colocar(posicao, novo);
                double mergulho = Math.asin(Mat.limitar(giro.frente().ponto(cima), -1, 1));
                if (mergulho < 0) {
                    girarLocal(1, 0, 0, -mergulho * Mat.suave(5, dt));
                }
            }
        }
        avisoLimite = Math.max(0, avisoLimite - dt);
        if (posicao.tamanho() > Relevo.RAIO + 9000) {
            posicao.comTamanho(Relevo.RAIO + 9000);
            if (avisoLimite == 0) {
                avisoLimite = 5;
                eventos.add(Evento.LIMITE);
            }
        }
        invulneravel = Math.max(0, invulneravel - dt);
        for (Mapa.Rocha rocha : rochas) {
            double minimo = rocha.raio + 7;
            if (posicao.distancia2(rocha.posicao) > minimo * minimo) {
                continue;
            }
            Vetor3 fora = posicao.copia().subtrair(rocha.posicao).comTamanho(minimo);
            posicao.set(rocha.posicao).somar(fora);
            if (invulneravel == 0) {
                invulneravel = 1.2;
                velocidade *= 0.3;
                eventos.add(Evento.IMPACTO);
            }
        }
    }

    /** Onde da para pousar daqui: numa pista proxima ou no chao a frente. */
    public Destino destinoDePouso() {
        Corpo corpo = mapa.corpoDe(posicao);
        Vetor3 emCima = corpo.cima(posicao, new Vetor3());
        Vetor3 rumo = giro.frente().noPlano(emCima).normalizar();
        Vetor3 abaixo = corpo.colocar(posicao.copia(), 0);
        Vetor3 adiante = corpo.colocar(posicao.copia().somar(rumo, Mat.limitar(velocidade * 1.1, 12, 70)), 0);
        for (Local l : mapa.locais()) {
            Local.Pista p = l.pista();
            if (l.corpo == corpo && (p.posicao.distancia(adiante) < 170 || p.posicao.distancia(abaixo) < 150)) {
                return new Destino(p.posicao, p.cima, p.frente, l.id, null);
            }
        }
        if (corpo instanceof Estacao) {
            return Destino.negado("Na estação, só dá para pousar na doca");
        }
        Vetor3 cimaAli = corpo.cima(adiante, new Vetor3());
        Vetor3 leste = rumo.copia().vetorial(cimaAli).normalizar();
        Vetor3 norte = rumo.copia().noPlano(cimaAli).normalizar();
        Vetor3 a = noChao(corpo, adiante, leste, 6, norte, 0).subtrair(noChao(corpo, adiante, leste, -6, norte, 0));
        Vetor3 b = noChao(corpo, adiante, leste, 0, norte, 6).subtrair(noChao(corpo, adiante, leste, 0, norte, -6));
        Vetor3 normal = a.vetorial(b).normalizar();
        if (normal.ponto(cimaAli) < 0) {
            normal.escalar(-1);
        }
        double inclinacao = normal.angulo(cimaAli);
        if (inclinacao > 0.36) {
            return Destino.negado("Terreno inclinado demais para pousar");
        }
        if (mapa.haConstrucaoPerto(adiante, 14)) {
            return Destino.negado("Há construções logo abaixo: afaste-se um pouco");
        }
        if (inclinacao > 0.2) {
            normal.misturar(cimaAli, 1 - 0.2 / inclinacao).normalizar();
        }
        double sobra = 0;
        double[][] apoios = {{4, 3}, {-4, 3}, {0, -5}};
        for (double[] apoio : apoios) {
            sobra = Math.max(sobra, noChao(corpo, adiante, leste, apoio[0], norte, apoio[1]).subtrair(adiante)
                    .ponto(normal));
        }
        return new Destino(adiante.copia().somar(normal, sobra), normal, rumo, null, null);
    }

    private static Vetor3 noChao(Corpo corpo, Vetor3 centro, Vetor3 leste, double l, Vetor3 norte, double n) {
        return corpo.colocar(centro.copia().somar(leste, l).somar(norte, n), 0);
    }

    public boolean pousar(Destino d) {
        if (modo != Modo.VOANDO || d.recusa != null) {
            return false;
        }
        Vetor3 alvo = d.ponto.copia().somar(d.cima, PE - 0.05);
        double distancia = posicao.distancia(alvo);
        manobra = new Manobra();
        manobra.duracao = Mat.limitar(distancia / 32, 3.6, 8);
        manobra.de = posicao.copia();
        manobra.meio = alvo.copia().somar(d.cima, Mat.limitar(distancia * 0.4, 22, 90));
        manobra.para = alvo;
        manobra.giroDe = giro.copia();
        manobra.giroPara = Giro.emPe(d.cima, d.frente);
        local = d.local;
        modo = Modo.POUSANDO;
        eventos.add(Evento.POUSANDO);
        return true;
    }

    public boolean decolar() {
        if (modo != Modo.POUSADA || rampa > 0.02) {
            return false;
        }
        Vetor3 alto = mapa.corpoDe(posicao).cima(posicao, new Vetor3());
        Vetor3 rumo = giro.frente().noPlano(alto).normalizar();
        manobra = new Manobra();
        manobra.duracao = 3.4;
        manobra.de = posicao.copia();
        manobra.meio = posicao.copia().somar(alto, 30);
        manobra.para = posicao.copia().somar(alto, 55).somar(rumo, 45);
        manobra.giroDe = giro.copia();
        manobra.giroPara = Giro.emPe(alto, rumo).vezes(new Giro().deEixo(1, 0, 0, 0.12));
        modo = Modo.DECOLANDO;
        ancorada = false;
        local = null;
        eventos.add(Evento.DECOLANDO);
        return true;
    }

    /** Nas luas e na estacao e preciso prender a nave antes de abrir a rampa. */
    public boolean faltaAncorar() {
        return modo == Modo.POUSADA && !ancorada && mapa.corpoDe(posicao).precisaAncorar();
    }

    public boolean ancorar() {
        if (!faltaAncorar()) {
            return false;
        }
        ancorada = true;
        eventos.add(Evento.ANCOROU);
        return true;
    }

    private void manobrar(double dt) {
        Manobra m = manobra;
        m.t = Math.min(1, m.t + dt / m.duracao);
        double s = m.t * m.t * (3 - 2 * m.t);
        Vetor3 antes = posicao.copia();
        posicao.set(m.de).escalar((1 - s) * (1 - s)).somar(m.meio, 2 * (1 - s) * s).somar(m.para, s * s);
        giro.set(m.giroDe).aproximar(m.giroPara, Mat.rampa(0, 0.75, m.t));
        velocidade = antes.distancia(posicao) / Math.max(dt, 1e-3);
        if (m.t < 1) {
            return;
        }
        if (modo == Modo.POUSANDO) {
            modo = Modo.POUSADA;
            velocidade = 0;
            potencia = 0;
            eventos.add(Evento.POUSOU);
        } else {
            modo = Modo.VOANDO;
            potencia = 0.45;
            velocidade = 28;
            eventos.add(Evento.DECOLOU);
        }
        manobra = null;
    }

    public void atualizar(double dt, Comando comando, boolean pairar) {
        falhaDoMotor = Math.max(0, falhaDoMotor - dt);
        if (modo == Modo.VOANDO) {
            voar(dt, comando, pairar);
        } else if (manobra != null) {
            manobrar(dt);
        }
        altura = alturaSobre(mapa.corpoDe(posicao));
        moverApoios(dt);
    }

    /** O trem baixa na segunda metade do pouso e recolhe depois que a nave se afasta do chao. */
    private void moverApoios(double dt) {
        boolean baixado = modo == Modo.POUSADA || modo == Modo.POUSANDO && progresso() > 0.45
                || modo == Modo.DECOLANDO && progresso() < 0.3;
        trem = Mat.limitar(trem + (baixado ? dt : -dt) / TEMPO_DO_TREM, 0, 1);
        ancoragem = ancorada ? Mat.limitar(ancoragem + dt / TEMPO_DAS_ANCORAS, 0, 1) : 0;
    }

    /** Coloca a nave direto num ponto, voando, olhando para outro. */
    public void posicionar(Vetor3 onde, Vetor3 olhandoPara) {
        Vetor3 alto = mapa.corpoDe(onde).cima(onde, new Vetor3());
        posicao.set(onde);
        giro.set(Giro.olhar(onde, olhandoPara, alto));
        zerar(Modo.VOANDO);
        velocidade = 40;
        potencia = 0.4;
        altura = alturaSobre(mapa.corpoDe(posicao));
    }

    /** Coloca a nave pousada na pista de um local. */
    public void estacionar(String idDoLocal) {
        Local.Pista p = mapa.local(idDoLocal).pista();
        posicao.set(p.posicao).somar(p.cima, PE - 0.05);
        giro.set(Giro.emPe(p.cima, p.frente));
        zerar(Modo.POUSADA);
        local = idDoLocal;
        altura = PE;
    }

    private void zerar(Modo novo) {
        modo = novo;
        manobra = null;
        velocidade = 0;
        potencia = 0;
        rampa = 0;
        porta = 0;
        ancorada = false;
        trem = novo == Modo.POUSADA ? 1 : 0;
        ancoragem = 0;
        local = null;
        falhaDoMotor = 0;
        eventos.clear();
    }

    public Vetor3 paraMundo(double x, double y, double z) {
        return giro.girar(new Vetor3(x, y, z)).somar(posicao);
    }

    public Vetor3 paraLocal(Vetor3 mundo) {
        return giro.inverso().girar(mundo.copia().subtrair(posicao));
    }

    /** Ponto da caminhada na rampa: 0 = dentro do casco, 1 = ja no chao, longe da nave. */
    public Vetor3 pontoDaRampa(double k) {
        double z = Mat.misturar(INICIO, FORA, k);
        double y = Math.max(-PE, RAMPA_Y - (z - RAMPA_Z) * Math.tan(RAMPA_ANGULO));
        Vetor3 p = paraMundo(0, y, z);
        Corpo corpo = mapa.corpoDe(p);
        if (z > FIM - 0.4 || corpo.altura(p) < 0) {
            corpo.colocar(p, 0);
        }
        return p;
    }

    /** Inclinacao da rampa para encostar no chao embaixo dela. */
    public double anguloDaRampa() {
        Vetor3 ponta = paraMundo(0, -PE, FIM);
        double folga = mapa.corpoDe(posicao).altura(ponta);
        return Math.asin(Mat.limitar((RAMPA_Y + PE + folga) / RAMPA_COMPRIMENTO, 0.05, 0.75));
    }

    private Volume casco;

    /** A forma do casco e do trem de pouso, no espaco da nave. */
    public void definirCasco(Volume forma) {
        casco = forma;
    }

    /**
     * Encontro de quem anda com a nave pousada: paredes do casco, apoio em cima dele ou na rampa e teto.
     *
     * @return nulo quando a nave nao esta pousada ou esta longe; piso e teto em altura acima do chao
     */
    public Volume.Contato apoiar(Vetor3 p, double raio) {
        if (casco == null || modo != Modo.POUSADA || p.distancia2(posicao) > 625) {
            return null;
        }
        Vetor3 l = paraLocal(p);
        Volume.Contato contato = casco.apoiar(l, raio);
        if (rampa > 0.9 && Math.abs(l.x) < 1.25) {
            double angulo = anguloDaRampa();
            double adiante = l.z - RAMPA_Z;
            double alto = RAMPA_Y - adiante * Math.tan(angulo);
            if (adiante >= 0 && adiante <= Math.cos(angulo) * RAMPA_COMPRIMENTO && alto <= l.y + Volume.DEGRAU) {
                contato.piso = Double.isNaN(contato.piso) ? alto : Math.max(contato.piso, alto);
            }
        }
        if (contato.empurrou) {
            p.set(paraMundo(l.x, l.y, l.z));
        }
        double altura = mapa.corpoDe(p).altura(p);
        contato.piso = altura + (contato.piso - l.y);
        contato.teto = altura + (contato.teto - l.y);
        return contato;
    }

    /** O ponto encosta no casco da nave pousada? (Para a camera nao entrar nele.) */
    public boolean bloqueia(Vetor3 p, double folga) {
        if (casco == null || modo != Modo.POUSADA || p.distancia2(posicao) > 625) {
            return false;
        }
        Vetor3 l = paraLocal(p);
        return casco.ocupa(l.x, l.z, folga, l.y - folga, l.y + folga);
    }

    public Modo modo() {
        return modo;
    }

    /** Fracao concluida da manobra de pouso ou decolagem. */
    public double progresso() {
        return manobra == null ? 1 : manobra.t;
    }

    public double velocidade() {
        return velocidade;
    }

    public void definirVelocidade(double v, double p) {
        velocidade = v;
        potencia = p;
    }

    public double altura() {
        return altura;
    }

    /** Local da pista onde a nave esta pousada, ou nulo. */
    public String local() {
        return local;
    }

    public boolean ancorada() {
        return ancorada;
    }
}
