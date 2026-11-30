package br.unifor.resgateorbital.gdx;

import br.unifor.resgateorbital.application.EntradaRanking;
import br.unifor.resgateorbital.application.PosicaoGlobal;
import br.unifor.resgateorbital.domain.jogo.Recursos;
import br.unifor.resgateorbital.domain.geo.Mat;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.historia.Historia;
import br.unifor.resgateorbital.domain.historia.Missao;
import br.unifor.resgateorbital.domain.jogo.Melhoria;
import br.unifor.resgateorbital.domain.jogo.Arsenal;
import br.unifor.resgateorbital.domain.jogo.Chefao;
import br.unifor.resgateorbital.domain.jogo.Clima;
import br.unifor.resgateorbital.domain.jogo.Zelador;
import br.unifor.resgateorbital.domain.jogo.Nave;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;

import java.util.ArrayList;
import java.util.List;

/** Tudo o que e desenhado por cima do mundo: indicadores, falas, botoes e paineis. */
public final class Interface implements Disposable {
    private static final Color TEXTO = Color.valueOf("e9f0f8");
    private static final Color SUAVE = Color.valueOf("a9bcd2");
    private static final Color AZUL = Color.valueOf("7cc4ff");
    private static final Color LARANJA = Color.valueOf("ff8a2a");
    private static final Color AMARELO = Color.valueOf("ffd166");
    private static final Color PAINEL = new Color(0.03f, 0.075f, 0.13f, 0.74f);
    private static final Color PAINEL_FORTE = new Color(0.024f, 0.047f, 0.086f, 0.95f);
    private static final Color LINHA = new Color(0.59f, 0.78f, 1f, 0.24f);

    private static final class Botao {
        private float x;
        private float y;
        private float largura;
        private float altura;
        private Runnable aoClicar;
        private String rotulo = "";
    }

    private final Jogo jogo;
    private final Fontes fontes;
    private final Som som;
    private final Runnable sair;
    private final SpriteBatch lote = new SpriteBatch();
    private final Texture branco;
    private final GlyphLayout medida = new GlyphLayout();
    private final List<Botao> botoes = new ArrayList<>();
    private final List<float[]> paineis = new ArrayList<>();
    private final Matrix4 projecao = new Matrix4();
    private float largura;
    private float altura;
    private float escala = 1;
    private String aba = "missoes";
    private Historia.Capitulo escolhido;

    public Interface(Jogo jogo, Fontes fontes, Som som, Runnable sair) {
        this.jogo = jogo;
        this.fontes = fontes;
        this.som = som;
        this.sair = sair;
        Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p.setColor(Color.WHITE);
        p.fill();
        branco = new Texture(p);
        p.dispose();
    }

    // ------------------------------------------------------------ cliques
    /** Processa cliques contra os botoes do ultimo quadro. */
    public void cliques(List<int[]> lista) {
        for (int[] c : lista) {
            float x = c[0] / escala;
            float y = c[1] / escala;
            for (int i = botoes.size() - 1; i >= 0; i--) {
                Botao b = botoes.get(i);
                if (x >= b.x && x <= b.x + b.largura && y >= b.y && y <= b.y + b.altura) {
                    b.aoClicar.run();
                    // O clique consumiu o quadro: botoes antigos nao podem disparar de novo.
                    botoes.clear();
                    return;
                }
            }
        }
    }

    /** Centro, em pixels da janela, do botao com este rotulo no ultimo quadro (usado nos testes). */
    int[] centroDe(String rotulo) {
        for (Botao b : botoes) {
            if (b.rotulo.equals(rotulo)) {
                return new int[] {Math.round((b.x + b.largura / 2) * escala), Math.round((b.y + b.altura / 2) * escala)};
            }
        }
        return null;
    }

