package br.unifor.resgateorbital.gdx;

import br.unifor.resgateorbital.gdx.render.AbrigoView;
import br.unifor.resgateorbital.domain.mundo.Abrigo;
import br.unifor.resgateorbital.domain.anim.Animador;
import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.jogo.Andarilho;
import br.unifor.resgateorbital.domain.jogo.Nave;
import br.unifor.resgateorbital.domain.jogo.Recursos;
import br.unifor.resgateorbital.domain.jogo.Sala;
import br.unifor.resgateorbital.domain.jogo.Servico;
import br.unifor.resgateorbital.domain.jogo.Tripulante;
import br.unifor.resgateorbital.domain.jogo.Arsenal;
import br.unifor.resgateorbital.domain.jogo.Chefao;
import br.unifor.resgateorbital.domain.jogo.Clima;
import br.unifor.resgateorbital.domain.jogo.Fenomenos;
import br.unifor.resgateorbital.domain.jogo.Veiculo;
import br.unifor.resgateorbital.domain.jogo.Zelador;
import br.unifor.resgateorbital.domain.mundo.Corpo;
import br.unifor.resgateorbital.domain.mundo.Relevo;
import br.unifor.resgateorbital.domain.mundo.Volume;
import br.unifor.resgateorbital.gdx.render.Ambiente;
import br.unifor.resgateorbital.gdx.render.Bonecos;
import br.unifor.resgateorbital.gdx.render.Brilhos;
import br.unifor.resgateorbital.gdx.render.CenarioView;
import br.unifor.resgateorbital.gdx.render.Construtor;
import br.unifor.resgateorbital.gdx.render.Cor;
import br.unifor.resgateorbital.gdx.render.Desenhista;
import br.unifor.resgateorbital.gdx.render.Hologramas;
import br.unifor.resgateorbital.gdx.render.Jato;
import br.unifor.resgateorbital.gdx.render.ModeloDoAstronauta;
import br.unifor.resgateorbital.gdx.render.Modelos;
import br.unifor.resgateorbital.gdx.render.NaveView;
import br.unifor.resgateorbital.gdx.render.PlanetaView;
import br.unifor.resgateorbital.gdx.render.PosProcesso;
import br.unifor.resgateorbital.gdx.render.Sombras;
import br.unifor.resgateorbital.gdx.render.Vista;

import com.badlogic.gdx.utils.Disposable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Desenha o mundo a partir do estado do jogo. */
public final class Cena3D implements Disposable {
    private static final double LONGE = 28;
    private static final Cor POEIRA_DE_MARTE = new Cor(0.86f, 0.56f, 0.37f);
    private static final Cor POEIRA_DE_LUA = new Cor(0.62f, 0.58f, 0.54f);

    private final Jogo jogo;
    private final Modelos modelos = new Modelos();
    public final Desenhista desenhista = new Desenhista();
    private final Brilhos brilhos = new Brilhos();
    private final AbrigoView abrigos = new AbrigoView();
    private final Jato jato = new Jato();
    private final Jato.Estado estadoDoJato = new Jato.Estado();
    private double relogioDoJato;
    private final PosProcesso pos = new PosProcesso();
    private final PlanetaView planeta;
    private final CenarioView cenario;
    private final NaveView naveView;
    private final Bonecos bonecos;
    private final Hologramas hologramas;
    private final PalcoView palco;
    private int planoDesenhado = -1;
    private final Hologramas.Mapeado mapeado = new Hologramas.Mapeado();
    private final Map<String, Construtor.Malha> pecas = new HashMap<>();
    private final Sombras sombras = new Sombras();
    private Boolean altos;
    private int largura;
    private int altura;
    private final Construtor.Malha meteoro;
    private final Construtor.Malha carro;
    private final Construtor.Malha[] rodas = new Construtor.Malha[4];
    private final Construtor.Malha[] rodasBorradas = new Construtor.Malha[4];
    private final Vetor3[] pivosDasRodas = new Vetor3[4];
    /* Poeira atras das rodas: posicao e vida de cada nuvem. */
    private final Vetor3[] rastro = new Vetor3[36];
    private final double[] vidaDoRastro = new double[36];
    private int proximoDoRastro;
    private double esperaDoRastro;

    public Cena3D(Jogo jogo, ModeloDoAstronauta astronauta) {
        this.jogo = jogo;
        bonecos = new Bonecos(modelos, astronauta);
        palco = new PalcoView(bonecos);
        hologramas = new Hologramas(jogo.mapa, modelos, astronauta);
        planeta = new PlanetaView(jogo.mapa);
        cenario = new CenarioView(jogo.mapa, modelos);
        naveView = new NaveView(jogo.nave, jogo.mapa, modelos);
        Construtor c = new Construtor();
        c.copiar(modelos.carregar("q_pedra2").vertices, 2, null, new Vetor3());
        meteoro = c.construir();
        c = new Construtor();
        c.copiar(modelos.carregar("q_carro").vertices, 1, null, new Vetor3());
        carro = c.construir();
        String[] nomes = {"q_roda_fe", "q_roda_fd", "q_roda_te", "q_roda_td"};
        for (int i = 0; i < nomes.length; i++) {
            pivosDasRodas[i] = modelos.pivo(nomes[i]);
            rodas[i] = malhaSolta(nomes[i]);
            rodasBorradas[i] = malhaSolta(nomes[i] + "_borrada");
            // A forma solida do carro inclui as rodas no lugar delas.
            c.copiar(modelos.carregar(nomes[i]).vertices, 1, null, pivosDasRodas[i]);
        }
        jogo.carro.definirForma(new Volume(c.vertices(), Construtor.FLOATS_POR_VERTICE));
    }

    private Construtor.Malha malhaSolta(String nome) {
        Construtor c = new Construtor();
        c.copiar(modelos.carregar(nome).vertices, 1, null, new Vetor3());
        return c.construir();
    }

