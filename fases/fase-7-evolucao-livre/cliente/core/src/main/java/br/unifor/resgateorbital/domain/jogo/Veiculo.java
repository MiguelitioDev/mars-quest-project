package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Mat;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.mundo.Corpo;
import br.unifor.resgateorbital.domain.mundo.Mapa;
import br.unifor.resgateorbital.domain.mundo.Volume;

/** O carro de Marte: anda pelo chao, inclina com o terreno e bate nas construcoes. */
public final class Veiculo {
    public static final double VELOCIDADE = 19;
    private static final double TURBO = 27;
    private static final double RE = 7;
    private static final double RAIO = 2.2;
    /** Acima desta subida (altura por metro, cerca de 57 graus) e um paredao: o carro para. */
    private static final double PAREDAO = 1.55;
    /** Quanto a subida freia, em metros por segundo ao quadrado para cada metro de altura por metro. */
    private static final double PESO_NA_SUBIDA = 5;
    public static final double RAIO_DA_RODA = 0.6;
    /** Acima desta velocidade o olho ja nao acompanha a roda: ela e desenhada borrada. */
    public static final double VELOCIDADE_DE_BORRAO = 7;
    /** Giro mais rapido mostrado, em radianos por segundo; mais que isso pareceria girar ao contrario. */
    private static final double GIRO_VISIVEL_MAXIMO = 11;
    private double giroDasRodas;
    private double estercamento;

    private final Mapa mapa;
    /** A nave pousada tambem e obstaculo; nula nos testes que so usam o mapa. */
    private final Nave nave;
    public final Vetor3 posicao = new Vetor3();
    /** Frente do carro, no plano do chao. */
    public final Vetor3 rumo = new Vetor3(1, 0, 0);
    /** "Cima" do carro, que acompanha a inclinacao do terreno. */
    public final Vetor3 cima = new Vetor3(0, 1, 0);
    private double velocidade;
    private Volume forma;

    public Veiculo(Mapa mapa) {
        this(mapa, null);
    }

    public Veiculo(Mapa mapa, Nave nave) {
        this.mapa = mapa;
        this.nave = nave;
    }

    /** Metros por segundo; negativa em marcha a re. */
    public double velocidade() {
        return velocidade;
    }

    /** Angulo atual das rodas, em radianos; cresce andando para a frente. */
    public double giroDasRodas() {
        return giroDasRodas;
    }

    /** Angulo das rodas da frente, em radianos; positivo para a direita. */
    public double estercamento() {
        return estercamento;
    }

    public boolean rodasBorradas() {
        return Math.abs(velocidade) > VELOCIDADE_DE_BORRAO;
    }

    /** A forma solida do carro, no espaco do modelo. */
    public void definirForma(Volume v) {
        forma = v;
    }

    /**
     * Encontro de quem anda a pe com o carro parado.
     *
     * @return nulo longe do carro; piso e teto em altura acima do chao
     */
    public Volume.Contato apoiar(Vetor3 p, double raio) {
        if (forma == null || p.distancia2(posicao) > 64) {
            return null;
        }
        Giro giro = orientacao();
        Vetor3 l = giro.inverso().girar(p.copia().subtrair(posicao));
        Volume.Contato contato = forma.apoiar(l, raio);
        if (contato.empurrou) {
            p.set(giro.girar(l.copia()).somar(posicao));
        }
        double altura = mapa.marte().altura(p);
        contato.piso = altura + (contato.piso - l.y);
        contato.teto = altura + (contato.teto - l.y);
        return contato;
    }

    public Giro orientacao() {
        return Giro.emPe(cima, rumo);
    }

    /** Deixa o carro parado no ponto, olhando para a direcao. */
    public void estacionar(Vetor3 onde, Vetor3 frente) {
        posicao.set(onde);
        mapa.marte().colocar(posicao, 0);
        Vetor3 vertical = mapa.marte().cima(posicao, new Vetor3());
        rumo.set(frente).noPlano(vertical).normalizar();
        cima.set(vertical);
        velocidade = 0;
        estercamento = 0;
        assentar(1);
    }

