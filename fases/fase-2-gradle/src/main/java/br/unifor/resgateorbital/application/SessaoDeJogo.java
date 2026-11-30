package br.unifor.resgateorbital.application;

import br.unifor.resgateorbital.domain.*;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;

public final class SessaoDeJogo {
    private static final float PASSO_MAXIMO = .05f;
    private static final float ALCANCE_RESGATE = 2.5f;
    private static final float ALCANCE_INTERACAO = 3f;
    private static final float ALCANCE_NAVE = 4f;
    private final OfertaDeMissao oferta;
    private final ObjetivoDeResgate objetivo;
    private final Dificuldade dificuldade;
    private final long semente;
    private final Random random;
    private final Terreno terreno;
    private final List<Passageiro> passageiros = new ArrayList<>();
    private final List<Alien> aliens = new ArrayList<>();
    private final List<Objeto> objetos = new ArrayList<>();
    private final Set<Imprevisto> imprevistos = new HashSet<>();
    private final Map<Imprevisto, Float> imprevistosTemporizados = new EnumMap<>(Imprevisto.class);
    private final List<Consumer<EventoJogo>> ouvintes = new ArrayList<>();

    private Vetor3 jogadorPosicao = Vetor3.ZERO;
    private Vetor3 jogadorVelocidade = Vetor3.ZERO;
    private Vetor3 navePosicao = Vetor3.ZERO;
    private Vetor3 naveVelocidade = Vetor3.ZERO;
    private EstadoJogador estado = EstadoJogador.NA_NAVE;
    private EtapaDaMissao etapa = EtapaDaMissao.DECOLAGEM;
    private StatusPartida status = StatusPartida.EM_ANDAMENTO;
    private float orientacao, combustivel = 100, combustivelMaximo = 100, distanciaRestante;
    private float energia = 100, oxigenio = 100, tempoDecorrido, movimentoFrente, movimentoLateral;
    private float impulso, tempoTropeco, tempoSemOxigenio, tempoSemEnergia, tempoContatoAlien, tempoAtaque;
    private float falhaMotorRestante, vazamentoCombustivelRestante;
    private int casco = 100, cascoMaximo = 100, vida = 100, pontuacao, creditosRover;
    private int nivelTremPouso, nivelAquecedor;
    private boolean correndo, ancorada, mapaRevelado, noite, noChao = true;
    private boolean imprevistosAtivos = true;
    private boolean sensoresComPoeira, comunicacaoPerdida, tempestadeAtiva;
    private boolean quedaDeRochasPendente, deslizamentoPendente;

    public static SessaoDeJogo nova(OfertaDeMissao oferta, Dificuldade dificuldade,
                                    Map<Melhoria, Integer> melhorias, long semente) {
        return nova(oferta, dificuldade, melhorias, semente, true);
    }

    public static SessaoDeJogo nova(OfertaDeMissao oferta, Dificuldade dificuldade,
                                    Map<Melhoria, Integer> melhorias, long semente, boolean imprevistosAtivos) {
        SessaoDeJogo sessao = new SessaoDeJogo(oferta, dificuldade, melhorias, semente, new Random(semente));
        sessao.imprevistosAtivos = imprevistosAtivos;
        if (imprevistosAtivos) sessao.iniciarImprevistoDaEtapa(EtapaDaMissao.DECOLAGEM);
        return sessao;
    }

    public SessaoDeJogo(OfertaDeMissao oferta, Dificuldade dificuldade, Map<Melhoria, Integer> melhorias,
                        long semente, Random random) {
        this.oferta = Objects.requireNonNull(oferta);
        this.objetivo = ObjetivoDeResgate.para(oferta.tipo());
        this.dificuldade = Objects.requireNonNull(dificuldade);
        this.semente = semente;
        this.random = Objects.requireNonNull(random);
        this.terreno = new TerrenoPorSemente(semente, oferta.local());
        Map<Melhoria, Integer> niveis = melhorias == null ? Map.of() : Map.copyOf(melhorias);
        combustivelMaximo += 25 * niveis.getOrDefault(Melhoria.TANQUE, 0);
        combustivel = combustivelMaximo;
        cascoMaximo += 25 * niveis.getOrDefault(Melhoria.CASCO, 0);
        casco = cascoMaximo;
        nivelTremPouso = niveis.getOrDefault(Melhoria.TREM_DE_POUSO, 0);
        nivelAquecedor = niveis.getOrDefault(Melhoria.AQUECEDOR, 0);
        navePosicao = new Vetor3(0, terreno.alturaEm(0, 0) + 3, 0);
        criarPassageiros();
        criarAliens();
        criarObjetos();
    }

