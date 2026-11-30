package br.unifor.resgateorbital.gdx;

import br.unifor.resgateorbital.application.EntradaRanking;
import br.unifor.resgateorbital.application.PonteDoRanking;
import br.unifor.resgateorbital.domain.anim.Animador;
import br.unifor.resgateorbital.domain.anim.Biblioteca;
import br.unifor.resgateorbital.domain.anim.Esqueleto;
import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Mat;
import br.unifor.resgateorbital.domain.geo.Sorte;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.historia.Campanha;
import br.unifor.resgateorbital.domain.historia.Historia;
import br.unifor.resgateorbital.domain.historia.Missao;
import br.unifor.resgateorbital.domain.jogo.Andarilho;
import br.unifor.resgateorbital.domain.jogo.Caminhada;
import br.unifor.resgateorbital.domain.jogo.Equipe;
import br.unifor.resgateorbital.domain.jogo.Melhoria;
import br.unifor.resgateorbital.domain.jogo.Alvo;
import br.unifor.resgateorbital.domain.jogo.Arsenal;
import br.unifor.resgateorbital.domain.jogo.Chefao;
import br.unifor.resgateorbital.domain.jogo.Clima;
import br.unifor.resgateorbital.domain.jogo.Fenomenos;
import br.unifor.resgateorbital.domain.jogo.Nave;
import br.unifor.resgateorbital.domain.jogo.PilotoAutomatico;
import br.unifor.resgateorbital.domain.jogo.Recursos;
import br.unifor.resgateorbital.domain.jogo.Sala;
import br.unifor.resgateorbital.domain.jogo.Servico;
import br.unifor.resgateorbital.domain.jogo.Tripulante;
import br.unifor.resgateorbital.domain.jogo.Veiculo;
import br.unifor.resgateorbital.domain.jogo.Zelador;
import br.unifor.resgateorbital.domain.mundo.Abrigo;
import br.unifor.resgateorbital.domain.mundo.Corpo;
import br.unifor.resgateorbital.domain.mundo.Local;
import br.unifor.resgateorbital.domain.mundo.Mapa;
import br.unifor.resgateorbital.domain.mundo.PontoDaOficina;
import br.unifor.resgateorbital.domain.mundo.Relevo;
import br.unifor.resgateorbital.gdx.render.Ambiente;
import br.unifor.resgateorbital.gdx.render.Vista;

import com.badlogic.gdx.Input.Keys;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleConsumer;
import java.util.stream.Collectors;

/** Junta as regras: quem controla o que, as missoes, os perigos e a camera. */
public final class Jogo {
    /** Onde o jogador esta. CENA e uma passagem automatica (descer ou embarcar). */
    public enum Modo { PILOTO, DENTRO, FORA, CARRO, CENA }

    /** Painel aberto. Fora de JOGO o mundo fica parado. */
    public enum Tela { INICIO, JOGO, PAUSA, DIARIO, CARTOES, ESCOLHA, FRACASSO, RANKING, CONTA, GLOBAL, ANIMACAO }

    /** Conta e ranking do servidor; nulos quando o jogo roda sem rede. */
    TelaEntrada conta;
    TelaRankingGlobal global;

    /** Ranking local do contrato; nulo quando o jogo roda sem armazenamento. */
    PonteDoRanking ranking;

    private List<EntradaRanking> topDoRanking = List.of();
    private double inicioDoCapitulo;

    List<EntradaRanking> topDoRanking() {
        return topDoRanking;
    }

    /** Botao de acao disponivel agora. */
    public static final class Acao {
        public final String id;
        public final String texto;
        public final String tecla;
        public final boolean ativo;
        public final boolean destaque;
        public final String motivo;

        private Acao(String id, String texto, String tecla, boolean ativo, boolean destaque, String motivo) {
            this.id = id;
            this.texto = texto;
            this.tecla = tecla;
            this.ativo = ativo;
            this.destaque = destaque;
            this.motivo = motivo;
        }
    }

    /** Marcador desenhado sobre o mundo. */
    public static final class Marca {
        public final String nome;
        public final Vetor3 posicao;
        public final boolean alvo;

        private Marca(String nome, Vetor3 posicao, boolean alvo) {
            this.nome = nome;
            this.posicao = posicao;
            this.alvo = alvo;
        }
    }

    /** Pedra caindo (no chao) ou cruzando o caminho (no espaco). */
    public static final class Meteoro {
        public final Vetor3 posicao = new Vetor3();
        public final Vetor3 velocidade = new Vetor3();
        public final Vetor3 alvo = new Vetor3();
        public double tempo;
        public double tamanho;
        public boolean noChao;
    }

    /** Fala em andamento, letra a letra. */
    public static final class Dialogo {
        public final String quem;
        public final String frase;
        public int letras;
        private double relogio;
        private double espera;

        private Dialogo(Historia.Fala f) {
            quem = f.quem();
            frase = f.frase();
        }
    }

    /** Pagina de texto em tela cheia. */
    public record Pagina(String acima, String titulo, String texto, String botao) {
    }

    private record Quadro(double duracao, DoubleConsumer fazer, Runnable comecar) {
    }

    public final Historia historia;
    public final Campanha campanha;
    public final Mapa mapa = new Mapa();
    public final Nave nave = new Nave(mapa);
    public final Caminhada caminhada = new Caminhada(mapa, nave);
    public final Equipe equipe = new Equipe(caminhada);
    public final Sala sala = new Sala();
    public final Andarilho jogador = new Andarilho();
    public final Recursos recursos;
    public final Vista vista = new Vista();
    public final Ambiente ambiente;
    public final Entrada entrada = new Entrada();
    private final Som som;
    private final PilotoAutomatico piloto = new PilotoAutomatico(mapa, nave);
    private final Sorte sorte = new Sorte(99);

    private Modo modo = Modo.PILOTO;
    private Tela tela = Tela.INICIO;
    private Tela telaAnterior = Tela.JOGO;
    private Missao missao;
    public double relogio;
    private boolean auto;
    private String destinoAuto;

    public final List<Zelador> zeladores = new ArrayList<>();
    public final List<Interativo> interativos = new ArrayList<>();
    public final List<Meteoro> meteoros = new ArrayList<>();
    public final Opcoes opcoes;
    private final Vetor3 rumoAnterior = new Vetor3(1, 0, 0);
    /** O carro de Marte; fica onde foi deixado. */
    public final Veiculo carro;
    /* Camera do carro: giro em volta dele e altura, mexidos pelo mouse. */
    private double carroYaw;
    private double carroAlto = 0.25;
    private final Vetor3 olhoDoCarro = new Vetor3();
    /** Segundos que ainda duram o efeito da capsula medica. */
    public double descanso;
    /** Aba do diario pedida por um movel ou terminal; a interface consome. */
    String abaPedida;
    /** Segredo que a antena marcou no visor, e por quanto tempo. */
    private String sinal;
    private double tempoDoSinal;
    /** Onde fica cada terminal: local, servico, leste e norte. */
    private static final Object[][] TERMINAIS = {
            {"ares", Servico.ANTENA, -31, -4}, {"ares", Servico.OXIGENIO, 28, -4},
            {"ares", Servico.ENERGIA, 23, 6}, {"hellas", Servico.ANTENA, 27, -11},
            {"hellas", Servico.OXIGENIO, 19, 0}, {"hellas", Servico.ENERGIA, 11, 7},
            {"marineris", Servico.OXIGENIO, 14, -11}, {"olimpo", Servico.ANTENA, 19, 29},
            {"polo", Servico.ENERGIA, 17, -19}, {"fobos", Servico.OXIGENIO, 25, 7},
            {"deimos", Servico.ANTENA, -27, 8}, {"estacao", Servico.ENERGIA, 29, 21}};
    /** A oficina so existe nas pistas e dentro da nave pousada. */
    private static final String[] LOCAIS_COM_OFICINA = {"ares", "hellas", "marineris", "olimpo", "polo", "fobos",
            "deimos", "estacao"};
    private boolean oficinaLiberada;

    /** Verdadeiro quando o diario foi aberto por um terminal ou pela bancada da nave. */
    boolean oficinaLiberada() {
        return oficinaLiberada;
    }
    public final Animador poseJogador;
    private final Esqueleto esqueleto;
    private final Biblioteca movimentos;
    private final Map<Andarilho, Animador> poses = new HashMap<>();
    private final Animador.Movimento movimento = new Animador.Movimento();
    public final List<Vetor3> pegadas = new ArrayList<>();
    public final List<Giro> girosDasPegadas = new ArrayList<>();
    public final Vetor3 faisca = new Vetor3();
    public final Giro giroDaFaisca = new Giro();
    private boolean faiscaApitou;
    private final java.util.Set<String> armariosAbertos = new java.util.HashSet<>();
    /** Como o robo esta agora, para o desenho. */
    public final br.unifor.resgateorbital.gdx.render.Bonecos.Humor humorDaFaisca =
            new br.unifor.resgateorbital.gdx.render.Bonecos.Humor();

    private final Deque<Historia.Fala> falas = new ArrayDeque<>();
    private Dialogo dialogo;
    private String faixa = "";
    private double faixaTempo;
    private final Deque<Pagina> paginas = new ArrayDeque<>();
    private Runnable depoisDasPaginas = () -> { };
    private String motivoDoFracasso = "";

    private Interativo interagindo;
    private String interacaoNave;
    private double progressoInteracao;
    private double recargaDoPulso;
    /** Anel do pulso se espalhando, de 0 a 1; negativo quando nao ha. */
    public double anelDoPulso = -1;
    public final Arsenal arsenal = new Arsenal();
    public final Clima clima = new Clima(41);
    public final Fenomenos fenomenos = new Fenomenos(97);
    /** O chefao de Olympus Mons; nulo enquanto o astronauta nao chega perto. */
    public Chefao chefao;
    private boolean chefaoDerrotado;
    private boolean chefaoAvisou;
    /** O ultimo disparo e por quanto tempo o feixe ainda aparece. */
    public Arsenal.Disparo disparo;
    public double brilhoDoDisparo;
    public final Vetor3 origemDoDisparo = new Vetor3();
    public final Vetor3 centroDoPulso = new Vetor3();
    public double tremor;
    public double dano;
    private double relogioDoPerigo;
    private double semSinal;
    private boolean noite;
    private double mistNoite;
    private boolean naAtmosfera;
    private boolean marcosIniciados;

    // Camera.
    private double orbitaYaw = 2.5;
    private double orbitaAlto = 0.2;
    private double dentroYaw;
    private double dentroAlto = 0.2;
    private double foraAlto = 0.24;
    private final Vetor3 frenteDaCamera = new Vetor3(0, 0, -1);
    private final Giro giroDaCameraDaNave = new Giro();
    private boolean estreito;

    // Cenas automaticas.
    private final Deque<Quadro> roteiro = new ArrayDeque<>();
    private Quadro quadroAtual;
    private double quadroT;
    private double quadroDt;
    private Modo depoisDaCena = Modo.FORA;
    private boolean cenaPorDentro = true;

    public Jogo(Historia historia, Campanha campanha, Som som, Esqueleto esqueleto, Biblioteca movimentos,
            Opcoes opcoes) {
        this.movimentos = movimentos;
        this.opcoes = opcoes;
        carro = new Veiculo(mapa, nave);
        caminhada.incluir(carro);
        this.esqueleto = esqueleto;
        poseJogador = new Animador(esqueleto, 0, movimentos);
        this.historia = historia;
        this.campanha = campanha;
        this.som = som;
        this.recursos = new Recursos(campanha::nivel);
        this.ambiente = new Ambiente(mapa.relevo().direcaoDaTempestade());
    }

    /** Chamado depois que o cenario registrou as rochas no espaco. */
    public void iniciar(List<Mapa.Rocha> rochas, Vetor3 inicio, Vetor3 olhar) {
        nave.rochas.addAll(rochas);
        nave.posicionar(inicio, olhar);
        giroDaCameraDaNave.set(nave.giro);
        inicioDaRota.set(inicio);
        olharDaRota.set(olhar);
        criarFixos();
        estacionarCarro();
        atualizarCamera(1);
    }

    private void estacionarCarro() {
        Local ares = mapa.local("ares");
        carro.estacionar(ares.ponto(-15, -6, 0), ares.norte);
    }

    private final Vetor3 inicioDaRota = new Vetor3();
    private final Vetor3 olharDaRota = new Vetor3();

    /** Geradores e segredos existem sempre, com ou sem missao. */
    private void criarFixos() {
        interativos.clear();
        for (Historia.Posicao g : historia.geradores()) {
            adicionar(g.id(), "gerador", "Coletar combustível", g.local(), g.leste(), g.norte(), null);
        }
        for (Historia.Segredo s : historia.segredos()) {
            if (!campanha.temSegredo(s.id())) {
                adicionar(s.id(), "segredo", "Examinar", s.local(), s.leste(), s.norte(), s);
            }
        }
        for (Abrigo a : mapa.abrigos()) {
            for (Abrigo.Ponto p : Abrigo.Ponto.values()) {
                interativos.add(new Interativo("ab_" + a.id + "_" + p.name(), "abrigo:" + p.name(),
                        rotuloDoAbrigo(p), a.ponto(p), a.giro, null));
            }
        }
        for (Object[] t : TERMINAIS) {
            Servico s = (Servico) t[1];
            adicionar("srv_" + t[0] + "_" + s.name(), "servico:" + s.name(), s.rotulo, (String) t[0],
                    (Integer) t[2], (Integer) t[3], null);
        }
        for (String id : LOCAIS_COM_OFICINA) {
            Local l = mapa.local(id);
            Vetor3 p = PontoDaOficina.em(mapa, l);
            Vetor3 paraAPista = l.pista().posicao.copia().subtrair(p);
            interativos.add(new Interativo("srv_" + id + "_OFICINA", "servico:" + Servico.OFICINA.name(),
                    Servico.OFICINA.rotulo, p, l.orientacao(p, Math.atan2(-paraAPista.ponto(l.leste),
                            paraAPista.ponto(l.norte))), null));
        }
    }

    private static String rotuloDoAbrigo(Abrigo.Ponto p) {
        return switch (p) {
            case OXIGENIO -> "Encher o ar do traje";
            case BANCADA -> "Ajustar o casco";
            case ARMARIO -> "Abrir o armário";
        };
    }