    /** Rochas no espaco e pontos de partida definidos pelo cenario. */
    public void prepararJogo() {
        jogo.iniciar(cenario.rochas, cenario.inicioDaRota(), cenario.olharInicial());
        for (int i = 0; i < 60; i++) {
            planeta.atualizar(jogo.vista.posicao, 50);
        }
    }

    public void redimensionar(int largura, int altura) {
        this.largura = largura;
        this.altura = altura;
        jogo.vista.largura = largura;
        jogo.vista.altura = altura;
        aplicarGraficos(jogo.opcoes.graficosAltos());
    }

    /** Nos graficos leves a cena e calculada menor e esticada para a tela. */
    private void aplicarGraficos(boolean querAltos) {
        altos = querAltos;
        double escala = altos ? 1 : 0.75;
        pos.redimensionar((int) Math.max(1, largura * escala), (int) Math.max(1, altura * escala));
        planeta.detalhe(altos);
        desenhista.texturas(altos);
    }

    /** Grava o que faz sombra, visto pelo sol, em volta do astronauta ou da nave. */
    private void gravarSombras(boolean aPe, boolean dentro, double t) {
        Vetor3 foco = jogo.centroDaAcao();
        Ambiente a = jogo.ambiente;
        boolean vale = altos && !dentro && a.po < 0.6 && jogo.mapa.corpoDe(foco).altura(foco) < 220
                && jogo.vista.posicao.distancia(foco) < 120
                && jogo.mapa.corpoDe(foco).cima(foco, new Vetor3()).ponto(a.sol) > 0.06;
        if (!vale) {
            desenhista.semSombras();
            return;
        }
        desenhista.semSombras();
        desenhista.comecarSombras(sombras, foco, aPe ? 28 : 55);
        planeta.desenharPedras(desenhista, t);
        cenario.desenhar(desenhista, jogo.vista, t);
        abrigos.desenhar(desenhista, jogo.mapa, jogo.vista, jogo.abrigoDoJogador(), t);
        naveView.desenharFora(desenhista, t);
        brilhos.comecar(jogo.vista);
        hologramas.comecar(jogo.vista);
        if (jogo.tela() == Jogo.Tela.ANIMACAO) {
            palco.desenhar(desenhista, null, jogo.mapa.local("ares"), jogo.animacao(), jogo, jogo.animacao().tempo());
        } else {
            desenharMundoVivo(t, aPe);
        }
        if (aPe) {
            desenharPersonagem(jogo.jogador, jogo.opcoes.corDoTraje(), jogo.poseJogador, t);
        }
        desenhista.terminarSombras();
    }

    /** Constroi o terreno que falta sem desenhar (usado nos testes). */
    public void construirTerreno(double milissegundos) {
        planeta.atualizar(jogo.vista.posicao, milissegundos);
    }

    public void atualizar(double dt) {
        if (jogo.tela() == Jogo.Tela.JOGO || jogo.tela() == Jogo.Tela.INICIO) {
            Nave.Comando c = jogo.modo() == Jogo.Modo.PILOTO ? jogo.entrada.voo() : new Nave.Comando();
            naveView.atualizar(dt, c, jogo.modo() != Jogo.Modo.PILOTO, jogo.ambiente.calma);
        } else if (jogo.tela() == Jogo.Tela.ANIMACAO) {
            Nave.Comando c = new Nave.Comando();
            c.turbo = true;
            naveView.atualizar(dt, c, false, jogo.ambiente.calma);
        }
        atualizarJato();
        atualizarRastro(dt);
    }

    public void desenhar(double dt) {
        Vista v = jogo.vista;
        Ambiente a = jogo.ambiente;
        double t = jogo.relogio;
        // Num corte de plano o terreno do novo enquadramento e montado de uma vez.
        int plano = jogo.tela() == Jogo.Tela.ANIMACAO ? jogo.animacao().indice() : -1;
        planeta.atualizar(v.posicao, plano != planoDesenhado ? 250 : 6);
        planoDesenhado = plano;
        boolean aPe = jogo.jogadorVisivel();
        planeta.atualizarPedras(jogo.centroDaAcao());
        jogo.mapa.fobos();
        cenario.luzes(a, jogo.centroDaAcao());
        Abrigo sala = jogo.abrigoDoJogador();
        if (sala != null) {
            // Luz de dentro: o sol nao entra, e as calhas do teto iluminam o traje e as paredes. A lanterna do
            // capacete, que usa a primeira luz, fica apagada aqui.
            a.farol = 0;
            for (int i = 0; i < 3; i++) {
                a.lampadas[i].set(sala.paraMundo(i == 0 ? -2.1 : i == 1 ? 2.1 : 0, Abrigo.ALTURA - 0.45,
                        i == 2 ? -2.4 : 0.6));
                a.lampadasCor[i].set(Cor.de(0xffe4c0)).vezes(i == 2 ? 0.13 : 0.19);
            }
        }
        jato.iluminar(a);
        boolean dentro = jogo.mostrandoInterior();

        if (altos != jogo.opcoes.graficosAltos()) {
            aplicarGraficos(jogo.opcoes.graficosAltos());
        }
        naveView.escolher(jogo.opcoes.casco(), jogo.opcoes.corDaNave());
        desenhista.comecar(v, a);
        gravarSombras(aPe, dentro, t);
        pos.comecar();
        desenhista.ceu(t);
        planeta.desenhar(desenhista, v, t);
        cenario.desenhar(desenhista, v, t);
        abrigos.desenhar(desenhista, jogo.mapa, v, jogo.abrigoDoJogador(), t);
        brilhos.comecar(v);
        hologramas.comecar(v);
        if (dentro) {
            naveView.desenharDentro(desenhista, a, t);
            desenharDentro(t);
            hologramasDaSala(t);
        } else {
            naveView.desenharFora(desenhista, t);
        }
        if (aPe) {
            desenharPersonagem(jogo.jogador, jogo.opcoes.corDoTraje(), jogo.poseJogador, t);
            jato.desenhar(brilhos, a.escuro);
            if (a.escuro > 0.15) {
                Vetor3 p = jogo.jogador.posicao.copia().somar(jogo.jogador.cima, 1.6).somar(jogo.jogador.rumo, 0.42);
                brilhos.luz(p, 0.9, 0.9, Cor.de(0xffd9a8), a.escuro * 0.8, Brilhos.REDONDO);
            }
        }
        if (jogo.tela() == Jogo.Tela.ANIMACAO) {
            palco.desenhar(desenhista, brilhos, jogo.mapa.local("ares"), jogo.animacao(), jogo,
                    jogo.animacao().tempo());
        } else {
            desenharMundoVivo(t, aPe);
        }
        cenario.brilhos(brilhos, v, a, t);
        abrigos.brilhos(brilhos, jogo.mapa, v, a.escuro, t);
        naveView.brilhos(brilhos, a, t, !dentro);
        if (!dentro && a.po > 0.02) {
            poeiraNoAr(a, t);
        }
        desenhista.chamadas += hologramas.desenhar(t);
        brilhos.desenhar();

        PosProcesso.Efeitos e = new PosProcesso.Efeitos();
        e.altos = altos;
        e.poeira = dentro ? a.po * 0.35 : a.po;
        e.corDaPoeira.set(Cor.de(0xe8a574)).misturar(Cor.de(0x5a3c48), (1 - a.dia) * 0.7).vezes(0.9);
        boolean frio = jogo.missao() != null && "frio".equals(jogo.missao().perigo()) && jogo.modo() == Jogo.Modo.FORA;
        e.frio = frio ? 0.45 + 0.5 * (1 - jogo.recursos.energia() / Recursos.ENERGIA_MAXIMA) : 0;
        e.dano = jogo.dano * 0.8;
        pos.terminar(desenhista, e, t);
    }

