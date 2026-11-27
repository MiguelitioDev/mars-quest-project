# C1 — Repositório, GitHub Project e issues

**Objetivo:** gestão pronta para os três trabalharem.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `docs/estrutura-inicial`
- **Issues:** 01, 02
- **Entradas:** repositório clonado; `bash tools/material-equipe.sh guardar` já executado; os três com escrita; `gh auth status` ok.
- **Saídas exatas:**
  - milestones `Fase 0`..`Fase 7` e `Final`; labels `tipo:analise|desenvolvimento|teste|documentacao`
  - uma issue por linha de `BACKLOG_ISSUES.md`, com responsável, milestone e critérios
  - GitHub Project com colunas Backlog, Em andamento, Em revisão, Concluído
  - `README.md` raiz inicial (nome do jogo, equipe, pastas, link do Project)
- **Só pode mexer em:** `README.md`, `.github/`, `.gitignore`, configurações do GitHub.
- **Verificação (rodar e colar a saída real):** `gh issue list --limit 100` · confirmar que o CI (`.github/workflows/ci.yml`, ainda não testado no GitHub) roda no primeiro PR · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh carlos`
- **Parar e avisar se:** o `gh` não estiver autenticado; **antes de criar issues, mostrar a lista e esperar o ok** (é visível para turma e professor).
- **Commits (mensagens exatas, nesta ordem):**
  1. `chore: remove material interno da equipe do repositório`
  2. `docs: README inicial com equipe e estrutura`
  3. `chore(github): ajusta template de pull request`

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/carlos/C1-repositorio-kanban.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Prepare a gestão do repositório conforme a Ficha, usando a CLI gh (não imprima tokens). O primeiro commit da Ficha é feito pelo script `bash tools/material-equipe.sh limpeza` SOMENTE se ninguém tiver feito a limpeza ainda (leia LEIA-ME-EQUIPE.md); caso contrário, pule esse commit. Peça os logins do GitHub do Lucas e do Miguel antes de atribuir issues.
```