    /** O abrigo em que o objeto esta guardado, ou nulo se ele fica ao ar livre. */
    public Abrigo abrigoDo(Interativo i) {
        return mapa.abrigoEm(i.posicao.copia().somar(mapa.marte().cima(i.posicao, new Vetor3()), 0.5));
    }

    /** O abrigo em que o astronauta esta, ou nulo. */
    public Abrigo abrigoDoJogador() {
        if (modo != Modo.FORA || tela == Tela.ANIMACAO) {
            return null;
        }
        return mapa.abrigoEm(jogador.posicao.copia().somar(jogador.cima, 0.5));
    }

    private void usarNoAbrigo(Interativo i) {
        switch (i.tipo) {
            case "abrigo:OXIGENIO" -> {
                recursos.encherOxigenio();
                recursos.recarregar();
                avisar("Ar e bateria do traje cheios", 2.4);
            }
            case "abrigo:BANCADA" -> {
                recursos.consertarCasco();
                avisar("Peças ajustadas: casco da nave inteiro", 2.8);
            }
            default -> {
                // Cada armario guarda suprimentos uma vez so, mesmo que a missao recomece.
                armariosAbertos.add(i.id);
                campanha.creditar(15);
                avisar("Suprimentos no armário: +15 créditos", 2.8);
            }
        }
    }

    private void adicionar(String id, String tipo, String rotulo, String localId, double leste, double norte,
            Historia.Segredo segredo) {
        Local l = mapa.local(localId);
        Vetor3 p = l.ponto(leste, norte, 0);
        interativos.add(new Interativo(id, tipo, rotulo, p, l.orientacao(p, Math.atan2(leste, norte)), segredo));
    }

    // ------------------------------------------------------------ consultas para a tela
    public Modo modo() {
        return modo;
    }

    public Tela tela() {
        return tela;
    }

    public Missao missao() {
        return missao;
    }

    public Dialogo dialogo() {
        return dialogo;
    }

    public String faixa() {
        return faixaTempo > 0 ? faixa : "";
    }

    public Pagina pagina() {
        return paginas.peek();
    }

    public String motivoDoFracasso() {
        return motivoDoFracasso;
    }

    public boolean pilotoAutomatico() {
        return auto;
    }

    public boolean noite() {
        return noite;
    }

    public boolean mostrandoInterior() {
        return tela != Tela.ANIMACAO && (modo == Modo.DENTRO || modo == Modo.CENA && cenaPorDentro);
    }

    /** Onde esta quem o jogador controla: o astronauta, a pe ou no carro, ou a nave. */
    public Vetor3 centroDaAcao() {
        if (tela == Tela.ANIMACAO && animacao.plano().cenario == Animacao.Cenario.BASE) {
            return focoDaCena;
        }
        return jogadorVisivel() || modo == Modo.CARRO ? jogador.posicao : nave.posicao;
    }

    public boolean jogadorVisivel() {
        return tela != Tela.ANIMACAO && (modo == Modo.FORA || modo == Modo.CENA && !cenaPorDentro);
    }

    public boolean temFaisca() {
        return campanha.concluido("c1") || campanha.emApresentacao()
                || missao != null && missao.capitulo().id().equals("c1") && missao.usado("faisca");
    }

    public double progressoDaInteracao() {
        return interagindo != null || interacaoNave != null ? progressoInteracao : -1;
    }

    public double cargaDoPulso() {
        return 1 - recargaDoPulso / 2.5;
    }

    public boolean semSinal() {
        return semSinal > 0 || missao != null && "sensores".equals(missao.perigo());
    }

    public String nomeDoLugar() {
        if (modo == Modo.DENTRO) {
            return "Dentro da Jangada";
        }
        Vetor3 p = modo == Modo.FORA || modo == Modo.CARRO ? jogador.posicao : nave.posicao;
        Corpo corpo = mapa.corpoDe(p);
        if (corpo != mapa.marte()) {
            return corpo.nome();
        }
        double alt = p.tamanho() - Relevo.RAIO;
        if (alt > 900) {
            return "Espaço de Marte";
        }
        for (Local l : mapa.locais()) {
            if (l.corpo == corpo && l.origem.distancia(p) < 280) {
                return l.nome;
            }
        }
        return alt > 320 ? "Alta atmosfera de Marte" : "Superfície de Marte";
    }

    // ------------------------------------------------------------ mensagens
    public void avisar(String texto, double segundos) {
        faixa = texto;
        faixaTempo = segundos;
    }

    private void falar(List<Historia.Fala> lista, boolean substituir) {
        if (substituir) {
            falas.clear();
            dialogo = null;
        }
        falas.addAll(lista);
    }

    private void falar(String quem, String frase) {
        falar(List.of(new Historia.Fala(quem, frase)), false);
    }

    public void avancarDialogo() {
        if (dialogo == null) {
            return;
        }
        if (dialogo.letras < dialogo.frase.length()) {
            dialogo.letras = dialogo.frase.length();
        } else {
            dialogo = null;
        }
    }

    private void atualizarDialogo(double dt) {
        faixaTempo = Math.max(0, faixaTempo - dt);
        if (dialogo == null) {
            Historia.Fala f = falas.poll();
            if (f == null) {
                return;
            }
            dialogo = new Dialogo(f);
        }
        if (dialogo.letras < dialogo.frase.length()) {
            dialogo.relogio += dt;
            while (dialogo.relogio > 0.026 && dialogo.letras < dialogo.frase.length()) {
                dialogo.relogio -= 0.026;
                dialogo.letras++;
                if (dialogo.letras % 3 == 1) {
                    Historia.Personagem p = historia.personagens().get(dialogo.quem);
                    som.tocar("tick_001", 0.18f, p == null ? 1 : (float) p.tom());
                }
            }
        } else {
            dialogo.espera += dt;
            if (dialogo.espera > 2.5 + dialogo.frase.length() * 0.03) {
                dialogo = null;
            }
        }
    }

    // ------------------------------------------------------------ telas
    private void mostrar(List<Pagina> lista, Runnable depois) {
        paginas.clear();
        paginas.addAll(lista);
        depoisDasPaginas = depois;
        tela = Tela.CARTOES;
        entrada.soltarTudo();
    }

    public void avancarPagina() {
        if (tela != Tela.CARTOES) {
            return;
        }
        som.tocar("select_001", 0.5f);
        paginas.poll();
        if (paginas.isEmpty()) {
            tela = Tela.JOGO;
            Runnable depois = depoisDasPaginas;
            depoisDasPaginas = () -> { };
            depois.run();
        }
    }

    /** Pula todas as paginas restantes. */
    public void pularPaginas() {
        while (tela == Tela.CARTOES) {
            avancarPagina();
        }
    }

    public void abrir(Tela nova) {
        if (painel(nova)) {
            if (tela == Tela.JOGO || tela == Tela.INICIO) {
                telaAnterior = tela;
            }
        }
        if (nova == Tela.RANKING && ranking != null) {
            topDoRanking = ranking.top(10);
        }
        tela = nova;
        oficinaLiberada = false;
        entrada.soltarTudo();
        som.tocar("select_001", 0.4f);
        if (nova == Tela.GLOBAL && global != null) {
            global.atualizar(conta::conexao);
        }
    }

    private static boolean painel(Tela t) {
        return t == Tela.DIARIO || t == Tela.PAUSA || t == Tela.RANKING || t == Tela.CONTA || t == Tela.GLOBAL;
    }

    public void fecharPainel() {
        if (painel(tela)) {
            tela = telaAnterior;
            entrada.soltarTudo();
        }
    }

    public void novaCampanha() {
        armariosAbertos.clear();
        campanha.novaCampanha();
        reiniciarMundo();
        // A abertura animada so passa aqui: quem continua a campanha ja viu.
        tocarAnimacao(CenasDaHistoria.abertura(historia), () -> {
            reiniciarMundo();
            tela = Tela.JOGO;
            iniciarCapitulo(historia.capitulo("c1"));
        });
    }

    public void continuarCampanha() {
        campanha.continuar();
        reiniciarMundo();
        if (campanha.derrota()) {
            encerrarPrograma();
            return;
        }
        tela = Tela.JOGO;
        Historia.Capitulo proximo = campanha.proximo();
        if (proximo != null) {
            abrir(Tela.DIARIO);
            telaAnterior = Tela.JOGO;
        } else {
            avisar("Campanha concluída. Explore à vontade.", 4);
        }
    }

    public void apresentacao() {
        campanha.modoApresentacao();
        reiniciarMundo();
        tela = Tela.JOGO;
        abrir(Tela.DIARIO);
        telaAnterior = Tela.JOGO;
        avisar("Modo apresentação: todos os capítulos liberados", 4);
    }

    public void explorarLivre() {
        campanha.modoApresentacao();
        reiniciarMundo();
        tela = Tela.JOGO;
        falar("Professor", "Céu livre. Abra o diário com M quando quiser uma missão.");
    }

    private void reiniciarMundo() {
        missao = null;
        equipe.limpar();
        zeladores.clear();
        meteoros.clear();
        reiniciarCombate();
        poses.clear();
        pegadas.clear();
        girosDasPegadas.clear();
        falas.clear();
        dialogo = null;
        sinal = null;
        descanso = 0;
        estacionarCarro();
        recursos.recuperar();
        ambiente.forcada = false;
        ambiente.po = 0;
        voltarAoAssento();
        nave.posicionar(inicioDaRota, olharDaRota);
        giroDaCameraDaNave.set(nave.giro);
        marcosIniciados = false;
        criarFixos();
        atualizarCamera(1);
    }

    private void voltarAoAssento() {
        roteiro.clear();
        quadroAtual = null;
        auto = false;
        interagindo = null;
        interacaoNave = null;
        modo = Modo.PILOTO;
        sala.ocupados.clear();
        entrada.centralizarMira();
    }

    // ------------------------------------------------------------ missoes
    public void iniciarCapitulo(Historia.Capitulo c) {
        if (!campanha.disponivel(c)) {
            return;
        }
        if (modo != Modo.PILOTO) {
            voltarAoAssento();
            nave.rampa = 0;
            nave.porta = 0;
        }
        List<Pagina> lista = new ArrayList<>();
        String acima = "Capítulo " + c.numero() + " · " + c.tipo() + " · " + historia.atos().get(c.ato());
        for (int i = 0; i < c.prologo().size(); i++) {
            lista.add(new Pagina(acima, c.titulo(), c.prologo().get(i),
                    i == c.prologo().size() - 1 ? "Começar" : "Continuar"));
        }
        prepararCapitulo(c);
        mostrar(lista, () -> {
            missao = new Missao(c);
            relogioDoPerigo = 0;
            semSinal = 0;
            aoEntrarNoPasso();
            avisar("Capítulo " + c.numero() + ": " + c.titulo(), 4);
        });
    }

    /** Larga a missao atual sem contar como fracasso. */
    public void abandonar() {
        if (missao == null) {
            return;
        }
        missao = null;
        equipe.membros().removeIf(t -> t.estado != Tripulante.Estado.EMBARCADO);
        zeladores.clear();
        meteoros.clear();
        ambiente.forcada = false;
        semSinal = 0;
        criarFixos();
        avisar("Missão abandonada", 2.4);
    }

    private void prepararCapitulo(Historia.Capitulo c) {
        inicioDoCapitulo = relogio;
        reiniciarCombate();
        missao = null;
        auto = false;
        equipe.limpar();
        sala.ocupados.clear();
        zeladores.clear();
        meteoros.clear();
        poses.clear();
        falas.clear();
        dialogo = null;
        ambiente.forcada = false;
        criarFixos();
        for (Historia.Npc n : c.npcs()) {
            Tripulante t = new Tripulante(n.id(), n.nome(), n.cor(), n.ferido());
            Local l = mapa.local(n.local());
            t.posicao.set(l.ponto(n.leste(), n.norte(), 0));
            t.rumo.set(l.origem).subtrair(t.posicao);
            caminhada.orientar(t, 0, null);
            equipe.adicionar(t);
        }
        for (Historia.Robo r : c.zeladores()) {
            Local l = mapa.local(r.local());
            Zelador z = new Zelador(l.ponto(r.leste(), r.norte(), 0), r.guarda());
            z.acordado = r.desperta() == 0;
            caminhada.orientar(z, 0, l.origem.copia().subtrair(z.posicao));
            zeladores.add(z);
        }
        for (Historia.Objeto o : c.objetos()) {
            if (o.tipo().startsWith("abrigo:")) {
                // Guardado no armario do abrigo daquele local, no lugar do armario comum.
                Abrigo a = mapa.abrigo(o.local());
                interativos.removeIf(i -> i.id.equals("ab_" + a.id + "_ARMARIO"));
                interativos.add(new Interativo(o.id(), o.tipo(), o.rotulo(), a.ponto(Abrigo.Ponto.ARMARIO), a.giro,
                        null));
            } else {
                adicionar(o.id(), o.tipo(), o.rotulo(), o.local(), o.leste(), o.norte(), null);
            }
        }
    }

    private void aoEntrarNoPasso() {
        Historia.Passo p = missao.passo();
        falar(p.falas(), false);
        if (p.desperta()) {
            zeladores.forEach(z -> z.acordado = true);
            som.tocar("computerNoise_000", 0.7f, 0.6f);
        }
        if ("sinal".equals(p.perigo())) {
            semSinal = 25;
            avisar("Sinal perdido", 3);
        } else if ("vazamento".equals(p.perigo())) {
            avisar("Vazamento de combustível", 3);
            som.tocar("impactMetal_light_002", 0.8f);
        } else if ("sensores".equals(p.perigo())) {
            avisar("Poeira nos sensores", 3);
        } else if ("deslizamento".equals(p.perigo())) {
            avisar("A encosta está se mexendo", 3);
        } else if ("rochas".equals(p.perigo())) {
            avisar("Queda de rochas: fuja das sombras", 3);
        } else if ("frio".equals(p.perigo())) {
            avisar("Frio extremo", 3);
        } else if ("motor".equals(p.perigo())) {
            avisar("Motor congelado", 3);
        }
        if (p.tipo() == Historia.TipoPasso.ESCOLHA) {
            tela = Tela.ESCOLHA;
            entrada.soltarTudo();
        }
    }

