# Build da Fase 2

O projeto `fases/fase-2-gradle` usa Gradle 8.7, Java 17 e JUnit 5.10.2. O ponto de entrada permanece `br.unifor.resgateorbital.Main`.

## Wrapper e dependências

`gradlew`, `gradlew.bat`, `gradle-wrapper.jar` e `gradle-wrapper.properties` são versionados. A distribuição vem de `https://services.gradle.org/distributions/gradle-8.7-bin.zip`, com SHA-256:

```text
544c35d6bd849ae8a5ed0bcea39ba677dc40f49df7d1835561582da2009b961d
```

O Wrapper foi gerado pela tarefa `wrapper` da distribuição oficial 8.7, cujo checksum foi conferido antes da extração. As dependências de teste vêm do Maven Central; versões Jupiter e Platform são alinhadas pelo BOM JUnit 5.10.2.

O JDK é selecionado pelo toolchain de Java 17. Configure `JAVA_HOME` para um JDK 17 antes de executar o Wrapper; não foi alterado o Java global da máquina.

## Comandos

Na pasta da fase:

```bash
./gradlew clean build --console=plain
./gradlew test --console=plain
./gradlew run -q --console=plain --args='--ajuda'
```

No Windows, use `gradlew.bat`. `run` encaminha `System.in` ao jogo, preserva UTF-8 e aceita `-PdiretorioExecucao=...` para manter partidas de validação separadas de saves pessoais.

Os exemplos de entrada e saída são copiados da Fase 1. Consulte o README da fase para executar cada um e comparar com `diff`.

## Escopo de reprodução

A migração adiciona somente estrutura de build, Wrapper, documentação e testes. Os arquivos de produção e os exemplos devem continuar iguais aos da Fase 1; um teste de arquitetura confere isso na atividade de testes. O cache `.gradle`, `build` e dados de partidas não fazem parte do código versionado.

## Evidência da atividade de testes

`clean build` executou 87 testes em 12 grupos, sem falhas, erros ou casos ignorados. `test` também foi executado separadamente. Os exemplos do núcleo e da campanha foram executados pelo Wrapper duas vezes cada, com as saídas esperadas.

- `LocalETerrenoTest`: parâmetros dos locais, limites, semente e operações de vetor.
- `MovimentoEGravidadeTest`: avanço por tempo, corrida, diagonal, frenagem, pulo e direção.
- `NaveEVooTest`: custo de decolagem, velocidade, consumo, arrasto, melhorias e derrota por casco.
- `TransicoesDeEstadoTest`: ações inválidas, embarque, ancoragem, aborto e snapshots imutáveis.
- `EtapasDaMissaoTest`: cinco etapas nos três tipos de missão, retorno e tempo inválido.
- `RecursosTest`: oxigênio, dia/noite, passageiros perdidos, geradores, rover e aquecedor.
- `ImprevistosTest`: os dez tipos, tempos de término, limites de chance por dificuldade, vazamento e efeitos em passageiros/casco.
- `ResgateEPontuacaoTest`: quantidade, objetivos, pontuação e recompensas.
- `AliensTest`: quantidade, ausência na estação, contato, ataque e recargas.
- `CampanhaTest`: créditos, compras, limites de nível, oito locais, três derrotas, reinício e retomada.
- `PersistenciaTest`: JSON, subpastas, erro de leitura, ranking e cópias de coleções.
- `ArquiteturaTest`: identidade dos fontes com a Fase 1, fronteiras, 33 tipos públicos, assinaturas e campos dos snapshots.

Os cenários usam a API pública e `Random` injetado; não alteram campos privados da sessão. Partidas de teste e arquivos JSON usam pastas temporárias. Testes de arquitetura leem os fontes e o contrato do próprio repositório; execute-os com as fases e `docs/` presentes.

Os testes protegem os casos descritos acima e a equivalência da migração. Não são uma prova exaustiva de toda combinação de local, dificuldade, evento ou sequência de entrada. Regras herdadas não foram ajustadas nesta migração; o comportamento de produção continua igual ao da Fase 1.

Fontes: [Gradle Wrapper](https://docs.gradle.org/8.7/userguide/gradle_wrapper.html), [Application plugin](https://docs.gradle.org/8.7/userguide/application_plugin.html) e [JUnit 5.10.2](https://docs.junit.org/5.10.2/user-guide/).
