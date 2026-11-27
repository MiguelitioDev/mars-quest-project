# L2 — Fase 1: refatoração arquitetural

**Objetivo:** mesmo comportamento da Fase 0, em camadas, com os nomes exatos do contrato e padrões aplicados com motivo.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `feat/fase-01-camadas`
- **Issues:** 09, 10, 11
- **Entradas:** L1b mergeado (com `exemplos/saida-*.txt`).
- **Saídas exatas:**
  - `fases/fase-1-refatoracao/src/main/java/br/unifor/resgateorbital/{domain,application,infrastructure,console}/**` com **todos os tipos de `docs/CONTRATO_DOMINIO.md`**, nomes e assinaturas exatos
  - `infrastructure/RankingLocalJson(java.io.File)` e `ProgressoLocalJson(java.io.File)`
  - `fases/fase-1-refatoracao/exemplos/` copiado da Fase 0 · `README.md` da fase
  - `docs/decisoes.md`: para cada padrão, onde aparece, problema resolvido, custo; diagrama Mermaid antes/depois
- **Só pode mexer em:** `fases/fase-1-refatoracao/` e `docs/decisoes.md`.
- **Verificação (rodar e colar a saída real):** compilar com `javac` · rodar os dois roteiros e `diff` com as saídas esperadas (idênticas) · conferir cada tipo do contrato · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh lucas`
- **Parar e avisar se:** faltar a saída esperada da Fase 0, ou o contrato precisar mudar (issue antes).
- **Commits (mensagens exatas, nesta ordem):**
  1. `chore(fase-1): copia fase 0 como ponto de partida`
  2. `refactor(dominio): isola regras sem entrada, saída e relógio`
  3. `refactor(aplicacao): introduz sessão, ações e eventos do contrato`
  4. `refactor(dominio): aplica Strategy a aliens e imprevistos`
  5. `refactor(dominio): aplica State a estados e etapas`
  6. `refactor(dominio): adiciona factories de locais, passageiros e missões`
  7. `refactor(infra): ranking e progresso atrás de portas`
  8. `docs(fase-1): registra decisões e diagrama antes e depois`

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/lucas/L2-fase1-refatoracao.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Crie fases/fase-1-refatoracao/ a partir de fases/fase-0-console/ (sem out/, ranking.json e progresso.json; não altere a fase 0) e refatore SEM mudar o comportamento.
Separe domain, application, infrastructure e console. Implemente exatamente os tipos de docs/CONTRATO_DOMINIO.md. Use Command (Acao), Observer (EventoJogo), Strategy (movimento dos aliens, efeitos dos imprevistos, locomoção), State (estado do jogador e etapa da missão), Factory e Port & Adapter, apenas onde resolvem um problema real. Nada de entrada/saída nem relógio em domain e application; Random injetado.
Se alguma diferença de saída for inevitável, documente linha a linha em docs/decisoes.md.
```