    public void escolher(Historia.Opcao o) {
        if (tela != Tela.ESCOLHA || missao == null) {
            return;
        }
        campanha.escolher(o.id());
        missao.escolher();
        for (Zelador z : zeladores) {
            if (o.id().equals("plantar")) {
                z.aliado = true;
                z.desligado = 0;
            } else {
                z.desligado = 100000;
            }
        }
        falar(o.falas(), true);
        som.tocar("confirmation_001", 0.8f);
        tela = Tela.JOGO;
    }

    private final Missao.Mundo mundoDaMissao = new Missao.Mundo() {
        @Override
        public boolean chefaoDerrotado() {
            return chefaoDerrotado;
        }

        @Override
        public boolean pousadaEm(String local) {
            return nave.modo() == Nave.Modo.POUSADA && local.equals(nave.local());
        }

        @Override
        public boolean ancorada() {
            return nave.ancorada();
        }

        @Override
        public boolean aPe() {
            return modo == Modo.FORA;
        }

        @Override
        public boolean encontrado(String npc) {
            Tripulante t = equipe.buscar(npc);
            return t == null || t.estado != Tripulante.Estado.ESPERANDO;
        }

        @Override
        public boolean embarcado(String npc) {
            Tripulante t = equipe.buscar(npc);
            return t == null || t.estado == Tripulante.Estado.EMBARCADO;
        }

        @Override
        public boolean aBordo() {
            return modo == Modo.PILOTO || modo == Modo.DENTRO;
        }

        @Override
        public boolean emOrbita() {
            if (nave.modo() != Nave.Modo.VOANDO) {
                return false;
            }
            Corpo c = mapa.corpoDe(nave.posicao);
            return c == mapa.marte() ? nave.altitudeSobreMarte() > 1500 : c.altura(nave.posicao) > 150;
        }
    };

    private void atualizarMissao(double dt) {
        if (missao == null) {
            return;
        }
        Historia.Passo antes = missao.passo();
        Missao.Aviso aviso = missao.atualizar(dt, mundoDaMissao);
        if (aviso == Missao.Aviso.NADA) {
            return;
        }
        if (aviso == Missao.Aviso.TEMPO_ESGOTADO) {
            fracassar("O tempo acabou.");
            return;
        }
        if (antes.tipo() == Historia.TipoPasso.ENTREGAR) {
            desembarcar();
        }
        som.tocar("confirmation_001", 0.5f);
        if (aviso == Missao.Aviso.NOVO_PASSO) {
            aoEntrarNoPasso();
        } else {
            concluirCapitulo();
        }
    }

    private void desembarcar() {
        equipe.membros().removeIf(t -> t.estado == Tripulante.Estado.EMBARCADO);
        sala.ocupados.clear();
        recursos.manutencao();
        avisar("Passageiros entregues em segurança", 3);
    }

    private void concluirCapitulo() {
        Historia.Capitulo c = missao.capitulo();
        int ganho = campanha.concluir(c);
        if (ranking != null && !campanha.emApresentacao()) {
            double segundos = relogio - inicioDoCapitulo;
            EntradaRanking entradaNoRanking = ranking.registrar(conta == null ? "Convidado" : conta.jogador(),
                    c.local(), c.tipo(), c.npcs().size(), recursos.combustivel(), segundos, Instant.now());
            if (conta != null) {
                conta.publicar(entradaNoRanking, c.npcs().size(), (int) Math.round(segundos),
                        aviso -> avisar(aviso, 4));
            }
        }
        falar(c.epilogo(), true);
        StringBuilder texto = new StringBuilder();
        for (Historia.Fala f : c.epilogo()) {
            texto.append(f.quem()).append(": ").append(f.frase()).append("\n\n");
        }
        texto.append(ganho > 0 ? "+" + ganho + " créditos" : "Capítulo repetido: sem créditos");
        List<Pagina> lista = new ArrayList<>();
        boolean fim = campanha.vitoria() || c.id().equals("c8");
        lista.add(new Pagina("Capítulo " + c.numero() + " concluído", c.titulo(), texto.toString(),
                fim ? "Ver o final" : "Continuar"));
        missao = null;
        ambiente.forcada = false;
        zeladores.removeIf(z -> !z.aliado);
        Runnable depois = () -> {
            falas.clear();
            dialogo = null;
            Historia.Capitulo proximo = campanha.proximo();
            avisar(proximo == null ? "Todos os capítulos concluídos"
                    : "Novo chamado no diário (M): " + proximo.titulo(), 5);
        };
        if (fim) {
            String escolha = campanha.escolha().isEmpty() ? "descansar" : campanha.escolha();
            mostrar(lista, () -> tocarFinal(escolha, depois));
        } else {
            mostrar(lista, depois);
        }
    }

    /** A animacao do final escolhido, seguida do final secreto (se merecido) e dos agradecimentos. */
    void tocarFinal(String escolha, Runnable depois) {
        falas.clear();
        dialogo = null;
        nave.estacionar("ares");
        giroDaCameraDaNave.set(nave.giro);
        tocarAnimacao(CenasDaHistoria.fim(historia, escolha), () -> {
            List<Pagina> lista = new ArrayList<>();
            if (campanha.finalSecreto()) {
                for (Historia.Cartao k : historia.finais().get("secreto")) {
                    lista.add(new Pagina("Final secreto", k.titulo(), k.texto(), "Continuar"));
                }
            }
            lista.add(new Pagina("Obrigado por jogar", historia.titulo(),
                    "Segredos encontrados: " + campanha.quantidadeDeSegredos() + " de " + historia.segredos().size()
                            + "\nMúsicas: Scott Buckley (CC BY 4.0), www.scottbuckley.com.au"
                            + "\nModelos: Kenney e Quaternius (CC0). Sons: Kenney (CC0)", "Voltar a Marte"));
            mostrar(lista, depois);
        });
    }

    private void fracassar(String motivo) {
        motivoDoFracasso = motivo;
        campanha.fracassar();
        auto = false;
        tela = Tela.FRACASSO;
        entrada.soltarTudo();
    }

    /** Depois de um fracasso: recomeca o capitulo na pista da Base Ares, ou encerra o programa. */
    public void tentarDeNovo() {
        if (campanha.derrota()) {
            encerrarPrograma();
            return;
        }
        Historia.Capitulo c = missao == null ? campanha.proximo() : missao.capitulo();
        recursos.recuperar();
        voltarAoAssento();
        nave.estacionar("ares");
        giroDaCameraDaNave.set(nave.giro);
        meteoros.clear();
        tela = Tela.JOGO;
        if (c != null) {
            iniciarCapitulo(c);
        }
    }

    private void encerrarPrograma() {
        missao = null;
        List<Pagina> lista = new ArrayList<>();
        for (Historia.Cartao c : historia.derrota()) {
            lista.add(new Pagina("Derrota", c.titulo(), c.texto(), "Voltar ao início"));
        }
        mostrar(lista, () -> {
            campanha.novaCampanha();
            reiniciarMundo();
            tela = Tela.INICIO;
        });
    }

    /** Local para onde o passo atual aponta, ou nulo quando o destino e a orbita. */
    String localDoObjetivo() {
        if (missao == null) {
            return campanha.proximo() == null ? "ares" : campanha.proximo().local();
        }
        Historia.Passo p = missao.passo();
        if (p.tipo() == Historia.TipoPasso.ORBITA) {
            return null;
        }
        return p.local() != null ? p.local() : missao.capitulo().local();
    }

    /** Leva a nave para perto de um local (usado nos atalhos e no modo apresentacao). */
    public void irPara(String destino) {
        voltarAoAssento();
        nave.rampa = 0;
        nave.porta = 0;
        meteoros.clear();
        if (destino.equals("orbita")) {
            nave.posicionar(inicioDaRota, olharDaRota);
        } else if (destino.equals("entrada")) {
            Local l = mapa.local("ares");
            Vetor3 de = alto(l, 420, -2100, 1150);
            nave.posicionar(de, alto(l, 0, 0, 100));
            nave.definirVelocidade(260, 1);
        } else if (destino.startsWith("voo:")) {
            Local l = mapa.local(destino.substring(4));
            Local.Pista p = l.pista();
            Vetor3 de = p.posicao.copia().somar(p.frente, -260).somar(p.cima, 120);
            if (l.corpo == mapa.estacao()) {
                de = p.posicao.copia().somar(p.frente, -150).somar(p.cima, 75);
            }
            nave.posicionar(de, p.posicao.copia().somar(p.cima, 30));
        } else {
            nave.estacionar(destino);
            orbitaYaw = 2.5;
            orbitaAlto = 0.2;
        }
        if (equipe.membros().stream().anyMatch(t -> t.estado == Tripulante.Estado.EMBARCADO)) {
            ocuparSala();
        }
        giroDaCameraDaNave.set(nave.giro);
        naAtmosfera = nave.altitudeSobreMarte() < 900;
        for (int i = 0; i < 30; i++) {
            atualizarCamera(0.1);
        }
    }

    private static Vetor3 alto(Local l, double leste, double norte, double altura) {
        return l.ponto(leste, norte, altura);
    }

    // ------------------------------------------------------------ acoes
    private boolean pertoDaNave() {
        return nave.modo() == Nave.Modo.POUSADA
                && jogador.posicao.distancia(nave.pontoDaRampa(Nave.PE_DA_RAMPA)) < 12;
    }

    private Interativo interativoPerto() {
        Interativo melhor = null;
        double menor = 4.2;
        Abrigo aqui = abrigoDoJogador();
        for (Interativo i : interativos) {
            // Parede no meio: so se alcanca o que esta do mesmo lado dela.
            if (!util(i) || abrigoDo(i) != aqui) {
                continue;
            }
            double d = i.posicao.distancia(jogador.posicao);
            if (d < menor) {
                menor = d;
                melhor = i;
            }
        }
        return melhor;
    }

    /** O objeto pode ser usado agora? */
    public boolean util(Interativo i) {
        if (i.segredo != null) {
            return !campanha.temSegredo(i.id);
        }
        if (missao != null && missao.espera(i.id)) {
            return true;
        }
        if (i.servico() != null) {
            return i.espera == 0;
        }
        if (i.tipo.equals("abrigo:BANCADA")) {
            return recursos.casco() < recursos.cascoMaximo() - 0.5;
        }
        if (i.tipo.equals("abrigo:ARMARIO")) {
            return !armariosAbertos.contains(i.id);
        }
        if (i.tipo.equals("abrigo:OXIGENIO")) {
            return i.espera == 0;
        }
        // Geradores, inclusive os que fazem parte de uma missao, funcionam fora dela.
        return i.tipo.equals("gerador") && i.espera == 0;
    }

    /** Conserto ou limpeza pedido pela missao, feito na propria nave. */
    private String tarefaNaNave() {
        if (missao == null) {
            return null;
        }
        for (String tarefa : new String[] {"sensores", "vazamento"}) {
            if (missao.espera(tarefa)) {
                return tarefa;
            }
        }
        return null;
    }

    public List<Acao> acoes() {
        List<Acao> l = new ArrayList<>();
        if (modo == Modo.CENA || tela != Tela.JOGO) {
            return l;
        }
        Nave.Modo e = nave.modo();
        Historia.TipoPasso passo = missao == null ? null : missao.passo().tipo();
        String tarefa = tarefaNaNave();
        if (modo == Modo.PILOTO) {
            if (e == Nave.Modo.POUSADA) {
                boolean falta = nave.faltaAncorar();
                if (falta) {
                    l.add(new Acao("pouso", "Ancorar", "E", true, true, ""));
                } else {
                    l.add(new Acao("pouso", "Decolar", "E", true, passo == Historia.TipoPasso.ORBITA, ""));
                }
                l.add(new Acao("porta", "Descer da nave", "G", !falta, !falta && passo == Historia.TipoPasso.DESCER,
                        "Ancore a nave antes de sair"));
                l.add(new Acao("assento", "Andar na nave", "F", true, false, ""));
            } else if (e == Nave.Modo.VOANDO) {
                boolean perto = nave.altura() < 280;
                l.add(new Acao("pouso", "Pousar", "E", perto, perto, "Chegue perto do chão"));
                l.add(new Acao("assento", "Andar na nave", "F", true, false, ""));
                l.add(new Acao("auto", auto ? "Parar piloto automático" : "Piloto automático", "P", true, auto, ""));
            }
        } else if (modo == Modo.DENTRO) {
            l.add(new Acao("assento", "Pilotar", "F", true,
                    passo == Historia.TipoPasso.ORBITA || passo == Historia.TipoPasso.ENTREGAR, ""));
            if (nave.faltaAncorar()) {
                l.add(new Acao("ancorar", "Ancorar", "E", true, true, ""));
            }
            if ("vazamento".equals(tarefa) && sala.posicao.distancia(Sala.MOTOR) < 2) {
                l.add(new Acao("usar", "Consertar o vazamento", "E", true, true, ""));
            } else if (!nave.faltaAncorar() && sala.pontoPerto() != null) {
                l.add(new Acao("usar", sala.pontoPerto().rotulo, "E", true, true, ""));
            }
            l.add(new Acao("porta", "Descer da nave", "G", e == Nave.Modo.POUSADA && !nave.faltaAncorar(), false,
                    e == Nave.Modo.POUSADA ? "Ancore a nave antes de sair" : "Pouse para descer"));
        } else if (modo == Modo.CARRO) {
            l.add(new Acao("carro", "Sair do carro", "V", Math.abs(carro.velocidade()) < 3, false,
                    "Pare o carro para sair"));
        } else {
            if (mapa.corpoDe(jogador.posicao) == mapa.marte()) {
                boolean junto = jogador.posicao.distancia(carro.posicao) < 5.5;
                l.add(new Acao("carro", junto ? "Dirigir o carro" : "Chamar o carro", "V", jogador.noChao, false,
                        "Fique no chão"));
            }
            boolean perto = pertoDaNave() && jogador.noChao;
            if (tarefa != null && jogador.posicao.distancia(nave.posicao) < 14) {
                l.add(new Acao("usar", tarefa.equals("sensores") ? "Limpar os sensores" : "Consertar o vazamento", "E",
                        true, true, ""));
            } else {
                Interativo i = interativoPerto();
                if (i != null) {
                    l.add(new Acao("usar", i.rotulo, "E", true, true, ""));
                }
            }
            if (temFaisca()) {
                l.add(new Acao("pulso", "Pulso", "Q", recargaDoPulso == 0, passo == Historia.TipoPasso.PULSAR,
                        "O pulso está recarregando"));
            }
            l.add(new Acao("porta", "Embarcar", "G", perto,
                    perto && (passo == Historia.TipoPasso.EMBARCAR), "Chegue perto da rampa, com os pés no chão"));
        }
        return l;
    }