    /** Alimenta o efeito do jato com o relogio do jogo, para ele parar junto na pausa. */
    private void atualizarJato() {
        double passou = Math.max(0, Math.min(0.05, jogo.relogio - relogioDoJato));
        relogioDoJato = jogo.relogio;
        if (!jogo.jogadorVisivel()) {
            jato.limpar();
            return;
        }
        Andarilho w = jogo.jogador;
        Corpo corpo = jogo.mapa.corpoDe(w.posicao);
        Giro g = w.orientacao();
        Jato.Estado e = estadoDoJato;
        e.bocais[0].set(Bonecos.bocal(w.posicao, g, jogo.poseJogador, 0));
        e.bocais[1].set(Bonecos.bocal(w.posicao, g, jogo.poseJogador, 1));
        e.posicao.set(w.posicao);
        e.cima.set(w.cima);
        e.velocidade.set(w.velocidade).somar(w.cima, w.subida);
        e.altura = Math.max(0, corpo.altura(w.posicao));
        corpo.colocar(e.chao.set(w.posicao), 0);
        e.subida = w.subida;
        e.carga = w.jato;
        e.ligado = w.jatoLigado;
        e.noChao = w.noChao;
        e.comAr = corpo.id().equals("marte");
        e.poeira = corpo.id().equals("estacao") ? null : e.comAr ? POEIRA_DE_MARTE : POEIRA_DE_LUA;
        jato.atualizar(passou, e);
    }

    private void desenharPersonagem(Andarilho w, int cor, Animador pose, double t) {
        Corpo corpo = jogo.mapa.corpoDe(w.posicao);
        Giro g = w.orientacao();
        // Nos graficos leves a versao simples aparece bem mais cedo.
        boolean leve = jogo.vista.posicao.distancia(w.posicao) > (altos ? LONGE : 9);
        bonecos.astronauta(desenhista, w.posicao, g, cor, pose, leve, t);
        // Sem o mapa de sombras, uma mancha macia segura o personagem no chao.
        if (w.noChao && !altos) {
            Vetor3 chao = corpo.colocar(w.posicao.copia(), 0.05);
            if (chao.distancia(w.posicao) < 0.5) {
                brilhos.mancha(chao, w.cima, 0.7, 0.55);
            }
        }
    }

    private void hologramasDaSala(double t) {
        mapeado.objetivo = jogo.localDoObjetivo();
        mapeado.nave.set(jogo.nave.posicao);
        int cor = jogo.opcoes.corDoTraje();
        mapeado.traje = cor < 0 ? null : Cor.de(cor);
        mapeado.descanso = jogo.descanso;
        hologramas.sala(brilhos, jogo.nave.paraMundo(0, NaveView.PISO, 0), jogo.nave.giro, mapeado, t);
    }

    private void atualizarRastro(double dt) {
        Veiculo v = jogo.carro;
        esperaDoRastro -= dt * Math.max(0, Math.abs(v.velocidade()) - 4) * 1.6;
        if (jogo.modo() == Jogo.Modo.CARRO && esperaDoRastro < 0 && jogo.tela() == Jogo.Tela.JOGO) {
            esperaDoRastro = 1;
            int i = proximoDoRastro++ % rastro.length;
            Vetor3 lado = v.rumo.copia().vetorial(v.cima).normalizar();
            rastro[i] = v.posicao.copia().somar(v.rumo, -2.1).somar(lado, proximoDoRastro % 2 == 0 ? 1.4 : -1.4)
                    .somar(v.cima, 0.4);
            vidaDoRastro[i] = 1;
        }
        for (int i = 0; i < rastro.length; i++) {
            vidaDoRastro[i] = Math.max(0, vidaDoRastro[i] - dt * 0.9);
        }
    }

