package br.unifor.resgateorbital.infrastructure;
import br.unifor.resgateorbital.application.*;

import br.unifor.resgateorbital.domain.*;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RankingLocalJson implements RankingRepository {
    private static final Pattern OBJETO = Pattern.compile("\\{([^{}]*)}");
    private final Path arquivo;

    public RankingLocalJson(File arquivo) { this.arquivo = Objects.requireNonNull(arquivo).toPath(); }

    @Override public synchronized List<EntradaRanking> top(int limite) {
        if (limite <= 0) return List.of();
        return carregar().stream()
                .sorted(Comparator.comparingInt(EntradaRanking::pontuacao).reversed()
                        .thenComparing(EntradaRanking::registradaEm, Comparator.reverseOrder()))
                .limit(limite).toList();
    }

    @Override public synchronized void registrar(EntradaRanking entrada) {
        List<EntradaRanking> entradas = carregar();
        entradas.add(Objects.requireNonNull(entrada));
        salvar(entradas);
    }

    private List<EntradaRanking> carregar() {
        if (!Files.exists(arquivo)) return new ArrayList<>();
        try {
            String json = Files.readString(arquivo, StandardCharsets.UTF_8);
            List<EntradaRanking> entradas = new ArrayList<>();
            Matcher matcher = OBJETO.matcher(json);
            while (matcher.find()) {
                String objeto = matcher.group(1);
                entradas.add(new EntradaRanking(string(objeto, "jogador"), inteiro(objeto, "pontuacao"),
                        Dificuldade.valueOf(string(objeto, "dificuldade")), Local.valueOf(string(objeto, "local")),
                        TipoMissao.valueOf(string(objeto, "tipoMissao")), Instant.parse(string(objeto, "registradaEm"))));
            }
            return entradas;
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível ler o ranking local.", e);
        } catch (IllegalArgumentException | java.time.DateTimeException e) {
            // Arquivo corrompido: o jogo segue com o ranking vazio.
            return new ArrayList<>();
        }
    }

    private void salvar(List<EntradaRanking> entradas) {
        StringBuilder json = new StringBuilder("[\n");
        for (int i = 0; i < entradas.size(); i++) {
            EntradaRanking e = entradas.get(i);
            json.append("  {\"jogador\":\"").append(escapar(e.jogador())).append("\",\"pontuacao\":")
                    .append(e.pontuacao()).append(",\"dificuldade\":\"").append(e.dificuldade())
                    .append("\",\"local\":\"").append(e.local()).append("\",\"tipoMissao\":\"")
                    .append(e.tipoMissao()).append("\",\"registradaEm\":\"").append(e.registradaEm())
                    .append("\"}").append(i + 1 == entradas.size() ? "\n" : ",\n");
        }
        json.append("]\n");
        try {
            Path pasta = arquivo.toAbsolutePath().getParent();
            if (pasta != null) Files.createDirectories(pasta);
            Files.writeString(arquivo, json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível salvar o ranking local.", e);
        }
    }

    private static String string(String objeto, String campo) {
        Matcher matcher = Pattern.compile("\"" + campo + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"").matcher(objeto);
        if (!matcher.find()) throw new IllegalArgumentException("Campo JSON inválido: " + campo);
        return desescapar(matcher.group(1));
    }

    private static int inteiro(String objeto, String campo) {
        Matcher matcher = Pattern.compile("\"" + campo + "\"\\s*:\\s*(-?\\d+)").matcher(objeto);
        if (!matcher.find()) throw new IllegalArgumentException("Campo JSON inválido: " + campo);
        return Integer.parseInt(matcher.group(1));
    }

    private static String desescapar(String valor) {
        StringBuilder resultado = new StringBuilder();
        boolean escape = false;
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            if (!escape && c == '\\') { escape = true; continue; }
            if (escape) {
                switch (c) {
                    case 'n' -> resultado.append('\n'); case 'r' -> resultado.append('\r'); case 't' -> resultado.append('\t');
                    case '"', '\\', '/' -> resultado.append(c);
                    default -> throw new IllegalArgumentException("Escape JSON inválido.");
                }
                escape = false;
            } else resultado.append(c);
        }
        if (escape) throw new IllegalArgumentException("Escape JSON incompleto.");
        return resultado.toString();
    }

    private static String escapar(String valor) {
        return valor.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")
                .replace("\r", "\\r").replace("\t", "\\t");
    }
}