    public void executar(String id) {
        if (tela != Tela.JOGO || modo == Modo.CENA) {
            return;
        }
        Acao acao = null;
        for (Acao a : acoes()) {
            if (a.id.equals(id)) {
                acao = a;
            }
        }
        if (acao == null) {
            return;
        }
        if (!acao.ativo) {
            avisar(acao.motivo, 2.2);
            return;
        }
        switch (id) {
            case "pouso" -> {
                auto = false;
                if (nave.modo() == Nave.Modo.VOANDO) {
                    Nave.Destino d = nave.destinoDePouso();
                    if (d.recusa != null) {
                        avisar(d.recusa, 2.6);
                    } else {
                        nave.pousar(d);
                    }
                } else if (nave.faltaAncorar()) {
                    nave.ancorar();
                } else {
                    nave.decolar();
                }
            }
            case "ancorar" -> nave.ancorar();
            case "assento" -> {
                if (modo == Modo.PILOTO) {
                    levantar();
                } else {
                    sentar();
                }
            }
            case "porta" -> {
                if (modo == Modo.FORA) {
                    embarcar();
                } else {
                    descer();
                }
            }
            case "auto" -> {
                auto = !auto;
                som.tocar("select_001", 0.5f);
                if (auto) {
                    destinoAuto = localDoObjetivo();
                    avisar("Rumo: " + (destinoAuto == null ? "órbita" : mapa.local(destinoAuto).nome), 2.4);
                }
            }
            case "usar" -> {
                // Dentro da nave, os moveis respondem na hora; consertos e objetos de fora levam um tempo.
                if (modo == Modo.DENTRO && !("vazamento".equals(tarefaNaNave())
                        && sala.posicao.distancia(Sala.MOTOR) < 2)) {
                    usarMovel(sala.pontoPerto());
                } else {
                    comecarInteracao();
                }
            }
            case "pulso" -> pulsar();
            case "carro" -> usarCarro();
            default -> {
            }
        }
    }

    private void usarCarro() {
        if (modo == Modo.CARRO) {
            sairDoCarro();
        } else if (jogador.posicao.distancia(carro.posicao) < 5.5) {
            modo = Modo.CARRO;
            interagindo = null;
            interacaoNave = null;
            carroYaw = 0;
            carroAlto = 0.25;
            olhoDoCarro.set(vista.posicao);
            jogador.parar();
            som.tocar("doorClose_000", 0.6f, 1.3f);
        } else if (carro.chamar(jogador.posicao, jogador.rumo)) {
            avisar("O carro está ao seu lado: chegue perto e aperte V", 3);
            som.tocar("computerNoise_000", 0.6f, 1.2f);
        } else {
            avisar("Não há espaço para o carro aqui", 2.4);
        }
    }

    private void sairDoCarro() {
        Corpo corpo = mapa.marte();
        Vetor3 cima = corpo.cima(carro.posicao, new Vetor3());
        Vetor3 direita = carro.rumo.copia().vetorial(cima).normalizar();
        // Tenta a porta da esquerda, depois a direita, atras e a frente.
        Vetor3[] lados = {direita.copia().escalar(-3.4), direita.copia().escalar(3.4),
                carro.rumo.copia().escalar(-4), carro.rumo.copia().escalar(4)};
        Vetor3 saida = null;
        for (Vetor3 lado : lados) {
            Vetor3 p = carro.posicao.copia().somar(lado);
            corpo.colocar(p, 0);
            if (saida == null && !mapa.dentroDeSolido(p.copia().somar(cima, 1), 0.6)) {
                saida = p;
            }
        }
        if (saida == null) {
            avisar("A porta está bloqueada: afaste o carro", 2.4);
            return;
        }
        jogador.parar();
        jogador.posicao.set(saida);
        caminhada.orientar(jogador, 1, carro.rumo);
        modo = Modo.FORA;
        frenteDaCamera.set(carro.rumo);
        foraAlto = 0.2;
        faisca.set(jogador.posicao).somar(jogador.cima, 2.2);
        som.tocar("doorOpen_000", 0.6f, 1.3f);
    }

    private void dirigir(double dt, double[] arrasto) {
        double[] p = entrada.passo();
        double antes = Math.abs(carro.velocidade());
        if (carro.mover(dt, p[1], p[0], entrada.correr()) && antes > 6) {
            tremor = 0.35;
            som.tocar("impactMetal_light_000", 0.7f, 0.7f);
        }
        carroYaw -= arrasto[0] * 0.006;
        carroAlto = Mat.limitar(carroAlto + arrasto[1] * 0.004, -0.05, 0.9);
        if (arrasto[0] == 0 && Math.abs(carro.velocidade()) > 2) {
            // Andando, a camera volta para tras do carro.
            carroYaw = Mat.misturar(carroYaw, 0, Mat.suave(1.6, dt));
        }
        // O astronauta viaja junto: nome do lugar, marcadores e equipe se medem por ele.
        jogador.posicao.set(carro.posicao);
        jogador.cima.set(mapa.marte().cima(carro.posicao, new Vetor3()));
        jogador.rumo.set(carro.rumo).noPlano(jogador.cima).normalizar();
    }

    private double cameraDoCarro() {
        Vetor3 cima = mapa.marte().cima(carro.posicao, new Vetor3());
        Vetor3 frente = carro.rumo.copia().noPlano(cima).normalizar();
        Giro.eixo(cima, carroYaw).girar(frente);
        Vetor3 centro = carro.posicao.copia().somar(cima, 3.2);
        Vetor3 direcao = frente.copia().escalar(Math.cos(carroAlto)).somar(cima, -Math.sin(carroAlto));
        double livre = 4;
        Vetor3 p = new Vetor3();
        for (double d = 4; d <= (estreito ? 15 : 12); d += 0.4) {
            if (mapa.dentroDeSolido(p.set(centro).somar(direcao, -d), 0.4)) {
                break;
            }
            livre = d;
        }
        p.set(centro).somar(direcao, -livre);
        if (mapa.marte().altura(p) < 1) {
            mapa.marte().colocar(p, 1);
        }
        if (olhoDoCarro.distancia(p) > 40) {
            olhoDoCarro.set(p);
        }
        olhoDoCarro.misturar(p, Mat.suave(10, quadroDt));
        vista.posicao.set(olhoDoCarro);
        vista.giro.set(Giro.olhar(olhoDoCarro, centro.somar(frente, 3.5).somar(cima, -1.2), cima));
        vista.atualizar();
        return 62 + Math.abs(carro.velocidade()) * 0.45;
    }

    private void usarMovel(Sala.Ponto ponto) {
        if (ponto == null) {
            return;
        }
        switch (ponto) {
            case MAPA -> abrirDiario("missoes");
            case OFICINA -> {
                if (nave.modo() == Nave.Modo.POUSADA) {
                    abrirDiario("oficina");
                } else {
                    avisar("A oficina só funciona com a nave pousada", 2.4);
                }
            }
            case TRAJES -> {
                opcoes.proximoTraje();
                som.tocar("confirmation_001", 0.5f);
                avisar("Traje " + opcoes.nomeDoTraje(), 2);
            }
            case CAPSULA -> {
                recursos.descansar();
                descanso = 2.5;
                som.tocar("forceField_001", 0.5f, 1.2f);
                avisar("Descansado: oxigênio e energia cheios", 2.4);
            }
        }
    }

    private void abrirDiario(String aba) {
        abaPedida = aba;
        abrir(Tela.DIARIO);
        oficinaLiberada = aba.equals("oficina");
    }

    private void usarTerminal(Interativo i, Servico servico) {
        i.espera = servico.espera;
        servico.usar(recursos);
        switch (servico) {
            case OFICINA -> abrirDiario("oficina");
            case OXIGENIO -> avisar("Cilindro trocado: oxigênio cheio", 2.4);
            case ENERGIA -> avisar("Traje carregado", 2.4);
            case ANTENA -> escanear(i);
        }
    }

    /** A antena aponta o segredo que ainda esta escondido neste lugar. */
    private void escanear(Interativo antena) {
        sinal = null;
        for (Interativo i : interativos) {
            if (i.segredo != null && !campanha.temSegredo(i.id) && i.posicao.distancia(antena.posicao) < 200) {
                sinal = i.id;
            }
        }
        tempoDoSinal = sinal == null ? 0 : 90;
        avisar(sinal == null ? "Nenhum sinal novo por aqui" : "Sinal estranho marcado no visor", 3);
    }

    private void comecarInteracao() {
        if (interagindo != null || interacaoNave != null) {
            return;
        }
        String tarefa = tarefaNaNave();
        boolean naNave = tarefa != null && (modo == Modo.DENTRO || jogador.posicao.distancia(nave.posicao) < 14);
        if (naNave) {
            interacaoNave = tarefa;
        } else {
            interagindo = interativoPerto();
        }
        progressoInteracao = 0;
        som.tocar("select_001", 0.5f, 1.3f);
    }

    private void atualizarInteracao(double dt) {
        if (interagindo == null && interacaoNave == null) {
            return;
        }
        boolean longe = interagindo != null
                ? modo != Modo.FORA || interagindo.posicao.distancia(jogador.posicao) > 5
                : modo == Modo.PILOTO || modo == Modo.FORA && jogador.posicao.distancia(nave.posicao) > 15
                        || modo == Modo.DENTRO && sala.posicao.distancia(Sala.MOTOR) > 2.4;
        if (longe) {
            interagindo = null;
            interacaoNave = null;
            avisar("Interrompido: fique por perto", 1.8);
            return;
        }
        progressoInteracao += dt / 1.4;
        if (progressoInteracao < 1) {
            return;
        }
        if (interacaoNave != null) {
            missao.usar(interacaoNave);
            missao.resolverPerigo(interacaoNave);
            avisar(interacaoNave.equals("sensores") ? "Sensores limpos" : "Vazamento consertado", 2.4);
        } else {
            concluirInteracao(interagindo);
        }
        som.tocar("forceField_001", 0.6f);
        interagindo = null;
        interacaoNave = null;
    }

    private void concluirInteracao(Interativo i) {
        if (i.servico() != null) {
            usarTerminal(i, i.servico());
            return;
        }
        if (i.segredo != null) {
            campanha.coletar(i.id);
            interativos.remove(i);
            mostrar(List.of(new Pagina("Segredo " + campanha.quantidadeDeSegredos() + " de "
                    + historia.segredos().size() + " · +25 créditos", i.segredo.titulo(), i.segredo.texto(),
                    "Guardar")), () -> { });
            return;
        }
        if (i.tipo.equals("abrigo:OXIGENIO") || i.tipo.equals("abrigo:BANCADA") || i.tipo.equals("abrigo:ARMARIO")) {
            usarNoAbrigo(i);
            return;
        }
        if (missao != null && missao.espera(i.id)) {
            missao.usar(i.id);
            if (i.id.contains("_baliza") || i.id.contains("_amostra")) {
                // Cada ponto novo traz um cilindro: a missao ficou mais longa sem virar corrida contra o ar.
                recursos.encherOxigenio();
                recursos.recarregar();
                avisar(i.id.contains("_baliza") ? "Baliza instalada: ar do traje recarregado" : "Dados copiados", 2.4);
            }
            if (i.tipo.equals("abrigo:peca")) {
                interativos.remove(i);
                avisar("Peça guardada na mochila", 2.4);
            }
            if (i.id.equals("faisca")) {
                faisca.set(i.posicao).somar(jogador.cima, 1.5);
                interativos.remove(i);
                falar("Faísca", "Bip! Bip bip! (Obrigado. Meu nome é Faísca.)");
            }
            if (i.id.startsWith("rover")) {
                campanha.creditar(50);
                avisar("Mapas recuperados: +50 créditos", 2.6);
            }
        }
        if (i.tipo.equals("gerador")) {
            recursos.abastecer(25);
            i.espera = 40;
            avisar("+25 de combustível", 2.2);
        }
    }

    private void pulsar() {
        if (recargaDoPulso > 0) {
            return;
        }
        recargaDoPulso = 2.5;
        anelDoPulso = 0;
        centroDoPulso.set(jogador.posicao).somar(jogador.cima, 0.3);
        som.tocar("forceField_000", 0.8f, 1.2f);
        for (Zelador z : zeladores) {
            if (z.posicao.distancia(jogador.posicao) < 8.5 && z.desativar() && missao != null) {
                missao.roboDesativado();
                avisar("Ciborgue desligado", 1.8);
            }
        }
    }

    /** Dispara a arma atual na direcao em que a camera olha. */
    private void atirar() {
        atirar(vista.posicao, vista.frente());
    }

    /** Dispara olhando de "olho" na direcao "olhar": o centro da tela. */
    void atirar(Vetor3 olho, Vetor3 olhar) {
        Vetor3 origem = jogador.posicao.copia().somar(jogador.cima, 1.2);
        List<Alvo> alvos = new ArrayList<>(zeladores);
        if (chefao != null) {
            alvos.add(chefao);
        }
        Arsenal.Disparo feito = arsenal.disparar(origem, olho, olhar, alvos,
                p -> mapa.corpoDe(p).altura(p) < 0.05);
        if (feito == null) {
            return;
        }
        disparo = feito;
        brilhoDoDisparo = 0.14;
        origemDoDisparo.set(origem);
        som.tocar(feito.arma() == Arsenal.Arma.CANHAO ? "lowFrequency_explosion_000" : "forceField_001", 0.45f,
                feito.arma() == Arsenal.Arma.PISTOLA ? 1.8f : 1.1f);
        // O astronauta vira para onde atirou.
        caminhada.orientar(jogador, 0.2, feito.fim().copia().subtrair(origem));
        for (Alvo alvo : feito.neutralizados()) {
            if (alvo == chefao) {
                chefaoDerrotado = true;
                tremor = 1;
                som.tocar("explosionCrunch_000", 0.9f);
                avisar("Chefão derrotado!", 3.5);
            } else {
                if (missao != null) {
                    missao.roboDesativado();
                }
                avisar("Ciborgue desligado", 1.6);
            }
        }
        if (chefaoDerrotado) {
            chefao = null;
        }
    }

