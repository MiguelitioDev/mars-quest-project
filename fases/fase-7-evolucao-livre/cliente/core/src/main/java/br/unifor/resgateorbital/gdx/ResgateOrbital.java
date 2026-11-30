package br.unifor.resgateorbital.gdx;

import br.unifor.resgateorbital.application.PonteDoRanking;
import br.unifor.resgateorbital.infrastructure.RankingGlobalHttp;
import br.unifor.resgateorbital.infrastructure.RankingLocalJson;
import br.unifor.resgateorbital.infrastructure.SessaoDeUsuario;
import br.unifor.resgateorbital.domain.anim.Biblioteca;
import br.unifor.resgateorbital.domain.historia.Campanha;
import br.unifor.resgateorbital.domain.historia.Historia;

import br.unifor.resgateorbital.gdx.render.ModeloDoAstronauta;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.ScreenUtils;

/** Ciclo de vida do jogo na libGDX. */
public final class ResgateOrbital extends ApplicationAdapter {
    private final String pastaDasFontes;
    private final String roteiroDeTeste;
    private Fontes fontes;
    private Som som;
    private Jogo jogo;
    private Cena3D cena;
    private Interface interfaceDoJogo;
    private RoteiroDeTeste teste;
    private String medidor = "";
    private float janela;
    private int quadros;

    /**
     * @param pastaDasFontes pasta com as fontes geradas, ou nulo
     * @param roteiroDeTeste arquivo com um roteiro automatico, ou nulo para jogar
     */
    public ResgateOrbital(String pastaDasFontes, String roteiroDeTeste) {
        this.pastaDasFontes = pastaDasFontes;
        this.roteiroDeTeste = roteiroDeTeste;
    }

    private boolean toque;
    /** Troca entre tela cheia e janela; so o computador sabe fazer isso. */
    private Runnable alternarTelaCheia = () -> { };
    /** Com F10 o cursor fica sempre visivel, para apresentar ou compartilhar a tela. */
    private boolean mouseLivre;
    private int quadrosDesenhados;
    private ControlesDeToque controles;

    /** Usado pelo celular: liga a alavanca, os botoes na tela e a escala maior. */
    public ResgateOrbital comToque() {
        toque = true;
        return this;
    }

    /** Usado pelo computador: o que a tecla F11 faz. */
    public ResgateOrbital comTelaCheia(Runnable alternar) {
        alternarTelaCheia = alternar;
        return this;
    }

