package br.unifor.resgateorbital.gdx;

import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.historia.Historia;
import br.unifor.resgateorbital.domain.jogo.Nave;
import br.unifor.resgateorbital.domain.jogo.Tripulante;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * Executa um roteiro em texto, um comando por linha, para conferir o jogo sozinho: avancar o tempo, apertar
 * acoes, caminhar ate alvos, jogar uma missao inteira e salvar imagens.
 */
final class RoteiroDeTeste {
    private static void dormir(int milissegundos) {
        try {
            Thread.sleep(milissegundos);
        } catch (InterruptedException erro) {
            Thread.currentThread().interrupt();
        }
    }

    /** Saída do roteiro pelo registro da libGDX. */
    private static void println(Object texto) {
        Gdx.app.log("ROTEIRO", String.valueOf(texto));
    }

    private static void printf(String formato, Object... valores) {
        println(String.format(formato, valores).replaceAll("\\s+$", ""));
    }

    private static final float PASSO = 1 / 30f;

    private final Deque<String> comandos = new ArrayDeque<>();
    private final Jogo jogo;
    private final Cena3D cena;
    private final ResgateOrbital aplicativo;

    RoteiroDeTeste(FileHandle arquivo, Jogo jogo, Cena3D cena, ResgateOrbital aplicativo) {
        this.jogo = jogo;
        this.cena = cena;
        this.aplicativo = aplicativo;
        jogo.entrada.ignorarMouse = true;
        for (String linha : arquivo.readString("UTF-8").split("\\r?\\n")) {
            if (!linha.trim().isEmpty() && !linha.startsWith("#")) {
                comandos.add(linha.trim());
            }
        }
    }