    private void criarPassageiros() {
        int quantidade = switch (oferta.tipo()) { case TRANSPORTE -> 2; case RESGATE -> 3; case EVACUACAO -> 5; };
        TipoPassageiro[] tipos = switch (oferta.tipo()) {
            case TRANSPORTE -> new TipoPassageiro[]{
                    oferta.local() == Local.DEIMOS ? TipoPassageiro.CIENTISTA : TipoPassageiro.ASTRONAUTA,
                    TipoPassageiro.ENGENHEIRO};
            case RESGATE -> new TipoPassageiro[]{TipoPassageiro.PROFESSOR, TipoPassageiro.ENGENHEIRO, TipoPassageiro.CIENTISTA};
            case EVACUACAO -> new TipoPassageiro[]{TipoPassageiro.PROFESSOR, TipoPassageiro.ENGENHEIRO,
                    TipoPassageiro.ASTRONAUTA, TipoPassageiro.CIENTISTA, TipoPassageiro.ASTRONAUTA};
        };
        for (int i = 0; i < quantidade; i++) {
            float x = random.nextFloat() * .5f - .25f, z = random.nextFloat() * .5f - .25f;
            passageiros.add(new Passageiro(i + 1, tipos[i], new Vetor3(x, terreno.alturaEm(x, z), z),
                    oferta.local().oxigenioIlimitadoDosResgatados() ? -1 : 180));
        }
    }

    private void criarAliens() {
        if (oferta.local() == Local.ESTACAO_ORBITAL) return;
        int quantidade = switch (dificuldade) { case FACIL -> 3; case NORMAL -> 5; case DIFICIL -> 8; };
        for (int i = 0; i < quantidade; i++) {
            float x = random.nextFloat() * 80 - 40, z = random.nextFloat() * 80 - 40;
            aliens.add(new Alien(i + 1, new Vetor3(x, terreno.alturaEm(x, z), z), 30));
        }
    }

    private void criarObjetos() {
        for (int i = 0; i < 3; i++) {
            float x = random.nextFloat() * 70 - 35, z = random.nextFloat() * 70 - 35;
            objetos.add(new Objeto(i + 1, TipoDeObjeto.GERADOR_CO2, new Vetor3(x, terreno.alturaEm(x, z), z)));
        }
        float x = random.nextFloat() * 12 - 6, z = random.nextFloat() * 12 - 6;
        objetos.add(new Objeto(4, TipoDeObjeto.ROVER, new Vetor3(x, terreno.alturaEm(x, z), z)));
        for (int i = 1; i <= 3; i++) {
            float zAsteroide = -oferta.local().distanciaDeViagem() * i / 4;
            objetos.add(new Objeto(50 + i, TipoDeObjeto.ASTEROIDE,
                    new Vetor3(0, navePosicao.y(), zAsteroide)));
        }
    }

    public void executar(Acao acao) {
        if (acao == null || status != StatusPartida.EM_ANDAMENTO || tempoTropeco > 0) return;
        if (acao instanceof Acao.Mover a) mover(a.frente(), a.lateral());
        else if (acao instanceof Acao.Girar a) orientacao = normalizar(orientacao + a.graus());
        else if (acao instanceof Acao.Correr a) correndo = a.ativo();
        else if (acao instanceof Acao.Pular) pular();
        else if (acao instanceof Acao.AlternarNave) alternarNave();
        else if (acao instanceof Acao.DecolarOuPousar) decolarOuPousar();
        else if (acao instanceof Acao.Impulso a && estado == EstadoJogador.PILOTANDO) impulso = limitar(a.intensidade(), 0, 1);
        else if (acao instanceof Acao.Ancorar && estado == EstadoJogador.POUSADO && oferta.local().exigeAncoragem()) {
            ancorada = true;
            emitir(new EventoJogo.NaveAncorada());
        } else if (acao instanceof Acao.Resgatar) resgatar();
        else if (acao instanceof Acao.Atacar) atacar();
        else if (acao instanceof Acao.Interagir) interagir();
    }

    private void mover(float frente, float lateral) {
        if (estado == EstadoJogador.PILOTANDO) {
            movimentoFrente = limitar(frente, -1, 1);
            movimentoLateral = limitar(lateral, -1, 1);
        } else if (estado == EstadoJogador.A_PE) {
            movimentoFrente = limitar(frente, -1, 1);
            movimentoLateral = limitar(lateral, -1, 1);
        }
    }

    private void pular() {
        if (estado == EstadoJogador.A_PE && noChao) {
            jogadorVelocidade = new Vetor3(jogadorVelocidade.x(), oferta.local().velocidadeDePulo(), jogadorVelocidade.z());
            noChao = false;
        }
    }