    private void desenharCarro(double t) {
        Veiculo v = jogo.carro;
        if (v.posicao.distancia(jogo.vista.posicao) > 600) {
            return;
        }
        Giro g = v.orientacao();
        desenhista.solido(carro, v.posicao, g, 1, Desenhista.OBJETO, 1, t);
        for (int i = 0; i < rodas.length; i++) {
            Vetor3 onde = g.girar(pivosDasRodas[i].copia()).somar(v.posicao);
            Giro roda = g.copia();
            if (i < 2) {
                roda.vezes(new Giro().deEixo(0, 1, 0, -v.estercamento()));
            }
            roda.vezes(new Giro().deEixo(1, 0, 0, -v.giroDasRodas()));
            desenhista.solido(v.rodasBorradas() ? rodasBorradas[i] : rodas[i], onde, roda, 1, Desenhista.OBJETO, 1, t);
        }
        for (int i = 0; i < rastro.length; i++) {
            double vida = vidaDoRastro[i];
            if (vida > 0) {
                double tamanho = 0.7 + (1 - vida) * 2.6;
                brilhos.nuvem(rastro[i].copia().somar(v.cima, (1 - vida) * 0.8), tamanho, i, Brilhos.FUMACA + i % 3,
                        POEIRA_DE_MARTE, vida * 0.55);
            }
        }
        if (jogo.ambiente.escuro > 0.15) {
            Vetor3 lado = v.rumo.copia().vetorial(v.cima).normalizar();
            for (int s = -1; s <= 1; s += 2) {
                Vetor3 farol = v.posicao.copia().somar(v.rumo, 2.4).somar(lado, s * 0.8).somar(v.cima, 1.2);
                brilhos.luz(farol, 1.1, 1.1, Cor.de(0xfff0c8), jogo.ambiente.escuro * 0.9, Brilhos.REDONDO);
                brilhos.deitado(v.posicao.copia().somar(v.rumo, 7).somar(lado, s).somar(v.cima, 0.2), v.cima, 3.5,
                        Cor.de(0xffe2a8), jogo.ambiente.escuro * 0.35, Brilhos.REDONDO);
            }
        }
    }

    private void desenharDentro(double t) {
        Nave nave = jogo.nave;
        Sala sala = jogo.sala;
        double piso = NaveView.PISO;
        Vetor3 p = nave.paraMundo(sala.posicao.x, sala.posicao.y + piso, sala.posicao.z);
        Giro g = nave.giro.copia().vezes(new Giro().deEixo(0, 1, 0, sala.angulo));
        bonecos.astronauta(desenhista, p, g, jogo.opcoes.corDoTraje(), jogo.poseJogador, false, t);
        int i = 0;
        for (Tripulante m : jogo.equipe.membros()) {
            if (m.estado != Tripulante.Estado.EMBARCADO || i >= Sala.LUGARES.length) {
                continue;
            }
            Vetor3 lugar = Sala.LUGARES[i++];
            Vetor3 q = nave.paraMundo(lugar.x, lugar.y + piso, lugar.z);
            Giro h = nave.giro.copia().vezes(new Giro().deEixo(0, 1, 0, lugar.x > 0 ? 0.5 : -0.5));
            bonecos.astronauta(desenhista, q, h, m.cor, jogo.animadorDe(m), false, t);
        }
        if (jogo.temFaisca()) {
            // No canto da cabine, longe dos hologramas.
            Vetor3 q = nave.paraMundo(0.95, piso + 1.7 + Math.sin(t * 2) * 0.08, -5.7);
            bonecos.faisca(desenhista, q, nave.giro.copia().vezes(new Giro().deEixo(0, 1, 0, 2.7)),
                    new Bonecos.Humor(), t, 0.65);
        }
    }

    private void desenharMundoVivo(double t, boolean aPe) {
        Vista v = jogo.vista;
        desenharCarro(t);
        for (Tripulante m : jogo.equipe.membros()) {
            if (m.estado == Tripulante.Estado.EMBARCADO || m.posicao.distancia(v.posicao) > 450) {
                continue;
            }
            desenharPersonagem(m, m.cor, jogo.animadorDe(m), t);
        }
        desenharInimigos(t);
        for (Interativo i : jogo.interativos) {
            if (i.posicao.distancia(v.posicao) > 380) {
                continue;
            }
            desenharInterativo(i, t);
        }
        if (aPe && jogo.temFaisca() && jogo.modo() == Jogo.Modo.FORA) {
            bonecos.faisca(desenhista, jogo.faisca, jogo.giroDaFaisca, jogo.humorDaFaisca, t, 0.85);
            brilhos.luz(jogo.faisca.copia().somar(jogo.giroDaFaisca.cima(), -0.35), 0.8, 0.5, Cor.de(0x7cf6ff), 0.6,
                    Brilhos.REDONDO);
        }
        for (int i = 0; i < jogo.pegadas.size(); i++) {
            if (jogo.pegadas.get(i).distancia(v.posicao) < 90) {
                Vetor3 cima = jogo.girosDasPegadas.get(i).cima();
                brilhos.mancha(jogo.pegadas.get(i).copia().somar(cima, 0.04), cima, 0.19, 0.38);
            }
        }
        for (Jogo.Meteoro m : jogo.meteoros) {
            if (m.noChao) {
                Vetor3 cima = jogo.mapa.corpoDe(m.alvo).cima(m.alvo, new Vetor3());
                brilhos.anel(m.alvo.copia().somar(cima, 0.12), cima, 3.2, Cor.de(0xff5a2a),
                        0.5 + 0.5 * Math.sin(t * 14));
                if (m.tempo < 0.7) {
                    desenhista.solido(meteoro, m.posicao, new Giro().deEixo(0.6, 0.8, 0, t * 5), m.tamanho,
                            Desenhista.OBJETO, 0, t);
                }
            } else {
                desenhista.solido(meteoro, m.posicao, new Giro().deEixo(0.6, 0.8, 0, t * 3 + m.tamanho), m.tamanho,
                        Desenhista.OBJETO, 0, t);
                brilhos.faixa(m.posicao, m.posicao.copia().somar(m.velocidade, -0.3), m.tamanho * 1.4, 0.2,
                        Cor.de(0xff8a3a), 0.45, Brilhos.TRACO);
            }
        }
        if (jogo.anelDoPulso >= 0) {
            brilhos.anel(jogo.centroDoPulso, jogo.jogador.cima, 1 + jogo.anelDoPulso * 8.5, Cor.de(0x7cf6ff),
                    1 - jogo.anelDoPulso);
        }
        if (jogo.brilhoDoDisparo > 0 && jogo.disparo != null) {
            desenharDisparo();
        }
        desenharClima(t);
    }

