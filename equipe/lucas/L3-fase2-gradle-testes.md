# L3 — Fase 2: Gradle e testes (issues 08, 09) — destrava o Miguel

**Objetivo:** build reproduzível com Gradle Wrapper e uma suíte JUnit 5 que protege as regras. Pasta: `fases/fase-2-gradle/`. Branch: `feat/fase-02-gradle`.

## Pré-requisito
JDK 17 no PATH e no `JAVA_HOME` (num terminal novo, `java -version` deve mostrar 17).

## Prompt
```text
Tarefa (Fase 2, Sprint L3): criar fases/fase-2-gradle/ a partir de fases/fase-1-refatoracao/ (sem build/, out/, ranking.json; NÃO alterar a fase 1).

Faça:
1. Projeto Gradle com Wrapper (Gradle 8.x), Java 17 (toolchain), JUnit 5, tarefa run para o console, mantendo o pacote br.unifor.resgateorbital e a estrutura em camadas.
2. Testes JUnit 5 para: gravidade (pulo, queda, custo de decolagem), transições de estado do jogador (válidas e inválidas), resgate de passageiros e pontuação, estratégias do alien com tempo simulado e semente fixa, ranking Top 5 (inserção, ordenação, limite, arquivo corrompido). Cubra casos normais, bordas (combustível zero, mochila cheia, limite do mapa, lista vazia) e o que NÃO deve acontecer.
3. Nenhum teste pode abrir janela, usar rede, relógio real ou Thread.sleep.
4. Um teste de arquitetura simples (varrendo o código-fonte) que falha se domain/application/infrastructure contiverem "com.badlogic".
5. README da fase com: ./gradlew build, ./gradlew test, ./gradlew run --console=plain, requisitos de ambiente.
6. docs/gradle.md curto explicando wrapper, toolchain e como os testes são organizados.
Rode ./gradlew clean build e mostre o resultado real. Se algo falhar, corrija ou me diga o que ficou pendente. Commits pequenos.
```

## Commits (usar estas mensagens exatas, nesta ordem)
1. `chore(fase-2): copia fase 1 como ponto de partida`
2. `build(gradle): adiciona wrapper, toolchain Java 17 e JUnit 5`
3. `test(dominio): cobre gravidade e custo de decolagem`
4. `test(dominio): cobre estados do jogador`
5. `test(aplicacao): cobre resgate, pontuação e eventos`
6. `test(dominio): cobre estratégias do alien com tempo simulado`
7. `test(infra): cobre ranking Top 5`
8. `test(arquitetura): proíbe com.badlogic fora de gdx/lwjgl3/android`
9. `docs(fase-2): README e guia do Gradle`

## Critérios de aceite
- [ ] `./gradlew clean build` e `./gradlew test` passam do zero (Windows: `gradlew.bat`).
- [ ] Testes cobrem normal, borda e o que não pode acontecer.
- [ ] Nenhum teste depende de janela, rede ou relógio real.
- [ ] Teste de arquitetura funcionando.
- [ ] Avisar Carlos e Miguel quando mergear: **o Miguel começa a Fase 3 a partir dela.**

## FICHA DE ENTREGA (manda mais que o prompt)
- **Entradas:** L2 mergeado (`fases/fase-1-refatoracao/`), `docs/CONTRATO_DOMINIO.md`.
- **Saídas exatas:**
  - `fases/fase-2-gradle/{settings.gradle, build.gradle, gradlew, gradlew.bat, gradle/wrapper/*}` (Gradle 8.7, toolchain Java 17, JUnit Jupiter 5.10.x, `application` com `mainClass = br.unifor.resgateorbital.Main`)
  - `fases/fase-2-gradle/src/main/java/**` copiado da Fase 1 **sem alteração de regra**; `src/test/java/br/unifor/resgateorbital/` com `GravidadeTest`, `TransicoesDeEstadoTest`, `ResgateEPontuacaoTest`, `AlienMovimentoTest`, `RankingLocalTest`, `ArquiteturaTest` (falha se `com.badlogic` aparecer em domain/application/infrastructure)
  - `fases/fase-2-gradle/exemplos/` copiado da Fase 1
  - `docs/gradle.md` · `fases/fase-2-gradle/README.md`
- **Verificação (colar saída):** `./gradlew clean build` · `./gradlew test` · `./gradlew run --console=plain -q < exemplos/entrada-semente42.txt` com `diff` contra `exemplos/saida-semente42.txt` · `bash tools/verificar.sh`.
- **Só pode mexer em:** `fases/fase-2-gradle/` e `docs/gradle.md`.
- **Parar e avisar se:** `./gradlew` não rodar por causa do JDK (precisa ser 17).
- **Branch:** `feat/fase-02-gradle`
- **Depois do merge:** avisar Miguel e Carlos (destrava o M1).