    private void decolarOuPousar() {
        if (estado == EstadoJogador.PILOTANDO) {
            if (etapa != EtapaDaMissao.ATERRISSAGEM) return;
            float alturaChao = terreno.alturaEm(navePosicao.x(), navePosicao.z());
            if (navePosicao.y() > alturaChao + 3.1f) return;
            float limitePouso = oferta.local() == Local.POLO_SUL ? 5 : 8;
            float velocidade = naveVelocidade.comprimento();
            float fatorTremPouso = (float)Math.pow(.5, nivelTremPouso);
            int dano = velocidade > limitePouso ? Math.round((velocidade - limitePouso) * 4 * fatorTremPouso) : 0;
            if (dano > 0) {
                casco = Math.max(0, casco - dano);
                emitir(new EventoJogo.NaveDanificada(dano, casco));
            }
            navePosicao = new Vetor3(navePosicao.x(), alturaChao + 3, navePosicao.z());
            naveVelocidade = Vetor3.ZERO;
            impulso = 0;
            mudarEstado(EstadoJogador.POUSADO);
            emitir(new EventoJogo.NavePousou(dano));
            mudarEtapa(EtapaDaMissao.EMBARQUE);
            ancorada = !oferta.local().exigeAncoragem();
            if (casco == 0) falhar("casco");
            return;
        }
        if ((estado != EstadoJogador.NA_NAVE && estado != EstadoJogador.POUSADO)
                || (etapa != EtapaDaMissao.DECOLAGEM && etapa != EtapaDaMissao.EMBARQUE)) return;
        if (etapa == EtapaDaMissao.EMBARQUE && passageiros.stream().noneMatch(p -> p.situacao == SituacaoPassageiro.A_BORDO)) return;
        float custo = (10 + .5f * pessoasABordo()) * oferta.local().gravidade() * .2f;
        if (combustivel < custo) { emitir(new EventoJogo.SemCombustivel()); return; }
        combustivel -= custo;
        mudarEstado(EstadoJogador.PILOTANDO);
        emitir(new EventoJogo.NaveDecolou());
        impulso = 0;
        distanciaRestante = oferta.local().distanciaDeViagem();
        if (etapa == EtapaDaMissao.DECOLAGEM) mudarEtapa(EtapaDaMissao.DESLOCAMENTO);
        else mudarEtapa(EtapaDaMissao.RETORNO);
    }

    private void alternarNave() {
        if (estado == EstadoJogador.POUSADO || estado == EstadoJogador.NA_NAVE) {
            if (etapa != EtapaDaMissao.EMBARQUE) return;
            if (oferta.local().exigeAncoragem() && !ancorada) { emitir(new EventoJogo.NaveNaoAncorada()); return; }
            mudarEstado(EstadoJogador.A_PE);
            jogadorPosicao = new Vetor3(navePosicao.x(), terreno.alturaEm(navePosicao.x(), navePosicao.z()), navePosicao.z());
            jogadorVelocidade = Vetor3.ZERO;
            if (quedaDeRochasPendente) {
                quedaDeRochasPendente = false;
                danificarJogador(15);
            }
            if (deslizamentoPendente) {
                deslizamentoPendente = false;
                jogadorPosicao = jogadorPosicao.mais(new Vetor3(random.nextFloat() * 8 - 4, 0, random.nextFloat() * 8 - 4));
                danificarJogador(8);
            }
        } else if (estado == EstadoJogador.A_PE && etapa == EtapaDaMissao.EMBARQUE
                && jogadorPosicao.distancia(navePosicao) <= ALCANCE_NAVE) {
            for (Passageiro p : passageiros) if (p.situacao == SituacaoPassageiro.ACOMPANHANDO) p.situacao = SituacaoPassageiro.A_BORDO;
            mudarEstado(EstadoJogador.NA_NAVE);
        }
    }

    private void resgatar() {
        if (estado != EstadoJogador.A_PE || etapa != EtapaDaMissao.EMBARQUE) return;
        passageiros.stream().filter(p -> p.situacao == SituacaoPassageiro.AGUARDANDO
                        && p.posicao.distancia(jogadorPosicao) <= ALCANCE_RESGATE)
                .findFirst().ifPresent(p -> {
                    p.situacao = SituacaoPassageiro.ACOMPANHANDO;
                    emitir(new EventoJogo.PassageiroResgatado(p.id, p.tipo));
                });
    }

    private void atacar() {
        if (estado != EstadoJogador.A_PE || tempoAtaque > 0) return;
        tempoAtaque = .6f;
        aliens.stream().filter(a -> a.vida > 0 && a.posicao.distancia(jogadorPosicao) <= 2.5f).forEach(a -> {
            a.vida -= 15;
            if (a.vida <= 0) { pontuacao += 10; emitir(new EventoJogo.AlienDerrotado(a.id)); }
        });
    }

