import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Verificações do repositório. Rode sempre na raiz.
 * <pre>
 * java tools/Verificar.java                                    regras comuns a todas as fases
 * java tools/Verificar.java propriedade lucas|carlos|miguel    arquivos alterados por autor [base]
 * </pre>
 * Sai com código 1 quando encontra violação.
 */
public final class Verificar {
    private static final Pattern BADLOGIC = Pattern.compile("com\\.badlogic");
    private static final Pattern NAO_VERSIONAR = Pattern.compile(
            "(^|/)(build|\\.gradle|out)/|(^|/)local\\.properties$|(^|/)ranking\\.json$|\\.mv\\.db$|\\.trace\\.db$|(^|/)\\.env$");
    private static final Pattern SEGREDO = Pattern.compile(
            "(password|senha|secret|segredo|token|api[_-]?key|jwt)[a-z_]*[\"']?\\s*[:=]\\s*[\"'][^\"'$\\{][^\"']{7,}[\"']",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern SEGREDO_FICTICIO = Pattern.compile(
            "exemplo|fict[ií]cio|\\$\\{|<[a-z_]+>|sua-senha|changeme", Pattern.CASE_INSENSITIVE);
    private static final Pattern ACENTO = Pattern.compile(
            "(class|interface|enum|record|void|int|long|float|double|boolean|String)\\s+[A-Za-z0-9_]*[^\\x00-\\x7F\\s]");
    private static final Pattern RELOGIO = Pattern.compile(
            "Thread\\.sleep|System\\.(currentTimeMillis|nanoTime)|Instant\\.now|LocalDateTime\\.now");

    private static int falhas;

    private Verificar() {
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        if (!Files.isDirectory(Path.of("tools"))) {
            System.out.println("Rode na raiz do repositório.");
            System.exit(2);
        }
        if (args.length > 0 && args[0].equals("propriedade")) {
            propriedade(args.length > 1 ? args[1] : "", args.length > 2 ? args[2] : "origin/main");
        } else {
            regrasComuns();
        }
    }

    private static void regrasComuns() throws IOException, InterruptedException {
        Path fases = Path.of("fases");
        if (!Files.isDirectory(fases)) {
            System.out.println("OK: ainda não há pasta fases/");
            return;
        }
        List<Path> arquivos;
        try (Stream<Path> caminho = Files.walk(fases)) {
            arquivos = caminho.filter(Files::isRegularFile).toList();
        }
        List<String> badlogic = new ArrayList<>();
        List<String> segredos = new ArrayList<>();
        List<String> acentos = new ArrayList<>();
        List<String> saidas = new ArrayList<>();
        List<String> relogios = new ArrayList<>();
        List<String> entidades = new ArrayList<>();

        for (Path arquivo : arquivos) {
            String nome = arquivo.toString().replace('\\', '/');
            if (nome.matches(".*/(build|\\.gradle|out)/.*")
                    || !nome.matches(".*\\.(java|properties|yml|yaml|gradle|json|md)$")) {
                continue;
            }
            boolean java = nome.endsWith(".java");
            boolean teste = nome.contains("/src/test/");
            List<String> linhas = ler(arquivo);
            String texto = String.join("\n", linhas);
            if (java && nome.matches(".*/(domain|application|infrastructure)/.*") && BADLOGIC.matcher(texto).find()) {
                badlogic.add(nome);
            }
            if (java && texto.contains("System.out") && !teste
                    && !nome.matches(".*(/console/.*|/lwjgl3/.*|Main\\.java)$")) {
                saidas.add(nome);
            }
            if (java && texto.contains("@RestController")
                    && Pattern.compile("import .*\\.(entidade|entity|modelo)\\.").matcher(texto).find()) {
                entidades.add(nome);
            }
            for (int i = 0; i < linhas.size(); i++) {
                String linha = linhas.get(i);
                String local = nome + ":" + (i + 1);
                if (!teste && SEGREDO.matcher(linha).find() && !SEGREDO_FICTICIO.matcher(linha).find()) {
                    segredos.add(local);
                }
                if (java && ACENTO.matcher(linha).find()) {
                    acentos.add(local);
                }
                if (java && !teste && nome.matches(".*/(domain|application)/.*") && RELOGIO.matcher(linha).find()) {
                    relogios.add(local);
                }
            }
        }

        relatar("com.badlogic em camada de regra", badlogic);
        relatar("arquivos que não devem ser versionados",
                git("ls-files", "fases").stream().filter(f -> NAO_VERSIONAR.matcher(f).find()).toList());
        relatar("possível segredo no código (valor omitido)", segredos);
        relatar("identificador Java com acento", acentos);
        relatar("System.out fora da camada console", saidas);
        relatar("relógio ou sleep em domain/application", relogios);
        try (Stream<Path> pastas = Files.list(fases)) {
            relatar("fase sem README.md", pastas.filter(Files::isDirectory)
                    .filter(p -> !Files.isRegularFile(p.resolve("README.md")))
                    .map(Path::toString).toList());
        }
        relatar("controller importa entidade (use DTO)", entidades);

        if (falhas == 0) {
            System.out.println("OK: verificações estáticas passaram.");
            return;
        }
        System.out.println("Total de falhas: " + falhas);
        System.exit(1);
    }

    private static void propriedade(String autor, String base) throws IOException, InterruptedException {
        String permitido = switch (autor) {
            case "lucas" -> "^(fases/fase-0-console/|fases/fase-1-refatoracao/|fases/fase-2-gradle/"
                    + "|docs/(CONTRATO_DOMINIO|decisoes|padroes-aplicados|perguntas-apresentacao|melhoria|gradle|auditoria)[^/]*\\.md$"
                    + "|fases/fase-7-evolucao-livre/README\\.md$|fases/fase-7-evolucao-livre/.*/(domain|application)/"
                    + "|fases/fase-7-evolucao-livre/(README|build\\.gradle|settings\\.gradle|gradlew|gradle/)"
                    + "|fases/fase-7-evolucao-livre/.*/src/test/|fases/fase-7-evolucao-livre/(cliente|servidor)/)";
            case "miguel" -> "^(fases/fase-3-libgdx/|fases/fase-4-interface-3d/|fases/fase-5-servidor-ranking/cliente/"
                    + "|fases/fase-6-android/cliente/|fases/fase-7-evolucao-livre/.*/(gdx|assets)/"
                    + "|fases/fase-7-evolucao-livre/.*/src/test/.*/gdx/|assets/(modelos|retratos)/|tools/blender/"
                    + "|fases/fase-6-android/README\\.md$|docs/ASSETS\\.md$"
                    + "|docs/(DESIGN_DO_JOGO|ciclo-de-vida-libgdx|tutorial-interface-3d|android-toque|melhoria-visual)[^/]*\\.md$)";
            case "carlos" -> "^(fases/fase-5-servidor-ranking/(servidor/|README\\.md|docs/)|fases/fase-6-android/servidor/"
                    + "|assets/audio/|tools/audio/|tools/[^/]+\\.sh$|README\\.md$|\\.github/|equipe/|tools/Verificar\\.java$|\\.gitignore$"
                    + "|\\.gitattributes$|\\.editorconfig$|AGENTS\\.md$|CLAUDE\\.md$|PLANO_DO_PROJETO\\.md$|BACKLOG_ISSUES\\.md$"
                    + "|docs/(CONTRATO_API|android|ASSETS_AUDIO|relatorio|roteiro-demo|roteiro-apresentacao|retrospectiva"
                    + "|checklist-entrega|checklist-qa|diagramas|dados-de-teste)[^/]*\\.(md|pdf)$)";
            default -> null;
        };
        if (permitido == null) {
            System.out.println("Uso: java tools/Verificar.java propriedade lucas|carlos|miguel [base]");
            System.exit(2);
        }
        Pattern padrao = Pattern.compile(permitido);
        List<String> fora = git("diff", "--name-only", base + "...HEAD").stream()
                .filter(f -> !padrao.matcher(f).find()).toList();
        if (fora.isEmpty()) {
            System.out.println("OK: só há arquivos permitidos para " + autor + ".");
            return;
        }
        System.out.println("FALHA: arquivos fora da propriedade de " + autor + ":");
        fora.forEach(System.out::println);
        System.out.println("Correção de domínio é do Lucas (abra issue). Caso contrário, abra issue para o dono.");
        System.exit(1);
    }

    private static void relatar(String titulo, List<String> ocorrencias) {
        if (ocorrencias.isEmpty()) {
            return;
        }
        falhas++;
        System.out.println("FALHA: " + titulo + ":");
        ocorrencias.forEach(System.out::println);
    }

    private static List<String> ler(Path arquivo) {
        try {
            return new String(Files.readAllBytes(arquivo), StandardCharsets.UTF_8).lines().toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível ler " + arquivo, e);
        }
    }

    private static List<String> git(String... argumentos) throws IOException, InterruptedException {
        List<String> comando = new ArrayList<>(List.of("git", "-c", "core.quotepath=false"));
        comando.addAll(List.of(argumentos));
        Process processo = new ProcessBuilder(comando).redirectError(ProcessBuilder.Redirect.INHERIT).start();
        List<String> linhas = new String(processo.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .lines().toList();
        if (processo.waitFor() != 0) {
            System.out.println("Falha ao executar o git (a base existe? faça git fetch).");
            System.exit(2);
        }
        return linhas;
    }
}
