# L5 — Auditoria final de arquitetura e seção de padrões do relatório

**Quando:** com a Fase 7 mergeada, antes do congelamento. Branch: `docs/auditoria-arquitetura`.

## Prompt
```text
Tarefa (Sprint L5): auditar o repositório inteiro e produzir evidências para a nota de "Arquitetura e qualidade" e para a seção "Padrões e princípios" do relatório.

Faça (sem mudar comportamento; só corrija o que for violação clara e pequena, e avise):
1. Buscar por com.badlogic em domain/application/infrastructure de TODAS as fases e reportar ocorrências.
2. Buscar regra de negócio dentro de telas/controllers/adaptadores e reportar.
3. Conferir que nenhuma entidade JPA é retornada pela API, que não há segredos no código ou no histórico (git log -p com busca por "password", "secret", "token", chaves), e que logs não imprimem senha/token.
4. Conferir que Random e tempo são injetados nas regras.
5. Gerar docs/padroes-aplicados.md: tabela padrão/princípio → classe/arquivo (com trecho curto de código) → problema que resolveu. Mínimo: Strategy, State, Command, Observer, Factory, Port & Adapter, Information Expert, Controller, Low Coupling, Polymorphism, DTO.
6. Responder, em docs/perguntas-apresentacao.md, as perguntas prováveis da banca (responsabilidades console vs gráfico, onde ficam as regras, como os testes provam independência da interface, DTO, hash de senha, reuso desktop/Android, decisão que facilitou a melhoria, o que faríamos diferente) com base no código real.
Mostre o relatório das buscas com os comandos usados. Seja honesto sobre qualquer coisa que não pôde verificar.
```

## Commits (usar estas mensagens exatas, nesta ordem)
1. `docs(auditoria): relatório das buscas (badlogic, segredos, regra em tela)`
2. `fix(arquitetura): corrige violações encontradas` (se houver)
3. `docs(padroes): tabela de padrões aplicados com exemplos`
4. `docs(apresentacao): respostas para perguntas prováveis`

## Critérios de aceite
- [ ] Buscas reproduzíveis e resultado documentado.
- [ ] Tabela de padrões aponta para código real.
- [ ] Respostas de apresentação revisadas pelos três.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Entradas:** Fase 7 mergeada (L4 e M7).
- **Saídas exatas:** `docs/auditoria.md` (comandos usados e resultados reais) · `docs/padroes-aplicados.md` · `docs/perguntas-apresentacao.md`. Correções, se houver, são pequenas e só no que for violação clara de `REGRAS_COMUNS.md`, uma por commit.
- **Verificação (colar saída):** `bash tools/verificar.sh` · `./gradlew test` em cada projeto Gradle de `fases/fase-7-evolucao-livre/` · `git log -p | grep -iE "password|secret|senha|token"` (reportar, sem imprimir valores reais).
- **Só pode mexer em:** `docs/{auditoria,padroes-aplicados,perguntas-apresentacao}.md` e correções pontuais registradas.
- **Parar e avisar se:** encontrar segredo real no histórico (avisar o grupo antes de qualquer outra ação).
- **Branch:** `docs/auditoria-arquitetura`
- **Antes do C5:** o C5 depende de `docs/padroes-aplicados.md`.