    void rodar() {
        String linha = comandos.poll();
        if (linha == null) {
            Gdx.app.exit();
            return;
        }
        String[] p = linha.split("\\s+");
        switch (p[0]) {
            case "esperar" -> avancar(Float.parseFloat(p[1]));
            case "seguir" -> {
                int fila = 0;
                for (Tripulante t : jogo.equipe.membros()) {
                    t.estado = Tripulante.Estado.SEGUINDO;
                    t.posicao.set(jogo.jogador.posicao).somar(jogo.jogador.rumo, -2.5 - 1.6 * fila++);
                }
                avancar(0.3f);
            }
            case "olharChefao" -> {
                jogo.olharPara(jogo.chefao.centro());
                avancar(Float.parseFloat(p[1]));
            }
            case "clima" -> {
                jogo.clima.comecar(br.unifor.resgateorbital.domain.jogo.Clima.Tipo.valueOf(p[1]));
                avancar(0.1f);
            }
            case "campo" -> jogo.conta.focar(TelaEntrada.Campo.valueOf(p[1]));
            case "digitar" -> jogo.conta.digitar(p[1]);
            case "cadastrar" -> jogo.conta.cadastrar();
            case "rede" -> {
                dormir(Integer.parseInt(p[1]));
                println("CONTA " + jogo.conta.aviso() + " | GLOBAL " + jogo.global.aviso() + " "
                        + jogo.global.posicoes());
            }
            case "registrarCapitulo" -> jogo.conta.publicar(jogo.ranking.registrar(jogo.conta.jogador(), p[1],
                    "Resgate", 2, 80, 95, java.time.Instant.now()), 2, 95, RoteiroDeTeste::println);
            case "nova" -> jogo.novaCampanha();
            case "continuar" -> jogo.continuarCampanha();
            case "apresentacao" -> jogo.apresentacao();
            case "livre" -> jogo.explorarLivre();
            case "pular" -> {
                // Cenas e paginas se alternam no fim da campanha: passa por tudo.
                for (int i = 0; i < 4; i++) {
                    jogo.encerrarAnimacao();
                    jogo.pularPaginas();
                }
                avancar(0.2f);
            }
            case "final" -> {
                jogo.tocarFinal(p[1], () -> { });
                avancar(0.1f);
            }
            case "plano" -> {
                jogo.irAoPlano(Integer.parseInt(p[1]));
                avancar(0.1f);
            }
            case "avancarCena" -> {
                jogo.avancarAnimacao();
                avancar(0.1f);
            }
            case "fechar" -> jogo.fecharPainel();
            case "abrir" -> jogo.abrir(Jogo.Tela.valueOf(p[1]));
            case "capitulo" -> {
                jogo.fecharPainel();
                jogo.iniciarCapitulo(jogo.historia.capitulo(p[1]));
            }
            case "ir" -> {
                jogo.irPara(p[1]);
                avancar(0.3f);
            }
            case "acao" -> {
                jogo.executar(p[1]);
                avancar(0.2f);
            }
            case "ate" -> ate(p[1], Float.parseFloat(p[2]));
            case "andar" -> andar(p[1], Float.parseFloat(p[2]));
            case "andarPonto" -> {
                Vetor3 d = jogo.mapa.local(p[1]).ponto(Double.parseDouble(p[2]), Double.parseDouble(p[3]), 0);
                boolean ok = caminhar(d, 3.5, 40, false);
                println("PONTO " + p[2] + "," + p[3] + (ok ? " ok" : " FALHOU a "
                        + Math.round(jogo.jogador.posicao.distancia(d)) + " m em "
                        + Math.round(jogo.jogador.posicao.copia().subtrair(jogo.mapa.local(p[1]).origem)
                                .ponto(jogo.mapa.local(p[1]).leste)) + ","
                        + Math.round(jogo.jogador.posicao.copia().subtrair(jogo.mapa.local(p[1]).origem)
                                .ponto(jogo.mapa.local(p[1]).norte))));
            }
            case "segurar" -> segurar(p[1], Float.parseFloat(p[2]));
            case "apertar" -> jogo.entrada.keyDown(Keys.valueOf(p[1].replace('_', ' ')));
            case "soltar" -> jogo.entrada.keyUp(Keys.valueOf(p[1].replace('_', ' ')));
            case "jogar" -> jogar(Float.parseFloat(p[1]));
            case "escolher" -> jogo.escolher(jogo.historia.escolha().opcoes().get(Integer.parseInt(p[1])));
            case "noite" -> jogo.alternarNoite();
            case "virar" -> {
                jogo.virarCameraDeDentro(Double.parseDouble(p[1]));
                avancar(0.2f);
            }
            case "estado" -> println("ESTADO " + estado());
            case "casco" -> jogo.opcoes.proximoCasco();
            case "carro" -> printf("CARRO modo=%s vel=%.1f dist=%.1f altura=%.2f lugar=%s%n", jogo.modo(),
                    jogo.carro.velocidade(), jogo.jogador.posicao.distancia(jogo.carro.posicao),
                    jogo.mapa.marte().altura(jogo.carro.posicao), jogo.nomeDoLugar());
            case "colocar" -> {
                // local leste norte olharLeste olharNorte [altura]
                var l = jogo.mapa.local(p[1]);
                double alto = p.length > 6 ? Double.parseDouble(p[6]) : 0;
                jogo.jogador.parar();
                jogo.jogador.posicao.set(l.ponto(Double.parseDouble(p[2]), Double.parseDouble(p[3]), alto));
                jogo.jogador.noChao = alto == 0;
                jogo.olharPara(l.ponto(Double.parseDouble(p[4]), Double.parseDouble(p[5]), alto));
                avancar(0.3f);
            }
            case "sobrenave" -> {
                jogo.jogador.parar();
                jogo.jogador.posicao.set(jogo.nave.paraMundo(Double.parseDouble(p[1]), 8, Double.parseDouble(p[2])));
                jogo.jogador.noChao = false;
                avancar(4);
                var l = jogo.nave.paraLocal(jogo.jogador.posicao);
                printf("SOBRE A NAVE %s %s -> local %.1f %.1f %.1f noChao=%s jato=%.2f%n", p[1], p[2], l.x,
                        l.y, l.z, jogo.jogador.noChao, jogo.jogador.jato);
            }
            case "onde" -> {
                var l = jogo.mapa.local(p[1]);
                Vetor3 d = jogo.jogador.posicao.copia().subtrair(l.origem);
                printf("ONDE %.1f %.1f altura %.1f noChao=%s%n", d.ponto(l.leste), d.ponto(l.norte),
                        jogo.mapa.corpoDe(jogo.jogador.posicao).altura(jogo.jogador.posicao), jogo.jogador.noChao);
            }
            case "ferir" -> jogo.recursos.ferir(Double.parseDouble(p[1]));
            case "pintar" -> jogo.opcoes.proximaPintura();
            case "relogio" -> printf("RELOGIO %s %.1f%n", p[1], jogo.relogio);
            case "graficos" -> {
                if (jogo.opcoes.graficosAltos() != p[1].equals("altos")) {
                    jogo.opcoes.alternarGraficos();
                }
                println("GRAFICOS " + (jogo.opcoes.graficosAltos() ? "altos" : "leves"));
            }
            case "sala" -> {
                jogo.sala.colocar(new Vetor3(Double.parseDouble(p[1]), 0, Double.parseDouble(p[2])),
                        Double.parseDouble(p[3]));
                avancar(0.3f);
            }
            case "abrigo" -> {
                // local x z olharX olharZ, no espaco do abrigo
                var a = jogo.mapa.abrigo(p[1]);
                jogo.jogador.parar();
                jogo.jogador.posicao.set(a.paraMundo(Double.parseDouble(p[2]), 0.1, Double.parseDouble(p[3])));
                jogo.jogador.noChao = true;
                jogo.olharPara(a.paraMundo(Double.parseDouble(p[4]), 0.1, Double.parseDouble(p[5])));
                avancar(0.3f);
            }
            case "entrar" -> {
                entrarNoAbrigo(jogo.mapa.abrigo(p[1]).ponto(br.unifor.resgateorbital.domain.mundo.Abrigo.Ponto.ARMARIO));
            }
            case "terminais" -> {
                for (Interativo i : jogo.interativos) {
                    if (i.servico() != null && jogo.mapa.dentroDeSolido(i.posicao.copia()
                            .somar(jogo.mapa.corpoDe(i.posicao).cima(i.posicao, new Vetor3()), 0.8), 0.7)) {
                        println("TERMINAL DENTRO DE CONSTRUCAO: " + i.id);
                    }
                }
                println("TERMINAIS conferidos");
            }
            case "foto" -> foto(p[1]);
            case "medir" -> medir(Float.parseFloat(p[1]), String.join(" ", Arrays.copyOfRange(p, 2, p.length)));
            case "clicar" -> {
                String rotulo = String.join(" ", Arrays.copyOfRange(p, 1, p.length));
                boolean achou = aplicativo.clicar(rotulo);
                avancar(0.2f);
                println("CLICAR " + rotulo + (achou ? " -> " : " (botao nao encontrado) -> ") + resumo());
            }
            case "tecla" -> {
                int codigo = Keys.valueOf(p[1].replace('_', ' '));
                jogo.entrada.keyDown(codigo);
                passo();
                jogo.entrada.keyUp(codigo);
                avancar(0.2f);
                println("TECLA " + p[1] + " -> " + resumo());
            }
            case "foco" -> {
                jogo.entrada.keyDown(Keys.W);
                aplicativo.perderFoco();
                println("PERDER FOCO com W apertado -> " + resumo() + " w=" + jogo.entrada.segurando(Keys.W));
            }
            case "sons" -> println("SONS abertos sem erro: " + aplicativo.conferirSons());
            case "sair" -> Gdx.app.exit();
            default -> println("COMANDO DESCONHECIDO " + linha);
        }
    }

