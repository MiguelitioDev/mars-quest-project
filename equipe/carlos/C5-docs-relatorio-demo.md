# C5 — README, relatório em PDF e roteiro da apresentação

**Objetivo:** entrega final no AVA e preparação da demonstração em PC e celular.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `docs/entrega-final`
- **Issues:** 40, 41, 42
- **Entradas:** L5 mergeado (`docs/padroes-aplicados.md`, `docs/perguntas-apresentacao.md`, `docs/auditoria.md`). Se faltar, pare.
- **Saídas exatas:**
  - `README.md` raiz completo
  - `docs/relatorio.md` e `docs/relatorio.pdf` (**2 a 4 páginas**: arquitetura com exemplos de código; padrões; testes e resultados; dificuldades, limitações, melhorias; participação de cada um)
  - `docs/roteiro-apresentacao.md` e `.pdf` (10 a 15 min: relatório, demo no PC, demo no celular, perguntas; o que cada pessoa fala; plano B)
  - `docs/retrospectiva.md` · `docs/checklist-entrega.md`
- **Só pode mexer em:** `README.md`, `docs/{relatorio,roteiro-apresentacao,retrospectiva,checklist-entrega}*`.
- **Verificação (rodar e colar a saída real):** cada comando do README executado numa cópia limpa · `git shortlog -sn` · contar páginas do PDF · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh carlos`
- **Parar e avisar se:** algum comando do README falhar (corrigir, não esconder).
- **Commits (mensagens exatas, nesta ordem):**
  1. `docs: README raiz com comandos testados`
  2. `docs: relatório técnico em markdown e pdf`
  3. `docs: roteiro de apresentação por integrante`
  4. `docs: retrospectiva e checklist de entrega`

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/carlos/C5-docs-relatorio-demo.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Prepare a entrega. Ordem da apresentação: relatório (Lucas: arquitetura, padrões e testes; Carlos: servidor e segurança; Miguel: jogo 3D e participação), demonstração no PC (nave, diálogo com o Professor, missão em uma região, uma lua com ancoragem, um imprevisto), demonstração no celular com ranking global, limitações e perguntas. Inclua plano B (vídeo ou prints) para o celular e o servidor. Só escreva resultados que foram medidos.
```