    private void interagir() {
        if (estado == EstadoJogador.NA_NAVE) {
            if (imprevistos.remove(Imprevisto.POEIRA_NOS_SENSORES))
                emitir(new EventoJogo.ImprevistoEncerrado(Imprevisto.POEIRA_NOS_SENSORES));
            sensoresComPoeira = false;
            if (imprevistos.remove(Imprevisto.VAZAMENTO_DE_COMBUSTIVEL)) {
                vazamentoCombustivelRestante = 0;
                emitir(new EventoJogo.ImprevistoEncerrado(Imprevisto.VAZAMENTO_DE_COMBUSTIVEL));
            }
            if (oferta.local() == Local.BASE_ARES || oferta.local() == Local.ESTACAO_ORBITAL) {
                combustivel = combustivelMaximo;
                casco = cascoMaximo;
                energia = 100;
            }
            return;
        }
        if (estado != EstadoJogador.A_PE) return;
        for (Objeto objeto : objetos) if (objeto.ativo && objeto.posicao.distancia(jogadorPosicao) <= ALCANCE_INTERACAO) {
        if (objeto.tipo == TipoDeObjeto.GERADOR_CO2) {
                objeto.ativo = false;
                float coletado = Math.min(25, combustivelMaximo - combustivel);
                combustivel = Math.min(combustivelMaximo, combustivel + 25);
                emitir(new EventoJogo.CombustivelColetado(coletado));
            } else if (objeto.tipo == TipoDeObjeto.ROVER) {
                objeto.ativo = false;
                mapaRevelado = true;
                creditosRover += 50;
                emitir(new EventoJogo.DadosColetados(objeto.id));
            }
            return;
        }
    }

    public void atualizar(float deltaSegundos) {
        if (!Float.isFinite(deltaSegundos) || deltaSegundos <= 0 || status != StatusPartida.EM_ANDAMENTO) return;
        float restante = deltaSegundos;
        while (restante > 0 && status == StatusPartida.EM_ANDAMENTO) {
            float dt = Math.min(PASSO_MAXIMO, restante);
            restante -= dt;
            atualizarPasso(dt);
        }
    }

    private void atualizarPasso(float dt) {
        tempoDecorrido += dt;
        tempoAtaque = Math.max(0, tempoAtaque - dt);
        tempoContatoAlien = Math.max(0, tempoContatoAlien - dt);
        if (tempoTropeco > 0) tempoTropeco = Math.max(0, tempoTropeco - dt);
        boolean noiteAgora = tempoDecorrido % 240 >= 150;
        if (noiteAgora != noite) {
            noite = noiteAgora;
            emitir(noite ? new EventoJogo.Anoiteceu() : new EventoJogo.Amanheceu());
        }

        atualizarImprevistos(dt);
        if (imprevistos.contains(Imprevisto.VAZAMENTO_DE_COMBUSTIVEL))
            combustivel = Math.max(0, combustivel - dt);
        if (noite && oferta.local().tipo() == TipoDeLocal.REGIAO_MARTE && estado == EstadoJogador.A_PE) {
            float gasto = .2f * (imprevistos.contains(Imprevisto.FRIO_EXTREMO) ? 2 : 1);
            energia = Math.max(0, energia - gasto * dt * (float)Math.pow(.5, nivelAquecedor));
            if (energia == 0) {
                tempoSemEnergia += dt;
                if (tempoSemEnergia >= 1) {
                    tempoSemEnergia -= 1;
                    danificarJogador(5);
                }
            } else {
                tempoSemEnergia = 0;
            }
        } else if (!noite && (estado == EstadoJogador.POUSADO || estado == EstadoJogador.A_PE)
                && oferta.local() != Local.PLANICIE_HELLAS) {
            energia = Math.min(100, energia + .5f * dt);
        }

        EstadoDaSessao.valueOf(estado.name()).atualizar(this, dt);
        atualizarPassageiros(dt);
        if (vida <= 0) falhar("vida");
        else if (casco <= 0) falhar("casco");
    }

    private void atualizarNave(float dt) {
        float velocidadeAnterior = naveVelocidade.comprimento();
        naveVelocidade = new Vetor3(naveVelocidade.x(), movimentoFrente * 8, naveVelocidade.z());
        orientacao = normalizar(orientacao - movimentoLateral * 60 * dt);
        if (impulso > 0 && combustivel > 0) {
            Vetor3 frente = frente(orientacao);
            float fatorMotor = falhaMotorRestante > 0 ? .5f : 1;
            naveVelocidade = naveVelocidade.mais(frente.vezes(25 * impulso * dt * fatorMotor));
            float velocidade = naveVelocidade.comprimento();
            if (velocidade > 25) naveVelocidade = naveVelocidade.vezes(25 / velocidade);
            combustivel = Math.max(0, combustivel - impulso * dt);
            if (combustivel == 0) { impulso = 0; emitir(new EventoJogo.SemCombustivel()); }
        }
        navePosicao = navePosicao.mais(naveVelocidade.vezes(dt));
        float alturaMinima = terreno.alturaEm(navePosicao.x(), navePosicao.z()) + 3;
        navePosicao = new Vetor3(navePosicao.x(), limitar(navePosicao.y(), alturaMinima, 120), navePosicao.z());
        naveVelocidade = naveVelocidade.vezes(Math.max(0, 1 - oferta.local().arrastoDaNave() * dt));
        if (etapa == EtapaDaMissao.DESLOCAMENTO || etapa == EtapaDaMissao.RETORNO) {
            distanciaRestante = Math.max(0, distanciaRestante - naveVelocidade.comprimento() * dt);
            if (distanciaRestante == 0) {
                naveVelocidade = Vetor3.ZERO;
                impulso = 0;
                if (etapa == EtapaDaMissao.DESLOCAMENTO) {
                    navePosicao = new Vetor3(0, terreno.alturaEm(0, 0) + 3, 0);
                    mudarEtapa(EtapaDaMissao.ATERRISSAGEM);
                } else concluir();
            }
        }
        if (velocidadeAnterior > 0 && combustivel == 0 && naveVelocidade.comprimento() < .1f
                && estado == EstadoJogador.PILOTANDO) falhar("combustivel");
        for (Objeto objeto : objetos) {
            if (objeto.ativo && objeto.tipo == TipoDeObjeto.ASTEROIDE
                    // A colisao vale no plano do voo: subir por causa do relevo nao livra a nave.
                    && Math.hypot(objeto.posicao.x() - navePosicao.x(), objeto.posicao.z() - navePosicao.z()) < 3) {
                objeto.ativo = false;
                casco = Math.max(0, casco - 10);
                emitir(new EventoJogo.NaveDanificada(10, casco));
            }
        }
    }