    private void passo() {
        jogo.atualizar(PASSO);
        cena.atualizar(PASSO);
    }

    private void avancar(float segundos) {
        int n = Math.round(segundos / PASSO);
        for (int i = 0; i < n; i++) {
            passo();
            if (i % 3 == 0) {
                cena.construirTerreno(12);
            }
        }
        cena.construirTerreno(300);
    }

    private boolean condicao(String c) {
        return switch (c) {
            case "pousada" -> jogo.nave.modo() == Nave.Modo.POUSADA;
            case "voando" -> jogo.nave.modo() == Nave.Modo.VOANDO;
            case "fora" -> jogo.modo() == Jogo.Modo.FORA;
            case "dentro" -> jogo.modo() == Jogo.Modo.DENTRO;
            case "piloto" -> jogo.modo() == Jogo.Modo.PILOTO;
            case "semauto" -> !jogo.pilotoAutomatico();
            case "atmosfera" -> jogo.nave.altitudeSobreMarte() < 700;
            default -> false;
        };
    }

    private void ate(String c, float maximo) {
        float t = 0;
        while (!condicao(c) && t < maximo) {
            avancar(0.5f);
            t += 0.5f;
        }
        println("ATE " + c + " -> " + (condicao(c) ? "ok em " + t + " s" : "ESTOUROU " + maximo + " s"));
    }