    private void reiniciarCombate() {
        chefao = null;
        chefaoDerrotado = false;
        chefaoAvisou = false;
        fenomenos.limpar();
        clima.comecar(Clima.Tipo.CALMO);
    }

    /** Ao ar livre, a pe ou no carro, e sem abrigo. */
    private boolean exposto() {
        return (modo == Modo.FORA || modo == Modo.CARRO) && abrigoDoJogador() == null;
    }

    /** Onde o chefao fica de guarda. */
    public Vetor3 postoDoChefao() {
        return mapa.local("olimpo").ponto(2, 34, 0);
    }

    private void atualizarChefao(double dt) {
        if (chefao == null) {
            if (!chefaoDerrotado && modo == Modo.FORA && jogador.posicao.distancia(postoDoChefao()) < 75) {
                chefao = new Chefao(postoDoChefao());
                avisar("Um chefão guarda Olympus Mons!", 3.5);
                som.tocar("computerNoise_000", 0.9f, 0.6f);
            }
            return;
        }
        if (chefao.posicao.distancia(jogador.posicao) > 300) {
            return;
        }
        double golpe = chefao.atualizar(dt, caminhada, jogador, modo == Modo.FORA && exposto());
        if (chefao.preparandoGolpe() && !chefaoAvisou) {
            avisar("O chefão vai golpear: afaste-se!", 1);
            som.tocar("forceField_000", 0.8f, 0.6f);
        }
        chefaoAvisou = chefao.preparandoGolpe();
        if (golpe > 0) {
            recursos.machucar(golpe);
            tremor = 1;
            dano = 0.9;
            som.tocar("impactPlate_light_001", 0.9f, 0.5f);
        }
    }

    private void atualizarClima(double dt) {
        Corpo corpo = mapa.corpoDe(jogador.posicao);
        if (!exposto() || corpo == mapa.estacao()) {
            fenomenos.limpar();
            return;
        }
        boolean gelo = jogador.posicao.distancia(mapa.local("polo").origem) < 600;
        Clima.Tipo novo = clima.atualizar(dt, gelo, corpo != mapa.marte());
        if (novo != null) {
            avisar(novo.aviso, 3);
        }
        Vetor3 cima = corpo.cima(jogador.posicao, new Vetor3());
        double sofrido = fenomenos.atualizar(dt, clima.atual(), jogador.posicao, cima, true,
                p -> corpo.colocar(p, 0));
        if (fenomenos.dentroDoRedemoinho() && modo == Modo.FORA) {
            jogador.velocidade.somar(cima, 14 * dt);
            jogador.noChao = false;
            tremor = Math.max(tremor, 0.4);
        }
        if (fenomenos.caiuAgora()) {
            som.tocar("explosionCrunch_000", 0.45f, 1.2f);
        }
        if (sofrido > 0) {
            recursos.machucar(sofrido);
            dano = Math.max(dano, sofrido > 5 ? 0.8 : 0.3);
        }
    }

    private void proximoClima() {
        Clima.Tipo tipo = clima.proximo();
        fenomenos.limpar();
        avisar(tipo == Clima.Tipo.CALMO ? tipo.nome : tipo.aviso, 3);
    }

    private void escolherArma(Arsenal.Arma arma) {
        arsenal.escolher(arma);
        som.tocar("select_001", 0.5f);
        avisar(arma.nome, 1.4);
    }

    // ------------------------------------------------------------ cenas automaticas
    private void passo(double duracao, DoubleConsumer fazer, Runnable comecar) {
        roteiro.add(new Quadro(Math.max(duracao, 0.01), fazer, comecar));
    }

    private void rodarCena(double dt) {
        quadroDt = dt;
        if (quadroAtual == null) {
            quadroAtual = roteiro.poll();
            if (quadroAtual == null) {
                modo = depoisDaCena;
                entrada.centralizarMira();
                return;
            }
            quadroT = 0;
            quadroAtual.comecar().run();
        }
        quadroT = Math.min(1, quadroT + dt / quadroAtual.duracao());
        Quadro q = quadroAtual;
        q.fazer().accept(quadroT);
        if (quadroT >= 1 && quadroAtual == q) {
            quadroAtual = null;
            if (roteiro.isEmpty()) {
                modo = depoisDaCena;
                entrada.centralizarMira();
            }
        }
    }

    private void levantar() {
        auto = false;
        interagindo = null;
        sala.colocar(Sala.ASSENTO, 0);
        ocuparSala();
        dentroYaw = 0;
        dentroAlto = 0.2;
        modo = Modo.DENTRO;
        som.tocar("select_001", 0.5f);
    }

    /** Animacao de um tripulante, criada na primeira vez que ele aparece. */
    public Animador animadorDe(Andarilho quem) {
        return poses.computeIfAbsent(quem,
                k -> new Animador(esqueleto, poses.size() * 1.7 + 0.9, movimentos));
    }

    private static void parado(Animador.Movimento m) {
        m.rapidez = 0;
        m.subida = 0;
        m.noAr = false;
        m.jato = false;
        m.tombo = 0;
        m.manco = false;
        m.acenando = false;
        m.usando = false;
        m.curva = 0;
    }

    /** O jogador andando dentro da nave ou numa cena. */
    private boolean animarJogador(double dt, double rapidez) {
        parado(movimento);
        movimento.rapidez = rapidez;
        return poseJogador.animar(dt, movimento);
    }

    private void ocuparSala() {
        sala.ocupados.clear();
        int i = 0;
        for (Tripulante t : equipe.membros()) {
            if (t.estado == Tripulante.Estado.EMBARCADO && i < Sala.LUGARES.length) {
                sala.ocupados.add(Sala.LUGARES[i++]);
            }
        }
    }

    private void andarNaSala(Vetor3[] caminho, double k) {
        Vetor3 antes = sala.posicao.copia();
        sala.posicao.set(Sala.noCaminho(caminho, k));
        Vetor3 d = sala.posicao.copia().subtrair(antes);
        double rapidez = d.tamanho() / Math.max(quadroDt, 1e-3);
        if (rapidez > 0.2) {
            sala.angulo = Math.atan2(-d.x, -d.z);
        }
        sala.rapidez = rapidez;
        if (animarJogador(quadroDt, rapidez)) {
            som.tocar("footstep_concrete_000", 0.25f);
        }
    }

    private void sentar() {
        Vetor3[] caminho = Sala.caminho(sala.posicao, Sala.ASSENTO);
        depoisDaCena = Modo.PILOTO;
        cenaPorDentro = true;
        modo = Modo.CENA;
        passo(Math.min(2.2, Sala.comprimento(caminho) / 5), k -> andarNaSala(caminho, k), () -> { });
        passo(0.05, k -> { }, () -> {
            giroDaCameraDaNave.set(nave.giro);
            som.tocar("select_001", 0.5f);
        });
    }

    private void andarNaRampa(double k, double sentido) {
        Vetor3 antes = jogador.posicao.copia();
        jogador.posicao.set(nave.pontoDaRampa(k));
        Vetor3 rumo = nave.giro.girar(new Vetor3(0, 0, sentido));
        caminhada.orientar(jogador, quadroDt, rumo);
        double rapidez = antes.distancia(jogador.posicao) / Math.max(quadroDt, 1e-3);
        if (animarJogador(quadroDt, Math.min(rapidez, 5))) {
            som.tocar("footstep_concrete_001", 0.25f, 0.9f);
        }
    }

    private void descer() {
        if (nave.modo() != Nave.Modo.POUSADA || nave.faltaAncorar()) {
            return;
        }
        if (modo == Modo.PILOTO) {
            levantar();
        }
        Vetor3[] ate = Sala.caminho(sala.posicao, Sala.SAIDA);
        Vetor3[] ultimo = {Sala.SAIDA, Sala.PORTA};
        depoisDaCena = Modo.FORA;
        cenaPorDentro = true;
        modo = Modo.CENA;
        dentroYaw = Math.PI;
        dentroAlto = 0.18;
        passo(Math.min(0.9, Sala.comprimento(ate) / 11), k -> andarNaSala(ate, k), () -> { });
        passo(0.3, k -> {
            nave.porta = k;
            andarNaSala(new Vetor3[] {Sala.SAIDA, Sala.SAIDA}, 1);
        }, () -> {
            sala.angulo = Math.PI;
            som.tocar("doorOpen_000", 0.8f);
        });
        passo(0.18, k -> andarNaSala(ultimo, k), () -> { });
        passo(0.35, k -> {
            nave.rampa = k;
            andarNaRampa(0, 1);
        }, () -> {
            cenaPorDentro = false;
            jogador.parar();
            jogador.posicao.set(nave.pontoDaRampa(0));
            som.tocar("forceField_000", 0.35f, 0.6f);
        });
        passo(1.15, k -> andarNaRampa(k, 1), () -> { });
        passo(0.05, k -> { }, () -> {
            Corpo c = mapa.corpoDe(jogador.posicao);
            c.colocar(jogador.posicao, 0);
            jogador.parar();
            jogador.jato = 1;
            // A camera assume atras do astronauta.
            frenteDaCamera.set(jogador.rumo);
            Giro.eixo(c.cima(jogador.posicao, new Vetor3()), 0.2).girar(frenteDaCamera);
            foraAlto = 0.2;
            faisca.set(jogador.posicao).somar(jogador.cima, 1.7);
        });
    }

    private void embarcar() {
        Vetor3 de = jogador.posicao.copia();
        Vetor3 pe = nave.pontoDaRampa(Nave.PE_DA_RAMPA);
        depoisDaCena = Modo.DENTRO;
        cenaPorDentro = false;
        modo = Modo.CENA;
        passo(Mat.limitar(de.distancia(pe) / 16, 0.1, 0.6), k -> {
            Vetor3 antes = jogador.posicao.copia();
            jogador.posicao.set(de).misturar(pe, k);
            caminhada.orientar(jogador, quadroDt, jogador.posicao.copia().subtrair(antes).escalar(60));
            animarJogador(quadroDt, 5);
        }, () -> jogador.parar());
        // Os passageiros sobem em fila atras do astronauta, um depois do outro.
        List<Tripulante> fila = equipe.comecarASubir();
        List<Vetor3> partidas = fila.stream().map(t -> t.posicao.copia()).collect(Collectors.toList());
        double total = 0.8 + SUBIDA_POR_PASSAGEIRO * fila.size() + (fila.isEmpty() ? 0 : 0.5);
        passo(total, k -> {
            double segundos = k * total;
            andarNaRampa(Nave.PE_DA_RAMPA * (1 - Math.min(1, segundos / 0.8)), -1);
            for (int i = 0; i < fila.size(); i++) {
                subirNaRampa(fila.get(i), partidas.get(i), pe, segundos - SUBIDA_POR_PASSAGEIRO * i);
            }
        }, () -> { });
        passo(0.3, k -> {
            nave.rampa = 1 - k;
            animarJogador(quadroDt, 0);
        }, () -> som.tocar("forceField_000", 0.35f, 0.5f));
        Vetor3[] entrar = {Sala.PORTA, new Vetor3(0, 0, 2.7)};
        passo(0.45, k -> {
            nave.porta = 1 - k;
            andarNaSala(entrar, k);
        }, () -> {
            cenaPorDentro = true;
            sala.colocar(Sala.PORTA, 0);
            dentroYaw = 0;
            dentroAlto = 0.22;
            nave.porta = 1;
            som.tocar("doorClose_000", 0.8f);
            List<Tripulante> subiram = equipe.embarcar();
            ocuparSala();
            if (!subiram.isEmpty()) {
                avisar("Embarcou: " + String.join(", ", subiram.stream().map(t -> t.nome).collect(Collectors.toList())), 3);
            }
        });
    }

    private static final double SUBIDA_POR_PASSAGEIRO = 0.55;

    /** Um passageiro: primeiro vai ao pe da rampa (0,5 s), depois sobe (0,8 s). */
    private void subirNaRampa(Tripulante t, Vetor3 partida, Vetor3 pe, double segundos) {
        if (segundos <= 0) {
            t.rapidez = 0;
            return;
        }
        Vetor3 antes = t.posicao.copia();
        if (segundos < 0.5) {
            t.posicao.set(partida).misturar(pe, segundos / 0.5);
        } else {
            t.posicao.set(nave.pontoDaRampa(Nave.PE_DA_RAMPA * (1 - Math.min(1, (segundos - 0.5) / 0.8))));
        }
        t.noChao = true;
        t.rapidez = antes.distancia(t.posicao) > 0.001 ? 3.5 : 0;
        caminhada.orientar(t, quadroDt, t.posicao.copia().subtrair(antes).escalar(60));
    }

    // ------------------------------------------------------------ cenas contadas
    private Animacao animacao;
    private Runnable depoisDaAnimacao = () -> { };
    private int planoPreparado = -1;
    private final Map<Animacao.Ator, Animador> posesDaCena = new HashMap<>();
    private final Vetor3 focoDaCena = new Vetor3();

    Animacao animacao() {
        return animacao;
    }

    Animador animadorDaCena(Animacao.Ator ator) {
        return posesDaCena.computeIfAbsent(ator, a -> new Animador(esqueleto, posesDaCena.size() * 0.7, movimentos));
    }

    private void tocarAnimacao(Animacao nova, Runnable depois) {
        animacao = nova;
        depoisDaAnimacao = depois;
        tela = Tela.ANIMACAO;
        planoPreparado = -1;
        entrada.soltarTudo();
        quadroDaAnimacao(0);
    }

    /** Salta para um plano da cena atual (testes automaticos). */
    void irAoPlano(int qual) {
        if (tela == Tela.ANIMACAO) {
            animacao.irAoPlano(qual);
            planoPreparado = -1;
            quadroDaAnimacao(0);
        }
    }

    /** Completa a legenda que esta sendo escrita ou passa para o plano seguinte. */
    void avancarAnimacao() {
        if (tela != Tela.ANIMACAO) {
            return;
        }
        if (animacao.avancar()) {
            quadroDaAnimacao(0);
        } else {
            encerrarAnimacao();
        }
    }