    private void desenharInimigos(double t) {
        Vista v = jogo.vista;
        int variante = 0;
        for (Zelador z : jogo.zeladores) {
            variante++;
            if (z.posicao.distancia(v.posicao) > 450) {
                continue;
            }
            boolean caido = z.desligado > 0 || !z.acordado;
            boolean atacando = !z.aliado && !z.guarda() && jogo.modo() == Jogo.Modo.FORA
                    && z.posicao.distancia(jogo.jogador.posicao) < Zelador.ALCANCE_DE_DRENAGEM;
            Bonecos.Gesto gesto = caido ? Bonecos.Gesto.CAIDO : atacando ? Bonecos.Gesto.ATACANDO
                    : z.rapidez > 0.2 ? Bonecos.Gesto.ANDANDO : Bonecos.Gesto.PARADO;
            // Quem dorme ou foi desligado de vez ja aparece no chao; quem acabou de cair ainda esta caindo.
            double desde = z.acordado ? Math.max(0, Zelador.TEMPO_DESLIGADO - z.desligado) : 60;
            if (z.desligado > Zelador.TEMPO_DESLIGADO) {
                desde = 60;
            }
            int cor = z.aliado ? Animacao.AZUL : caido ? Animacao.APAGADO : Animacao.VERDE;
            Vetor3[] olhos = bonecos.inimigo(desenhista, z.posicao, z.orientacao(), variante, gesto, desde, cor, t);
            acenderOlhos(olhos, z.orientacao(), cor, 0.3);
        }
        Chefao chefao = jogo.chefao;
        if (chefao != null && chefao.posicao.distancia(v.posicao) < 450) {
            boolean bravo = chefao.preparandoGolpe() || chefao.furioso();
            int cor = bravo ? 0xff3b30 : Animacao.VERDE;
            Vetor3[] olhos = bonecos.chefao(desenhista, chefao.posicao, chefao.orientacao(), chefao.preparandoGolpe(),
                    chefao.rapidez > 0.2, cor, t);
            acenderOlhos(olhos, chefao.orientacao(), cor, 0.75);
            if (chefao.preparandoGolpe()) {
                brilhos.anel(chefao.posicao, chefao.cima, Chefao.ALCANCE_DO_GOLPE, Cor.de(0xff2010), 0.3);
            }
            brilhos.luz(chefao.centro(), 2.4, 2.4, Cor.de(bravo ? 0xff3b30 : 0xffa45c), 0.3, Brilhos.REDONDO);
        }
    }

    private void acenderOlhos(Vetor3[] olhos, Giro giro, int cor, double tamanho) {
        if (cor == Animacao.APAGADO) {
            return;
        }
        Vetor3 frente = giro.frente();
        for (Vetor3 olho : olhos) {
            brilhos.luz(olho.somar(frente, tamanho * 0.25), tamanho, tamanho, Cor.de(cor), 0.8, Brilhos.REDONDO);
        }
    }

    /** Redemoinho, meteoros, particulas da tempestade solar e neve. */
    private void desenharClima(double t) {
        Vetor3 cima = jogo.jogador.cima;
        Vetor3 leste = new Vetor3(1, 0, 0).noPlano(cima);
        if (leste.tamanho() < 0.1) {
            leste = new Vetor3(0, 0, 1).noPlano(cima);
        }
        leste.normalizar();
        Vetor3 norte = leste.copia().vetorial(cima).normalizar();
        Vetor3 centro = jogo.fenomenos.redemoinho();
        if (centro != null) {
            for (int i = 0; i < 110; i++) {
                double alto = (i * 0.13 + t * 3.4) % 13;
                double raio = 0.5 + alto * 0.27;
                double a = t * 7 + i * 0.9;
                Vetor3 p = centro.copia().somar(cima, alto).somar(leste, Math.cos(a) * raio)
                        .somar(norte, Math.sin(a) * raio);
                brilhos.luz(p, 1.5, 1.5, Cor.de(0xb06a3a), 0.5, Brilhos.POEIRA);
            }
        }
        for (Fenomenos.Impacto m : jogo.fenomenos.impactos()) {
            if (m.resta() > 0) {
                double perto = 1 - m.resta() / Fenomenos.AVISO_DO_METEORO;
                brilhos.anel(m.posicao, cima, Fenomenos.RAIO_DO_METEORO, Cor.de(0xff2010), 0.18 + perto * 0.3);
                for (int i = 0; i < 6; i++) {
                    Vetor3 p = m.posicao.copia().somar(cima, m.resta() * 28 + i * 0.9).somar(leste, m.resta() * 9);
                    brilhos.luz(p, 1.6 - i * 0.2, 1.6 - i * 0.2, Cor.de(i == 0 ? 0xffe0a0 : 0xff7a2a),
                            1 - i * 0.14, Brilhos.REDONDO);
                }
            } else {
                brilhos.luz(m.posicao.copia().somar(cima, 0.8), 5, 3.5, Cor.de(0xff8020), 0.55 + m.resta() * 1.3,
                        Brilhos.REDONDO);
            }
        }
        Clima.Tipo tipo = jogo.clima.atual();
        if (jogo.fenomenos == null || tipo != Clima.Tipo.NEVE && tipo != Clima.Tipo.RADIACAO
                || jogo.modo() != Jogo.Modo.FORA && jogo.modo() != Jogo.Modo.CARRO) {
            return;
        }
        boolean neve = tipo == Clima.Tipo.NEVE;
        for (int i = 0; i < 160; i++) {
            double giro = i * 2.399;
            double raio = 2 + (i * 0.61) % 17;
            double ciclo = (i * 0.37 + t * (neve ? 1.6 : 4.5)) % 9;
            Vetor3 p = jogo.jogador.posicao.copia().somar(leste, Math.cos(giro) * raio)
                    .somar(norte, Math.sin(giro) * raio).somar(cima, neve ? 9 - ciclo : ciclo);
            double tamanho = neve ? 0.14 : 0.2;
            brilhos.luz(p, tamanho, neve ? tamanho : 0.8, Cor.de(neve ? 0xeaf6ff : 0x9dff8a), 0.8, Brilhos.REDONDO);
        }
    }

