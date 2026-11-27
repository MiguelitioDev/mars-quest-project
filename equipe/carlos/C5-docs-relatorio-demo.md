# C5 — README final, relatório técnico e demo (issues 33, 34, 35)

**Quando:** com a Fase 7 mergeada; congelar funcionalidades antes. Branch: `docs/entrega-final`.

## Prompt
```text
Tarefa (Sprint C5): preparar a entrega final do projeto no AVA.

Faça:
1. README.md raiz: nome do jogo, equipe, requisitos de ambiente (JDK 17, Android SDK opcional), tabela das fases com pasta e estado real (não marque "concluída" o que não rodou), comandos de build/teste/execução de cada fase e do servidor, variáveis de ambiente, link do GitHub Project. Testar cada comando listado e corrigir o README onde falhar.
2. Relatório técnico (docs/relatorio.md, 2 a 4 páginas): arquitetura e decisões com exemplos de código; padrões e princípios (usar docs/padroes-aplicados.md do Lucas); testes feitos e resultados reais; dificuldades, limitações (incluindo que o servidor não valida pontuação) e melhorias futuras; participação de cada integrante (conferir com git shortlog -sn e as issues). Exportar também em PDF se possível.
3. Roteiro da demo de 10 a 15 min (docs/roteiro-demo.md): ordem das telas, quem fala o quê, plano B se o servidor ou o Android falhar, dados de teste fictícios (nunca credenciais reais).
4. Retrospectiva da equipe (docs/retrospectiva.md): o que funcionou, o que não, o que mudaríamos.
5. Checklist de entrega: repositório público, Project com histórico, sem segredos (buscar no histórico), testes passando, links do repositório e do Project prontos para o AVA.
Seja honesto sobre qualquer coisa não verificada. Commits pequenos.
```

## Commits (usar estas mensagens exatas, nesta ordem)
1. `docs: README raiz com comandos testados`
2. `docs: relatório técnico`
3. `docs: roteiro da demonstração`
4. `docs: retrospectiva da equipe`
5. `chore: checklist final e fechamento do quadro`

## Critérios de aceite
- [ ] Todos os comandos do README testados em outra máquina ou conta.
- [ ] Relatório com participação real de cada integrante.
- [ ] Kanban encerrado e links prontos para o AVA até **03/12**.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Entradas:** Fase 7 mergeada (L4, M7) e **L5 mergeado** (`docs/padroes-aplicados.md`, `docs/perguntas-apresentacao.md`, `docs/auditoria.md`). Se algum faltar, **pare e avise** (não invente conteúdo).
- **Saídas exatas:** `README.md` raiz completo · `docs/relatorio.md` e **`docs/relatorio.pdf`** (2 a 4 páginas, entregável do AVA) · `docs/roteiro-demo.md` e **`docs/roteiro-apresentacao.pdf`** (guia de fala, 1 a 2 páginas por pessoa, uso da equipe) · `docs/retrospectiva.md` · checklist de entrega em `docs/checklist-entrega.md`.
- **Verificação (colar saída):** cada comando do README executado do zero em outra pasta clonada (ou pelo Lucas/Miguel) · `git shortlog -sn` e contagem de issues por responsável · `bash tools/verificar.sh`.
- **Só pode mexer em:** `README.md`, `docs/{relatorio,roteiro-demo,retrospectiva,checklist-entrega}*`.
- **Parar e avisar se:** algum comando do README falhar (corrigir o README, não esconder).
- **Branch:** `docs/entrega-final`