    private void atualizarJogador(float dt) {
        boolean comFerido = passageiros.stream().anyMatch(p -> p.situacao == SituacaoPassageiro.ACOMPANHANDO
                && p.condicao == CondicaoPassageiro.FERIDO);
        float maximo = 5 * (correndo ? 1.6f : 1) * (comFerido ? .7f : 1);
        float atrito = oferta.local().atrito();
        float aceleracao = maximo / (.25f / atrito);
        float rad = (float)Math.toRadians(orientacao);
        float alvoX = (float)-Math.sin(rad) * movimentoFrente + (float)Math.cos(rad) * movimentoLateral;
        float alvoZ = (float)-Math.cos(rad) * movimentoFrente - (float)Math.sin(rad) * movimentoLateral;
        Vetor3 alvo = new Vetor3(alvoX, 0, alvoZ);
        if (alvo.comprimento() > 1) alvo = alvo.vezes(1 / alvo.comprimento());
        Vetor3 velocidadeAlvo = alvo.vezes(maximo);
        // A aceleracao vale so no plano: a subida e a queda dependem apenas da gravidade.
        Vetor3 plana = aproximar(new Vetor3(jogadorVelocidade.x(), 0, jogadorVelocidade.z()), velocidadeAlvo,
                aceleracao * dt);
        float vertical = noChao ? 0 : jogadorVelocidade.y() - oferta.local().gravidade() * dt;
        jogadorVelocidade = new Vetor3(plana.x(), vertical, plana.z());
        Vetor3 anterior = jogadorPosicao;
        jogadorPosicao = jogadorPosicao.mais(jogadorVelocidade.vezes(dt));
        jogadorPosicao = new Vetor3(limitar(jogadorPosicao.x(), -100, 100), jogadorPosicao.y(), limitar(jogadorPosicao.z(), -100, 100));
        float chao = terreno.alturaEm(jogadorPosicao.x(), jogadorPosicao.z());
        if (noChao || jogadorPosicao.y() <= chao) {
            if (!noChao && jogadorVelocidade.y() < -6) {
                tempoTropeco = .8f;
                emitir(new EventoJogo.JogadorCambaleou());
            }
            jogadorPosicao = new Vetor3(jogadorPosicao.x(), chao, jogadorPosicao.z());
            jogadorVelocidade = new Vetor3(jogadorVelocidade.x(), 0, jogadorVelocidade.z());
            noChao = true;
        }
        for (Passageiro p : passageiros) if (p.situacao == SituacaoPassageiro.ACOMPANHANDO) {
            p.posicao = anterior.mais(p.posicao.menos(anterior).vezes(.85f)).mais(jogadorVelocidade.vezes(dt));
        }
        oxigenio = Math.max(0, oxigenio - .5f * dt);
        if (oxigenio == 0) {
            tempoSemOxigenio += dt;
            if (tempoSemOxigenio >= .2f) {
                int dano = (int)(tempoSemOxigenio / .2f);
                tempoSemOxigenio %= .2f;
                danificarJogador(dano);
            }
        }
        atualizarAliens(dt);
    }

    private void atualizarAliens(float dt) {
        for (Alien alien : aliens) {
            if (alien.vida <= 0) continue;
            Vetor3 diferenca = jogadorPosicao.menos(alien.posicao);
            float distancia = diferenca.comprimento();
            if (distancia <= 1.5f) {
                if (tempoContatoAlien == 0) { tempoContatoAlien = 1; danificarJogador(10); }
            } else if (distancia > 0) {
                Vetor3 movimento = diferenca.vezes(Math.min(1, 2 * dt / distancia));
                alien.posicao = alien.posicao.mais(movimento);
            }
        }
    }

