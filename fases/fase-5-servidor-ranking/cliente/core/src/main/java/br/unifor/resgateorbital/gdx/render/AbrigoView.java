package br.unifor.resgateorbital.gdx.render;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.mundo.Abrigo;
import br.unifor.resgateorbital.domain.mundo.Mapa;

import com.badlogic.gdx.utils.Disposable;

/** Os modulos em que se entra: paredes, porta de correr, luzes e os equipamentos de dentro. */
public final class AbrigoView implements Disposable {
    private static final double W = Abrigo.MEIA_LARGURA;
    private static final double D = Abrigo.MEIA_PROFUNDIDADE;
    private static final double P = Abrigo.PAREDE;
    private static final Cor CASCA = Cor.de(0xaeb6c2);
    private static final Cor PISO = Cor.de(0x4a515e);
    private static final Cor METAL = Cor.de(0x8b919c);
    private static final Cor ESCURO = Cor.de(0x2c313b);
    private static final Cor LARANJA = Cor.de(0xd9661a);
    private static final Cor LUZ = Cor.de(0xffe8c4);
    private static final Cor AZUL = Cor.de(0x4fd6ff);
    private static final Cor VERDE = Cor.de(0x41ffa0);
    private static final Cor TANQUE = Cor.de(0x2f78c4);

    /** O que nunca some (o piso) e, depois, um pedaco por lado, na ordem de Abrigo.Lado. */
    private final Construtor.Malha[] corpo = montarCorpo();
    private final Construtor.Malha folhaEsquerda = montarFolha(-1);
    private final Construtor.Malha folhaDireita = montarFolha(1);
    private final Construtor.Malha placa = montarPlaca();
    private final Construtor.Malha caderno = montarCaderno();

