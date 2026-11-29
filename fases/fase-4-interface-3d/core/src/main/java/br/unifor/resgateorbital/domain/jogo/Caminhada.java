package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Mat;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.mundo.Corpo;
import br.unifor.resgateorbital.domain.mundo.Mapa;
import br.unifor.resgateorbital.domain.mundo.Volume;

/**
 * Fisica de quem anda. Regras que evitam defeitos classicos: o jato tem carga propria e teto (segurar o
 * botao nao faz o boneco flutuar), paredoes ingremes nao se sobem a pe, construcoes sao solidas, ninguem
 * atravessa o chao e uma queda forte derruba.
 */
public final class Caminhada {
    public static final double DURACAO_DO_JATO = 2.4;
    private static final double RECARGA_DO_JATO = 1.2;
    /** Meia largura com os bracos, para nao afundar em pedras e paredes. */
    private static final double RAIO_DO_CORPO = 0.54;

    private final Mapa mapa;
    private final Nave nave;

    private Veiculo carro;

    /** O carro tambem e solido para quem anda a pe. */
    public void incluir(Veiculo v) {
        carro = v;
    }

    public Caminhada(Mapa mapa, Nave nave) {
        this.mapa = mapa;
        this.nave = nave;
    }

    /** Altura maxima que o jato alcanca, conforme o corpo celeste. */
    public static double tetoDoJato(Corpo corpo) {
        if (corpo.id().equals("marte")) {
            return 10;
        }
        return corpo.id().equals("estacao") ? 12 : 24;
    }

    /**
     * Avanca um quadro.
     *
     * @param desejo velocidade pretendida, no plano do chao
     * @param pediuJato botao do jato apertado
     * @return verdadeiro quando o personagem acabou de levar um tombo
     */
    public boolean mover(Andarilho w, double dt, Vetor3 desejo, boolean pediuJato) {
        Corpo corpo = mapa.corpoDe(w.posicao);
        boolean emMarte = corpo.id().equals("marte");
        double gravidade = corpo.gravidade() * 1.65;
        double empuxo = gravidade + (emMarte ? 16 : 7.5);
        corpo.cima(w.posicao, w.cima);
        Vetor3 querer = desejo.copia();
        boolean jato = pediuJato;
        if (w.tombo > 0) {
            w.tombo = Math.max(0, w.tombo - dt);
            querer.set(0, 0, 0);
            jato = false;
        }
        w.velocidade.misturar(querer, Mat.suave(w.noChao ? 8 : 4.5, dt)).noPlano(w.cima);
        // Paredao ingreme nao se sobe a pe.
        if (w.noChao && !jato && w.velocidade.tamanho2() > 0.04 && !corpo.id().equals("estacao")) {
            Vetor3 adiante = w.velocidade.copia().comTamanho(0.8).somar(w.posicao);
            if ((corpo.altura(w.posicao) - corpo.altura(adiante)) / 0.8 > 1.15) {
                w.velocidade.set(0, 0, 0);
            }
        }
        w.posicao.somar(w.velocidade, dt);
        double telhado = mapa.colidir(w.posicao, RAIO_DO_CORPO, corpo);
        double teto = mapa.teto();
        Volume.Contato naNave = nave == null ? null : nave.apoiar(w.posicao, RAIO_DO_CORPO);
        if (naNave != null) {
            if (!Double.isNaN(naNave.piso)) {
                telhado = Math.max(telhado, naNave.piso);
            }
            teto = Math.min(teto, naNave.teto);
        }
        Volume.Contato noCarro = carro == null ? null : carro.apoiar(w.posicao, RAIO_DO_CORPO);
        if (noCarro != null) {
            if (!Double.isNaN(noCarro.piso)) {
                telhado = Math.max(telhado, noCarro.piso);
            }
            teto = Math.min(teto, noCarro.teto);
        }
        corpo.prender(w.posicao);
        double altura = corpo.altura(w.posicao);
        if (!pediuJato) {
            w.jatoEsgotado = false;
        }
        w.jatoLigado = jato && !w.jatoEsgotado && w.jato > 0;
        if (w.jatoLigado) {
            w.subida = Math.min(emMarte ? 6.5 : 5, w.subida + empuxo * dt);
            w.jato = Math.max(0, w.jato - dt / DURACAO_DO_JATO);
            w.jatoEsgotado = w.jato == 0;
        }
        w.subida = Math.max(emMarte ? -11 : -7, w.subida - gravidade * dt);
        if (altura > tetoDoJato(corpo) && w.subida > 0) {
            w.subida = 0;
        }
        // A cabeca para no teto.
        if (w.subida > 0 && altura + Volume.ALTURA + w.subida * dt > teto) {
            w.subida = 0;
        }
        boolean estavaNoChao = w.noChao;
        boolean caiu = false;
        altura += w.subida * dt;
        if (altura <= telhado || w.noChao && !w.jatoLigado && altura - telhado < 0.75) {
            if (!estavaNoChao && w.subida < -9.5) {
                w.tombo = 0.9;
                caiu = true;
            }
            altura = telhado;
            w.subida = 0;
            w.noChao = true;
        } else {
            w.noChao = false;
        }
        if (w.noChao && !w.jatoLigado) {
            w.jato = Math.min(1, w.jato + dt / RECARGA_DO_JATO);
        }
        corpo.colocar(w.posicao, altura);
        w.rapidez = w.velocidade.tamanho();
        orientar(w, dt, w.rapidez > 0.4 ? w.velocidade : null);
        return caiu;
    }

    /** Vira o personagem aos poucos para a direcao pedida, mantendo-o em pe. */
    public void orientar(Andarilho w, double dt, Vetor3 direcao) {
        mapa.corpoDe(w.posicao).cima(w.posicao, w.cima);
        w.rumo.noPlano(w.cima);
        Vetor3 alvo = direcao == null || direcao.tamanho2() <= 0.05 ? null : direcao.copia().noPlano(w.cima);
        if (alvo != null && alvo.tamanho2() > 1e-6 && w.rumo.tamanho2() > 1e-6) {
            // Gira em torno do eixo vertical. Misturar os vetores travava quando o sentido se invertia.
            double angulo = Math.atan2(w.rumo.copia().vetorial(alvo).ponto(w.cima), w.rumo.ponto(alvo));
            Giro.eixo(w.cima, angulo * Mat.suave(10, dt)).girar(w.rumo);
        }
        if (w.rumo.tamanho2() < 1e-4) {
            w.rumo.set(1, 0, 0).noPlano(w.cima);
        }
        w.rumo.normalizar();
    }
}