    private Vetor3 alvo(String nome) {
        if (nome.equals("carro")) {
            return jogo.carro.posicao;
        }
        if (nome.equals("nave")) {
            return jogo.nave.pontoDaRampa(Nave.PE_DA_RAMPA);
        }
        Tripulante t = jogo.equipe.buscar(nome);
        if (t != null) {
            return t.posicao;
        }
        for (Interativo i : jogo.interativos) {
            if (i.id.equals(nome)) {
                return i.posicao;
            }
        }
        return null;
    }

    /** Anda ate perto do alvo, contornando obstaculos quando empaca. */
    private boolean caminhar(Vetor3 destino, double folga, float maximo, boolean humano) {
        float t = 0;
        double menor = Double.MAX_VALUE;
        float semProgresso = 0;
        double desvio = 0;
        jogo.entrada.keyDown(Keys.W);
        jogo.entrada.keyDown(Keys.SHIFT_LEFT);
        while (t < maximo && jogo.jogador.posicao.distancia(destino) > folga && jogo.modo() == Jogo.Modo.FORA
                && jogo.tela() == Jogo.Tela.JOGO) {
            Vetor3 mira = destino.copia();
            if (desvio != 0) {
                Vetor3 lado = destino.copia().subtrair(jogo.jogador.posicao).vetorial(jogo.jogador.cima).normalizar();
                mira = jogo.jogador.posicao.copia().somar(lado, desvio * 10)
                        .somar(destino.copia().subtrair(jogo.jogador.posicao).normalizar(), 2);
            }
            jogo.olharPara(mira);
            for (int i = 0; i < 6; i++) {
                passo();
            }
            t += PASSO * 6;
            double d = jogo.jogador.posicao.distancia(destino);
            semProgresso = d < menor - 0.3 ? 0 : semProgresso + PASSO * 6;
            menor = Math.min(menor, d);
            if (semProgresso > 1.2f) {
                desvio = desvio > 0 ? -1.4 : 1.4;
                semProgresso = 0;
                menor = d;
                jogo.entrada.keyDown(Keys.SPACE);
            } else if (semProgresso > 0.5f) {
                jogo.entrada.keyUp(Keys.SPACE);
                desvio *= 0.9;
            }
        }
        jogo.entrada.keyUp(Keys.W);
        jogo.entrada.keyUp(Keys.SHIFT_LEFT);
        jogo.entrada.keyUp(Keys.SPACE);
        avancar(0.6f);
        return jogo.jogador.posicao.distancia(destino) <= folga + 1;
    }

    private void andar(String nome, float maximo) {
        Vetor3 d = alvo(nome);
        boolean ok = d != null && caminhar(d.copia(), nome.equals("nave") ? 4 : 3.2, maximo, true);
        println("ANDAR " + nome + " -> " + (ok ? "ok" : "FALHOU"
                + (d == null ? " (alvo nao existe)" : " a " + Math.round(jogo.jogador.posicao.distancia(d)) + " m")));
    }

    private void segurar(String tecla, float segundos) {
        int codigo = Keys.valueOf(tecla.replace('_', ' '));
        jogo.entrada.keyDown(codigo);
        double maior = 0;
        for (float t = 0; t < segundos; t += 0.2f) {
            avancar(0.2f);
            maior = Math.max(maior, jogo.mapa.corpoDe(jogo.jogador.posicao).altura(jogo.jogador.posicao));
        }
        jogo.entrada.keyUp(codigo);
        printf("SEGURAR %s %.0f s -> altura maxima %.1f m, carga do jato %.2f%n", tecla, segundos, maior,
                jogo.jogador.jato);
    }