    void encerrarAnimacao() {
        if (tela != Tela.ANIMACAO) {
            return;
        }
        tela = Tela.JOGO;
        animacao = null;
        posesDaCena.clear();
        ambiente.poDaCena = -1;
        ambiente.po = 0;
        entrada.soltarTudo();
        Runnable depois = depoisDaAnimacao;
        depoisDaAnimacao = () -> { };
        depois.run();
        if (tela != Tela.ANIMACAO) {
            // Os cartoes que vem depois mostram o mundo com a luz do jogo, nao a do ultimo plano.
            acertarSol(mistNoite);
            atualizarCamera(1);
            atualizarAmbiente(1);
        }
    }

    /** Poe camera, clima, nave, atores e sons no instante atual da cena. */
    private void quadroDaAnimacao(double dt) {
        Animacao.Plano plano = animacao.plano();
        double t = animacao.tempo();
        boolean novo = planoPreparado != animacao.indice();
        if (novo) {
            planoPreparado = animacao.indice();
            posesDaCena.clear();
            if (plano.cenario == Animacao.Cenario.ESPACO) {
                nave.posicionar(inicioDaRota, olharDaRota);
                giroDaCameraDaNave.set(nave.giro);
            }
        }
        Local ares = mapa.local("ares");
        Vetor3 olho;
        Vetor3 mira;
        Vetor3 cima;
        double[] o = plano.olho(t);
        double[] m = plano.mira(t);
        if (plano.cenario == Animacao.Cenario.BASE) {
            olho = ares.ponto(o[0], o[2], o[1]);
            mira = ares.ponto(m[0], m[2], m[1]);
            cima = ares.corpo.cima(olho, new Vetor3());
            focoDaCena.set(ares.ponto(m[0], m[2], 0));
        } else {
            nave.posicao.somar(nave.giro.frente(), dt * 28);
            olho = nave.paraMundo(o[0], o[1], o[2]);
            mira = nave.paraMundo(m[0], m[1], m[2]);
            cima = nave.giro.cima();
        }
        vista.posicao.set(olho);
        vista.giro.set(Giro.olhar(olho, mira, cima));
        vista.campoDeVisao = plano.campo(t);
        vista.perto = 0.2;
        vista.longe = 40000;
        vista.atualizar();

        for (Animacao.Ator ator : plano.atores) {
            if (ator.quem == Animacao.Quem.PESSOA) {
                parado(movimento);
                movimento.rapidez = ator.rapidez(t);
                movimento.acenando = ator.acenando(t);
                movimento.consertando = ator.trabalhando(t);
                animadorDaCena(ator).animar(dt, movimento);
            }
        }
        for (Animacao.Ruido r = animacao.ruido(); r != null; r = animacao.ruido()) {
            som.tocar(r.nome, r.volume, r.tom);
        }
        acertarSol(plano.noite(t));
        ambiente.poDaCena = plano.cenario == Animacao.Cenario.BASE ? plano.poeira(t) : 0;
        // Ao trocar de plano a luz ja chega pronta, sem herdar a do anterior.
        atualizarAmbiente(novo ? 1 : dt);
    }

    // ------------------------------------------------------------ teclado
    public void teclas(List<Integer> apertadas) {
        for (int t : apertadas) {
            if (tela == Tela.CONTA) {
                teclaDaConta(t);
            } else if (tela == Tela.ANIMACAO) {
                if (t == Keys.ESCAPE) {
                    encerrarAnimacao();
                } else if (t == Keys.ENTER || t == Keys.SPACE) {
                    avancarAnimacao();
                }
            } else if (t == Keys.ESCAPE) {
                if (tela == Tela.JOGO) {
                    abrir(Tela.PAUSA);
                } else {
                    fecharPainel();
                }
            } else if (t == Keys.M && (tela == Tela.JOGO || tela == Tela.DIARIO)) {
                if (tela == Tela.JOGO) {
                    abrir(Tela.DIARIO);
                } else {
                    fecharPainel();
                }
            } else if ((t == Keys.ENTER || t == Keys.SPACE) && tela == Tela.CARTOES) {
                avancarPagina();
            } else if (t == Keys.ENTER && tela == Tela.JOGO) {
                avancarDialogo();
            } else if (tela == Tela.JOGO) {
                if (t == Keys.E) {
                    boolean usar = acoes().stream().anyMatch(a -> a.id.equals("usar"));
                    boolean ancorar = acoes().stream().anyMatch(a -> a.id.equals("ancorar"));
                    executar(modo == Modo.PILOTO ? "pouso" : usar ? "usar" : ancorar ? "ancorar" : "pouso");
                } else if (t == Keys.F) {
                    executar("assento");
                } else if (t == Keys.G) {
                    executar("porta");
                } else if (t == Keys.V) {
                    executar("carro");
                } else if (t == Keys.Q) {
                    executar("pulso");
                } else if (t == Keys.P) {
                    executar("auto");
                } else if (t >= Keys.NUM_1 && t <= Keys.NUM_3 && modo == Modo.FORA) {
                    escolherArma(Arsenal.Arma.values()[t - Keys.NUM_1]);
                } else if (t == Keys.TAB && modo == Modo.FORA) {
                    Arsenal.Arma[] armas = Arsenal.Arma.values();
                    escolherArma(armas[(arsenal.atual().ordinal() + 1) % armas.length]);
                } else if (t == Keys.Y) {
                    proximoClima();
                } else if (t == Keys.T) {
                    alternarTempestade();
                } else if (t == Keys.N) {
                    alternarNoite();
                }
            }
        }
    }

    /** Na tela de conta o teclado escreve; so as teclas de navegacao viram comando. */
    private void teclaDaConta(int t) {
        if (t == Keys.ESCAPE) {
            fecharPainel();
        } else if (t == Keys.ENTER) {
            conta.entrar();
        } else if (t == Keys.TAB) {
            conta.proximoCampo();
        }
    }

    /** Fora do voo e sem painel aberto, mover o mouse gira a camera sem precisar clicar. */
    boolean mouseEhCamera() {
        return tela == Tela.JOGO && (modo != Modo.PILOTO || nave.modo() != Nave.Modo.VOANDO);
    }

    public void alternarTempestade() {
        ambiente.forcada = !ambiente.forcada;
        som.tocar("select_001", 0.5f);
        if (ambiente.forcada && nave.altitudeSobreMarte() > 900) {
            avisar("A tempestade aparece perto do chão de Marte", 2.4);
        }
    }

    public void alternarNoite() {
        noite = !noite;
        som.tocar("select_001", 0.5f);
    }

    // ------------------------------------------------------------ simulacao
    /** Avanca o jogo. Com um painel aberto o mundo fica parado. */
    public void atualizar(double dt) {
        teclas(entrada.teclasApertadas());
        String digitado = entrada.textoDigitado();
        if (tela == Tela.CONTA) {
            conta.digitar(digitado);
        }
        if (tela == Tela.ANIMACAO) {
            relogio += dt;
            if (animacao.passar(dt)) {
                quadroDaAnimacao(dt);
            } else {
                encerrarAnimacao();
            }
            entrada.arrasto();
            return;
        }
        if (tela != Tela.JOGO) {
            // Na tela inicial a camera continua viva.
            if (tela == Tela.INICIO) {
                relogio += dt;
                atualizarCamera(dt);
                atualizarAmbiente(dt);
            }
            entrada.arrasto();
            return;
        }
        relogio += dt;
        double[] arrasto = entrada.arrasto();
        Nave.Comando comando = new Nave.Comando();
        boolean pairar = modo != Modo.PILOTO;
        if (modo == Modo.PILOTO) {
            if (nave.modo() == Nave.Modo.VOANDO) {
                comando = entrada.voo();
                if (auto) {
                    if (entrada.mexeuNoManche()) {
                        auto = false;
                        avisar("Piloto automático desligado", 1.8);
                    } else {
                        Nave.Comando guiado = piloto.guiar(dt, destinoAuto);
                        if (guiado == null) {
                            auto = false;
                            if (destinoAuto == null) {
                                avisar("Em órbita", 2.4);
                            }
                            comando = new Nave.Comando();
                        } else {
                            comando = guiado;
                        }
                    }
                }
            } else if (nave.modo() == Nave.Modo.POUSADA) {
                orbitaYaw -= arrasto[0] * 0.006;
                orbitaAlto = Mat.limitar(orbitaAlto + arrasto[1] * 0.004, 0.05, 0.9);
            }
        }
        boolean turboAgora = comando.turbo && !pairar && nave.modo() == Nave.Modo.VOANDO;
        nave.semCombustivel = recursos.combustivel() <= 0;
        nave.motor = auto ? 1 : 1 + 0.2 * campanha.nivel(Melhoria.MOTOR);
        nave.atualizar(dt, comando, pairar);

        boolean drenado = false;
        if (modo == Modo.DENTRO) {
            dentroYaw -= arrasto[0] * 0.006;
            dentroAlto = Mat.limitar(dentroAlto + arrasto[1] * 0.004, -0.35, 0.75);
            double[] p = entrada.passo();
            double y = dentroYaw;
            Vetor3 desejo = new Vetor3(Math.cos(y) * p[0] - Math.sin(y) * p[1], 0,
                    -Math.sin(y) * p[0] - Math.cos(y) * p[1]).escalar(entrada.correr() ? 4.8 : 3.2);
            sala.mover(dt, desejo);
            if (animarJogador(dt, sala.rapidez)) {
                som.tocar("footstep_concrete_00" + (poseJogador.passada() % 3), 0.28f);
            }
        } else if (modo == Modo.FORA) {
            caminharFora(dt, arrasto);
        } else if (modo == Modo.CARRO) {
            dirigir(dt, arrasto);
        } else if (modo == Modo.CENA) {
            rodarCena(dt);
        }
        for (Tripulante t : equipe.atualizar(dt, jogador, modo == Modo.FORA)) {
            som.tocar("confirmation_001", 0.7f);
            avisar(t.nome + " está com você", 2.4);
        }
        for (Tripulante t : equipe.membros()) {
            boolean dentro = t.estado == Tripulante.Estado.EMBARCADO;
            boolean chamando = t.estado == Tripulante.Estado.ESPERANDO && !t.ferido && modo == Modo.FORA
                    && t.posicao.distancia(jogador.posicao) < 60;
            if (chamando) {
                caminhada.orientar(t, dt, jogador.posicao.copia().subtrair(t.posicao));
            }
            parado(movimento);
            movimento.rapidez = dentro ? 0 : t.rapidez;
            movimento.noAr = !dentro && !t.noChao;
            movimento.subida = dentro ? 0 : t.subida;
            movimento.manco = t.ferido && !dentro;
            movimento.acenando = chamando;
            if (animadorDe(t).animar(dt, movimento) && !dentro && t.estado == Tripulante.Estado.SEGUINDO) {
                marcarPegada(t);
            }
        }
        for (Zelador z : zeladores) {
            if (z.posicao.distancia(jogador.posicao) < 500) {
                drenado |= z.atualizar(dt, caminhada, jogador, modo == Modo.FORA);
            }
        }
        atualizarAbrigos(dt);
        atualizarChefao(dt);
        atualizarClima(dt);
        atualizarFaisca(dt);
        atualizarInteracao(dt);
        for (Interativo i : interativos) {
            i.espera = Math.max(0, i.espera - dt);
        }
        descanso = Math.max(0, descanso - dt);
        tempoDoSinal = Math.max(0, tempoDoSinal - dt);
        recargaDoPulso = Math.max(0, recargaDoPulso - dt);
        arsenal.atualizar(dt);
        brilhoDoDisparo = Math.max(0, brilhoDoDisparo - dt);
        if (modo == Modo.FORA && entrada.atirando()) {
            atirar();
        }
        if (anelDoPulso >= 0) {
            anelDoPulso += dt * 2.4;
            if (anelDoPulso > 1) {
                anelDoPulso = -1;
            }
        }
        tratarEventosDaNave();
        atualizarPerigos(dt);
        marcos();

        mistNoite = Mat.misturar(mistNoite, noite ? 1 : 0, Mat.suave(1.1, dt));
        acertarSol(mistNoite);
        tremor = Math.max(0, tremor - dt * 2);
        dano = Math.max(0, dano - dt * 1.6);
        atualizarCamera(dt);
        atualizarAmbiente(dt);

        Recursos.Situacao s = new Recursos.Situacao();
        s.voando = nave.modo() == Nave.Modo.VOANDO;
        s.turbo = turboAgora;
        // Dentro de um abrigo o ar e a temperatura sao os de dentro da nave.
        s.foraDaNave = modo == Modo.FORA && abrigoDoJogador() == null;
        s.escuro = ambiente.escuro > 0.5;
        s.frio = missao != null && "frio".equals(missao.perigo());
        s.vazamento = missao != null && "vazamento".equals(missao.perigo());
        s.drenado = drenado;
        // Numa missao de frio extremo o frio ja cobra: o clima nao soma outra conta.
        s.gastoDoClima = exposto() && !s.frio ? clima.energiaPorSegundo() : 0;
        recursos.atualizar(dt, s);
        Recursos.AvisoDeAr ar = recursos.avisoDeAr();
        if (ar != null && tela == Tela.JOGO) {
            avisar(ar == Recursos.AvisoDeAr.BAIXO ? "Oxigênio baixo: volte à nave ou use um terminal"
                    : "Oxigênio quase no fim!", 4.5);
            som.tocar("computerNoise_000", 0.8f, ar == Recursos.AvisoDeAr.BAIXO ? 1.1f : 1.6f);
        }
        if (drenado) {
            dano = Math.max(dano, 0.35);
        }
        verificarLimites();
        if (tela == Tela.JOGO) {
            atualizarMissao(dt);
        }
        atualizarDialogo(dt);
    }