    private void atualizarPassageiros(float dt) {
        if (oferta.local().oxigenioIlimitadoDosResgatados()) return;
        for (Passageiro p : passageiros) {
            if (p.situacao != SituacaoPassageiro.AGUARDANDO || p.oxigenio < 0) continue;
            p.oxigenio = Math.max(0, p.oxigenio - dt);
            if (p.oxigenio == 0) {
                p.tempoSemOxigenio += dt;
                p.condicao = CondicaoPassageiro.SEM_OXIGENIO;
                if (p.tempoSemOxigenio >= 60) {
                    p.situacao = SituacaoPassageiro.PERDIDO;
                    emitir(new EventoJogo.PassageiroPerdido(p.id));
                    if (oferta.tipo() == TipoMissao.EVACUACAO) falhar("evacuacao");
                }
            }
        }
    }

    private void concluir() {
        long aBordo = passageiros.stream().filter(p -> p.situacao == SituacaoPassageiro.A_BORDO).count();
        if (!objetivo.cumprido(aBordo, passageiros.size())) { falhar("evacuacao"); return; }
        int pontosPassageiros = passageiros.stream().filter(p -> p.situacao == SituacaoPassageiro.A_BORDO)
                .mapToInt(p -> p.tipo.pontos()).sum();
        pontuacao = Math.max(0, pontosPassageiros + pontuacao + (int)combustivel - (int)(tempoDecorrido / 10));
        int creditos = oferta.creditos() + pontosPassageiros / 2 + creditosRover;
        status = StatusPartida.VITORIA;
        emitir(new EventoJogo.MissaoConcluida(pontuacao, creditos));
    }

    private void falhar(String motivo) {
        if (status != StatusPartida.EM_ANDAMENTO) return;
        status = StatusPartida.DERROTA;
        emitir(new EventoJogo.MissaoFalhou(motivo));
    }

    private void danificarJogador(int dano) {
        vida = Math.max(0, vida - dano);
        emitir(new EventoJogo.JogadorDanificado(dano, vida));
        if (vida == 0) falhar("vida");
    }

    private int pessoasABordo() {
        return 1 + (int)passageiros.stream().filter(p -> p.situacao == SituacaoPassageiro.A_BORDO).count();
    }
    private void mudarEstado(EstadoJogador novo) {
        EstadoJogador anterior = estado; estado = novo;
        movimentoFrente = 0;
        movimentoLateral = 0;
        emitir(new EventoJogo.EstadoMudou(anterior, novo));
    }
    private void mudarEtapa(EtapaDaMissao nova) {
        etapa = nova;
        emitir(new EventoJogo.EtapaMudou(nova));
        if (imprevistosAtivos) iniciarImprevistoDaEtapa(nova);
    }

