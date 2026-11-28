package br.unifor.resgateorbital;

import br.unifor.resgateorbital.application.*;
import br.unifor.resgateorbital.domain.*;
import br.unifor.resgateorbital.infrastructure.RankingLocalJson;
import java.io.File;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public final class Main {
    private static boolean mostrarEventos = true;
    private Main() {}

    public static void main(String[] args) {
        long semente = 42;
        Local local = Local.BASE_ARES;
        TipoMissao tipo = TipoMissao.RESGATE;
        Dificuldade dificuldade = Dificuldade.NORMAL;
        boolean roteiro = false;
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--semente" -> semente = Long.parseLong(args[++i]);
                case "--local" -> local = Local.valueOf(args[++i].toUpperCase(Locale.ROOT));
                case "--missao" -> tipo = TipoMissao.valueOf(args[++i].toUpperCase(Locale.ROOT));
                case "--dificuldade" -> dificuldade = Dificuldade.valueOf(args[++i].toUpperCase(Locale.ROOT));
                case "--imprevistos" -> {
                    String valor = args[++i];
                    if (!valor.equalsIgnoreCase("sim") && !valor.equalsIgnoreCase("nao"))
                        throw new IllegalArgumentException("Use --imprevistos sim|nao.");
                }
                case "--roteiro" -> roteiro = true;
                case "--ajuda" -> { ajudaOpcoes(); return; }
                default -> throw new IllegalArgumentException("Opção desconhecida: " + args[i]);
            }
        }

        OfertaDeMissao oferta = new OfertaDeMissao(1, tipo, local, creditosBase(tipo), "missao." + tipo.name().toLowerCase(Locale.ROOT));
        SessaoDeJogo sessao = SessaoDeJogo.nova(oferta, dificuldade, Map.of(), semente);
        System.out.printf("Resgate Orbital | %s | %s | semente %d%n", local.nomeExibicao(), tipo, semente);
        if (roteiro) executarRoteiro(sessao);
        else executarConsole(sessao);

        if (sessao.visao().status() != StatusPartida.EM_ANDAMENTO) {
            ResultadoDaMissao resultado = sessao.resultado();
            if (resultado.status() == StatusPartida.VITORIA) {
                new RankingLocalJson(new File("ranking.json")).registrar(new EntradaRanking(
                        "Jogador", resultado.pontuacao(), dificuldade, local, tipo, Instant.now()));
            }
            System.out.println("Resultado: " + resultado.status());
            System.out.println("Passageiros resgatados: " + resultado.resgatados());
            System.out.println("Etapas: DECOLAGEM -> DESLOCAMENTO -> ATERRISSAGEM -> EMBARQUE -> RETORNO");
        }
    }

    private static int creditosBase(TipoMissao tipo) {
        return switch (tipo) { case TRANSPORTE -> 100; case RESGATE -> 150; case EVACUACAO -> 200; };
    }

    private static void executarRoteiro(SessaoDeJogo sessao) {
        sessao.executar(new Acao.DecolarOuPousar());
        sessao.executar(new Acao.Impulso(1));
        avancarAte(sessao, EtapaDaMissao.ATERRISSAGEM);
        if (sessao.visao().status() != StatusPartida.EM_ANDAMENTO) return;
        sessao.executar(new Acao.DecolarOuPousar());
        sessao.executar(new Acao.AlternarNave());
        for (int i = 0; i < sessao.visao().passageiros().size(); i++) sessao.executar(new Acao.Resgatar());
        boolean resgatou = sessao.visao().passageiros().stream()
                .anyMatch(p -> p.situacao() == SituacaoPassageiro.ACOMPANHANDO);
        if (!resgatou) { sessao.abortar(); return; }
        sessao.executar(new Acao.AlternarNave());
        if (sessao.visao().jogador().estado() != EstadoJogador.NA_NAVE) { sessao.abortar(); return; }
        sessao.executar(new Acao.DecolarOuPousar());
        sessao.executar(new Acao.Impulso(1));
        for (int i = 0; i < 100_000 && sessao.visao().status() == StatusPartida.EM_ANDAMENTO; i++) sessao.atualizar(.05f);
        if (sessao.visao().status() == StatusPartida.EM_ANDAMENTO) sessao.abortar();
    }

    private static void avancarAte(SessaoDeJogo sessao, EtapaDaMissao etapa) {
        int passos = 0;
        while (sessao.visao().etapa() != etapa && sessao.visao().status() == StatusPartida.EM_ANDAMENTO && passos++ < 100_000)
            sessao.atualizar(.05f);
        if (sessao.visao().etapa() != etapa && sessao.visao().status() == StatusPartida.EM_ANDAMENTO) sessao.abortar();
    }

    private static void executarConsole(SessaoDeJogo sessao) {
        sessao.aoEvento(evento -> { if (mostrarEventos) System.out.println("- " + evento); });
        System.out.println("Comandos: status, ranking, roteiro, andar FRENTE LADO, virar GRAUS, correr on|off, pular,");
        System.out.println("          decolar, pousar, sair, entrar, resgatar, atacar, interagir, ancorar,");
        System.out.println("          impulso 0..1, avancar SEGUNDOS, ajuda, fim");
        try (Scanner entrada = new Scanner(System.in)) {
            while (sessao.visao().status() == StatusPartida.EM_ANDAMENTO && entrada.hasNextLine()) {
                String linha = entrada.nextLine().trim();
                if (linha.isEmpty()) continue;
                String[] partes = linha.split("\\s+");
                switch (partes[0].toLowerCase(Locale.ROOT)) {
                    case "status" -> mostrarStatus(sessao);
                    case "ranking" -> mostrarRanking();
                    case "roteiro" -> {
                        mostrarEventos = false;
                        try { executarRoteiro(sessao); }
                        finally { mostrarEventos = true; }
                    }
                    case "andar" -> sessao.executar(new Acao.Mover(numero(partes, 1, 0), numero(partes, 2, 0)));
                    case "virar" -> sessao.executar(new Acao.Girar(numero(partes, 1, 0)));
                    case "correr" -> sessao.executar(new Acao.Correr(partes.length > 1 && partes[1].equalsIgnoreCase("on")));
                    case "pular" -> sessao.executar(new Acao.Pular());
                    case "decolar", "pousar" -> sessao.executar(new Acao.DecolarOuPousar());
                    case "sair", "entrar" -> sessao.executar(new Acao.AlternarNave());
                    case "resgatar" -> sessao.executar(new Acao.Resgatar());
                    case "atacar" -> sessao.executar(new Acao.Atacar());
                    case "interagir" -> sessao.executar(new Acao.Interagir());
                    case "ancorar" -> sessao.executar(new Acao.Ancorar());
                    case "impulso" -> sessao.executar(new Acao.Impulso(numero(partes, 1, 1)));
                    case "avancar" -> sessao.atualizar(numero(partes, 1, .05f));
                    case "ajuda" -> ajudaComandos();
                    case "fim" -> sessao.abortar();
                    default -> System.out.println("Comando desconhecido. Digite ajuda.");
                }
                if (!partes[0].equalsIgnoreCase("roteiro")) mostrarStatus(sessao);
            }
        }
    }

    private static float numero(String[] partes, int indice, float padrao) {
        return partes.length > indice ? Float.parseFloat(partes[indice]) : padrao;
    }

    private static void mostrarStatus(SessaoDeJogo sessao) {
        VisaoDaPartida v = sessao.visao();
        long aBordo = v.passageiros().stream().filter(p -> p.situacao() == SituacaoPassageiro.A_BORDO).count();
        System.out.printf("Etapa: %s | Estado: %s | Combustível: %.1f | Casco: %d | Passageiros: %d/%d%n",
                v.etapa(), v.jogador().estado(), v.nave().combustivel(), v.nave().casco(), aBordo, v.passageiros().size());
    }

    private static void mostrarRanking() {
        var ranking = new RankingLocalJson(new File("ranking.json")).top(10);
        if (ranking.isEmpty()) { System.out.println("Ainda não há resultados no ranking local."); return; }
        for (int i = 0; i < ranking.size(); i++) {
            EntradaRanking entrada = ranking.get(i);
            System.out.printf("%d. %s — %d pontos (%s, %s, %s)%n", i + 1, entrada.jogador(), entrada.pontuacao(),
                    entrada.dificuldade(), entrada.local().nomeExibicao(), entrada.tipoMissao());
        }
    }

    private static void ajudaOpcoes() {
        System.out.println("Opções: --semente <n> --local <Local> --missao TRANSPORTE|RESGATE|EVACUACAO");
        System.out.println("         --dificuldade FACIL|NORMAL|DIFICIL --imprevistos sim|nao [--roteiro]");
    }

    private static void ajudaComandos() {
        System.out.println("Use andar frente lado, virar graus, correr on|off, pular, decolar, impulso 0..1,");
        System.out.println("avancar segundos, pousar, sair/entrar, resgatar, atacar, interagir, ancorar e status.");
    }
}
