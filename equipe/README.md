# Equipe — como usar esta pasta

**Primeiro leia [REGRAS_COMUNS.md](REGRAS_COMUNS.md)** (vale para as três ferramentas de IA) e os contratos em `docs/CONTRATO_DOMINIO.md` e `docs/CONTRATO_API.md`. Cada sprint tem uma **Ficha de entrega** que manda mais que o prompt.

Cada pessoa tem uma pasta com um arquivo `.md` por sprint. Cada arquivo traz: objetivo, issues, branch, a **Ficha de entrega** (entradas, saídas exatas, verificação, o que pode tocar), commits **obrigatórios** (mensagens exatas), critérios de aceite e **um prompt pronto para colar na sua ferramenta** (Claude, Codex ou Antigravity).

```
equipe/
├─ PROMPT_BASE.md      colar PRIMEIRO em toda sessão (regras comuns)
├─ lucas/              domínio, refatoração, Gradle, testes   (base do projeto)
├─ carlos/             repositório, Kanban, servidor, Android build, docs (base do projeto)
└─ miguel/             jogo 3D, interface e visual            (entra depois da base)
```

## Ordem e dependências

```
Miguel M0 (modelos e retratos)        ── agora
Carlos C1 ─► C2 ─► C3  ;  C3b (áudio) ── agora
Lucas  L1a ─► L1b ─► L2 ─► L3         ── agora  (caminho crítico)
L3 + M0 ─► M1 ─► M2 ─► M3 ─► M4 (+C3b) ─► M4b ─► M5 (+C3) ─► M6 ─► C4 ─► L4 ─► M7
L3 ─► C3c (QA e diagramas, Carlos)
M7 ─► L5 ─► C5
```

Se o prazo apertar, siga as prioridades P0 → P1 → P2 de `docs/DESIGN_DO_JOGO.md` §10 e avise o grupo antes de cortar.

## Divisão de trabalho

Commits pequenos, com as mensagens das Fichas. O Miguel fica com o 3D e a interface; Lucas com regras, arquitetura e testes; Carlos com gestão, servidor, áudio, build e entrega.

## Fluxo de PR (Carlos é o dono dos PRs)

1. Cada pessoa trabalha em branch própria (`feat/...`) e faz **commit com a própria identidade** (`git config user.name` e `user.email`).
2. Ao terminar, faz `git push` e avisa o Carlos no grupo, com o número da issue.
3. Carlos abre o PR (template em `.github/`), confere checklist, pede revisão cruzada, faz merge e move o cartão no Project.
4. Issue só vai para **Concluído** depois do merge e da revisão.
5. **As datas dos commits são as reais**; nada de reescrever histórico.

## Regras fixas (resumo; o detalhe está em `PROMPT_BASE.md`)

Java 17 · Gradle Wrapper · domínio sem `com.badlogic` · tempo e `Random` como parâmetro · DTOs na API · senha com hash · nenhum segredo no repo · não copiar o código do projeto-base do professor · cada fase é uma pasta independente que compila sozinha.
