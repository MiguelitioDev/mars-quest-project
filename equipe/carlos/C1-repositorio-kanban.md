# C1 — Repositório, GitHub Project e issues (issues 01, 02)

**Objetivo:** deixar a base de gestão pronta para todos trabalharem. Branch: `docs/estrutura-inicial` (o primeiro commit pode ir direto na `main`).

## Passo a passo manual (o Miguel cria o repositório)
1. Repositório **público** no GitHub; adicionar Carlos e Lucas com permissão de **escrita**.
2. Criar um **GitHub Project** (quadro) ligado ao repositório, com colunas **Backlog, Em andamento, Em revisão, Concluído** e campo `Sprint` (iteração).
3. Criar milestones `Fase 0` a `Fase 7` e `Final`; labels `tipo:analise`, `tipo:desenvolvimento`, `tipo:teste`, `tipo:documentacao`.
4. Copiar para o repositório: `PLANO_DO_PROJETO.md`, `BACKLOG_ISSUES.md`, `equipe/`, `docs/`, `.github/`, `.gitignore`. Não subir `_referencia-base/` nem `assets-candidatos/` (já no `.gitignore`).

## Prompt
```text
Tarefa (Sprint C1): preparar a gestão do repositório. Use a CLI gh (já autenticada na minha conta; confirme com gh auth status e NÃO imprima tokens).

Faça:
1. Listar os milestones e labels existentes no repositório e criar os que faltam: milestones "Fase 0".."Fase 7" e "Final"; labels tipo:analise, tipo:desenvolvimento, tipo:teste, tipo:documentacao.
2. Ler BACKLOG_ISSUES.md e criar uma issue por linha da tabela (35 issues), com título "[Fase N] ...", descrição no formato "Como equipe, queremos..." e critérios de aceite em checklist (use a coluna de critérios; amplie com bom senso), label, milestone e responsável (M = Miguel, L = Lucas, C = Carlos; use os logins do GitHub que eu informar). ANTES de criar, mostre-me a lista e espere meu OK, pois criar issues é visível para a turma e professor.
3. Mostrar como adicionar as issues ao GitHub Project e preencher o campo Sprint (se a CLI não permitir, dar o passo a passo na interface).
4. Criar README.md raiz inicial (nome do jogo, equipe, estrutura de pastas, "como rodar" ainda a preencher por fase, link para o Project).
Não escreva código do jogo. Commits pequenos: um para README, um para templates, um para docs.
```

## Commits (usar estas mensagens exatas, nesta ordem)
O repositório já nasce com a estrutura inicial (commit do Miguel). Portanto:
1. `chore: remove material interno da equipe do repositório` (feito pelo script `bash tools/material-equipe.sh limpeza`, **somente se ninguém tiver feito ainda**; ver `LEIA-ME-EQUIPE.md`)
2. `docs: README inicial com equipe e estrutura`
3. `chore(github): ajusta template de pull request e proteção da main`

## Critérios de aceite
- [ ] Três pessoas com escrita; repositório público.
- [ ] Project com as 4 colunas e issues dentro, cada uma com responsável, milestone e critérios.
- [ ] Nenhum segredo no repositório.
- [ ] Primeiro print do quadro guardado (evidência de acompanhamento).

## FICHA DE ENTREGA (manda mais que o prompt)
- **Entradas:** repositório criado pelo Miguel e os três com acesso de escrita; `gh auth status` ok.
- **Saídas exatas:** milestones `Fase 0`..`Fase 7`, `Final`; labels `tipo:analise|desenvolvimento|teste|documentacao`; as issues do `BACKLOG_ISSUES.md` (mais as novas: L3b, C3b, M0 — ver o arquivo); `README.md` raiz inicial; arquivos de `equipe/`, `docs/`, `.github/`, `tools/`, `AGENTS.md`, `CLAUDE.md`, `.editorconfig`, `.gitattributes`, `.gitignore` já presentes no primeiro commit.
- **Verificação:** `gh issue list --limit 100` mostra todas com responsável; o CI roda no primeiro PR (**confirmar que `.github/workflows/ci.yml` executa e passa; ele não foi testado no GitHub**). Colar os resultados.
- **Só pode mexer em:** `README.md`, `.github/`, `equipe/`, `tools/verificar*.sh`, `docs/CONTRATO_API.md`, configurações do GitHub.
- **Parar e avisar se:** `gh` não estiver autenticado, ou antes de criar issues (mostrar a lista e esperar o "ok").
- **Branch:** `docs/estrutura-inicial` (o 1º commit pode ir direto na `main`)