    private static Construtor.Malha[] montarCorpo() {
        Construtor base = new Construtor();
        Construtor[] lados = new Construtor[Abrigo.Lado.values().length];
        for (int i = 0; i < lados.length; i++) {
            lados[i] = new Construtor();
        }
        Construtor fundo = lados[Abrigo.Lado.FUNDO.ordinal()];
        Construtor frente = lados[Abrigo.Lado.FRENTE.ordinal()];
        Construtor teto = lados[Abrigo.Lado.TETO.ordinal()];
        double h = Abrigo.ALTURA;
        for (Abrigo.Bloco b : Abrigo.estrutura()) {
            Cor cor = b.parte == Abrigo.Parte.PISO ? PISO : b.parte == Abrigo.Parte.MOLDURA ? LARANJA : CASCA;
            Construtor onde = b.parte == Abrigo.Parte.PISO ? base : b.parte == Abrigo.Parte.TETO ? teto
                    : b.z > D ? frente : b.z < -D ? fundo
                    : lados[(b.x < 0 ? Abrigo.Lado.ESQUERDA : Abrigo.Lado.DIREITA).ordinal()];
            onde.caixa(new Vetor3(b.x, b.y, b.z), b.largura, b.altura, b.profundidade, null, cor, 0);
        }
        // Cinta laranja, cantos reforcados, beiral e janelas.
        for (int lado = -1; lado <= 1; lado += 2) {
            Construtor c = lados[(lado < 0 ? Abrigo.Lado.ESQUERDA : Abrigo.Lado.DIREITA).ordinal()];
            c.caixa(new Vetor3(lado * (W + P + 0.02), 0.95, 0), 0.06, 0.34, 2 * D + 2 * P, null, LARANJA, 0);
            frente.caixa(new Vetor3(lado * (Abrigo.MEIO_VAO + (W + P - Abrigo.MEIO_VAO) / 2), 0.95, D + P + 0.02),
                    W + P - Abrigo.MEIO_VAO, 0.34, 0.06, null, LARANJA, 0);
            c.caixa(new Vetor3(lado * (W + P), h / 2, D + P), 0.28, h + 0.1, 0.28, null, METAL, 0);
            c.caixa(new Vetor3(lado * (W + P), h / 2, -D - P), 0.28, h + 0.1, 0.28, null, METAL, 0);
            teto.caixa(new Vetor3(lado * (W + P), h + P + 0.06, 0), 0.22, 0.16, 2 * D + 2 * P + 0.22, null, ESCURO, 0);
            teto.caixa(new Vetor3(0, h + P + 0.06, lado * (D + P)), 2 * W + 2 * P, 0.16, 0.22, null, ESCURO, 0);
            // Janelas acesas, vistas de fora e de dentro.
            for (int j = -1; j <= 1; j += 2) {
                for (double x : new double[] {W + P + 0.03, W - 0.03}) {
                    c.caixa(new Vetor3(lado * x, 2.15, j * 1.5), 0.05, 0.75, 1.3, null, ESCURO, 0);
                    c.caixa(new Vetor3(lado * x + (x > W ? lado : -lado) * 0.015, 2.15, j * 1.5), 0.04, 0.6, 1.12,
                            null, Cor.de(0x7fd2ff), 0.9f);
                }
            }
            c.caixa(new Vetor3(lado * (W - 0.04), 0.75, 0), 0.08, 0.1, 6.6, null, METAL, 0);
            // Calhas de luz no teto e faixas no piso.
            teto.caixa(new Vetor3(lado * 2.1, h - 0.05, 0), 0.22, 0.08, 5.2, null, LUZ, 0.7f);
            base.caixa(new Vetor3(lado * 1.25, 0.105, 0.4), 0.09, 0.02, 5.6, null, LARANJA, 0.25f);
        }
        fundo.caixa(new Vetor3(0, 0.95, -D - P - 0.02), 2 * W + 2 * P, 0.34, 0.06, null, LARANJA, 0);
        // Telhado: cupula baixa, antena e uma saida de ar.
        teto.esfera(new Vetor3(-1.2, h + P, -0.6), 1.5, 0.55, 1.5, 12, METAL, 0);
        teto.cilindro(new Vetor3(2.4, h + P, -1.8), 0.06, 0.03, 1.9, 6, METAL, 0);
        teto.esfera(new Vetor3(2.4, h + P + 1.95, -1.8), 0.11, 0.11, 0.11, 6, Cor.de(0xff4a30), 2);
        teto.caixa(new Vetor3(2.2, h + P + 0.22, 1.2), 1.2, 0.42, 0.9, null, ESCURO, 0);
        // Entrada: soleira, lampada e a cruz verde que marca o abrigo.
        base.caixa(new Vetor3(0, 0.03, D + P + 0.45), 2.8, 0.06, 0.9, null, ESCURO, 0);
        frente.caixa(new Vetor3(0, 2.75, D + P + 0.05), 1.5, 0.09, 0.1, null, LUZ, 1.6f);
        frente.caixa(new Vetor3(0, 3.15, D + P + 0.04), 0.5, 0.16, 0.05, null, VERDE, 1.8f);
        frente.caixa(new Vetor3(0, 3.15, D + P + 0.04), 0.16, 0.5, 0.05, null, VERDE, 1.8f);
        for (int lado = -1; lado <= 1; lado += 2) {
            frente.caixa(new Vetor3(lado * (Abrigo.MEIO_VAO + 0.08), Abrigo.ALTO_DO_VAO / 2, D + P + 0.04), 0.14,
                    Abrigo.ALTO_DO_VAO, 0.08, null, LARANJA, 0.35f);
        }
        // Os moveis do fundo somem junto com a parede, para nao taparem o astronauta.
        oxigenio(fundo, Abrigo.Ponto.OXIGENIO.x);
        bancada(fundo, Abrigo.Ponto.BANCADA.x);
        armario(fundo);
        Construtor.Malha[] r = new Construtor.Malha[lados.length + 1];
        r[0] = base.construir();
        for (int i = 0; i < lados.length; i++) {
            r[i + 1] = lados[i].construir();
        }
        return r;
    }

    /** Suporte com tres cilindros e um mostrador, encostado no fundo. */
    private static void oxigenio(Construtor c, double x) {
        double z = -D + 0.28;
        c.caixa(new Vetor3(x, 0.22, z), 1.7, 0.24, 0.5, null, ESCURO, 0);
        for (int i = -1; i <= 1; i++) {
            c.cilindro(new Vetor3(x + i * 0.52, 0.32, z), 0.2, 0.2, 1.35, 12, TANQUE, 0);
            c.esfera(new Vetor3(x + i * 0.52, 1.67, z), 0.2, 0.13, 0.2, 10, TANQUE, 0);
            c.cilindro(new Vetor3(x + i * 0.52, 1.76, z), 0.05, 0.05, 0.16, 6, METAL, 0);
            c.caixa(new Vetor3(x + i * 0.52, 1.0, z + 0.2), 0.12, 0.3, 0.03, null, VERDE, 1.4f);
        }
        c.caixa(new Vetor3(x, 1.2, z - 0.02), 1.75, 0.08, 0.1, null, METAL, 0);
        c.caixa(new Vetor3(x, 2.35, -D + 0.06), 1.1, 0.55, 0.1, null, ESCURO, 0);
        c.caixa(new Vetor3(x, 2.35, -D + 0.12), 0.34, 0.11, 0.03, null, VERDE, 1.8f);
        c.caixa(new Vetor3(x, 2.35, -D + 0.12), 0.11, 0.34, 0.03, null, VERDE, 1.8f);
        c.cilindro(new Vetor3(x, 0.1, z + 0.75), 0.55, 0.55, 0.015, 20, VERDE, 0.5f);
    }