    /** Feixe em contas de luz; o canhao deixa um anel do tamanho da explosao. */
    private void desenharDisparo() {
        Arsenal.Disparo d = jogo.disparo;
        double forca = jogo.brilhoDoDisparo / 0.14;
        Cor cor = Cor.de(d.arma() == Arsenal.Arma.PISTOLA ? 0x7cf6ff
                : d.arma() == Arsenal.Arma.ESPALHADOR ? 0xffd166 : 0xc07cff);
        double grossura = d.arma() == Arsenal.Arma.CANHAO ? 0.55 : 0.24;
        List<Vetor3> pontas = new ArrayList<>();
        pontas.add(d.fim());
        if (d.arma() == Arsenal.Arma.ESPALHADOR) {
            Vetor3 reto = d.fim().copia().subtrair(jogo.origemDoDisparo);
            for (double graus : new double[] {-22, 22}) {
                Giro leque = Giro.eixo(jogo.jogador.cima, Math.toRadians(graus));
                pontas.add(leque.girar(reto.copia()).somar(jogo.origemDoDisparo));
            }
        }
        for (Vetor3 fim : pontas) {
            double comprimento = fim.distancia(jogo.origemDoDisparo);
            int contas = (int) Math.max(4, comprimento / 0.7);
            for (int i = 1; i <= contas; i++) {
                Vetor3 p = jogo.origemDoDisparo.copia().misturar(fim, (double) i / contas);
                brilhos.luz(p, grossura, grossura, cor, forca, Brilhos.REDONDO);
            }
        }
        if (d.arma().explosao > 0 && !d.atingidos().isEmpty()) {
            brilhos.anel(d.fim(), jogo.jogador.cima, d.arma().explosao * (1.1 - forca), cor, forca);
        }
    }

    private void desenharInterativo(Interativo i, double t) {
        Servico servico = i.servico();
        if (servico != null) {
            Construtor.Malha pedestal = pecas.computeIfAbsent("terminal", this::montar);
            desenhista.solido(pedestal, i.posicao, i.giro, 1, Desenhista.OBJETO, 1, t);
            hologramas.servico(brilhos, servico, i.posicao, i.giro, jogo.util(i), t);
            return;
        }
        if (i.tipo.startsWith("abrigo:")) {
            // Os equipamentos fazem parte do abrigo; so o que a missao pede aparece a mais.
            if (jogo.missao() != null && jogo.missao().espera(i.id)) {
                abrigos.guardado(desenhista, desenhista.gravandoSombra() ? null : brilhos, jogo.abrigoDo(i), i.tipo, t);
            }
            return;
        }
        String tipo = i.segredo != null ? "segredo:" + i.segredo.modelo() : i.tipo;
        Construtor.Malha m = pecas.computeIfAbsent(tipo, this::montar);
        desenhista.solido(m, i.posicao, i.giro, 1, Desenhista.OBJETO, 1, t);
        if (!jogo.util(i)) {
            return;
        }
        Vetor3 cima = i.giro.cima();
        if (i.segredo != null) {
            // Cintilacao discreta: o segredo precisa ser procurado.
            double k = Math.max(0, Math.sin(t * 2.3 + i.id.hashCode() % 10));
            brilhos.luz(i.posicao.copia().somar(cima, 1.6), 1.2, 1.2, Cor.de(0xfff2b0), k * k * 0.8,
                    Brilhos.REDONDO);
        } else if (jogo.missao() != null && jogo.missao().espera(i.id)) {
            Vetor3 base = i.posicao.copia().somar(cima, 0.15);
            brilhos.anel(base, cima, 2.4 + Math.sin(t * 3) * 0.25, Cor.de(0xffa43a), 0.9);
            brilhos.faixa(base, base.copia().somar(cima, 9), 1.1, 0.2, Cor.de(0xffa43a), 0.35, Brilhos.TRACO);
        } else {
            brilhos.luz(i.posicao.copia().somar(cima, 2.6), 1.4, 1.4, Cor.de(0x59ffb0), 0.6, Brilhos.REDONDO);
        }
    }

