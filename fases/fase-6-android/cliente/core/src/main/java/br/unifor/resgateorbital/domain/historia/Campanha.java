package br.unifor.resgateorbital.domain.historia;

import br.unifor.resgateorbital.domain.jogo.Melhoria;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** Progresso da campanha: capitulos, segredos, creditos, melhorias, vitoria e derrota. */
public final class Campanha {
    public static final int CREDITOS_INICIAIS = 100;
    public static final int LIMITE_DE_FRACASSOS = 3;

    private final Historia historia;
    private final ProgressoRepository repositorio;
    private final Set<String> concluidos = new LinkedHashSet<>();
    private final Set<String> segredos = new LinkedHashSet<>();
    private final Map<Melhoria, Integer> melhorias = new EnumMap<>(Melhoria.class);
    private int creditos = CREDITOS_INICIAIS;
    private int fracassos;
    private String escolha = "";
    /** Libera todos os capitulos e nao conta fracassos, para apresentar o jogo. */
    private boolean apresentacao;
    private boolean temSalvamento;

    public Campanha(Historia historia, ProgressoRepository repositorio) {
        this.historia = historia;
        this.repositorio = repositorio;
        carregar();
    }

    private void carregar() {
        Map<String, String> d = repositorio.carregar();
        temSalvamento = d.containsKey("creditos");
        if (!temSalvamento) {
            return;
        }
        separar(d.getOrDefault("concluidos", ""), concluidos);
        separar(d.getOrDefault("segredos", ""), segredos);
        creditos = numero(d.get("creditos"), CREDITOS_INICIAIS);
        fracassos = numero(d.get("fracassos"), 0);
        escolha = d.getOrDefault("escolha", "");
        for (Melhoria m : Melhoria.values()) {
            melhorias.put(m, Math.min(Melhoria.NIVEL_MAXIMO, numero(d.get(m.id()), 0)));
        }
    }

    private static void separar(String texto, Set<String> destino) {
        for (String parte : texto.split(",")) {
            if (!parte.isEmpty()) {
                destino.add(parte);
            }
        }
    }

    /** Um valor corrompido no salvamento nao pode derrubar o jogo. */
    private static int numero(String texto, int padrao) {
        try {
            return texto == null ? padrao : Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return padrao;
        }
    }

    private void salvar() {
        if (apresentacao) {
            return;
        }
        Map<String, String> d = new HashMap<>();
        d.put("concluidos", String.join(",", concluidos));
        d.put("segredos", String.join(",", segredos));
        d.put("creditos", Integer.toString(creditos));
        d.put("fracassos", Integer.toString(fracassos));
        d.put("escolha", escolha);
        for (Melhoria m : Melhoria.values()) {
            d.put(m.id(), Integer.toString(nivel(m)));
        }
        repositorio.salvar(d);
        temSalvamento = true;
    }

    public void novaCampanha() {
        apresentacao = false;
        zerar();
        salvar();
    }

    private void zerar() {
        concluidos.clear();
        segredos.clear();
        melhorias.clear();
        creditos = CREDITOS_INICIAIS;
        fracassos = 0;
        escolha = "";
    }

    public void continuar() {
        apresentacao = false;
        zerar();
        carregar();
    }

    /** Modo de apresentacao: tudo liberado, sem gravar por cima da campanha do jogador. */
    public void modoApresentacao() {
        zerar();
        apresentacao = true;
        creditos = 600;
    }

    public boolean emApresentacao() {
        return apresentacao;
    }

    public boolean temSalvamento() {
        return temSalvamento;
    }

    public boolean concluido(String id) {
        return concluidos.contains(id);
    }

    public boolean disponivel(Historia.Capitulo c) {
        return apresentacao || concluidos.containsAll(c.requer());
    }

    /** O primeiro capitulo liberado e ainda nao concluido, ou nulo. */
    public Historia.Capitulo proximo() {
        for (Historia.Capitulo c : historia.capitulos()) {
            if (!concluido(c.id()) && disponivel(c)) {
                return c;
            }
        }
        return null;
    }

    /** Registra a vitoria no capitulo e devolve os creditos ganhos (repetir nao paga de novo). */
    public int concluir(Historia.Capitulo c) {
        int ganho = concluidos.add(c.id()) ? c.recompensa() : 0;
        creditos += ganho;
        salvar();
        return ganho;
    }

    public void fracassar() {
        if (!apresentacao) {
            fracassos++;
            salvar();
        }
    }

    public boolean derrota() {
        return fracassos >= LIMITE_DE_FRACASSOS;
    }

    public boolean vitoria() {
        return concluidos.size() >= historia.capitulos().size();
    }

    public boolean coletar(String segredo) {
        boolean novo = segredos.add(segredo);
        if (novo) {
            creditos += 25;
            salvar();
        }
        return novo;
    }

    public boolean temSegredo(String id) {
        return segredos.contains(id);
    }

    public int quantidadeDeSegredos() {
        return segredos.size();
    }

    public boolean finalSecreto() {
        return segredos.size() >= historia.segredos().size();
    }

    public void creditar(int valor) {
        creditos += valor;
        salvar();
    }

    public int nivel(Melhoria m) {
        return melhorias.getOrDefault(m, 0);
    }

    public boolean comprar(Melhoria m) {
        int atual = nivel(m);
        if (atual >= Melhoria.NIVEL_MAXIMO || creditos < Melhoria.preco(atual)) {
            return false;
        }
        creditos -= Melhoria.preco(atual);
        melhorias.put(m, atual + 1);
        salvar();
        return true;
    }

    public void escolher(String opcao) {
        escolha = opcao;
        salvar();
    }

    public String escolha() {
        return escolha;
    }

    public int creditos() {
        return creditos;
    }

    public int fracassos() {
        return fracassos;
    }

    public Historia historia() {
        return historia;
    }
}
