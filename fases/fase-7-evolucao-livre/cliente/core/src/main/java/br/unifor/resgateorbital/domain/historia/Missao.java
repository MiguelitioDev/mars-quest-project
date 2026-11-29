package br.unifor.resgateorbital.domain.historia;

import java.util.HashSet;
import java.util.Set;

/** Um capitulo em andamento: qual passo falta, que perigo esta ativo e quanto tempo resta. */
public final class Missao {
    /** O que a missao precisa saber sobre o jogo. */
    public interface Mundo {
        boolean pousadaEm(String local);

        boolean ancorada();

        boolean aPe();

        /** Encontrado: ja esta seguindo o jogador ou dentro da nave. */
        boolean encontrado(String npc);

        boolean embarcado(String npc);

        boolean aBordo();

        /** O chefao do capitulo ja caiu. */
        default boolean chefaoDerrotado() {
            return false;
        }

        boolean emOrbita();
    }

    public enum Aviso { NADA, NOVO_PASSO, CONCLUIDA, TEMPO_ESGOTADO }

    private final Historia.Capitulo capitulo;
    private final Set<String> usados = new HashSet<>();
    private int indice;
    private int desativados;
    private String perigo;
    private double tempo;
    private boolean escolheu;
    private boolean encerrada;

    public Missao(Historia.Capitulo capitulo) {
        this.capitulo = capitulo;
        entrar();
    }

    private void entrar() {
        Historia.Passo p = passo();
        if (p.perigo() != null) {
            perigo = p.perigo();
        }
        if (p.tempo() > 0) {
            tempo = p.tempo();
        }
        desativados = 0;
    }

    private void sair() {
        Historia.Passo p = passo();
        if (p.fimDoPerigo()) {
            perigo = null;
        }
        if (p.tempo() > 0) {
            tempo = 0;
        }
    }

    public Aviso atualizar(double dt, Mundo mundo) {
        if (encerrada) {
            return Aviso.NADA;
        }
        if (tempo > 0) {
            tempo = Math.max(0, tempo - dt);
            if (tempo == 0 && !cumprido(mundo)) {
                encerrada = true;
                return Aviso.TEMPO_ESGOTADO;
            }
        }
        if (!cumprido(mundo)) {
            return Aviso.NADA;
        }
        sair();
        if (indice == capitulo.passos().size() - 1) {
            encerrada = true;
            perigo = null;
            return Aviso.CONCLUIDA;
        }
        indice++;
        entrar();
        return Aviso.NOVO_PASSO;
    }

    private boolean cumprido(Mundo m) {
        Historia.Passo p = passo();
        switch (p.tipo()) {
            case POUSAR:
            case ENTREGAR:
                return m.pousadaEm(p.local());
            case ANCORAR:
                return m.ancorada();
            case DESCER:
                return m.aPe();
            case USAR:
                return usados.containsAll(p.objetos());
            case RESGATAR:
                return p.npcs().stream().allMatch(m::encontrado);
            case PULSAR:
                return desativados >= p.quantidade();
            case EMBARCAR:
                return m.aBordo() && capitulo.npcs().stream().allMatch(n -> m.embarcado(n.id()));
            case ORBITA:
                return m.emOrbita();
            case ESCOLHA:
                return escolheu;
            case CHEFAO:
                return m.chefaoDerrotado();
            default:
                return false;
        }
    }

    public Historia.Passo passo() {
        return capitulo.passos().get(indice);
    }

    public Historia.Capitulo capitulo() {
        return capitulo;
    }

    public int indice() {
        return indice;
    }

    /** Registra o uso de um objeto. */
    public void usar(String objeto) {
        usados.add(objeto);
    }

    public boolean usado(String objeto) {
        return usados.contains(objeto);
    }

    /** O objeto faz parte do passo atual e ainda nao foi usado? */
    public boolean espera(String objeto) {
        return passo().tipo() == Historia.TipoPasso.USAR && passo().objetos().contains(objeto)
                && !usados.contains(objeto);
    }

    public void roboDesativado() {
        if (passo().tipo() == Historia.TipoPasso.PULSAR) {
            desativados++;
        }
    }

    public int desativados() {
        return desativados;
    }

    public void escolher() {
        escolheu = true;
    }

    /** Perigo em curso (rochas, frio, sinal...), ou nulo. */
    public String perigo() {
        return perigo;
    }

    public void resolverPerigo(String qual) {
        if (qual.equals(perigo)) {
            perigo = null;
        }
    }

    /** Segundos restantes, ou 0 quando nao ha contagem. */
    public double tempo() {
        return tempo;
    }
}
