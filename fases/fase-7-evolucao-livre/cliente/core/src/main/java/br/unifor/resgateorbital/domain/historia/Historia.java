package br.unifor.resgateorbital.domain.historia;

import java.util.List;
import java.util.Map;

/** A campanha como dados. Quem le o JSON e monta estes objetos e a camada de apresentacao. */
public record Historia(String titulo, Map<String, Personagem> personagens, List<Cartao> prologo, List<String> atos,
        List<Capitulo> capitulos, Escolha escolha, Map<String, List<Cartao>> finais, List<Cartao> derrota,
        List<Segredo> segredos, List<Posicao> geradores, List<Melhoria> melhorias) {

    /** Aparencia do retrato em pixels e tom da voz. Cores em RGB hexadecimal. */
    public record Personagem(String fundo, String traje, String pele, String cabelo, String robo, String olho,
            boolean oculos, double tom) {
    }

    public record Cartao(String titulo, String texto) {
    }

    public record Fala(String quem, String frase) {
    }

    /** Algo em um local, a (leste, norte) metros da origem. */
    public record Posicao(String id, String local, double leste, double norte) {
    }

    public record Npc(String id, String nome, int cor, String local, double leste, double norte, boolean ferido) {
    }

    public record Objeto(String id, String tipo, String local, double leste, double norte, String rotulo) {
    }

    public record Robo(String local, double leste, double norte, boolean guarda, int desperta) {
    }

    public enum TipoPasso {
        POUSAR, ANCORAR, DESCER, USAR, RESGATAR, PULSAR, EMBARCAR, ORBITA, ENTREGAR, ESCOLHA, CHEFAO
    }

    public record Passo(TipoPasso tipo, String texto, String local, List<String> objetos, List<String> npcs,
            int quantidade, String perigo, boolean fimDoPerigo, double tempo, boolean desperta, List<Fala> falas) {
    }

    public record Capitulo(String id, int numero, int ato, String titulo, String local, String tipo,
            int recompensa, String imprevisto, List<String> requer, String sinopse, List<String> prologo,
            List<Npc> npcs, List<Objeto> objetos, List<Robo> zeladores, List<Passo> passos, List<Fala> epilogo) {
    }

    public record Opcao(String id, String rotulo, String detalhe, List<Fala> falas) {
    }

    public record Escolha(String titulo, String texto, List<Opcao> opcoes) {
    }

    public record Segredo(String id, String local, double leste, double norte, String modelo, String titulo,
            String texto) {
    }

    public record Melhoria(String id, String nome, String efeito) {
    }

    public Capitulo capitulo(String id) {
        for (Capitulo c : capitulos) {
            if (c.id().equals(id)) {
                return c;
            }
        }
        throw new IllegalArgumentException("capitulo desconhecido: " + id);
    }
}