    private void iniciarImprevistoDaEtapa(EtapaDaMissao etapaDaTentativa) {
        float chance = switch (dificuldade) { case FACIL -> .20f; case NORMAL -> .35f; case DIFICIL -> .50f; };
        if (random.nextFloat() >= chance) return;
        List<Imprevisto> candidatos = switch (etapaDaTentativa) {
            case DECOLAGEM -> List.of(Imprevisto.FALHA_NO_MOTOR);
            case DESLOCAMENTO -> List.of(Imprevisto.TEMPESTADE_DE_POEIRA, Imprevisto.CHUVA_DE_ASTEROIDES,
                    Imprevisto.VAZAMENTO_DE_COMBUSTIVEL);
            case ATERRISSAGEM -> List.of(Imprevisto.TEMPESTADE_DE_POEIRA, Imprevisto.POEIRA_NOS_SENSORES,
                    Imprevisto.QUEDA_DE_ROCHAS, Imprevisto.DESLIZAMENTO);
            case EMBARQUE -> List.of(Imprevisto.TEMPESTADE_DE_POEIRA, Imprevisto.POEIRA_NOS_SENSORES,
                    Imprevisto.QUEDA_DE_ROCHAS, Imprevisto.DESLIZAMENTO, Imprevisto.PERDA_DE_COMUNICACAO,
                    Imprevisto.PASSAGEIRO_FERIDO, Imprevisto.FRIO_EXTREMO);
            case RETORNO -> List.of(Imprevisto.FALHA_NO_MOTOR, Imprevisto.CHUVA_DE_ASTEROIDES,
                    Imprevisto.VAZAMENTO_DE_COMBUSTIVEL, Imprevisto.FRIO_EXTREMO);
        };
        List<Imprevisto> disponiveis = candidatos.stream()
                .filter(i -> !imprevistos.contains(i))
                .filter(i -> i != Imprevisto.FRIO_EXTREMO || (oferta.local() == Local.POLO_SUL && noite))
                .toList();
        if (disponiveis.isEmpty()) return;
        List<Imprevisto> sorteio = new ArrayList<>();
        for (Imprevisto candidato : disponiveis) {
            int peso = pesoLocal(candidato, oferta.local());
            for (int i = 0; i < peso; i++) sorteio.add(candidato);
        }
        Imprevisto escolhido = sorteio.get(random.nextInt(sorteio.size()));
        imprevistos.add(escolhido);
        emitir(new EventoJogo.ImprevistoIniciado(escolhido));
        switch (escolhido) {
            case FALHA_NO_MOTOR -> { falhaMotorRestante = 8; temporizar(escolhido, 8); }
            case TEMPESTADE_DE_POEIRA -> { tempestadeAtiva = true; temporizar(escolhido, 15); }
            case CHUVA_DE_ASTEROIDES -> {
                temporizar(escolhido, 15);
                Vetor3 direcao = naveVelocidade.comprimento() > 0
                        ? naveVelocidade.vezes(1 / naveVelocidade.comprimento()) : frente(orientacao);
                for (int i = 1; i <= 3; i++) {
                    objetos.add(new Objeto(100 + i, TipoDeObjeto.ASTEROIDE,
                            navePosicao.mais(direcao.vezes(8 * i))));
                }
            }
            case POEIRA_NOS_SENSORES -> sensoresComPoeira = true;
            case QUEDA_DE_ROCHAS -> {
                casco = Math.max(0, casco - 12);
                emitir(new EventoJogo.NaveDanificada(12, casco));
                if (estado == EstadoJogador.A_PE) danificarJogador(15);
                else quedaDeRochasPendente = true;
            }
            case DESLIZAMENTO -> {
                casco = Math.max(0, casco - 8);
                emitir(new EventoJogo.NaveDanificada(8, casco));
                if (estado == EstadoJogador.A_PE) {
                    jogadorPosicao = jogadorPosicao.mais(new Vetor3(random.nextFloat() * 8 - 4, 0, random.nextFloat() * 8 - 4));
                    danificarJogador(8);
                } else deslizamentoPendente = true;
            }
            case PERDA_DE_COMUNICACAO -> { comunicacaoPerdida = true; temporizar(escolhido, 20); }
            case VAZAMENTO_DE_COMBUSTIVEL -> vazamentoCombustivelRestante = Float.POSITIVE_INFINITY;
            case PASSAGEIRO_FERIDO -> passageiros.stream()
                    .filter(p -> p.situacao == SituacaoPassageiro.AGUARDANDO)
                    .findFirst().ifPresent(p -> p.condicao = CondicaoPassageiro.FERIDO);
            case FRIO_EXTREMO -> temporizar(escolhido, 20);
        }
    }

    private void temporizar(Imprevisto imprevisto, float duracao) {
        imprevistosTemporizados.put(imprevisto, duracao);
    }

    private static int pesoLocal(Imprevisto imprevisto, Local local) {
        return switch (imprevisto) {
            case FALHA_NO_MOTOR, FRIO_EXTREMO -> local == Local.POLO_SUL ? 3 : 1;
            case TEMPESTADE_DE_POEIRA -> local == Local.PLANICIE_HELLAS ? 3 : 1;
            case POEIRA_NOS_SENSORES -> local == Local.BASE_ARES ? 3 : 1;
            case QUEDA_DE_ROCHAS -> local == Local.VALLES_MARINERIS ? 3 : 1;
            case DESLIZAMENTO -> local == Local.OLYMPUS_MONS ? 3 : 1;
            case PERDA_DE_COMUNICACAO -> local == Local.VALLES_MARINERIS || local.tipo() == TipoDeLocal.LUA ? 3 : 1;
            case CHUVA_DE_ASTEROIDES, VAZAMENTO_DE_COMBUSTIVEL, PASSAGEIRO_FERIDO -> 1;
        };
    }

    private void atualizarImprevistos(float dt) {
        if (falhaMotorRestante > 0) falhaMotorRestante = Math.max(0, falhaMotorRestante - dt);
        if (Float.isFinite(vazamentoCombustivelRestante) && vazamentoCombustivelRestante > 0)
            vazamentoCombustivelRestante = Math.max(0, vazamentoCombustivelRestante - dt);
        var iterator = imprevistosTemporizados.entrySet().iterator();
        while (iterator.hasNext()) {
            var entrada = iterator.next();
            float restante = entrada.getValue() - dt;
            if (restante <= 0) {
                imprevistos.remove(entrada.getKey());
                if (entrada.getKey() == Imprevisto.PERDA_DE_COMUNICACAO) comunicacaoPerdida = false;
                if (entrada.getKey() == Imprevisto.TEMPESTADE_DE_POEIRA) tempestadeAtiva = false;
                emitir(new EventoJogo.ImprevistoEncerrado(entrada.getKey()));
                iterator.remove();
            } else entrada.setValue(restante);
        }
        if (vazamentoCombustivelRestante == 0 && imprevistos.remove(Imprevisto.VAZAMENTO_DE_COMBUSTIVEL))
            emitir(new EventoJogo.ImprevistoEncerrado(Imprevisto.VAZAMENTO_DE_COMBUSTIVEL));
    }
    private void emitir(EventoJogo evento) { for (Consumer<EventoJogo> ouvinte : List.copyOf(ouvintes)) ouvinte.accept(evento); }
    private static Vetor3 frente(float graus) {
        double rad = Math.toRadians(graus);
        return new Vetor3((float)-Math.sin(rad), 0, (float)-Math.cos(rad));
    }
    private static Vetor3 aproximar(Vetor3 atual, Vetor3 alvo, float maximoDelta) {
        Vetor3 diferenca = alvo.menos(atual);
        return diferenca.comprimento() <= maximoDelta ? alvo : atual.mais(diferenca.vezes(maximoDelta / diferenca.comprimento()));
    }
    private static float limitar(float valor, float minimo, float maximo) { return Math.max(minimo, Math.min(maximo, valor)); }
    private static float normalizar(float graus) { return (graus % 360 + 360) % 360; }