    /**
     * Joga o capitulo em andamento do comeco ao fim, usando so as acoes do jogador. Os recursos sao
     * acompanhados: um fracasso aparece no relatorio.
     */
    private void jogar(float maximo) {
        if (jogo.missao() == null) {
            println("JOGAR sem missao ativa");
            return;
        }
        String id = jogo.missao().capitulo().id();
        float inicio = (float) jogo.relogio;
        int passoAnterior = -1;
        float parado = 0;
        while (jogo.missao() != null && jogo.relogio - inicio < maximo) {
            if (jogo.tela() == Jogo.Tela.ESCOLHA) {
                jogo.escolher(jogo.historia.escolha().opcoes().get(1));
                avancar(0.5f);
                continue;
            }
            if (jogo.tela() == Jogo.Tela.CARTOES) {
                jogo.pularPaginas();
                avancar(0.2f);
                continue;
            }
            if (jogo.tela() == Jogo.Tela.ANIMACAO) {
                passarCena();
                continue;
            }
            if (jogo.tela() == Jogo.Tela.FRACASSO) {
                println("FRACASSO em " + id + ": " + jogo.motivoDoFracasso());
                return;
            }
            Historia.Passo p = jogo.missao().passo();
            if (jogo.missao().indice() != passoAnterior) {
                passoAnterior = jogo.missao().indice();
                printf("  %s passo %d %s  (t=%.0f s, O2=%.0f, casco=%.0f)%n", id, passoAnterior + 1,
                        p.tipo(), jogo.relogio - inicio, jogo.recursos.oxigenio(), jogo.recursos.casco());
            }
            executarPasso(p);
            avancar(0.5f);
            parado += 0.5f;
        }
        boolean concluida = jogo.campanha.concluido(id);
        while (jogo.tela() == Jogo.Tela.CARTOES || jogo.tela() == Jogo.Tela.ANIMACAO) {
            if (jogo.tela() == Jogo.Tela.ANIMACAO) {
                passarCena();
            }
            jogo.pularPaginas();
            avancar(0.5f);
        }
        printf("JOGAR %s -> %s em %.0f s (creditos %d)%n", id,
                concluida && jogo.missao() == null ? "CONCLUIDA" : "NAO CONCLUIDA", jogo.relogio - inicio,
                jogo.campanha.creditos());
    }

    private void passarCena() {
        println("CENA " + jogo.animacao().acima);
        jogo.encerrarAnimacao();
    }

    /** Se o alvo esta dentro de um abrigo, da a volta ate a porta e entra antes de chegar nele. */
    private void entrarNoAbrigo(Vetor3 alvo) {
        if (alvo == null) {
            return;
        }
        var a = jogo.mapa.abrigoEm(alvo.copia().somar(jogo.jogador.cima, 0.5));
        if (a == null || jogo.abrigoDoJogador() == a) {
            return;
        }
        Vetor3 eu = a.paraLocal(jogo.jogador.posicao);
        if (eu.z < 5 && Math.abs(eu.x) < 7) {
            double lado = eu.x < 0 ? -8 : 8;
            caminhar(a.paraMundo(lado, 0, Math.min(eu.z, 0)), 1.5, 30, false);
            caminhar(a.paraMundo(lado, 0, 7), 1.5, 30, false);
        }
        caminhar(a.frenteDaPorta(2.2), 1.2, 60, false);
        boolean entrou = caminhar(a.paraMundo(0, 0, 0.5), 1.2, 20, false);
        println("ABRIGO " + a.id + (jogo.abrigoDoJogador() == a ? " entrou" : " NAO ENTROU " + entrou));
    }

    /** Combate automatico: chega perto e atira com o canhao. Recupera o corpo para o teste nao depender de esquiva. */
    private void combater() {
        var chefao = jogo.chefao;
        Vetor3 alvo = chefao == null ? jogo.postoDoChefao() : chefao.posicao;
        if (jogo.jogador.posicao.distancia(alvo) > 30) {
            caminhar(alvo.copia(), 24, 60, false);
        }
        if (chefao != null) {
            jogo.arsenal.escolher(br.unifor.resgateorbital.domain.jogo.Arsenal.Arma.CANHAO);
            Vetor3 olho = jogo.jogador.posicao.copia().somar(jogo.jogador.cima, 3);
            jogo.atirar(olho, chefao.centro().subtrair(olho));
            if (jogo.recursos.vida() < 40) {
                jogo.recursos.descansar();
                println("COMBATE vida recuperada pelo roteiro");
            }
            printf("COMBATE chefao %d de vida a %.0f m%n", chefao.vida(),
                    jogo.jogador.posicao.distancia(chefao.posicao));
        }
        avancar(0.7f);
    }