    /** Bancada com ferramentas, uma engrenagem em conserto e a tela do diagnostico. */
    private static void bancada(Construtor c, double x) {
        double z = -D + 0.3;
        c.caixa(new Vetor3(x, 0.98, z), 1.9, 0.1, 0.58, null, METAL, 0);
        for (int lado = -1; lado <= 1; lado += 2) {
            c.caixa(new Vetor3(x + lado * 0.85, 0.5, z), 0.1, 0.9, 0.45, null, ESCURO, 0);
        }
        c.caixa(new Vetor3(x, 0.4, z), 1.6, 0.06, 0.4, null, ESCURO, 0);
        c.cilindro(new Vetor3(x - 0.45, 1.03, z + 0.05), 0.22, 0.22, 0.07, 10, LARANJA, 0);
        c.cilindro(new Vetor3(x - 0.45, 1.1, z + 0.05), 0.08, 0.08, 0.04, 8, ESCURO, 0);
        c.caixa(new Vetor3(x + 0.1, 1.07, z), 0.5, 0.06, 0.1, new Giro().deEixo(0, 1, 0, 0.5), ESCURO, 0);
        c.caixa(new Vetor3(x + 0.62, 1.17, z - 0.08), 0.34, 0.28, 0.26, null, LARANJA, 0);
        c.caixa(new Vetor3(x, 2.1, -D + 0.06), 1.5, 0.85, 0.1, null, ESCURO, 0);
        c.caixa(new Vetor3(x, 2.1, -D + 0.12), 1.32, 0.68, 0.03, null, Cor.de(0x8a4310), 1.1f);
        for (int i = 0; i < 4; i++) {
            c.caixa(new Vetor3(x - 0.15, 2.32 - i * 0.15, -D + 0.14), 0.8 - i * 0.13, 0.04, 0.02, null,
                    Cor.de(0xffb066), 1.8f);
        }
        c.cilindro(new Vetor3(x, 0.1, z + 0.75), 0.55, 0.55, 0.015, 20, LARANJA, 0.5f);
    }

    /** Armario de pecas e registros, no meio do fundo. */
    private static void armario(Construtor c) {
        double z = -D + 0.2;
        c.caixa(new Vetor3(0, 0.65, z), 1.7, 1.1, 0.42, null, METAL, 0);
        c.caixa(new Vetor3(0, 0.65, z + 0.22), 0.04, 1.0, 0.02, null, ESCURO, 0);
        for (int lado = -1; lado <= 1; lado += 2) {
            c.caixa(new Vetor3(lado * 0.14, 0.7, z + 0.24), 0.06, 0.26, 0.04, null, ESCURO, 0);
            c.caixa(new Vetor3(lado * 0.62, 1.05, z + 0.23), 0.18, 0.07, 0.02, null, AZUL, 1.6f);
        }
        c.caixa(new Vetor3(0, 1.24, z), 1.8, 0.08, 0.46, null, ESCURO, 0);
        c.caixa(new Vetor3(0, 2.7, -D + 0.07), 2.2, 0.08, 0.06, null, AZUL, 1.4f);
    }

    private static Construtor.Malha montarFolha(int lado) {
        Construtor c = new Construtor();
        double largura = Abrigo.MEIO_VAO;
        double x = lado * largura / 2;
        double h = Abrigo.ALTO_DO_VAO;
        c.caixa(new Vetor3(x, h / 2, 0), largura, h, 0.14, null, METAL, 0);
        for (int face = -1; face <= 1; face += 2) {
            c.caixa(new Vetor3(x, h * 0.72, face * 0.08), largura * 0.62, 0.42, 0.03, null, ESCURO, 0);
            c.caixa(new Vetor3(x, h * 0.72, face * 0.1), largura * 0.46, 0.26, 0.02, null, Cor.de(0x7fd2ff), 0.8f);
            c.caixa(new Vetor3(x, h * 0.34, face * 0.08), largura * 0.8, 0.16, 0.03,
                    new Giro().deEixo(0, 0, 1, lado * 0.35), LARANJA, 0.2f);
            c.caixa(new Vetor3(lado * 0.04, h / 2, face * 0.085), 0.05, h * 0.92, 0.02, null, VERDE, 1.3f);
        }
        return c.construir();
    }