    public VisaoDaPartida visao() {
        JogadorVisao jogador = new JogadorVisao(jogadorPosicao, jogadorVelocidade, orientacao, estado, vida, 100, oxigenio, tempoTropeco > 0);
        NaveVisao nave = new NaveVisao(navePosicao, naveVelocidade, orientacao, combustivel, combustivelMaximo,
                casco, cascoMaximo, energia, ancorada, distanciaRestante);
        List<PassageiroVisao> passageirosVisao = passageiros.stream().map(p -> new PassageiroVisao(
                p.id, p.tipo, p.posicao, p.condicao, p.situacao, p.oxigenio)).toList();
        List<AlienVisao> aliensVisao = aliens.stream().map(a -> new AlienVisao(a.id, a.posicao, a.orientacao, a.vida, a.vida > 0)).toList();
        List<ObjetoVisao> objetosVisao = objetos.stream().map(o -> new ObjetoVisao(o.id, o.tipo, o.posicao, o.ativo)).toList();
        return new VisaoDaPartida(oferta.local(), dificuldade, semente, oferta.tipo(), etapa, jogador, nave,
                passageirosVisao, aliensVisao, objetosVisao, imprevistos, noite,
                mapaRevelado && !sensoresComPoeira && !comunicacaoPerdida && !tempestadeAtiva,
                pontuacao, tempoDecorrido, status);
    }

    public ResultadoDaMissao resultado() {
        if (status == StatusPartida.EM_ANDAMENTO) throw new IllegalStateException("A missão ainda está em andamento.");
        int resgatados = (int)passageiros.stream().filter(p -> p.situacao == SituacaoPassageiro.A_BORDO).count();
        int creditos = status == StatusPartida.VITORIA
                ? oferta.creditos()
                    + passageiros.stream().filter(p -> p.situacao == SituacaoPassageiro.A_BORDO).mapToInt(p -> p.tipo.pontos() / 2).sum()
                    + creditosRover
                : 0;
        return new ResultadoDaMissao(status, pontuacao, creditos, resgatados, tempoDecorrido);
    }
    public Terreno terreno() { return terreno; }
    public void aoEvento(Consumer<EventoJogo> ouvinte) { ouvintes.add(Objects.requireNonNull(ouvinte)); }
    public void abortar() { if (status == StatusPartida.EM_ANDAMENTO) status = StatusPartida.ABORTADA; }

    private enum EstadoDaSessao {
        A_PE {
            @Override void atualizar(SessaoDeJogo sessao, float dt) { sessao.atualizarJogador(dt); }
        },
        NA_NAVE {
            @Override void atualizar(SessaoDeJogo sessao, float dt) {
                sessao.oxigenio = Math.min(100, sessao.oxigenio + 10 * dt);
            }
        },
        PILOTANDO {
            @Override void atualizar(SessaoDeJogo sessao, float dt) { sessao.atualizarNave(dt); }
        },
        POUSADO {
            @Override void atualizar(SessaoDeJogo sessao, float dt) { }
        };

        abstract void atualizar(SessaoDeJogo sessao, float dt);
    }

    private static final class Passageiro {
        final int id; final TipoPassageiro tipo;
        Vetor3 posicao; CondicaoPassageiro condicao = CondicaoPassageiro.BEM;
        SituacaoPassageiro situacao = SituacaoPassageiro.AGUARDANDO;
        float oxigenio, tempoSemOxigenio;
        Passageiro(int id, TipoPassageiro tipo, Vetor3 posicao, float oxigenio) {
            this.id = id; this.tipo = tipo; this.posicao = posicao; this.oxigenio = oxigenio;
        }
    }
    private static final class Alien {
        final int id; Vetor3 posicao; float orientacao; int vida;
        Alien(int id, Vetor3 posicao, int vida) { this.id = id; this.posicao = posicao; this.vida = vida; }
    }
    private static final class Objeto {
        final int id; final TipoDeObjeto tipo; final Vetor3 posicao; boolean ativo = true;
        Objeto(int id, TipoDeObjeto tipo, Vetor3 posicao) { this.id = id; this.tipo = tipo; this.posicao = posicao; }
    }
}
