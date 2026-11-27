# L5 — Auditoria final e padrões para o relatório

**Objetivo:** evidências para a nota de arquitetura e respostas para a apresentação.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `docs/auditoria-arquitetura`
- **Issues:** 39
- **Entradas:** L4 e M7 mergeados.
- **Saídas exatas:**
  - `docs/auditoria.md` (comandos e resultados reais) · `docs/padroes-aplicados.md` (padrão → arquivo → trecho → problema resolvido: Strategy, State, Command, Observer, Factory, Port & Adapter, Information Expert, Controller, Low Coupling, Polymorphism, DTO)
  - `docs/perguntas-apresentacao.md`: respostas às perguntas do enunciado, com base no código real
- **Só pode mexer em:** esses três documentos; correções pequenas de violação clara, uma por commit.
- **Verificação (rodar e colar a saída real):** `./gradlew test` nos projetos da Fase 7 · busca por segredos no histórico sem imprimir valores · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh lucas`
- **Parar e avisar se:** encontrar segredo real no histórico (avisar o grupo antes de tudo).
- **Commits (mensagens exatas, nesta ordem):**
  1. `docs(auditoria): relatório das buscas e testes`
  2. `docs(padroes): tabela de padrões aplicados com exemplos`
  3. `docs(apresentacao): respostas para perguntas prováveis`

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/lucas/L5-auditoria-final.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Audite o repositório: com.badlogic nas camadas de regra; regra de jogo em tela ou controller; entidade JPA exposta; segredos no código, histórico ou logs; Random e tempo injetados. Produza os três documentos da Ficha. Seja honesto sobre o que não pôde verificar.
```
