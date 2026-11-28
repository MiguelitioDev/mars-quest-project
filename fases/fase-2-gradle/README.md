# Fase 2 — Gradle e testes de regras

Java 17, Gradle Wrapper 8.7 e JUnit 5.10.2. Os fontes de produção são cópia da Fase 1; a migração não altera regras.

## Compilar e testar

Nesta pasta, com `JAVA_HOME` apontando para um JDK 17:

```bash
./gradlew clean build
./gradlew test
```

No PowerShell, use `.\gradlew.bat clean build` e `.\gradlew.bat test`. Não é necessário instalar Gradle globalmente. Na primeira execução, o Wrapper baixa a distribuição e confere o SHA-256 fixado em `gradle/wrapper/gradle-wrapper.properties`.

## Rodar

```bash
./gradlew run -q --console=plain --args='--semente 42 --local BASE_ARES --missao RESGATE --dificuldade NORMAL --imprevistos nao' < exemplos/entrada-nucleo.txt > nucleo-real.txt
diff exemplos/saida-nucleo.txt nucleo-real.txt
./gradlew run -q --console=plain --args='--campanha --reiniciar-campanha --semente 73 --dificuldade DIFICIL --imprevistos sim' < exemplos/entrada-campanha.txt > campanha-real.txt
diff exemplos/saida-campanha.txt campanha-real.txt
```

`--reiniciar-campanha` substitui o progresso local. Para isolar saídas, crie uma pasta de trabalho e passe `-PdiretorioExecucao=/caminho/da/pasta` ao Gradle. Os arquivos JSON ficam nessa pasta; os fontes e as saídas esperadas não são alterados.

Para jogar sem roteiro: `./gradlew run -q --console=plain --args='--campanha'`.

## Organização e testes

- `src/main/java`: domínio, aplicação, adaptadores JSON, console e ponto de entrada.
- `src/test/java/br/unifor/resgateorbital`: testes das regras e das fronteiras.
- `exemplos`: mesmas entradas e saídas da Fase 1.
- Relatório de testes: `build/reports/tests/test/index.html`.

A suíte possui 87 testes em 12 grupos. Ela verifica as regras por cenários determinísticos, os dez imprevistos, persistência e arquitetura. Os fontes de produção permanecem iguais aos da Fase 1; consulte `docs/gradle.md` para o escopo de cada grupo.

Detalhes de comandos e versões: [gradle.md](../../docs/gradle.md). Decisões de arquitetura: [decisoes.md](../../docs/decisoes.md).

Na raiz do repositório:

```bash
bash tools/verificar.sh
bash tools/verificar-propriedade.sh lucas
```