    private boolean sobre(float x, float y) {
        for (float[] r : paineis) {
            if (x >= r[0] && x <= r[0] + r[2] && y >= r[1] && y <= r[1] + r[3]) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------ desenho basico (y a partir de cima)
    private void caixa(float x, float y, float w, float h, Color c) {
        lote.setColor(c);
        lote.draw(branco, x, altura - y - h, w, h);
    }

    private void moldura(float x, float y, float w, float h, Color c, float espessura) {
        caixa(x, y, w, espessura, c);
        caixa(x, y + h - espessura, w, espessura, c);
        caixa(x, y, espessura, h, c);
        caixa(x + w - espessura, y, espessura, h, c);
    }

    private float texto(BitmapFont f, String s, float x, float y, Color c) {
        f.setColor(c);
        medida.setText(f, s);
        f.draw(lote, medida, x, altura - y);
        return medida.height;
    }

    private float paragrafo(BitmapFont f, String s, float x, float y, float w, Color c, int alinhamento) {
        medida.setText(f, s, c, w, alinhamento, true);
        f.draw(lote, medida, x, altura - y);
        return medida.height;
    }

    private float larguraDe(BitmapFont f, String s) {
        medida.setText(f, s);
        return medida.width;
    }

    private void centrado(BitmapFont f, String s, float cx, float y, Color c) {
        texto(f, s, cx - larguraDe(f, s) / 2, y, c);
    }

    private void botao(float x, float y, float w, float h, String rotulo, String tecla, boolean ativo,
            boolean destaque, Runnable aoClicar) {
        caixa(x, y, w, h, destaque && ativo ? LARANJA : PAINEL);
        moldura(x, y, w, h, destaque && ativo ? LARANJA : LINHA, 1);
        Color c = destaque && ativo ? Color.valueOf("1a0d03") : ativo ? TEXTO : new Color(0.7f, 0.76f, 0.84f, 0.45f);
        medida.setText(fontes.media, rotulo);
        float tx = tecla == null ? x + (w - medida.width) / 2 : x + 12;
        texto(fontes.media, rotulo, tx, y + (h - medida.height) / 2, c);
        if (tecla != null) {
            float lt = larguraDe(fontes.pequena, tecla) + 10;
            moldura(x + w - lt - 8, y + h / 2 - 10, lt, 20, c, 1);
            texto(fontes.pequena, tecla, x + w - lt - 3, y + h / 2 - 5, c);
        }
        Botao b = new Botao();
        b.x = x;
        b.y = y;
        b.largura = w;
        b.altura = h;
        b.aoClicar = aoClicar;
        b.rotulo = rotulo;
        botoes.add(b);
        paineis.add(new float[] {x, y, w, h});
    }

    private ControlesDeToque controles;
    private boolean tecladoNaTela;

    /** Passa a desenhar os controles do celular. */
    void usarToque(ControlesDeToque novos) {
        controles = novos;
    }

    /** Alavanca e botoes redondos, desenhados como quadros; as posicoes vem em pixels. */
    private void desenharControles() {
        if (controles == null || !controles.visivel()) {
            return;
        }
        float r = controles.raioDaAlavanca() / escala;
        float x = controles.alavancaX() / escala;
        float y = controles.alavancaY() / escala;
        moldura(x - r, y - r, 2 * r, 2 * r, LINHA, 3);
        caixa(x - r * 0.25f, y - r * 0.25f, r * 0.5f, r * 0.5f, PAINEL);
        for (ControlesDeToque.Botao b : controles.botoes()) {
            float lado = b.raio() / escala;
            float bx = b.x() / escala;
            float by = b.y() / escala;
            caixa(bx - lado, by - lado, 2 * lado, 2 * lado, PAINEL);
            moldura(bx - lado, by - lado, 2 * lado, 2 * lado, LINHA, 2);
            centrado(fontes.media, b.rotulo(), bx, by - 8, TEXTO);
        }
    }

    // ------------------------------------------------------------ quadro
    public void desenhar(String medidor) {
        int w = Gdx.graphics.getWidth();
        int h = Gdx.graphics.getHeight();
        escala = LayoutResponsivo.escala(w, h, controles != null);
        largura = w / escala;
        altura = h / escala;
        boolean estavaSobre = sobre(jogo.entrada.mouseX() / escala, jogo.entrada.mouseY() / escala);
        jogo.entrada.sobreInterface = estavaSobre;
        botoes.clear();
        paineis.clear();
        projecao.setToOrtho2D(0, 0, largura, altura);
        lote.setProjectionMatrix(projecao);
        lote.begin();
        switch (jogo.tela()) {
            case INICIO -> inicio();
            case JOGO -> hud(medidor);
            case PAUSA -> pausa();
            case DIARIO -> diario();
            case CARTOES -> cartao();
            case ESCOLHA -> escolha();
            case FRACASSO -> fracasso();
            case RANKING -> ranking();
            case CONTA -> conta();
            case GLOBAL -> rankingGlobal();
            case ANIMACAO -> animacao();
        }
        desenharControles();
        if (controles != null && tecladoNaTela != (jogo.tela() == Jogo.Tela.CONTA)) {
            // So quando muda: pedir o teclado a cada quadro pesa no celular.
            tecladoNaTela = !tecladoNaTela;
            Gdx.input.setOnscreenKeyboardVisible(tecladoNaTela);
        }
        lote.end();
    }

    private void marcadores() {
        Vetor3 origem = jogo.modo() == Jogo.Modo.FORA || jogo.modo() == Jogo.Modo.CARRO ? jogo.jogador.posicao
                : jogo.nave.posicao;
        for (Jogo.Marca m : jogo.marcas()) {
            double[] p = jogo.vista.projetar(m.posicao);
            float x = (float) p[0] / escala;
            float y = (float) p[1] / escala;
            boolean atras = p[2] < 0;
            if (atras) {
                x = largura - x;
                y = altura;
            }
            boolean fora = atras || x < 24 || x > largura - 24 || y < 24 || y > altura - 24;
            if (fora) {
                if (!m.alvo) {
                    continue;
                }
                x = (float) Mat.limitar(x, 24, largura - 24);
                y = (float) Mat.limitar(y, altura * 0.2, altura * 0.74);
            }
            float t = m.alvo ? 13 : 9;
            lote.setColor(m.alvo ? LARANJA : Color.valueOf("cfe3ff"));
            lote.draw(branco, x - t / 2, altura - y - t / 2, t / 2, t / 2, t, t, 1, 1, 45, 0, 0, 1, 1, false, false);
            float interno = t - 4;
            lote.setColor(PAINEL_FORTE);
            lote.draw(branco, x - interno / 2, altura - y - interno / 2, interno / 2, interno / 2, interno, interno, 1,
                    1, 45, 0, 0, 1, 1, false, false);
            double d = origem.distancia(m.posicao);
            String distancia = d > 999 ? String.format("%.1f km", d / 1000) : Math.round(d) + " m";
            float larguraDoTexto = larguraDe(fontes.pequena, m.nome);
            float tx = x + 12 + larguraDoTexto > largura - 8 ? x - 12 - larguraDoTexto : x + 12;
            texto(fontes.pequena, m.nome, tx + 1, y - 11, Color.BLACK);
            texto(fontes.pequena, m.nome, tx, y - 12, m.alvo ? Color.valueOf("ffd3a1") : TEXTO);
            texto(fontes.pequena, distancia, tx + 1, y + 3, Color.BLACK);
            texto(fontes.pequena, distancia, tx, y + 2, SUAVE);
        }
    }

    private void barra(float x, float y, float w, String nome, double valor, double maximo, Color c) {
        texto(fontes.pequena, nome, x, y, TEXTO);
        String n = Long.toString(Math.round(valor));
        texto(fontes.pequena, n, x + w - larguraDe(fontes.pequena, n), y, TEXTO);
        caixa(x, y + 15, w, 7, new Color(1, 1, 1, 0.14f));
        caixa(x, y + 15, w * (float) Mat.limitar(valor / maximo, 0, 1), 7, c);
    }

    /** Vida sobre cada alien por perto e a barra grande do chefao. */
    private void barrasDosInimigos() {
        if (jogo.modo() != Jogo.Modo.FORA && jogo.modo() != Jogo.Modo.CARRO) {
            return;
        }
        for (Zelador z : jogo.zeladores) {
            if (!z.podeSerAtingido() || z.posicao.distancia(jogo.jogador.posicao) > 45) {
                continue;
            }
            double[] tela = jogo.vista.projetar(z.posicao.copia().somar(z.cima, 2.4));
            if (tela[2] <= 0) {
                continue;
            }
            float x = (float) tela[0] / escala;
            float y = (float) tela[1] / escala;
            caixa(x - 26, y, 52, 6, new Color(0, 0, 0, 0.65f));
            caixa(x - 25, y + 1, 50 * (float) z.fracaoDeVida(), 4, Color.valueOf("7fd65a"));
        }
        Chefao chefao = jogo.chefao;
        if (chefao != null && chefao.posicao.distancia(jogo.jogador.posicao) < 70) {
            float w = Math.min(420, largura - 640);
            float x = (largura - w) / 2;
            centrado(fontes.titulo, "CHEFÃO", largura / 2, 14, Color.valueOf("ff5a5f"));
            caixa(x, 46, w, 14, new Color(0, 0, 0, 0.7f));
            caixa(x + 2, 48, (w - 4) * (float) chefao.fracaoDeVida(), 10, Color.valueOf("ff3b30"));
        }
    }

    /** Faixas de cinema, titulo do plano e a legenda escrita aos poucos. */
    private void animacao() {
        Animacao a = jogo.animacao();
        float escuro = (float) a.escuro();
        if (escuro > 0) {
            caixa(0, 0, largura, altura, new Color(0, 0, 0, escuro));
        }
        Animacao.Plano p = a.plano();
        float w = Math.min(820, largura - 80);
        medida.setText(fontes.texto, p.legenda, TEXTO, w, Align.center, true);
        float emCima = altura * 0.14f;
        float embaixo = Math.max(altura * 0.2f, medida.height + 108);
        caixa(0, 0, largura, emCima, Color.BLACK);
        caixa(0, altura - embaixo, largura, embaixo, new Color(0, 0, 0, 0.92f));
        centrado(fontes.pequena, a.acima, largura / 2, emCima / 2 - 26, SUAVE);
        centrado(fontes.titulo, p.titulo, largura / 2, emCima / 2 - 6, LARANJA);
        paragrafo(fontes.texto, p.legenda.substring(0, a.letras()), (largura - w) / 2, altura - embaixo + 22, w,
                TEXTO, Align.center);
        botao(largura - 400, altura - 58, 180, 40, a.ultimo() ? "Concluir" : "Avançar", "Enter", true, false,
                jogo::avancarAnimacao);
        botao(largura - 210, altura - 58, 180, 40, "Pular", "Esc", true, false, jogo::encerrarAnimacao);
    }

    private void hud(String medidor) {
        marcadores();
        texto(fontes.grande, "Resgate Orbital", 20, 16, TEXTO);
        texto(fontes.media, jogo.nomeDoLugar(), 20, 58, SUAVE);
        float y = 86;
        if (jogo.clima.atual() == Clima.Tipo.RADIACAO && jogo.modo() != Jogo.Modo.DENTRO) {
            caixa(0, 0, largura, altura, new Color(0.3f, 1f, 0.35f,
                    0.07f + 0.04f * (float) Math.sin(jogo.relogio * 5)));
        }
        barrasDosInimigos();
        caixa(12, y - 8, 226, 224, new Color(0.02f, 0.05f, 0.09f, 0.6f));
        barra(20, y + 128, 210, "Vida", jogo.recursos.vida(), Recursos.VIDA_MAXIMA, Color.valueOf("ff5a5f"));
        texto(fontes.pequena, "Clima: " + jogo.clima.atual().nome + "  (Y)", 20, y + 194, AZUL);
        barra(20, y, 210, "Combustível", jogo.recursos.combustivel(), jogo.recursos.combustivelMaximo(), LARANJA);
        barra(20, y + 32, 210, "Casco", jogo.recursos.casco(), jogo.recursos.cascoMaximo(), Color.valueOf("dfe8f2"));
        boolean semAr = jogo.recursos.oxigenio() <= Recursos.AR_BAIXO;
        barra(20, y + 64, 210, semAr ? "Oxigênio baixo" : "Oxigênio", jogo.recursos.oxigenio(), 100,
                semAr && (int) (jogo.relogio * 3) % 2 == 0 ? Color.valueOf("ff3b30") : semAr ? LARANJA : AZUL);
        barra(20, y + 96, 210, "Energia", jogo.recursos.energia(), Recursos.ENERGIA_MAXIMA, AMARELO);
        texto(fontes.pequena, "Créditos: " + jogo.campanha.creditos() + "    Segredos: "
                + jogo.campanha.quantidadeDeSegredos() + "/" + jogo.historia.segredos().size(), 20, y + 170, SUAVE);

        missaoNaTela();
        botao(largura - 330, altura < 600 ? 150 : 176, 150, 36, "Missões", "M", true,
                jogo.missao() == null && jogo.campanha.proximo() != null, () -> jogo.abrir(Jogo.Tela.DIARIO));
        botao(largura - 172, altura < 600 ? 150 : 176, 152, 36, "Menu", "Esc", true, false,
                () -> jogo.abrir(Jogo.Tela.PAUSA));

        String faixa = jogo.faixa();
        if (!faixa.isEmpty()) {
            float lf = larguraDe(fontes.titulo, faixa) + 48;
            caixa((largura - lf) / 2, altura * 0.22f, lf, 38, new Color(0.024f, 0.047f, 0.086f, 0.78f));
            centrado(fontes.titulo, faixa, largura / 2, altura * 0.22f + 10, TEXTO);
        }
        dialogo();
        acoes();
        if (jogo.modo() == Jogo.Modo.CARRO) {
            String kmh = Math.round(Math.abs(jogo.carro.velocidade()) * 3.6) + " km/h";
            texto(fontes.titulo, kmh, largura - 24 - larguraDe(fontes.titulo, kmh), altura - 58, TEXTO);
        }
        if (jogo.modo() == Jogo.Modo.PILOTO) {
            String v = Long.toString(Math.round(jogo.nave.velocidade()));
            double alt = Math.max(0, Math.min(jogo.nave.altura(), Math.max(jogo.nave.altura(), 0)));
            String a = alt > 999 ? String.format("%.1f km", alt / 1000) : Math.round(alt) + " m";
            texto(fontes.titulo, v + " m/s", largura - 24 - larguraDe(fontes.titulo, v + " m/s"), altura - 70, TEXTO);
            texto(fontes.titulo, a, largura - 24 - larguraDe(fontes.titulo, a), altura - 38, TEXTO);
        }
        texto(fontes.pequena, medidor, largura - 20 - larguraDe(fontes.pequena, medidor), altura - 92, SUAVE);
    }

    private void missaoNaTela() {
        float w = 310;
        float x = largura - w - 20;
        Missao m = jogo.missao();
        String titulo;
        String objetivo;
        String detalhe = "";
        if (m == null) {
            Historia.Capitulo p = jogo.campanha.proximo();
            titulo = p == null ? "Marte em paz" : "Sem missão ativa";
            objetivo = p == null ? "Explore à vontade e procure os segredos."
                    : "Aperte M e inicie: " + p.titulo() + ".";
        } else {
            titulo = m.capitulo().numero() + ". " + m.capitulo().titulo();
            objetivo = m.passo().texto();
            detalhe = "Passo " + (m.indice() + 1) + " de " + m.capitulo().passos().size();
            if (m.passo().tipo() == Historia.TipoPasso.PULSAR) {
                detalhe += "  ·  " + m.desativados() + "/" + m.passo().quantidade() + " desligados";
            }
        }
        medida.setText(fontes.media, objetivo, TEXTO, w - 28, Align.left, true);
        float h = 70 + medida.height + (m != null && m.tempo() > 0 ? 26 : 0);
        caixa(x, 16, w, h, PAINEL);
        caixa(x, 16, w, 2, LARANJA);
        paineis.add(new float[] {x, 16, w, h});
        texto(fontes.media, titulo, x + 14, 28, TEXTO);
        float usado = paragrafo(fontes.media, objetivo, x + 14, 50, w - 28, SUAVE, Align.left);
        texto(fontes.pequena, detalhe, x + 14, 62 + usado, AZUL);
        if (m != null && m.tempo() > 0) {
            int s = (int) Math.ceil(m.tempo());
            texto(fontes.titulo, String.format("%d:%02d", s / 60, s % 60), x + 14, 80 + usado,
                    s < 40 ? LARANJA : TEXTO);
        }
        if (jogo.semSinal()) {
            boolean poeira = m != null && "sensores".equals(m.perigo());
            caixa(x, 20 + h, w, 24, PAINEL_FORTE);
            texto(fontes.media, poeira ? "SENSORES COBERTOS: sem marcadores" : "SEM SINAL: sem marcadores", x + 14,
                    26 + h, LARANJA);
        }
    }

    private void dialogo() {
        Jogo.Dialogo d = jogo.dialogo();
        if (d == null) {
            return;
        }
        float w = Math.min(390, largura - 32);
        medida.setText(fontes.media, d.frase, TEXTO, w - 100, Align.left, true);
        float h = Math.max(88, medida.height + 52);
        float x = 20;
        float y = altura - h - 20;
        if (largura < 1180) {
            y -= 70;
        }
        if (controles != null) {
            // No celular os cantos de baixo sao da alavanca e dos botoes: a fala sobe para o alto.
            x = (largura - w) / 2;
            y = 12;
        }
        caixa(x, y, w, h, PAINEL_FORTE);
        moldura(x, y, w, h, TEXTO, 2);
        retrato(d.quem, x + 12, y + 12);
        texto(fontes.media, d.quem, x + 88, y + 13, LARANJA);
        paragrafo(fontes.media, d.frase.substring(0, d.letras), x + 88, y + 36, w - 100, TEXTO, Align.left);
        Botao b = new Botao();
        b.x = x;
        b.y = y;
        b.largura = w;
        b.altura = h;
        b.aoClicar = jogo::avancarDialogo;
        botoes.add(b);
        paineis.add(new float[] {x, y, w, h});
    }

    /** Retrato generico em pixels; os rostos reais so entram com autorizacao. */
    private void retrato(String nome, float x, float y) {
        Historia.Personagem p = jogo.historia.personagens().get(nome);
        if (p == null) {
            return;
        }
        float u = 4;
        pixel(x, y, u, p.fundo(), 0, 0, 16, 16);
        if (p.robo() != null) {
            pixel(x, y, u, p.robo(), 4, 4, 8, 8);
            pixel(x, y, u, p.robo(), 3, 12, 10, 4);
            pixel(x, y, u, "#14181f", 5, 6, 6, 3);
            pixel(x, y, u, p.olho(), 6, 7, 1, 1);
            pixel(x, y, u, p.olho(), 9, 7, 1, 1);
            pixel(x, y, u, p.robo(), 8, 2, 1, 2);
            pixel(x, y, u, p.olho(), 8, 1, 1, 1);
            return;
        }
        pixel(x, y, u, p.traje(), 2, 12, 12, 4);
        pixel(x, y, u, p.traje(), 4, 11, 8, 1);
        pixel(x, y, u, p.pele(), 5, 4, 6, 7);
        pixel(x, y, u, p.pele(), 6, 11, 4, 1);
        pixel(x, y, u, p.cabelo(), 4, 3, 8, 2);
        pixel(x, y, u, p.cabelo(), 5, 2, 6, 1);
        pixel(x, y, u, p.cabelo(), 4, 5, 1, 3);
        pixel(x, y, u, p.cabelo(), 11, 5, 1, 3);
        pixel(x, y, u, "#1a1210", 6, 7, 1, 1);
        pixel(x, y, u, "#1a1210", 9, 7, 1, 1);
        pixel(x, y, u, "#7a3b2e", 7, 9, 2, 1);
        if (p.oculos()) {
            pixel(x, y, u, "#25272e", 5, 6, 3, 1);
            pixel(x, y, u, "#25272e", 8, 6, 3, 1);
        }
    }

    private void pixel(float x, float y, float u, String cor, int px, int py, int w, int h) {
        caixa(x + px * u, y + py * u, w * u, h * u, Color.valueOf(cor.substring(1)));
    }

    private void acoes() {
        List<Jogo.Acao> lista = jogo.acoes();
        float total = 0;
        float[] larguras = new float[lista.size()];
        for (int i = 0; i < lista.size(); i++) {
            larguras[i] = larguraDe(fontes.media, lista.get(i).texto) + 62;
            total += larguras[i] + 8;
        }
        float base = altura - 64;
        float esquerda = jogo.dialogo() != null && largura >= 1180 ? 420 : 20;
        float x = Math.max(esquerda, (largura - total) / 2);
        for (int i = 0; i < lista.size(); i++) {
            Jogo.Acao a = lista.get(i);
            botao(x, base, larguras[i], 46, a.texto, a.tecla, a.ativo, a.destaque, () -> jogo.executar(a.id));
            x += larguras[i] + 8;
        }
        String dica = switch (jogo.modo()) {
            case PILOTO -> jogo.nave.modo() == Nave.Modo.POUSADA ? "Mouse olha em volta; Alt solta o cursor."
                    : "Mouse mira. W e S aceleram, A e D giram, Shift turbo.";
            case DENTRO -> "WASD para andar. Chegue perto dos hologramas e aperte E.";
            case FORA -> "WASD anda, Shift corre, Espaço liga o jato. Mouse olha; Alt solta o cursor.";
            case CARRO -> "W acelera, S freia e dá ré, A e D viram, Shift é turbo. V para sair.";
            default -> "";
        };
        centrado(fontes.pequena, dica, Math.max(esquerda + 190, largura / 2), base - 18, SUAVE);
        float centro = Math.max(esquerda + 190, largura / 2);
        double progresso = jogo.progressoDaInteracao();
        if (progresso >= 0) {
            caixa(centro - 110, base - 52, 220, 12, new Color(1, 1, 1, 0.18f));
            caixa(centro - 110, base - 52, 220 * (float) Math.min(1, progresso), 12, LARANJA);
        }
        if (jogo.modo() == Jogo.Modo.FORA) {
            float jx = centro - 80;
            texto(fontes.pequena, "Jato", jx - 36, base - 36, SUAVE);
            caixa(jx, base - 34, 160, 8, new Color(1, 1, 1, 0.16f));
            caixa(jx, base - 34, 160 * (float) jogo.jogador.jato, 8, AZUL);
            centrado(fontes.pequena, jogo.arsenal.atual().nome + "  ·  clique ou R atira  ·  1, 2 e 3 trocam", centro,
                    base - 86, TEXTO);
            caixa(jx, base - 66, 160, 8, new Color(1, 1, 1, 0.16f));
            caixa(jx, base - 66, 160 * (float) (jogo.arsenal.carga() / Arsenal.CARGA_MAXIMA), 8, LARANJA);
            // Mira no meio da tela.
            caixa(largura / 2 - 7, altura / 2 - 1, 5, 2, TEXTO);
            caixa(largura / 2 + 2, altura / 2 - 1, 5, 2, TEXTO);
            caixa(largura / 2 - 1, altura / 2 - 7, 2, 5, TEXTO);
            caixa(largura / 2 - 1, altura / 2 + 2, 2, 5, TEXTO);
        }
    }

    // ------------------------------------------------------------ paineis
    private void inicio() {
        caixa(0, 0, largura, altura, new Color(0, 0.02f, 0.05f, 0.28f));
        float x = 70;
        texto(fontes.enorme, "Resgate Orbital", x, altura * 0.16f, TEXTO);
        texto(fontes.titulo, jogo.historia.titulo() + ", uma campanha em três atos", x, altura * 0.16f + 72, LARANJA);
        paragrafo(fontes.media, "Marte, 2087. Os ciborgues da colônia se voltaram contra as bases, a tempestade piora "
                + "e só uma nave ainda voa.", x, altura * 0.16f + 108, 460, SUAVE, Align.left);
        float y = altura * 0.16f + 180;
        if (jogo.campanha.temSalvamento()) {
            botao(x, y, 340, 50, "Continuar campanha", null, true, true, jogo::continuarCampanha);
            y += 58;
        }
        botao(x, y, 340, 50, "Nova campanha", null, true, !jogo.campanha.temSalvamento(), jogo::novaCampanha);
        botao(x, y + 58, 340, 50, "Modo apresentação", null, true, false, jogo::apresentacao);
        botao(x, y + 116, 340, 50, "Exploração livre", null, true, false, jogo::explorarLivre);
        botao(x, y + 174, 166, 50, "Ranking", null, true, false, () -> jogo.abrir(Jogo.Tela.RANKING));
        botao(x + 174, y + 174, 166, 50, "Sair", null, true, false, sair);
        botao(largura - 250, 28, 220, 40, "Conta e servidor", null, true, false,
                () -> jogo.abrir(Jogo.Tela.CONTA));
        texto(fontes.pequena, "Versão em Java 17 + libGDX 1.12.1", x, altura - 34, SUAVE);
    }

    private void conta() {
        fundoDePainel("Conta e servidor");
        TelaEntrada t = jogo.conta;
        String[] rotulos = {"Endereço do servidor", "Usuário (3 a 20: letras, números e _)",
                "Senha (mínimo de 8 caracteres)"};
        float y = 96;
        for (TelaEntrada.Campo campo : TelaEntrada.Campo.values()) {
            texto(fontes.pequena, rotulos[campo.ordinal()], 40, y, SUAVE);
            boolean foco = t.foco() == campo;
            botao(40, y + 20, 460, 40, t.valor(campo) + (foco ? "_" : ""), null, true, false, () -> t.focar(campo));
            if (foco) {
                moldura(40, y + 20, 460, 40, LARANJA, 2);
            }
            y += 78;
        }
        botao(40, y, 150, 44, "Entrar", "Enter", !t.ocupado(), true, t::entrar);
        botao(198, y, 150, 44, "Criar conta", null, !t.ocupado(), false, t::cadastrar);
        botao(356, y, 144, 44, "Sair da conta", null, t.conectado(), false, t::sairDaConta);
        botao(40, y + 54, 224, 44, "Jogar como convidado", null, true, false, jogo::fecharPainel);
        botao(276, y + 54, 224, 44, "Ranking global", null, true, false, () -> jogo.abrir(Jogo.Tela.GLOBAL));
        paragrafo(fontes.media, t.aviso(), 40, y + 112, 460, AMARELO, Align.left);
    }

    private void rankingGlobal() {
        fundoDePainel("Ranking global");
        TelaRankingGlobal t = jogo.global;
        botao(largura - 370, 28, 170, 40, "Atualizar", null, true, false,
                () -> t.atualizar(jogo.conta::conexao));
        float y = 100;
        if (!t.aviso().isEmpty()) {
            y += paragrafo(fontes.media, t.aviso(), 40, y, largura - 80, AMARELO, Align.left) + 18;
        }
        for (PosicaoGlobal p : t.posicoes()) {
            texto(fontes.media, p.posicao() + ". " + p.usuario(), 40, y, p.posicao() == 1 ? AMARELO : TEXTO);
            texto(fontes.media, p.local().nomeExibicao(), 280, y, SUAVE);
            texto(fontes.media, p.pontuacao() + " pontos", 580, y, TEXTO);
            y += 32;
        }
        botao(40, altura - 70, 220, 44, "Ranking local", null, true, false, () -> jogo.abrir(Jogo.Tela.RANKING));
    }

    private void ranking() {
        fundoDePainel("Ranking local");
        botao(largura - 370, 28, 170, 40, "Ranking global", null, true, false,
                () -> jogo.abrir(Jogo.Tela.GLOBAL));
        float y = 110;
        if (jogo.topDoRanking().isEmpty()) {
            texto(fontes.media, "Conclua um capítulo para entrar no ranking.", 40, y, SUAVE);
            return;
        }
        int posicao = 1;
        for (EntradaRanking e : jogo.topDoRanking()) {
            texto(fontes.media, posicao + ". " + e.jogador(), 40, y, posicao == 1 ? AMARELO : TEXTO);
            texto(fontes.media, e.local().nomeExibicao(), 260, y, SUAVE);
            texto(fontes.media, e.pontuacao() + " pontos", 560, y, TEXTO);
            posicao++;
            y += 34;
        }
    }

    private void fundoDePainel(String titulo) {
        caixa(0, 0, largura, altura, new Color(0, 0.015f, 0.035f, 0.72f));
        texto(fontes.grande, titulo, 40, 26, TEXTO);
        botao(largura - 190, 28, 150, 40, "Fechar", "Esc", true, false, jogo::fecharPainel);
    }

    private void pausa() {
        fundoDePainel("Pausa");
        float x = 40;
        texto(fontes.media, "Ir direto para (atalhos de apresentação)", x, 96, SUAVE);
        String[][] destinos = {{"Órbita", "orbita"}, {"Entrada na atmosfera", "entrada"}, {"Base Ares", "ares"},
                {"Tempestade em Hellas", "hellas"}, {"Olympus Mons", "olimpo"}, {"Valles Marineris", "marineris"},
                {"Polo Sul", "polo"}, {"Campo de cristais", "cristais"}, {"Fobos", "fobos"}, {"Deimos", "deimos"},
                {"Estação Marte I", "estacao"}};
        for (int i = 0; i < destinos.length; i++) {
            String destino = destinos[i][1];
            botao(x + (i % 2) * 268, 122 + (i / 2) * 48, 260, 42, destinos[i][0], null, true, false, () -> {
                jogo.fecharPainel();
                if (jogo.tela() == Jogo.Tela.JOGO) {
                    jogo.irPara(destino);
                }
            });
        }
        float dx = x + 580;
        texto(fontes.media, "Mundo e jogo", dx, 96, SUAVE);
        botao(dx, 122, 300, 42, jogo.noite() ? "Amanhecer" : "Anoitecer", "N", true, jogo.noite(), jogo::alternarNoite);
        botao(dx, 170, 300, 42, "Tempestade", "T", true, jogo.ambiente.forcada, jogo::alternarTempestade);
        botao(dx, 218, 300, 42, som.ligado ? "Som: ligado" : "Som: desligado", null, true, false, () -> {
            som.ligado = !som.ligado;
            if (!som.ligado) {
                som.calar();
            }
        });
        botao(dx, 266, 300, 42, "Diário de missões", "M", true, false, () -> {
            jogo.fecharPainel();
            jogo.abrir(Jogo.Tela.DIARIO);
        });
        botao(dx, 314, 300, 42, jogo.opcoes.graficosAltos() ? "Gráficos: altos (PC)" : "Gráficos: leves (celular)",
                null, true, false, jogo.opcoes::alternarGraficos);
        botao(dx, 362, 300, 42, "Voltar ao início", null, true, false, () -> jogo.abrir(Jogo.Tela.INICIO));
        botao(dx, 410, 300, 42, "Sair do jogo", null, true, false, sair);
        controles(x, 468);
    }

    private void creditos(float x, float y) {
        String[] linhas = {"Créditos",
                "\"Astronauta\" de Duvan-R (Sketchfab), CC BY 4.0, adaptado: esqueleto, cores e versão leve.",
                "Músicas \"Starfire\", \"Aurora\" e \"Eyes In The Void\" de Scott Buckley, CC BY 4.0.",
                "Naves, rochas e carro: Quaternius. Bases: Kay Lousberg (KayKit). Modelos, sons e partículas: Kenney. CC0."};
        for (int i = 0; i < linhas.length; i++) {
            texto(i == 0 ? fontes.media : fontes.pequena, linhas[i], x, y + i * 22, i == 0 ? LARANJA : SUAVE);
        }
    }

    private void controles(float x, float y) {
        String[][] linhas = {{"Pilotando", "Mouse ou setas miram. W e S aceleram e freiam, A e D giram, Shift é turbo."},
                {"A pé", "WASD anda, Shift corre, Espaço liga o jato. O mouse gira a câmera."},
                {"E", "Pousar, ancorar, decolar ou interagir."}, {"F", "Andar na nave ou voltar a pilotar."},
                {"G", "Descer da nave ou embarcar."}, {"V", "Chamar, dirigir ou sair do carro de Marte."},
                {"Q", "Pulso da Faísca (desliga ciborgues)."},
                {"Clique ou R", "Atira onde a cruz aponta; 1, 2 e 3 trocam a arma."},
                {"Y", "Muda o clima."},
                {"P", "Piloto automático até o objetivo."}, {"M", "Diário de missões."},
                {"N e T", "Noite e tempestade."}, {"Enter", "Avançar falas."},
                {"Na nave", "Mesa holográfica, oficina, trajes e cápsula médica respondem ao E."}};
        for (int i = 0; i < linhas.length; i++) {
            texto(fontes.media, linhas[i][0], x, y + i * 24, LARANJA);
            texto(fontes.media, linhas[i][1], x + 110, y + i * 24, TEXTO);
        }
    }

    private void diario() {
        if (jogo.abaPedida != null) {
            aba = jogo.abaPedida;
            jogo.abaPedida = null;
        }
        fundoDePainel("Diário de missões");
        if (aba.equals("oficina") && !jogo.oficinaLiberada()) {
            aba = "missoes";
        }
        String[][] abas = jogo.oficinaLiberada()
                ? new String[][] {{"missoes", "Missões"}, {"segredos", "Segredos"}, {"oficina", "Oficina"},
                        {"controles", "Como jogar"}}
                : new String[][] {{"missoes", "Missões"}, {"segredos", "Segredos"}, {"controles", "Como jogar"}};
        for (int i = 0; i < abas.length; i++) {
            String id = abas[i][0];
            botao(40 + i * 160, 84, 152, 38, abas[i][1], null, true, aba.equals(id), () -> aba = id);
        }
        texto(fontes.media, "Créditos: " + jogo.campanha.creditos()
                + (jogo.campanha.emApresentacao() ? "   ·   modo apresentação"
                        : "   ·   fracassos: " + jogo.campanha.fracassos() + "/3"), 700, 94, AMARELO);
        switch (aba) {
            case "segredos" -> abaSegredos();
            case "oficina" -> abaOficina();
            case "controles" -> {
                controles(40, 160);
                creditos(40, 520);
            }
            default -> abaMissoes();
        }
    }

    private void abaMissoes() {
        List<Historia.Capitulo> capitulos = jogo.historia.capitulos();
        if (escolhido == null) {
            Historia.Capitulo p = jogo.missao() != null ? jogo.missao().capitulo() : jogo.campanha.proximo();
            escolhido = p != null ? p : capitulos.get(0);
        }
        float y = 138;
        int ato = -1;
        float passo = Math.min(52, (altura - 230) / 8);
        for (Historia.Capitulo c : capitulos) {
            if (c.ato() != ato) {
                ato = c.ato();
                texto(fontes.pequena, jogo.historia.atos().get(ato), 40, y + 2, AZUL);
                y += 20;
            }
            boolean ativa = jogo.missao() != null && jogo.missao().capitulo().id().equals(c.id());
            String estado = ativa ? "em andamento" : jogo.campanha.concluido(c.id()) ? "concluída"
                    : jogo.campanha.disponivel(c) ? "disponível" : "bloqueada";
            float yy = y;
            botao(40, yy, 400, passo - 6, "", null, true, false, () -> escolhido = c);
            if (c == escolhido) {
                moldura(40, yy, 400, passo - 6, LARANJA, 2);
            }
            boolean livre = jogo.campanha.disponivel(c) || jogo.campanha.concluido(c.id());
            float meio = yy + (passo - 6) / 2 - 6;
            texto(fontes.media, c.numero() + ". " + c.titulo(), 54, meio, livre ? TEXTO : SUAVE);
            texto(fontes.pequena, estado, 428 - larguraDe(fontes.pequena, estado), meio + 2,
                    ativa ? LARANJA : estado.equals("concluída") ? AZUL : SUAVE);
            y += passo;
        }
        detalhe(470, 138, largura - 510);
    }

    private void detalhe(float x, float y, float w) {
        Historia.Capitulo c = escolhido;
        caixa(x, y, w, altura - y - 30, PAINEL);
        boolean livre = jogo.campanha.disponivel(c) || jogo.campanha.concluido(c.id());
        float yy = y + 18;
        texto(fontes.titulo, c.titulo(), x + 20, yy, TEXTO);
        yy += 36;
        String local = jogo.mapa.local(c.local()).nome;
        texto(fontes.media, c.tipo() + "  ·  " + local + "  ·  " + c.recompensa() + " créditos", x + 20, yy, LARANJA);
        yy += 26;
        texto(fontes.media, "Imprevisto: " + c.imprevisto(), x + 20, yy, SUAVE);
        yy += 36;
        yy += paragrafo(fontes.media, c.sinopse(), x + 20, yy, w - 40, TEXTO, Align.left) + 22;
        if (!livre) {
            List<String> faltam = new ArrayList<>();
            for (String id : c.requer()) {
                if (!jogo.campanha.concluido(id)) {
                    faltam.add(jogo.historia.capitulo(id).titulo());
                }
            }
            paragrafo(fontes.media, "Bloqueada. Conclua antes: " + String.join(", ", faltam) + ".", x + 20, yy,
                    w - 40, AZUL, Align.left);
            return;
        }
        for (String t : c.prologo()) {
            yy += paragrafo(fontes.media, t, x + 20, yy, w - 40, SUAVE, Align.left) + 16;
        }
        boolean achou = jogo.historia.segredos().stream()
                .anyMatch(s -> s.local().equals(c.local()) && jogo.campanha.temSegredo(s.id()));
        texto(fontes.media, achou ? "Segredo do local: encontrado" : "Há um segredo escondido neste local.",
                x + 20, yy, achou ? AZUL : AMARELO);
        float by = altura - 90;
        boolean ativa = jogo.missao() != null && jogo.missao().capitulo() == c;
        if (ativa) {
            botao(x + 20, by, 210, 44, "Retomar", null, true, true, jogo::fecharPainel);
            botao(x + 240, by, 190, 44, "Abandonar", null, true, false, jogo::abandonar);
        } else {
            botao(x + 20, by, 210, 44, jogo.campanha.concluido(c.id()) ? "Jogar de novo" : "Iniciar missão", null,
                    true, true, () -> {
                        jogo.fecharPainel();
                        if (jogo.tela() != Jogo.Tela.JOGO) {
                            return;
                        }
                        jogo.iniciarCapitulo(c);
                    });
        }
        if (jogo.campanha.emApresentacao()) {
            botao(x + w - 240, by, 220, 44, "Levar a nave até lá", null, true, false, () -> {
                jogo.fecharPainel();
                jogo.irPara("voo:" + c.local());
            });
        }
    }

    private void abaSegredos() {
        float y = 150;
        for (Historia.Segredo s : jogo.historia.segredos()) {
            boolean achou = jogo.campanha.temSegredo(s.id());
            String local = jogo.mapa.local(s.local()).nome;
            texto(fontes.media, local, 40, y, achou ? AZUL : SUAVE);
            float h = paragrafo(fontes.media, achou ? s.titulo() + ". " + s.texto()
                    : "Ainda não encontrado. A Faísca apita quando você chega perto.", 240, y, largura - 290,
                    achou ? TEXTO : SUAVE, Align.left);
            y += Math.max(30, h + 14);
        }
        texto(fontes.media, jogo.campanha.finalSecreto() ? "Todos os fragmentos reunidos: o final secreto será exibido."
                : "Junte os oito fragmentos para ver o final secreto.", 40, y + 10, AMARELO);
    }

    private void abaOficina() {
        float y = 150;
        for (Melhoria m : Melhoria.values()) {
            Historia.Melhoria dados = jogo.historia.melhorias().get(m.ordinal());
            int nivel = jogo.campanha.nivel(m);
            texto(fontes.titulo, dados.nome(), 40, y, TEXTO);
            texto(fontes.media, dados.efeito(), 40, y + 30, SUAVE);
            texto(fontes.media, "Nível " + nivel + " de " + Melhoria.NIVEL_MAXIMO, 520, y + 12, AZUL);
            if (nivel < Melhoria.NIVEL_MAXIMO) {
                int preco = Melhoria.preco(nivel);
                boolean pode = jogo.campanha.creditos() >= preco;
                botao(680, y + 4, 250, 42, "Comprar por " + preco, null, pode, pode, () -> {
                    if (jogo.campanha.comprar(m)) {
                        som.tocar("confirmation_001", 0.6f);
                    }
                });
            }
            y += 70;
        }
        texto(fontes.titulo, "Pintura da nave", 40, y + 8, TEXTO);
        texto(fontes.media, "De graça: muda a cor das faixas e o tom do casco.", 40, y + 38, SUAVE);
        botao(680, y + 12, 250, 42, "Cor: " + jogo.opcoes.nomeDaPintura(), null, true, false,
                jogo.opcoes::proximaPintura);
        texto(fontes.titulo, "Casco da nave", 40, y + 70, TEXTO);
        texto(fontes.media, "Cinco modelos. O interior e a rampa continuam os mesmos.", 40, y + 100, SUAVE);
        botao(680, y + 74, 250, 42, "Casco: " + jogo.opcoes.nomeDoCasco(), null, true, false,
                jogo.opcoes::proximoCasco);
    }

    private void cartao() {
        Jogo.Pagina p = jogo.pagina();
        if (p == null) {
            return;
        }
        float w = Math.min(760, largura - 60);
        medida.setText(fontes.texto, p.texto(), TEXTO, w - 72, Align.left, true);
        float h = Math.max(300, medida.height + 190);
        float x = (largura - w) / 2;
        float y = Math.max(20, (altura - h) / 2);
        caixa(0, 0, largura, altura, new Color(0, 0.01f, 0.03f, 0.62f));
        caixa(x, y, w, h, PAINEL_FORTE);
        caixa(x, y, w, 3, LARANJA);
        texto(fontes.media, p.acima(), x + 36, y + 30, AZUL);
        texto(fontes.grande, p.titulo(), x + 36, y + 56, TEXTO);
        paragrafo(fontes.texto, p.texto(), x + 36, y + 112, w - 72, TEXTO, Align.left);
        botao(x + w - 256, y + h - 66, 220, 44, p.botao(), "Enter", true, true, jogo::avancarPagina);
        botao(x + 36, y + h - 66, 140, 44, "Pular", null, true, false, jogo::pularPaginas);
    }

    private void escolha() {
        Historia.Escolha e = jogo.historia.escolha();
        float w = Math.min(760, largura - 60);
        float x = (largura - w) / 2;
        float y = altura * 0.2f;
        caixa(0, 0, largura, altura, new Color(0, 0.02f, 0.02f, 0.66f));
        caixa(x, y, w, 340, PAINEL_FORTE);
        caixa(x, y, w, 3, Color.valueOf("41ffa0"));
        texto(fontes.grande, e.titulo(), x + 36, y + 28, TEXTO);
        paragrafo(fontes.texto, e.texto(), x + 36, y + 84, w - 72, SUAVE, Align.left);
        float yy = y + 160;
        for (Historia.Opcao o : e.opcoes()) {
            botao(x + 36, yy, 250, 52, o.rotulo(), null, true, true, () -> jogo.escolher(o));
            paragrafo(fontes.media, o.detalhe(), x + 306, yy + 14, w - 340, TEXTO, Align.left);
            yy += 72;
        }
    }

    private void fracasso() {
        float w = 620;
        float x = (largura - w) / 2;
        float y = altura * 0.28f;
        caixa(0, 0, largura, altura, new Color(0.08f, 0, 0, 0.7f));
        caixa(x, y, w, 270, PAINEL_FORTE);
        caixa(x, y, w, 3, Color.valueOf("ff4a3a"));
        texto(fontes.grande, "Missão fracassada", x + 36, y + 30, TEXTO);
        paragrafo(fontes.texto, jogo.motivoDoFracasso(), x + 36, y + 90, w - 72, SUAVE, Align.left);
        texto(fontes.media, jogo.campanha.emApresentacao() ? "No modo apresentação os fracassos não contam."
                : "Fracassos: " + jogo.campanha.fracassos() + " de 3", x + 36, y + 140, AMARELO);
        botao(x + 36, y + 190, 260, 48, jogo.campanha.derrota() ? "Ver o desfecho" : "Tentar de novo", null, true,
                true, jogo::tentarDeNovo);
    }

    @Override
    public void dispose() {
        lote.dispose();
        branco.dispose();
    }
}