    private void caminharFora(double dt, double[] arrasto) {
        Corpo corpo = mapa.corpoDe(jogador.posicao);
        Vetor3 cima = corpo.cima(jogador.posicao, new Vetor3());
        Giro.eixo(cima, -arrasto[0] * 0.006).girar(frenteDaCamera);
        frenteDaCamera.noPlano(cima).normalizar();
        foraAlto = Mat.limitar(foraAlto + arrasto[1] * 0.004, -0.85, 1.1);
        double[] p = entrada.passo();
        Vetor3 direita = frenteDaCamera.copia().vetorial(cima).normalizar();
        Vetor3 desejo = frenteDaCamera.copia().escalar(p[1]).somar(direita, p[0])
                .escalar(entrada.correr() ? 10 : 5.2);
        if (ambiente.po > 0.4) {
            desejo.escalar(0.72);
        }
        if (caminhada.mover(jogador, dt, desejo, entrada.jato())) {
            tremor = 0.8;
            dano = 0.6;
            recursos.ferir(5);
            recursos.machucar(8);
            som.tocar("impactPlate_light_001", 0.8f, 0.7f);
            avisar("Queda forte: use o jato para frear", 2.2);
        }
        parado(movimento);
        movimento.rapidez = jogador.rapidez;
        movimento.noAr = !jogador.noChao;
        movimento.subida = jogador.subida;
        movimento.jato = jogador.jatoLigado;
        movimento.tombo = jogador.tombo;
        movimento.usando = interagindo != null || interacaoNave != null;
        movimento.consertando = "vazamento".equals(interacaoNave) || "sensores".equals(interacaoNave)
                || interagindo != null && (interagindo.rotulo.startsWith("Consertar")
                        || interagindo.rotulo.startsWith("Reparar"));
        // Quanto o astronauta girou desde o quadro anterior, em volta da vertical.
        movimento.curva = Math.atan2(rumoAnterior.copia().vetorial(jogador.rumo).ponto(jogador.cima),
                rumoAnterior.ponto(jogador.rumo)) / Math.max(dt, 1e-3);
        rumoAnterior.set(jogador.rumo);
        if (poseJogador.animar(dt, movimento)) {
            marcarPegada(jogador);
            som.tocar("footstep_snow_00" + (poseJogador.passada() % 3), 0.35f, 0.85f);
        }
    }

    private void marcarPegada(Andarilho w) {
        Corpo c = mapa.corpoDe(w.posicao);
        if (c == mapa.estacao() || !w.noChao) {
            return;
        }
        Vetor3 direita = w.rumo.copia().vetorial(w.cima).normalizar();
        Vetor3 p = w.posicao.copia().somar(direita, pegadas.size() % 2 == 0 ? 0.18 : -0.18);
        pegadas.add(c.colocar(p, 0.07));
        girosDasPegadas.add(w.orientacao());
        if (pegadas.size() > 80) {
            pegadas.remove(0);
            girosDasPegadas.remove(0);
        }
    }

    /** As portas abrem para o astronauta a pe e para quem vem atras dele. */
    private void atualizarAbrigos(double dt) {
        List<Vetor3> presentes = new ArrayList<>();
        if (modo == Modo.FORA) {
            presentes.add(jogador.posicao);
        }
        for (Tripulante t : equipe.membros()) {
            if (t.estado == Tripulante.Estado.SEGUINDO) {
                presentes.add(t.posicao);
            }
        }
        Vetor3[] quem = presentes.toArray(new Vetor3[0]);
        for (Abrigo a : mapa.abrigos()) {
            boolean fechada = a.abertura() == 0;
            boolean quase = a.abertura() > 0.999;
            mapa.atualizarAbrigo(a, dt, quem);
            if (fechada && a.abertura() > 0) {
                som.tocar("doorOpen_000", 0.6f);
            } else if (quase && a.abertura() <= 0.999) {
                som.tocar("doorClose_000", 0.5f);
            }
        }
    }

    private void atualizarFaisca(double dt) {
        if (!temFaisca() || modo != Modo.FORA) {
            return;
        }
        // A esquerda e um pouco a frente na tela: assim nunca fica entre a camera e o astronauta.
        Vetor3 direita = frenteDaCamera.copia().vetorial(jogador.cima).normalizar();
        Vetor3 quer = jogador.posicao.copia().somar(jogador.cima, 2.25 + Math.sin(relogio * 2.2) * 0.12)
                .somar(direita, -1.6).somar(frenteDaCamera, 0.5);
        Abrigo dentro = abrigoDoJogador();
        if (dentro != null) {
            quer = dentro.limitarCamera(quer);
        }
        if (faisca.distancia(quer) > 25) {
            faisca.set(quer);
        }
        Vetor3 antes = faisca.copia();
        faisca.misturar(quer, Mat.suave(4, dt));
        if (dt > 0) {
            humorDaFaisca.rapidez = Mat.misturar(humorDaFaisca.rapidez, faisca.distancia(antes) / dt, Mat.suave(6, dt));
        }
        // Ao girar a camera o robo contorna o astronauta em vez de atravessa-lo.
        Vetor3 afastado = faisca.copia().subtrair(jogador.posicao).noPlano(jogador.cima);
        if (afastado.tamanho() < 1.3) {
            faisca.somar(direita, -(1.3 - afastado.tamanho()));
        }
        // Perto de uma pedra ou parede ele sobe ate ficar livre.
        for (int i = 0; dentro == null && i < 12 && mapa.dentroDeSolido(faisca, 0.55); i++) {
            faisca.somar(jogador.cima, 0.25);
        }
        // Olha para o segredo mais proximo e apita quando ele esta perto.
        Vetor3 olhar = faisca.copia().somar(jogador.rumo, 5);
        boolean perto = false;
        for (Interativo i : interativos) {
            if (i.segredo != null && i.posicao.distancia(jogador.posicao) < 32) {
                olhar = i.posicao;
                perto = true;
            }
        }
        if (perto && !faiscaApitou) {
            som.tocar("computerNoise_000", 0.5f, 1.6f);
            avisar("Faísca apitou: há um segredo por perto", 2.8);
        }
        faiscaApitou = perto;
        humorDaFaisca.alerta = Mat.misturar(humorDaFaisca.alerta, perto ? 1 : 0, Mat.suave(3, dt));
        // Da uma volta nos primeiros instantes depois do pulso (a recarga comeca em 2,5 s).
        humorDaFaisca.rodopio = Mat.limitar((2.5 - recargaDoPulso) / 0.8, 0, 1);
        giroDaFaisca.aproximar(Giro.emPe(jogador.cima, olhar.copia().subtrair(faisca)), Mat.suave(6, dt));
    }

    private void tratarEventosDaNave() {
        for (Nave.Evento e : nave.eventos) {
            switch (e) {
                case POUSANDO -> {
                    som.tocar("forceField_000", 0.4f, 0.8f);
                    avisar("Pouso automático", 2.4);
                }
                case POUSOU -> {
                    auto = false;
                    som.tocar("impactPlate_light_001", 0.8f, 0.6f);
                    tremor = 0.4;
                    orbitaYaw = 2.5;
                    orbitaAlto = 0.2;
                    String l = nave.local();
                    avisar(l == null ? "Pouso concluído" : "Pouso: " + mapa.local(l).nome, 2.6);
                    if ("ares".equals(l) || "estacao".equals(l)) {
                        recursos.manutencao();
                        avisar("Manutenção feita: casco, tanque e energia cheios", 3);
                    }
                }
                case DECOLANDO -> {
                    som.tocar("thrusterFire_000", 0.6f);
                    avisar("Decolando", 2);
                }
                case ANCOROU -> {
                    som.tocar("impactMetal_light_000", 0.8f, 0.7f);
                    avisar("Nave ancorada", 2.2);
                }
                case IMPACTO -> {
                    recursos.danificar(Nave.ROCHA_DANO);
                    tremor = 1;
                    dano = 0.8;
                    som.tocar("impactMetal_light_000", 0.8f);
                    avisar("Impacto no casco", 1.6);
                }
                case LIMITE -> avisar("Limite da área de resgate: volte para perto de Marte", 3);
                default -> {
                }
            }
        }
        nave.eventos.clear();
    }

    private void atualizarPerigos(double dt) {
        semSinal = Math.max(0, semSinal - dt);
        String perigo = missao == null ? null : missao.perigo();
        if (missao != null) {
            ambiente.forcada = "tempestade".equals(perigo);
        }
        relogioDoPerigo -= dt;
        if (relogioDoPerigo <= 0 && perigo != null) {
            if ((perigo.equals("rochas") || perigo.equals("deslizamento")) && modo == Modo.FORA) {
                relogioDoPerigo = 2.4;
                derrubarPedra();
                if (perigo.equals("deslizamento") && sorte.proximo() < 0.35) {
                    tremor = 1;
                    jogador.velocidade.somar(sorte.direcao().noPlano(jogador.cima).comTamanho(11));
                    som.tocar("lowFrequency_explosion_000", 0.7f, 0.6f);
                }
            } else if (perigo.equals("asteroides") && nave.modo() == Nave.Modo.VOANDO && nave.altura() > 200) {
                relogioDoPerigo = 0.7;
                lancarAsteroide();
            } else if (perigo.equals("motor") && nave.modo() == Nave.Modo.VOANDO) {
                relogioDoPerigo = 11;
                nave.falhaDoMotor = 4;
                avisar("Falha no motor: metade da força", 2.4);
                som.tocar("impactMetal_light_002", 0.7f, 0.6f);
            }
        }
        for (Iterator<Meteoro> it = meteoros.iterator(); it.hasNext();) {
            Meteoro m = it.next();
            m.tempo -= dt;
            if (m.noChao) {
                if (m.tempo < 0.7) {
                    m.posicao.set(m.alvo).somar(mapa.corpoDe(m.alvo).cima(m.alvo, new Vetor3()),
                            Math.max(0, m.tempo) * 40);
                }
                if (m.tempo <= 0) {
                    som.tocar("explosionCrunch_000", 0.6f, 1.1f);
                    tremor = Math.max(tremor, 0.5);
                    if (modo == Modo.FORA && jogador.posicao.distancia(m.alvo) < 2.8) {
                        recursos.ferir(14);
                        dano = 1;
                        avisar("Uma pedra acertou você", 1.8);
                    }
                    it.remove();
                }
            } else {
                m.posicao.somar(m.velocidade, dt);
                if (m.posicao.distancia(nave.posicao) < m.tamanho + 8 && nave.modo() == Nave.Modo.VOANDO) {
                    recursos.danificar(6);
                    tremor = 1;
                    dano = 0.7;
                    som.tocar("impactMetal_light_000", 0.8f);
                    it.remove();
                } else if (m.tempo <= 0) {
                    it.remove();
                }
            }
        }
    }

    private void derrubarPedra() {
        Meteoro m = new Meteoro();
        m.noChao = true;
        m.tempo = 1.7;
        m.tamanho = sorte.entre(0.8, 1.6);
        Vetor3 desvio = sorte.direcao().noPlano(jogador.cima).comTamanho(sorte.entre(0, 5));
        m.alvo.set(jogador.posicao).somar(desvio).somar(jogador.velocidade, 0.8);
        mapa.corpoDe(m.alvo).colocar(m.alvo, 0.1);
        m.posicao.set(m.alvo).somar(jogador.cima, 40);
        meteoros.add(m);
    }

    private void lancarAsteroide() {
        Meteoro m = new Meteoro();
        m.tamanho = sorte.entre(2, 7);
        Vetor3 frente = nave.giro.frente();
        Vetor3 lado = nave.giro.direita().escalar(sorte.entre(-90, 90)).somar(nave.giro.cima(), sorte.entre(-50, 50));
        double adiante = Math.max(180, nave.velocidade() * 1.6);
        m.posicao.set(nave.posicao).somar(frente, adiante).somar(lado);
        Vetor3 mira = nave.posicao.copia().somar(frente, nave.velocidade() * 1.2)
                .somar(sorte.direcao(), sorte.entre(0, 22));
        m.velocidade.set(mira).subtrair(m.posicao).escalar(1 / 2.2);
        m.tempo = 4;
        meteoros.add(m);
    }

    private void marcos() {
        double alt = nave.altitudeSobreMarte();
        boolean dentro = alt < 900;
        if (!marcosIniciados) {
            marcosIniciados = true;
            naAtmosfera = dentro;
        }
        if (dentro != naAtmosfera) {
            naAtmosfera = dentro;
            avisar(dentro ? "Entrando na atmosfera" : "Saindo para o espaço", 3);
            if (dentro) {
                som.tocar("lowFrequency_explosion_000", 0.5f, 0.6f);
            }
        }
    }

    /** Oxigenio ou casco zerados: fracasso na missao; fora dela, resgate de emergencia. */
    private void verificarLimites() {
        boolean semAr = recursos.oxigenio() <= 0;
        boolean semCasco = recursos.casco() <= 0;
        boolean caido = recursos.vida() <= 0;
        if (!semAr && !semCasco && !caido) {
            return;
        }
        if (missao != null) {
            fracassar(caido ? "Você foi derrubado." : semAr ? "O oxigênio do traje acabou."
                    : "O casco da Jangada não resistiu.");
            return;
        }
        recursos.recuperar();
        if (semAr || caido) {
            chefao = null;
            fenomenos.limpar();
            clima.comecar(Clima.Tipo.CALMO);
            voltarAoAssento();
            nave.rampa = 0;
            nave.porta = 0;
            avisar("Resgate de emergência: você voltou para a nave", 3);
        } else {
            avisar("Reparo de emergência no casco", 3);
        }
    }

    /** 0 e o sol de dia; 1, o sol baixo que faz a noite na Base Ares. */
    private void acertarSol(double quantoNoite) {
        Vetor3 base = mapa.relevo().sitio("ares").direcao;
        Vetor3 solNoite = base.copia().escalar(-0.42).somar(Relevo.leste(base), 0.9).normalizar();
        ambiente.sol.set(Mapa.SOL_DE_DIA).misturar(solNoite, quantoNoite).normalizar();
    }

    private void atualizarAmbiente(double dt) {
        boolean aPe = jogadorVisivel();
        Vetor3 foco = centroDaAcao();
        ambiente.atualizar(dt, relogio, vista.posicao, foco,
                () -> som.tocar("lowFrequency_explosion_000", 0.55f, 0.7f));
        ambiente.apagarLampadas();
        if (aPe && ambiente.escuro > 0.15) {
            // Lanterna do capacete.
            ambiente.lampadas[0].set(jogador.posicao).somar(jogador.cima, 2).somar(jogador.rumo, 0.5);
            ambiente.farol = ambiente.escuro * 1.5;
            ambiente.farolDirecao.set(jogador.rumo).somar(jogador.cima, -0.3).normalizar();
            ambiente.lampadasCor[0].r = (float) (ambiente.escuro * 0.7);
            ambiente.lampadasCor[0].g = (float) (ambiente.escuro * 0.5);
            ambiente.lampadasCor[0].b = (float) (ambiente.escuro * 0.32);
        } else if (modo == Modo.CARRO && ambiente.escuro > 0.15) {
            // Farois do carro.
            ambiente.lampadas[0].set(carro.posicao).somar(carro.cima, 1.7).somar(carro.rumo, 2.6);
            ambiente.farol = ambiente.escuro * 2.2;
            ambiente.farolDirecao.set(carro.rumo).somar(carro.cima, -0.22).normalizar();
            ambiente.lampadasCor[0].r = (float) (ambiente.escuro * 0.55);
            ambiente.lampadasCor[0].g = (float) (ambiente.escuro * 0.46);
            ambiente.lampadasCor[0].b = (float) (ambiente.escuro * 0.32);
        } else if (modo == Modo.PILOTO && ambiente.escuro > 0.15 && nave.altura() < 90) {
            ambiente.lampadas[0].set(nave.posicao);
            ambiente.farol = ambiente.escuro * 5;
            ambiente.farolDirecao.set(nave.posicao).normalizar().escalar(-1);
        }
    }