    /** A peca de reparo que a missao pede: um nucleo aceso entre dois aros. */
    private static Construtor.Malha montarPlaca() {
        Construtor c = new Construtor();
        c.caixa(new Vetor3(), 0.5, 0.36, 0.14, null, LARANJA, 0.4f);
        c.caixa(new Vetor3(0, 0, 0.09), 0.3, 0.18, 0.04, null, AZUL, 1.8f);
        c.caixa(new Vetor3(0, 0, -0.09), 0.3, 0.18, 0.04, null, AZUL, 1.8f);
        for (int lado = -1; lado <= 1; lado += 2) {
            c.caixa(new Vetor3(lado * 0.3, 0, 0), 0.08, 0.46, 0.2, null, METAL, 0);
        }
        return c.construir();
    }

    private static Construtor.Malha montarCaderno() {
        Construtor c = new Construtor();
        c.caixa(new Vetor3(), 0.38, 0.5, 0.09, null, ESCURO, 0);
        c.caixa(new Vetor3(0, 0.02, 0.055), 0.29, 0.34, 0.02, null, AZUL, 1.6f);
        return c.construir();
    }

    /** O objeto de missao guardado no armario, girando acima dele. */
    public void guardado(Desenhista d, Brilhos b, Abrigo a, String tipo, double tempo) {
        Vetor3 p = a.paraMundo(0, 1.7 + Math.sin(tempo * 2.4) * 0.08, -D + 0.45);
        Giro g = a.giro.copia().vezes(new Giro().deEixo(0, 1, 0, tempo * 1.4));
        d.solido(tipo.endsWith("registro") ? caderno : placa, p, g, 1, Desenhista.OBJETO, 1, tempo);
        if (b != null) {
            b.luz(p, 1.5, 1.5, Cor.de(0xffa43a), 0.45 + 0.2 * Math.sin(tempo * 3), Brilhos.REDONDO);
            b.anel(a.paraMundo(0, 0.14, -D + 1.4), a.giro.cima(), 0.75 + Math.sin(tempo * 3) * 0.08,
                    Cor.de(0xffa43a), 0.8);
        }
    }

    /** @param ocupado o abrigo em que o astronauta esta (os lados na frente da camera somem), ou nulo */
    public void desenhar(Desenhista d, Mapa mapa, Vista vista, Abrigo ocupado, double tempo) {
        for (Abrigo a : mapa.abrigos()) {
            if (vista.posicao.distancia(a.posicao) > 600) {
                continue;
            }
            d.solido(corpo[0], a.posicao, a.giro, 1, Desenhista.OBJETO, 1, tempo);
            // Para as sombras todos os lados contam: o sol continua sem entrar.
            boolean cortar = a == ocupado && !d.gravandoSombra();
            for (Abrigo.Lado lado : Abrigo.Lado.values()) {
                if (!cortar || !a.encobre(lado, vista.posicao)) {
                    d.solido(corpo[lado.ordinal() + 1], a.posicao, a.giro, 1, Desenhista.OBJETO, 1, tempo);
                }
            }
            double corre = a.abertura() * a.abertura() * (3 - 2 * a.abertura()) * (Abrigo.MEIO_VAO - 0.08);
            double z = D + P / 2;
            if (cortar && a.encobre(Abrigo.Lado.FRENTE, vista.posicao)) {
                continue;
            }
            d.solido(folhaEsquerda, a.paraMundo(-corre, 0, z), a.giro, 1, Desenhista.OBJETO, 1, tempo);
            d.solido(folhaDireita, a.paraMundo(corre, 0, z), a.giro, 1, Desenhista.OBJETO, 1, tempo);
        }
    }

    /** Clarao da entrada e das estacoes. */
    public void brilhos(Brilhos b, Mapa mapa, Vista vista, double escuro, double tempo) {
        for (Abrigo a : mapa.abrigos()) {
            double longe = vista.posicao.distancia(a.posicao);
            if (longe > 600) {
                continue;
            }
            b.luz(a.paraMundo(0, 2.75, D + P + 0.3), 1.8, 0.9, LUZ, 0.08 + escuro * 0.22, Brilhos.REDONDO);
            b.luz(a.paraMundo(2.4, Abrigo.ALTURA + P + 1.95, -1.8), 1.4, 1.4, Cor.de(0xff4a30),
                    Math.max(0, Math.sin(tempo * 3)) * 0.8, Brilhos.REDONDO);
            if (longe < 30) {
                b.luz(a.paraMundo(Abrigo.Ponto.OXIGENIO.x, 1.5, -D + 0.7), 1.6, 1.8, VERDE, 0.18, Brilhos.REDONDO);
                b.luz(a.paraMundo(Abrigo.Ponto.BANCADA.x, 2.0, -D + 0.5), 1.8, 1.2, LARANJA, 0.2, Brilhos.REDONDO);
            }
        }
    }

    @Override
    public void dispose() {
        for (Construtor.Malha m : corpo) {
            m.dispose();
        }
        folhaEsquerda.dispose();
        folhaDireita.dispose();
        placa.dispose();
        caderno.dispose();
    }
}