    private void executarPasso(Historia.Passo p) {
        Jogo.Modo modo = jogo.modo();
        if (modo == Jogo.Modo.CENA) {
            return;
        }
        boolean precisaSair = p.tipo() == Historia.TipoPasso.DESCER || p.tipo() == Historia.TipoPasso.RESGATAR
                || p.tipo() == Historia.TipoPasso.USAR || p.tipo() == Historia.TipoPasso.PULSAR
                || p.tipo() == Historia.TipoPasso.CHEFAO;
        boolean precisaVoar = p.tipo() == Historia.TipoPasso.POUSAR || p.tipo() == Historia.TipoPasso.ENTREGAR
                || p.tipo() == Historia.TipoPasso.ORBITA;
        if (precisaSair && modo != Jogo.Modo.FORA) {
            if (jogo.nave.modo() != Nave.Modo.POUSADA) {
                voar(jogo.missao().capitulo().local());
            } else if (jogo.nave.faltaAncorar()) {
                jogo.executar(modo == Jogo.Modo.DENTRO ? "ancorar" : "pouso");
            } else {
                jogo.executar("porta");
            }
            return;
        }
        if ((precisaVoar || p.tipo() == Historia.TipoPasso.EMBARCAR || p.tipo() == Historia.TipoPasso.ANCORAR)
                && modo == Jogo.Modo.FORA) {
            Vetor3 pe = jogo.nave.pontoDaRampa(Nave.PE_DA_RAMPA);
            if (jogo.jogador.posicao.distancia(pe) > 6) {
                contornarNave();
                caminhar(pe, 4, 60, false);
            }
            jogo.executar("porta");
            return;
        }
        if (precisaVoar || p.tipo() == Historia.TipoPasso.ANCORAR) {
            if (modo == Jogo.Modo.DENTRO) {
                jogo.executar("assento");
                return;
            }
            if (p.tipo() == Historia.TipoPasso.ANCORAR) {
                if (jogo.nave.modo() == Nave.Modo.POUSADA) {
                    jogo.executar("pouso");
                }
                return;
            }
            voar(p.tipo() == Historia.TipoPasso.ORBITA ? null : p.local());
            return;
        }
        switch (p.tipo()) {
            case CHEFAO -> combater();
            case RESGATAR -> {
                for (String npc : p.npcs()) {
                    Tripulante t = jogo.equipe.buscar(npc);
                    if (t != null && t.estado == Tripulante.Estado.ESPERANDO) {
                        caminhar(t.posicao.copia(), 4, 60, false);
                        return;
                    }
                }
            }
            case USAR -> {
                for (String objeto : p.objetos()) {
                    if (jogo.missao().usado(objeto)) {
                        continue;
                    }
                    if (objeto.equals("sensores") || objeto.equals("vazamento")) {
                        if (jogo.jogador.posicao.distancia(jogo.nave.posicao) > 12) {
                            caminhar(jogo.nave.posicao.copia(), 11, 60, false);
                        }
                    } else {
                        entrarNoAbrigo(alvo(objeto));
                        Vetor3 d = alvo(objeto);
                        boolean guardado = d != null && jogo.mapa.abrigoEm(d.copia().somar(jogo.jogador.cima, 0.5)) != null;
                        if (d != null && jogo.jogador.posicao.distancia(d) > (guardado ? 2 : 4)) {
                            caminhar(d.copia(), guardado ? 1.2 : 3.2, 60, false);
                        }
                    }
                    if (jogo.progressoDaInteracao() < 0) {
                        jogo.executar("usar");
                    }
                    avancar(1.6f);
                    return;
                }
            }
            case PULSAR -> {
                for (br.unifor.resgateorbital.domain.jogo.Zelador z : jogo.zeladores) {
                    if (z.desligado == 0 && z.acordado) {
                        caminhar(z.posicao.copia(), 6, 20, false);
                        jogo.executar("pulso");
                        return;
                    }
                }
            }
            default -> {
            }
        }
    }

