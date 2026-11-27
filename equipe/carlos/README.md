# Carlos — Repositório, Kanban, servidor e documentação (base do projeto)

Você é o **dono dos pull requests** e entrega o **servidor de ranking** e a parte de gestão/documentação. Seu trabalho é independente do domínio do Lucas e do 3D do Miguel, então começa já.

| Sprint | Arquivo | Fase | Issues | Depende de |
|---|---|---|---|---|
| C1 | [C1-repositorio-kanban.md](C1-repositorio-kanban.md) | Gestão | 01, 02 | Miguel criar o repo |
| C2 | [C2-servidor-nucleo.md](C2-servidor-nucleo.md) | 5 | 20, 21 | C1 |
| C3 | [C3-servidor-ranking-docs.md](C3-servidor-ranking-docs.md) | 5 | 22, 23, 25 | C2 |
| C3b | [C3b-audio-sintetizado.md](C3b-audio-sintetizado.md) | Apoio | nova | C1 |
| C4 | [C4-android-build-deploy.md](C4-android-build-deploy.md) | 6 | 28, 29, 30 | M6 |
| C5 | [C5-docs-relatorio-demo.md](C5-docs-relatorio-demo.md) | Final | 33, 34, 35 | tudo |

Leia também [REGRAS.md](REGRAS.md) e [../REGRAS_COMUNS.md](../REGRAS_COMUNS.md). **Cada sprint: abra a sessão, cole `equipe/PROMPT_BASE.md`, depois o prompt do arquivo da sprint.**

## Rotina permanente de dono dos PRs
- Quando alguém avisar "branch X, issue N pronta": abra o PR (template em `.github/PULL_REQUEST_TEMPLATE.md`), título `[Fase N] ...`, corpo com `Closes #N`.
- Confira o checklist (testes, segredos, `com.badlogic`), peça revisão de outra pessoa, faça o merge e mova o cartão para Concluído.
- Mantenha o Project atualizado durante o trabalho (**Em andamento → Em revisão → Concluído**); tire prints do quadro em dias diferentes como evidência.
- Um PR não pode ser aprovado por quem o abriu: peça ao Lucas ou ao Miguel para aprovar.

Meta: 12 a 16 commits (docs, servidor, build, testes). O servidor é independente: **não importe nada do cliente**.