    // ------------------------------------------------------------ camera
    private void atualizarCamera(double dt) {
        estreito = vista.largura < vista.altura * 0.8;
        double campo;
        double perto;
        if (modo == Modo.PILOTO) {
            campo = cameraDaNave(dt);
            perto = Mat.limitar(nave.altura() * 0.004, 0.4, 3);
        } else if (mostrandoInterior()) {
            campo = cameraDentro();
            perto = 0.08;
        } else if (modo == Modo.CENA) {
            campo = cameraDaRampa();
            perto = 0.3;
        } else if (modo == Modo.CARRO) {
            campo = cameraDoCarro();
            perto = 0.3;
        } else {
            campo = cameraFora();
            perto = 0.2;
        }
        double calor = tela == Tela.JOGO ? 1 : 0;
        if (!ambiente.calma) {
            double forca = (tremor * 0.5 + ambiente.po * 0.05 + ambiente.raio * 0.1) * calor;
            double escala = modo == Modo.PILOTO ? 1 : 0.12;
            vista.posicao.somar(vista.direita().copia(), Math.sin(relogio * 71) * Math.sin(relogio * 9.1) * forca
                    * escala);
            vista.posicao.somar(vista.topo().copia(), Math.cos(relogio * 63) * Math.sin(relogio * 7.3) * forca
                    * escala);
        }
        vista.campoDeVisao = Mat.misturar(vista.campoDeVisao, campo + (estreito ? 8 : 0), Mat.suave(7, dt));
        vista.perto = perto;
        vista.longe = 40000;
        vista.atualizar();
    }

    private double cameraDaNave(double dt) {
        giroDaCameraDaNave.aproximar(nave.giro, Mat.suave(6.5, dt));
        double extra = Mat.rampa(80, 600, nave.velocidade());
        Vetor3 posicao = giroDaCameraDaNave.girar(new Vetor3(0, 8, 33 + extra * 5)).somar(nave.posicao);
        Giro giro = giroDaCameraDaNave.copia().vezes(new Giro().deEixo(1, 0, 0, -0.14));
        double peso = 0;
        if (nave.modo() == Nave.Modo.POUSADA) {
            peso = 1;
        } else if (nave.modo() == Nave.Modo.POUSANDO) {
            peso = Mat.rampa(0.45, 1, nave.progresso());
        } else if (nave.modo() == Nave.Modo.DECOLANDO) {
            peso = 1 - Mat.rampa(0, 0.7, nave.progresso());
        }
        Corpo corpo = mapa.corpoDe(nave.posicao);
        if (peso > 0) {
            Vetor3 cima = corpo.cima(nave.posicao, new Vetor3());
            Vetor3 tras = nave.giro.girar(new Vetor3(0, 0, 1)).noPlano(cima).normalizar();
            Giro.eixo(cima, orbitaYaw).girar(tras);
            Vetor3 orbita = nave.posicao.copia().somar(tras, Math.cos(orbitaAlto) * 36)
                    .somar(cima, Math.sin(orbitaAlto) * 36);
            if (corpo.altura(orbita) < 2.2) {
                corpo.colocar(orbita, 2.2);
            }
            double teto = mapa.telhadoPerto(orbita, 1);
            if (teto > 0 && corpo.altura(orbita) < teto + 1.5) {
                corpo.colocar(orbita, teto + 1.5);
            }
            posicao.misturar(orbita, peso);
            giro.aproximar(Giro.olhar(orbita, nave.posicao.copia().somar(cima, 0.5), cima), peso);
        }
        if (corpo != mapa.estacao() && corpo.altura(posicao) < 2.5) {
            corpo.colocar(posicao, 2.5);
        }
        vista.posicao.set(posicao);
        vista.giro.set(giro);
        vista.atualizar();
        return 62 + (nave.modo() == Nave.Modo.VOANDO ? extra * 11 : 0);
    }

    private double cameraDentro() {
        Vetor3 cabeca = sala.posicao.copia().somar(0, 1.6, 0);
        Vetor3 direcao = new Vetor3(-Math.sin(dentroYaw) * Math.cos(dentroAlto), -Math.sin(dentroAlto),
                -Math.cos(dentroYaw) * Math.cos(dentroAlto));
        Vetor3 p = Sala.limitarCamera(cabeca.copia().somar(direcao, -3.7).somar(0, 0.25, 0));
        // Encostada numa parede, a camera sobe para olhar por cima em vez de entrar no capacete.
        double perto = Math.max(0, 2.2 - Math.hypot(p.x - cabeca.x, p.z - cabeca.z));
        p = Sala.limitarCamera(p.somar(0, perto * 0.75, 0));
        // Quanto mais perto a camera, mais ela mira o proprio astronauta, para ele nao sair do quadro.
        Vetor3 alvo = cabeca.somar(direcao, 2.6 * (1 - Math.min(1, perto / 1.6))).somar(0, -0.25 * perto, 0);
        Vetor3 olho = nave.paraMundo(p.x, p.y + br.unifor.resgateorbital.gdx.render.NaveView.PISO, p.z);
        Vetor3 mira = nave.paraMundo(alvo.x, alvo.y + br.unifor.resgateorbital.gdx.render.NaveView.PISO, alvo.z);
        vista.posicao.set(olho);
        vista.giro.set(Giro.olhar(olho, mira, nave.giro.cima()));
        vista.atualizar();
        return 70;
    }

    /** A camera nao pode ficar dentro do casco, de uma construcao ou debaixo do chao. */
    private boolean cameraBloqueada(Vetor3 p) {
        if (mapa.dentroDeSolido(p, 0.35)) {
            return true;
        }
        return nave.bloqueia(p, 0.35);
    }

    private double distanciaDaCamera = 6.6;
    /** Quanto a camera ja passou para o modo de dentro de um abrigo, de 0 a 1. */
    private double naSala;
    private Abrigo ultimaSala;

    private double cameraFora() {
        Corpo corpo = mapa.corpoDe(jogador.posicao);
        Vetor3 cima = corpo.cima(jogador.posicao, new Vetor3());
        frenteDaCamera.noPlano(cima).normalizar();
        Vetor3 cabeca = jogador.posicao.copia().somar(cima, 1.75);
        Vetor3 direcao = frenteDaCamera.copia().escalar(Math.cos(foraAlto)).somar(cima, -Math.sin(foraAlto));
        Vetor3 direita = frenteDaCamera.copia().vetorial(cima).normalizar();
        Abrigo sala = abrigoDoJogador();
        double maxima = estreito ? 8.5 : 6.6;
        double lado = estreito ? 0.2 : 0.75;
        Vetor3 p = new Vetor3();
        // Anda do astronauta para tras e para antes do primeiro obstaculo: nunca fica do outro lado da parede.
        double livre = 1.4;
        for (double d = 1.4; d <= maxima + 1e-6; d += 0.3) {
            if (cameraBloqueada(p.set(cabeca).somar(direcao, -d).somar(direita, lado))) {
                break;
            }
            livre = d;
        }
        // Aproxima na hora e se afasta devagar, sem solavancos.
        distanciaDaCamera = livre < distanciaDaCamera ? livre
                : Mat.misturar(distanciaDaCamera, livre, Mat.suave(3, quadroDt));
        p.set(cabeca).somar(direcao, -distanciaDaCamera).somar(direita, lado);
        if (corpo.altura(p) < 0.5) {
            corpo.colocar(p, 0.5);
        }
        // Dentro de um abrigo a camera nao para nas paredes: elas saem do desenho. A passagem e gradual.
        if (sala != null) {
            ultimaSala = sala;
        }
        naSala = Mat.misturar(naSala, sala != null ? 1 : 0, Mat.suave(5, quadroDt));
        if (ultimaSala != null && naSala > 0.002 && cabeca.distancia2(ultimaSala.posicao) < 200) {
            Vetor3 deDentro = cabeca.copia().somar(direcao, -4.4).somar(direita, 0.35);
            if (corpo.altura(deDentro) < 0.6) {
                corpo.colocar(deDentro, 0.6);
            }
            p.misturar(deDentro, naSala);
        }
        Vetor3 alvo = cabeca.somar(direcao, Mat.misturar(5, 2.5, naSala))
                .somar(direita, estreito ? 0.2 : Mat.misturar(0.55, 0.3, naSala));
        vista.posicao.set(p);
        vista.giro.set(Giro.olhar(p, alvo, cima));
        vista.atualizar();
        return 62;
    }

    private double cameraDaRampa() {
        Corpo corpo = mapa.corpoDe(nave.posicao);
        Vetor3 cima = corpo.cima(nave.posicao, new Vetor3());
        double[][] pontos = {{12, 0.2, 25}, {-12, 0.2, 25}, {0, 5, 31}, {14, 11, 22}};
        Vetor3 p = null;
        for (double[] k : pontos) {
            p = nave.paraMundo(k[0], k[1], k[2]);
            if (corpo.altura(p) < 1.6) {
                corpo.colocar(p, 1.6);
            }
            if (!mapa.dentroDeSolido(p, 1.5)) {
                break;
            }
        }
        vista.posicao.set(p);
        vista.giro.set(Giro.olhar(p, nave.paraMundo(0, -1.7, 8), cima));
        vista.atualizar();
        return 56;
    }

    // ------------------------------------------------------------ marcadores
    public List<Marca> marcas() {
        List<Marca> lista = new ArrayList<>();
        if (mostrandoInterior() || modo == Modo.CENA || tela != Tela.JOGO) {
            return lista;
        }
        Vetor3 aqui = modo == Modo.FORA || modo == Modo.CARRO ? jogador.posicao : nave.posicao;
        boolean alto = mapa.corpoDe(aqui) == mapa.marte() && aqui.tamanho() - Relevo.RAIO > 900;
        boolean mudo = semSinal();
        String alvoLocal = null;
        if (missao != null && !mudo) {
            Historia.Passo p = missao.passo();
            switch (p.tipo()) {
                case POUSAR, ENTREGAR -> alvoLocal = p.local();
                case RESGATAR -> p.npcs().stream().map(equipe::buscar)
                        .filter(t -> t != null && t.estado == Tripulante.Estado.ESPERANDO)
                        .forEach(t -> lista.add(new Marca(t.nome, t.posicao.copia().somar(t.cima, 2.4), true)));
                case USAR -> interativos.stream().filter(i -> missao.espera(i.id))
                        .forEach(i -> lista.add(new Marca(i.rotulo, i.posicao.copia()
                                .somar(mapa.corpoDe(i.posicao).cima(i.posicao, new Vetor3()), 2.6), true)));
                case PULSAR -> zeladores.stream().filter(z -> z.desligado == 0 && z.acordado)
                        .forEach(z -> lista.add(new Marca("Ciborgue", z.posicao.copia().somar(z.cima, 2.4), true)));
                default -> {
                }
            }
            if (lista.isEmpty() && p.tipo() != Historia.TipoPasso.ORBITA && modo == Modo.PILOTO && alvoLocal == null
                    && nave.modo() == Nave.Modo.VOANDO) {
                alvoLocal = missao.capitulo().local();
            }
        } else if (missao == null && campanha.proximo() != null) {
            alvoLocal = campanha.proximo().local();
        }
        if (modo == Modo.FORA && jogador.posicao.distancia(carro.posicao) > 25
                && jogador.posicao.distancia(carro.posicao) < 400) {
            lista.add(new Marca("Carro", carro.posicao.copia().somar(carro.cima, 3), false));
        }
        if (modo == Modo.FORA || modo == Modo.CARRO) {
            double longe = jogador.posicao.distancia(nave.posicao);
            boolean alvo = missao != null && (missao.passo().tipo() == Historia.TipoPasso.EMBARCAR
                    || tarefaNaNave() != null);
            if (longe > 22 || alvo) {
                lista.add(new Marca("Jangada", nave.posicao, alvo));
            }
        }
        if (tempoDoSinal > 0 && modo == Modo.FORA) {
            for (Interativo i : interativos) {
                if (i.id.equals(sinal) && !campanha.temSegredo(i.id)) {
                    lista.add(new Marca("Sinal estranho", i.posicao.copia()
                            .somar(mapa.corpoDe(i.posicao).cima(i.posicao, new Vetor3()), 2), true));
                }
            }
        }
        if (!mudo) {
            for (Local l : mapa.locais()) {
                boolean alvo = l.id.equals(alvoLocal);
                Vetor3 p = l.pista().posicao.copia().somar(l.pista().cima, 8);
                double d = p.distancia(aqui);
                if (d < 90 || l.id.equals("cristais") && !alto && d > 900) {
                    continue;
                }
                if (alvo || alto && !escondidoPeloPlaneta(p) || !alto && d < 900) {
                    lista.add(new Marca(l.nome, p, alvo));
                }
            }
        }
        return lista;
    }

    private boolean escondidoPeloPlaneta(Vetor3 p) {
        Vetor3 d = p.copia().subtrair(vista.posicao);
        double t = -vista.posicao.ponto(d) / d.tamanho2();
        return t > 0 && t < 1 && vista.posicao.copia().somar(d, t).tamanho() < Relevo.RAIO - 60;
    }

    // ------------------------------------------------------------ para os testes automaticos
    /** Aponta a camera a pe para um ponto. */
    public void olharPara(Vetor3 alvo) {
        frenteDaCamera.set(alvo).subtrair(jogador.posicao);
    }

    public void virarCameraDeDentro(double yaw) {
        dentroYaw = yaw;
    }
}