    /** Se a nave esta no caminho ate a rampa, passa primeiro por tras dela. */
    private void contornarNave() {
        Vetor3 l = jogo.nave.paraLocal(jogo.jogador.posicao);
        if (l.z < 9) {
            double lado = l.x >= 0 ? 14 : -14;
            Vetor3 canto = jogo.nave.paraMundo(lado, -Nave.PE, 15);
            jogo.mapa.corpoDe(canto).colocar(canto, 0);
            caminhar(canto, 4, 40, false);
        }
    }

    private void voar(String destino) {
        if (jogo.modo() == Jogo.Modo.DENTRO) {
            jogo.executar("assento");
            return;
        }
        if (jogo.modo() != Jogo.Modo.PILOTO) {
            return;
        }
        if (jogo.nave.modo() == Nave.Modo.POUSADA) {
            if (destino == null || !destino.equals(jogo.nave.local())) {
                if (jogo.nave.faltaAncorar()) {
                    jogo.nave.ancorar();
                }
                jogo.executar("pouso");
            }
        } else if (jogo.nave.modo() == Nave.Modo.VOANDO && !jogo.pilotoAutomatico()) {
            jogo.executar("auto");
        }
    }

    private String resumo() {
        return "tela=" + jogo.tela() + " modo=" + jogo.modo() + " nave=" + jogo.nave.modo() + " alt="
                + Math.round(jogo.nave.altura());
    }

    private String estado() {
        return "modo=" + jogo.modo() + " tela=" + jogo.tela() + " nave=" + jogo.nave.modo() + " local="
                + jogo.nave.local() + " altura=" + Math.round(jogo.nave.altura()) + " altMarte="
                + Math.round(jogo.nave.altitudeSobreMarte()) + " vel=" + Math.round(jogo.nave.velocidade())
                + " lugar=\"" + jogo.nomeDoLugar() + "\" O2=" + Math.round(jogo.recursos.oxigenio()) + " casco="
                + Math.round(jogo.recursos.casco()) + " comb=" + Math.round(jogo.recursos.combustivel()) + " faixa=\""
                + jogo.faixa() + "\" acoes="
                + jogo.acoes().stream().map(a -> a.texto + (a.ativo ? "" : " (inativo)")).collect(java.util.stream.Collectors.toList());
    }

    private void foto(String nome) {
        aplicativo.desenhar(PASSO);
        Pixmap imagem = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(),
                Gdx.graphics.getBackBufferHeight());
        FileHandle arquivo = Gdx.files.absolute(System.getProperty("capturas", ".") + "/" + nome + ".png");
        PixmapIO.writePNG(arquivo, imagem, 6, true);
        imagem.dispose();
        println("FOTO " + arquivo.path() + " (" + cena.desenhista.triangulos / 1000 + " mil triangulos, "
                + cena.desenhista.chamadas + " chamadas)");
    }

    /** Mede o custo de quadros completos (regras e desenho) no ponto atual. */
    private void medir(float segundos, String nome) {
        long inicio = System.nanoTime();
        long pior = 0;
        int n = 0;
        float dt = 1 / 60f;
        while (System.nanoTime() - inicio < segundos * 1e9) {
            long antes = System.nanoTime();
            // O tempo de jogo acompanha o relogio, como numa partida de verdade.
            aplicativo.quadro(dt);
            Gdx.gl.glFinish();
            dt = Math.min(0.05f, (System.nanoTime() - antes) / 1e9f);
            pior = Math.max(pior, System.nanoTime() - antes);
            n++;
        }
        printf("MEDIR %s: %.0f quadros por segundo sem sincronia, pior quadro %.1f ms, %d mil triangulos, "
                + "%d chamadas%n", nome, n / ((System.nanoTime() - inicio) / 1e9), pior / 1e6,
                cena.desenhista.triangulos / 1000, cena.desenhista.chamadas);
    }
}
