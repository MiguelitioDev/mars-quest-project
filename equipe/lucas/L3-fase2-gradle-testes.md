# L3 — Fase 2: Gradle e testes (destrava o Miguel)

**Objetivo:** build reproduzível com Gradle Wrapper e testes JUnit 5 que protegem todas as regras.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `feat/fase-02-gradle`
- **Issues:** 12, 13
- **Entradas:** L2 mergeado.
- **Saídas exatas:**
  - `fases/fase-2-gradle/{settings.gradle, build.gradle, gradlew, gradlew.bat, gradle/wrapper/*}` (Gradle 8.7, Java 17, JUnit 5.10.x, `application` com `mainClass = br.unifor.resgateorbital.Main`)
  - `src/main/java/**` igual à Fase 1 (sem mudar regra) · `exemplos/` copiado
  - `src/test/java/br/unifor/resgateorbital/`: `LocalETerrenoTest`, `MovimentoEGravidadeTest`, `NaveEVooTest`, `TransicoesDeEstadoTest`, `EtapasDaMissaoTest`, `RecursosTest`, `ImprevistosTest`, `ResgateEPontuacaoTest`, `AliensTest`, `CampanhaTest`, `PersistenciaTest`, `ArquiteturaTest`
  - `docs/gradle.md` · `README.md` da fase
- **Só pode mexer em:** `fases/fase-2-gradle/` e `docs/gradle.md`.
- **Verificação (rodar e colar a saída real):** `./gradlew clean build` · `./gradlew test` · `./gradlew run -q --console=plain` com cada roteiro e `diff` com a saída esperada · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh lucas`
- **Parar e avisar se:** o `./gradlew` falhar por causa do JDK.
- **Commits (mensagens exatas, nesta ordem):**
  1. `chore(fase-2): copia fase 1 como ponto de partida`
  2. `build(gradle): adiciona wrapper, Java 17 e JUnit 5`
  3. `test(dominio): cobre locais, terreno, gravidade e movimento`
  4. `test(dominio): cobre nave, voo, estados e etapas`
  5. `test(dominio): cobre recursos e imprevistos`
  6. `test(aplicacao): cobre resgate, pontuação e campanha`
  7. `test(infra): cobre persistência de ranking e progresso`
  8. `test(arquitetura): proíbe com.badlogic nas camadas de regra`
  9. `docs(fase-2): guia do Gradle e README`
- **Depois do merge:** avisar Miguel e Carlos: o Miguel começa o M1.

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/lucas/L3-fase2-gradle-testes.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Crie fases/fase-2-gradle/ a partir de fases/fase-1-refatoracao/ (sem build/ e arquivos salvos; não altere a fase 1). Configure Gradle com wrapper e escreva os testes da Ficha cobrindo casos normais, bordas (combustível 0, casco 0, energia 0, limite do mapa, sem crédito, nível máximo, arquivo corrompido) e o que NÃO pode acontecer (ação inválida não muda estado). Testes com semente fixa e tempo simulado: sem janela, rede, relógio real ou Thread.sleep. O ArquiteturaTest varre o código-fonte e falha se domain, application ou infrastructure usarem com.badlogic.
```