    @Override
    public void create() {
        Historia historia = LeitorDeHistoria.ler(Gdx.files.internal("historia.json"));
        // O roteiro de teste usa um salvamento separado, para nao mexer na campanha do jogador.
        String preferencias = roteiroDeTeste == null ? "resgate-orbital" : "resgate-orbital-teste";
        Campanha campanha = new Campanha(historia, new ProgressoEmPreferencias(preferencias));
        if (roteiroDeTeste != null) {
            // Cada teste comeca com os graficos e o traje de fabrica.
            Preferences antigas = Gdx.app.getPreferences(preferencias + "-opcoes");
            antigas.clear();
            antigas.flush();
        }
        fontes = new Fontes(pastaDasFontes);
        som = new Som();
        som.ligado = roteiroDeTeste == null;
        ModeloDoAstronauta astronauta = ModeloDoAstronauta.ler(Gdx.files.internal("personagem/astronauta.bin"));
        jogo = new Jogo(historia, campanha, som, astronauta.esqueleto, lerMovimentos(),
                new Opcoes(preferencias + "-opcoes"));
        jogo.ranking = new PonteDoRanking(new RankingLocalJson(
                Gdx.files.external(".resgate-orbital/" + preferencias + "-ranking.json").file()));
        // Cada endereco ganha uma sessao propria: o token de um servidor nunca vai para outro.
        jogo.conta = new TelaEntrada(System.getProperty("resgate.servidor", "http://localhost:8080"),
                endereco -> new RankingGlobalHttp(endereco, new SessaoDeUsuario(), 4000), Gdx.app::postRunnable);
        jogo.global = new TelaRankingGlobal(Gdx.app::postRunnable);
        jogo.vista.largura = Gdx.graphics.getWidth();
        jogo.vista.altura = Gdx.graphics.getHeight();
        cena = new Cena3D(jogo, astronauta);
        cena.redimensionar(Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        cena.prepararJogo();
        interfaceDoJogo = new Interface(jogo, fontes, som, () -> Gdx.app.exit());
        if (toque) {
            jogo.entrada.semMira = true;
            controles = new ControlesDeToque(jogo.entrada, () -> jogo.tela() == Jogo.Tela.JOGO);
            controles.redimensionar(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            interfaceDoJogo.usarToque(controles);
            Gdx.input.setInputProcessor(controles);
        } else {
            Gdx.input.setInputProcessor(jogo.entrada);
        }
        if (roteiroDeTeste != null) {
            teste = new RoteiroDeTeste(Gdx.files.absolute(roteiroDeTeste), jogo, cena, this);
        }
    }

    @Override
    public void resize(int largura, int altura) {
        if (largura > 0 && altura > 0 && controles != null) {
            controles.redimensionar(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        }
        if (largura > 0 && altura > 0 && cena != null) {
            cena.redimensionar(Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        }
    }

    @Override
    public void render() {
        if (Gdx.graphics.getWidth() == 0 || Gdx.graphics.getHeight() == 0) {
            return;
        }
        if (teste != null) {
            teste.rodar();
            return;
        }
        if (!toque) {
            teclasDaJanela();
        }
        if (quadrosDesenhados < 60 && ++quadrosDesenhados == 60) {
            // Usado pelo teste automatico do APK: prova que o jogo abriu e esta desenhando.
            Gdx.app.log("RESGATE", "jogo desenhando");
        }
        float real = Gdx.graphics.getDeltaTime();
        // Um engasgo nunca faz o jogo dar um salto.
        float dt = Math.min(0.05f, Math.max(0.001f, real));
        interfaceDoJogo.cliques(jogo.entrada.cliques());
        quadro(dt);
        janela += real;
        quadros++;
        if (janela > 0.6f) {
            medidor = Math.round(quadros / janela) + " qps  ·  " + cena.desenhista.triangulos / 1000
                    + " mil triângulos  ·  " + cena.desenhista.chamadas + " chamadas";
            janela = 0;
            quadros = 0;
        }
    }

    /** F11 alterna a tela cheia; F10 solta o mouse; sem isso ele fica preso enquanto serve de camera. */
    private void teclasDaJanela() {
        if (Gdx.input.isKeyJustPressed(Keys.F11)) {
            alternarTelaCheia.run();
        }
        if (Gdx.input.isKeyJustPressed(Keys.F10)) {
            mouseLivre = !mouseLivre;
            jogo.avisar(mouseLivre ? "Mouse livre: arraste para olhar, R atira (F10 volta)"
                    : "Mouse preso: mova para olhar (F10 solta)", 4);
        }
        boolean prender = jogo.mouseEhCamera() && !mouseLivre && !Gdx.input.isKeyPressed(Keys.ALT_LEFT);
        if (prender != Gdx.input.isCursorCatched()) {
            Gdx.input.setCursorCatched(prender);
        }
        jogo.entrada.capturar(prender);
    }

    /** Desenha, procura o botao pelo rotulo e clica nele como o mouse faria. */
    boolean clicar(String rotulo) {
        desenhar(1 / 60f);
        int[] c = interfaceDoJogo.centroDe(rotulo);
        if (c == null) {
            return false;
        }
        jogo.entrada.touchDown(c[0], c[1], 0, 0);
        jogo.entrada.touchUp(c[0], c[1], 0, 0);
        interfaceDoJogo.cliques(jogo.entrada.cliques());
        return true;
    }

    int conferirSons() {
        return som.conferir();
    }

    /** Um quadro completo: regras, desenho do mundo, interface e som. */
    void quadro(float dt) {
        jogo.atualizar(dt);
        cena.atualizar(dt);
        desenhar(dt);
        tocar(dt);
    }

    void desenhar(float dt) {
        ScreenUtils.clear(0, 0, 0, 1, true);
        cena.desenhar(dt);
        interfaceDoJogo.desenhar(medidor);
    }

    private void tocar(float dt) {
        boolean fora = jogo.modo() == Jogo.Modo.FORA;
        double altitude = jogo.vista.posicao.tamanho() - br.unifor.resgateorbital.domain.mundo.Relevo.RAIO;
        String clima = jogo.ambiente.po > 0.4 ? "tempestade" : altitude > 700 ? "espaco" : "marte";
        float motor = jogo.tela() != Jogo.Tela.JOGO || fora ? 0
                : jogo.modo() == Jogo.Modo.DENTRO ? 0.14f
                        : jogo.nave.modo() == br.unifor.resgateorbital.domain.jogo.Nave.Modo.POUSADA ? 0.05f
                                : 0.2f + (float) Math.min(0.4, jogo.nave.velocidade() / 500);
        float tom = 0.8f + (float) Math.min(1.2, jogo.nave.velocidade() / 320);
        if (jogo.modo() == Jogo.Modo.CARRO && jogo.tela() == Jogo.Tela.JOGO) {
            float v = (float) Math.abs(jogo.carro.velocidade());
            motor = 0.08f + Math.min(0.32f, v / 70);
            tom = 0.55f + v / 55;
        }
        float vento = (float) (jogo.ambiente.po * (jogo.modo() == Jogo.Modo.DENTRO ? 0.2 : 0.7));
        som.atualizar(dt, clima, motor, tom, vento);
        som.jato(jogo.tela() == Jogo.Tela.JOGO && jogo.jogadorVisivel() && jogo.jogador.jatoLigado,
                jogo.mapa.corpoDe(jogo.jogador.posicao) == jogo.mapa.marte());
    }

    private static Biblioteca lerMovimentos() {
        try (java.io.InputStream entrada = Gdx.files.internal("personagem/clipes.bin").read()) {
            return Biblioteca.ler(entrada);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /** Chamado ao minimizar ou quando a janela perde o foco: nenhuma tecla fica presa e o som para. */
    public void perderFoco() {
        if (jogo == null) {
            return;
        }
        jogo.entrada.soltarTudo();
        if (jogo.tela() == Jogo.Tela.JOGO) {
            jogo.abrir(Jogo.Tela.PAUSA);
        }
        som.calar();
    }

    @Override
    public void pause() {
        if (teste == null) {
            perderFoco();
        }
    }

    @Override
    public void dispose() {
        interfaceDoJogo.dispose();
        cena.dispose();
        fontes.dispose();
        som.dispose();
    }
}