    /** Objetos de missao e segredos, montados com pecas do kit e solidos simples. */
    private Construtor.Malha montar(String tipo) {
        Construtor c = new Construtor();
        Cor metal = Cor.de(0x8b919c);
        Cor escuro = Cor.de(0x2c313b);
        Cor laranja = Cor.de(0xd9661a);
        Cor tela = Cor.de(0x4fd6ff);
        Cor verde = Cor.de(0x41ffa0);
        switch (tipo) {
            case "terminal" -> {
                c.cilindro(new Vetor3(), 0.75, 0.62, 0.16, 14, escuro, 0);
                c.cilindro(new Vetor3(0, 0.16, 0), 0.24, 0.17, 0.62, 8, metal, 0);
                c.cilindro(new Vetor3(0, 0.78, 0), 0.34, 0.42, 0.1, 14, escuro, 0);
                c.cilindro(new Vetor3(0, 0.88, 0), 0.3, 0.3, 0.025, 14, tela, 1.8f);
            }
            case "antena" -> kit(c, "satelliteDish_detailed", 3.4, 0, 0, 0);
            case "gerador" -> kit(c, "machine_generator", 2.6, 0, 0, 0);
            case "registro", "console" -> {
                c.cilindro(new Vetor3(), 0.35, 0.22, 1.0, 8, escuro, 0);
                c.caixa(new Vetor3(0, 1.25, 0), 1.2, 0.75, 0.18, new Giro().deEixo(1, 0, 0, -0.35), metal, 0);
                c.caixa(new Vetor3(0, 1.27, 0.12), 1.0, 0.56, 0.04, new Giro().deEixo(1, 0, 0, -0.35), tela, 1.6f);
                if (tipo.equals("console")) {
                    c.cilindro(new Vetor3(), 1.5, 1.3, 0.12, 20, metal, 0);
                    c.cilindro(new Vetor3(0.75, 0, 0.4), 0.14, 0.14, 0.9, 8, laranja, 0.8f);
                }
            }
            case "rover" -> kit(c, "rover", 5, 0, 0, 0);
            case "faisca" -> {
                // Caido de lado, com as pecas soltas ao redor.
                Giro tombado = new Giro().deEixo(0, 0, 1, 0.45).vezes(new Giro().deEixo(1, 0, 0, -0.3));
                peca(c, "f_corpo", new Vetor3(0, 0.27, 0), tombado);
                peca(c, "f_olhos", new Vetor3(0, 0.27, 0).somar(tombado.girar(new Vetor3(0, 0.018, -0.296))), tombado);
                peca(c, "f_mao_e", new Vetor3(0.62, 0.07, -0.15), new Giro().deEixo(1, 0, 0, 1.4));
                peca(c, "f_propulsor_d", new Vetor3(-0.6, 0.1, 0.2), new Giro().deEixo(0, 0, 1, 1.5));
                peca(c, "f_anel", new Vetor3(0.15, 0.04, 0.55), new Giro().deEixo(1, 0, 0, 0.12));
            }
            case "cofre" -> {
                c.caixa(new Vetor3(0, 2.2, -0.4), 5.2, 4.4, 0.6, null, escuro, 0);
                for (int lado = -1; lado <= 1; lado += 2) {
                    c.caixa(new Vetor3(lado * 2.9, 2.4, -0.2), 0.7, 4.8, 1.2, null, metal, 0);
                    c.caixa(new Vetor3(lado * 0.8, 1.9, -0.05), 1.5, 3.6, 0.2, null, metal, 0);
                    c.caixa(new Vetor3(lado * 2.9, 2.4, 0.45), 0.14, 3.8, 0.08, null, verde, 2);
                }
                c.caixa(new Vetor3(0, 4.9, -0.2), 6.5, 0.6, 1.2, null, metal, 0);
                // O broto da Missao Semente.
                c.caixa(new Vetor3(0, 2.2, 0.12), 0.12, 1.0, 0.08, null, verde, 2);
                c.esfera(new Vetor3(-0.34, 2.75, 0.12), 0.34, 0.18, 0.06, 6, verde, 2);
                c.esfera(new Vetor3(0.34, 2.75, 0.12), 0.34, 0.18, 0.06, 6, verde, 2);
            }
            case "segredo:placa" -> {
                c.caixa(new Vetor3(-0.55, 0.45, 0), 0.12, 0.9, 0.12, null, escuro, 0);
                c.caixa(new Vetor3(0.55, 0.45, 0), 0.12, 0.9, 0.12, null, escuro, 0);
                c.caixa(new Vetor3(0, 1.05, 0), 1.7, 0.75, 0.1, null, Cor.de(0x1d4a8a), 0);
                for (int i = 0; i < 3; i++) {
                    c.caixa(new Vetor3(0, 1.25 - i * 0.2, 0.07), 1.3 - i * 0.25, 0.08, 0.03, null,
                            Cor.de(0xf2f2f2), 0.3f);
                }
            }
            case "segredo:rover" -> kit(c, "rover", 3, 0, -0.25, 0);
            case "segredo:pato" -> {
                Cor amarelo = Cor.de(0xffd21f);
                c.esfera(new Vetor3(0, 0.35, 0), 0.45, 0.35, 0.55, 7, amarelo, 0.15f);
                c.esfera(new Vetor3(0, 0.85, 0.3), 0.28, 0.28, 0.28, 7, amarelo, 0.15f);
                c.caixa(new Vetor3(0, 0.8, 0.62), 0.22, 0.09, 0.2, null, laranja, 0.15f);
                c.esfera(new Vetor3(-0.12, 0.95, 0.54), 0.05, 0.05, 0.04, 4, escuro, 0);
                c.esfera(new Vetor3(0.12, 0.95, 0.54), 0.05, 0.05, 0.04, 4, escuro, 0);
                c.caixa(new Vetor3(0, 0.42, 0.56), 0.28, 0.18, 0.04, null, Cor.de(0xf2f2f2), 0);
            }
            case "segredo:capsula" -> {
                c.cilindro(new Vetor3(0, 0, 0), 0.55, 0.55, 0.18, 12, escuro, 0);
                c.cilindro(new Vetor3(0, 0.18, 0), 0.36, 0.36, 0.9, 12, Cor.de(0xb8a06a), 0);
                c.esfera(new Vetor3(0, 1.08, 0), 0.36, 0.28, 0.36, 7, Cor.de(0xb8a06a), 0);
                c.cilindro(new Vetor3(0, 0.5, 0), 0.38, 0.38, 0.1, 12, laranja, 0.3f);
            }
            case "segredo:boneco" -> {
                Cor gelo = Cor.de(0xe9f4ff);
                c.esfera(new Vetor3(0, 0.5, 0), 0.6, 0.55, 0.6, 6, gelo, 0);
                c.esfera(new Vetor3(0, 1.3, 0), 0.42, 0.4, 0.42, 6, gelo, 0);
                c.esfera(new Vetor3(0, 1.9, 0), 0.3, 0.3, 0.3, 6, gelo, 0);
                c.esfera(new Vetor3(-0.1, 1.95, 0.27), 0.06, 0.06, 0.05, 4, verde, 3);
                c.esfera(new Vetor3(0.1, 1.95, 0.27), 0.06, 0.06, 0.05, 4, verde, 3);
                c.caixa(new Vetor3(0, 1.85, 0.34), 0.08, 0.08, 0.16, null, escuro, 0);
                c.caixa(new Vetor3(0.1, 2.35, 0), 0.04, 0.5, 0.04, new Giro().deEixo(0, 0, 1, -0.3), escuro, 0);
            }
            case "segredo:ossos" -> kit(c, "bones", 5, 0, 0, 0);
            case "segredo:visitante" -> {
                c.caixa(new Vetor3(0, 0.4, 0), 1.0, 0.8, 1.0, null, Cor.de(0x8a6a38), 0);
                kit(c, "alien_visitante", 2.2, 0, 0.8, 0);
            }
            default -> {
                c.caixa(new Vetor3(0, 0.35, 0), 1.0, 0.7, 0.7, new Giro().deEixo(0, 0, 1, 0.18), laranja, 0.1f);
                c.caixa(new Vetor3(0.02, 0.38, 0.37), 0.5, 0.14, 0.04, null, Cor.de(0xf2f2f2), 0.4f);
            }
        }
        return c.construir();
    }