    /**
     * Traz o carro para perto do ponto, no primeiro lugar sem construcao.
     *
     * @return falso quando nao ha espaco livre por perto
     */
    public boolean chamar(Vetor3 perto, Vetor3 frente) {
        Vetor3 vertical = mapa.marte().cima(perto, new Vetor3());
        Vetor3 adiante = frente.copia().noPlano(vertical).normalizar();
        Vetor3 lado = adiante.copia().vetorial(vertical).normalizar();
        for (double d = 6; d <= 24; d += 3) {
            for (int k = 0; k < 8; k++) {
                double a = Math.PI / 2 + k * Math.PI / 4;
                Vetor3 p = perto.copia().somar(adiante, Math.cos(a) * d).somar(lado, Math.sin(a) * d);
                mapa.marte().colocar(p, 0);
                if (!mapa.dentroDeSolido(p.copia().somar(vertical, 1), RAIO)) {
                    estacionar(p, frente);
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * @param acelerar de -1 (frear ou re) a 1
     * @param volante de -1 (esquerda) a 1 (direita)
     * @return verdadeiro quando bateu em alguma coisa neste quadro
     */
    public boolean mover(double passou, double acelerar, double volante, boolean turbo) {
        double dt = Mat.limitar(passou, 0, 0.05);
        double alvo = acelerar > 0 ? acelerar * (turbo ? TURBO : VELOCIDADE) : acelerar * RE;
        // Frear e mais forte que acelerar; sem pedal, o carro vai parando.
        double taxa = acelerar == 0 ? 7 : Math.signum(alvo) != Math.signum(velocidade) && velocidade != 0 ? 22 : 10;
        velocidade += Mat.limitar(alvo - velocidade, -taxa * dt, taxa * dt);

        Corpo corpo = mapa.marte();
        Vetor3 vertical = corpo.cima(posicao, new Vetor3());
        rumo.noPlano(vertical).normalizar();
        // So vira andando; em alta velocidade a curva e mais aberta, e de re o volante se inverte.
        double aderencia = Mat.limitar(Math.abs(velocidade) / 6, 0, 1) * (1 - 0.45 * Math.abs(velocidade) / TURBO);
        double giro = -volante * 1.5 * aderencia * Math.signum(velocidade) * dt;
        Giro.eixo(vertical, giro).girar(rumo);

        Vetor3 antes = posicao.copia();
        posicao.somar(rumo, velocidade * dt);
        double andou = Math.abs(velocidade * dt);
        boolean bateu = false;
        // Subida: freia conforme a inclinacao e so para num paredao. Os dois pontos medidos estao no mesmo
        // plano, para a velocidade nao inventar paredes.
        double sentido = Math.signum(velocidade);
        Vetor3 sonda = posicao.copia().somar(rumo, sentido * 1.6);
        double subida = andou > 1e-5 ? (corpo.altura(posicao) - corpo.altura(sonda)) / 1.6 : 0;
        if (subida > PAREDAO) {
            posicao.set(antes);
            velocidade = 0;
            bateu = true;
        } else if (subida > 0) {
            velocidade -= sentido * Math.min(Math.abs(velocidade), subida * PESO_NA_SUBIDA * dt);
        }
        Vetor3 livre = posicao.copia();
        corpo.colocar(posicao, 0);
        corpo.colocar(livre, 0);
        mapa.colidir(posicao, RAIO, corpo);
        corpo.colocar(posicao, 0);
        if (posicao.distancia(livre) > 0.02) {
            bateu = true;
            velocidade *= 0.55;
        }
        if (nave != null && andou > 1e-5) {
            // Confere o para-choque no sentido do movimento, na altura da cabine.
            Vetor3 bico = posicao.copia().somar(vertical, 1.4).somar(rumo, Math.signum(velocidade) * 1.2);
            if (nave.bloqueia(bico, 1.4)) {
                posicao.set(antes);
                velocidade = 0;
                bateu = true;
            }
        }
        assentar(Mat.suave(8, dt));
        double giroDaRoda = Mat.limitar(velocidade / RAIO_DA_RODA, -GIRO_VISIVEL_MAXIMO, GIRO_VISIVEL_MAXIMO);
        giroDasRodas = (giroDasRodas + giroDaRoda * dt) % (2 * Math.PI);
        estercamento += (Mat.limitar(volante, -1, 1) * 0.45 - estercamento) * Mat.suave(10, dt);
        return bateu;
    }

    /** Inclina o carro conforme a altura do chao a frente, atras e dos lados. */
    private void assentar(double k) {
        Corpo corpo = mapa.marte();
        Vetor3 vertical = corpo.cima(posicao, new Vetor3());
        Vetor3 frente = rumo.copia().noPlano(vertical).normalizar();
        Vetor3 direita = frente.copia().vetorial(vertical).normalizar();
        double deFrente = corpo.altura(posicao.copia().somar(frente, 1.8));
        double deTras = corpo.altura(posicao.copia().somar(frente, -1.8));
        double daDireita = corpo.altura(posicao.copia().somar(direita, 1.4));
        double daEsquerda = corpo.altura(posicao.copia().somar(direita, -1.4));
        // Altura acima do chao menor num lado significa chao mais alto ali.
        double subidaFrente = Mat.limitar((deTras - deFrente) / 3.6, -0.7, 0.7);
        double subidaDireita = Mat.limitar((daEsquerda - daDireita) / 2.8, -0.7, 0.7);
        Vetor3 normal = vertical.somar(frente, -subidaFrente).somar(direita, -subidaDireita).normalizar();
        cima.misturar(normal, k).normalizar();
    }
}
