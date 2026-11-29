package br.unifor.resgateorbital.infrastructure;
import br.unifor.resgateorbital.application.*;

import br.unifor.resgateorbital.domain.Local;
import br.unifor.resgateorbital.domain.Melhoria;
import br.unifor.resgateorbital.application.ProgressoDaCampanha;
import br.unifor.resgateorbital.application.ProgressoRepository;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ProgressoLocalJson implements ProgressoRepository {
    private final Path arquivo;

    public ProgressoLocalJson(File arquivo) {
        this.arquivo = arquivo.toPath();
    }

    @Override
    public ProgressoDaCampanha carregar() {
        if (!Files.exists(arquivo)) return new ProgressoDaCampanha(100, Map.of(), Set.of(), 0);
        try {
            String json = new String(Files.readAllBytes(arquivo), StandardCharsets.UTF_8);
            int creditos = inteiro(json, "creditos");
            int fracassadas = inteiro(json, "missoesFracassadas");
            EnumMap<Melhoria, Integer> melhorias = new EnumMap<>(Melhoria.class);
            String blocoMelhorias = bloco(json, "melhorias", '{', '}');
            Matcher melhoria = Pattern.compile("\"([A-Z_]+)\"\\s*:\\s*(\\d+)").matcher(blocoMelhorias);
            while (melhoria.find()) melhorias.put(Melhoria.valueOf(melhoria.group(1)), Integer.parseInt(melhoria.group(2)));
            EnumSet<Local> locais = EnumSet.noneOf(Local.class);
            String blocoLocais = bloco(json, "locaisConcluidos", '[', ']');
            Matcher local = Pattern.compile("\"([A-Z_]+)\"").matcher(blocoLocais);
            while (local.find()) locais.add(Local.valueOf(local.group(1)));
            return new ProgressoDaCampanha(creditos, melhorias, locais, fracassadas);
        } catch (RuntimeException | IOException e) {
            throw new IllegalStateException("Não foi possível ler o progresso da campanha em " + arquivo + ".", e);
        }
    }

    @Override
    public void salvar(ProgressoDaCampanha progresso) {
        StringBuilder json = new StringBuilder("{\n  \"creditos\": ")
                .append(progresso.creditos()).append(",\n  \"missoesFracassadas\": ")
                .append(progresso.missoesFracassadas()).append(",\n  \"melhorias\": {");
        boolean primeiro = true;
        for (Melhoria melhoria : Melhoria.values()) {
            int nivel = progresso.melhorias().getOrDefault(melhoria, 0);
            if (nivel == 0) continue;
            json.append(primeiro ? "\n    " : ",\n    ").append('"').append(melhoria).append("\": ").append(nivel);
            primeiro = false;
        }
        if (!primeiro) json.append('\n').append("  ");
        json.append("},\n  \"locaisConcluidos\": [");
        primeiro = true;
        for (Local local : Local.values()) {
            if (!progresso.locaisConcluidos().contains(local)) continue;
            json.append(primeiro ? "\n    \"" : ",\n    \"").append(local).append('"');
            primeiro = false;
        }
        if (!primeiro) json.append('\n').append("  ");
        json.append("]\n}\n");
        try {
            Path parent = arquivo.toAbsolutePath().getParent();
            Files.createDirectories(parent);
            Path temporario = Files.createTempFile(parent, "progresso-", ".json.tmp");
            Files.write(temporario, json.toString().getBytes(StandardCharsets.UTF_8));
            try {
                Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException semMovimentoAtomico) {
                Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível salvar o progresso da campanha em " + arquivo + ".", e);
        }
    }

    private static int inteiro(String json, String campo) {
        Matcher matcher = Pattern.compile("\"" + campo + "\"\\s*:\\s*(\\d+)").matcher(json);
        if (!matcher.find()) throw new IllegalArgumentException("Campo ausente: " + campo);
        return Integer.parseInt(matcher.group(1));
    }

    private static String bloco(String json, String campo, char abertura, char fechamento) {
        int inicioCampo = json.indexOf('"' + campo + '"');
        if (inicioCampo < 0) throw new IllegalArgumentException("Campo ausente: " + campo);
        int inicio = json.indexOf(abertura == '{' ? '{' : '[', inicioCampo);
        int fim = json.indexOf(fechamento == '}' ? '}' : ']', inicio + 1);
        if (inicio < 0 || fim < 0) throw new IllegalArgumentException("Campo inválido: " + campo);
        return json.substring(inicio + 1, fim);
    }
}