    private void kit(Construtor c, String nome, double escala, double x, double y, double z) {
        Modelos.Peca p = modelos.carregar(nome);
        Vetor3 meio = new Vetor3((p.minimo.x + p.maximo.x) / 2, p.minimo.y, (p.minimo.z + p.maximo.z) / 2)
                .escalar(escala);
        c.copiar(p.vertices, escala, null, new Vetor3(x, y, z).subtrair(meio));
    }

    /** Copia um modelo para a malha, girado em torno da propria origem e levado ate o ponto. */
    private void peca(Construtor c, String nome, Vetor3 onde, Giro giro) {
        c.copiar(modelos.carregar(nome).vertices, 1, giro, onde);
    }

    /** Graos e riscos de poeira soprando em volta da camera. */
    private void poeiraNoAr(Ambiente a, double t) {
        Vista v = jogo.vista;
        Vetor3 cima = v.posicao.copia().normalizar();
        Vetor3 x = new Vetor3(1, 0, 0).noPlano(cima).normalizar();
        Vetor3 z = x.copia().vetorial(cima);
        Cor cor = Cor.de(0xe8a574).misturar(Cor.de(0x5a3c48), (1 - a.dia) * 0.7);
        double base = v.posicao.tamanho() - Relevo.RAIO;
        for (int i = 0; i < 1600; i++) {
            double s = fracao(i * 0.754877);
            double u = fracao(i * 0.569840);
            double w = fracao(i * 0.438289);
            double vel = 14 + 18 * s;
            double px = fracao(u + t * vel / 90) * 90 - 45;
            double pz = fracao(w + t * vel * 0.28 / 90) * 90 - 45;
            double py = Math.pow(s, 1.6) * 26 - Math.min(9, base * 0.6) + Math.sin(t * (1 + s * 3) + i) * 0.45;
            Vetor3 p = v.posicao.copia().somar(x, px).somar(cima, py).somar(z, pz);
            double d = p.distancia(v.posicao);
            if (d < 4 || d > 48) {
                continue;
            }
            double alfa = a.po * 0.95 * (1 - d / 52);
            if (i % 2 == 0) {
                double comprimento = 0.5 + s * 1.8;
                brilhos.faixa(p, p.copia().somar(x, -comprimento * 1.6).somar(z, -comprimento * 0.45), 0.11, 0.03, cor, alfa,
                        Brilhos.TRACO);
            } else {
                brilhos.luz(p, 0.34, 0.34, cor, alfa, Brilhos.REDONDO);
            }
        }
        for (int i = 0; i < 18; i++) {
            double s = fracao(i * 0.754877 + 0.3);
            double px = fracao(i * 0.569840 + t * (5 + s * 9) / 130) * 130 - 65;
            double pz = fracao(i * 0.438289) * 120 - 60;
            Vetor3 p = v.posicao.copia().somar(x, px).somar(cima, s * 8 - Math.min(5, base * 0.4)).somar(z, pz);
            double tamanho = 16 + s * 22;
            brilhos.luz(p, tamanho, tamanho * 0.5, Cor.de(0xb4623a).misturar(Cor.de(0x2c1614), 1 - a.dia),
                    a.po * 0.16 * Math.min(1, p.distancia(v.posicao) / 20), Brilhos.POEIRA);
        }
    }

    private static double fracao(double v) {
        return v - Math.floor(v);
    }

    @Override
    public void dispose() {
        planeta.dispose();
        abrigos.dispose();
        cenario.dispose();
        naveView.dispose();
        palco.dispose();
        bonecos.dispose();
        desenhista.dispose();
        brilhos.dispose();
        pos.dispose();
        pecas.values().forEach(Construtor.Malha::dispose);
        sombras.dispose();
        hologramas.dispose();
        meteoro.dispose();
        carro.dispose();
        for (int i = 0; i < rodas.length; i++) {
            rodas[i].dispose();
            rodasBorradas[i].dispose();
        }
    }
}
