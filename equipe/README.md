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
Miguel M0 (assets Blender)  ── pode começar agora
Carlos C1 (repo, Project, issues)
Lucas  L1 → L2 → L3 (Fases 0-2) ──► Miguel M1 → M2 → M3 → M4 (Fases 3-4; M2 precisa do M0, M4 precisa do C3b)
Carlos C2 → C3 (servidor) ; C3b (áudio, sem dependência) ; Lucas L3b (QA e diagramas)
M4 + C3 ──► M5 (cliente HTTP) ──► M6 (Android/toque) ──► C4 (build/deploy)
M6 + C4 ──► Lucas L4 (regras Fase 7) ──► Miguel M7 (visual Fase 7)
Lucas L5 ──► Carlos C5 (auditoria, README, relatório, demo)
```

- **Miguel só começa o M1 depois que o L3 (Gradle + testes) do Lucas estiver mergeado.** Até lá ele pode estudar e preparar modelos no Blender (`assets-candidatos/`), sem mexer nas fases.
- **Lucas e Carlos trabalham ao mesmo tempo:** o servidor não depende do domínio, só do contrato em `docs/CONTRATO_API.md`.

## Divisão de commits

Meta: **quantidade parecida de commits e issues por pessoa** (cerca de 12 a 16 cada), commits pequenos. As partes de maior peso visual e técnico (3D, interface, câmera, HUD, Android com toque) ficam com o Miguel; as bases (domínio, testes, servidor, gestão) ficam com Lucas e Carlos. O Miguel deve quebrar o trabalho 3D em commits pequenos (um modelo, um comportamento, um ajuste de câmera por commit) para o histórico refletir o esforço.

## Fluxo de PR (Carlos é o dono dos PRs)

1. Cada pessoa trabalha em branch própria (`feat/...`) e faz **commit com a própria identidade** (`git config user.name` e `user.email`).
2. Ao terminar, faz `git push` e avisa o Carlos no grupo, com o número da issue.
3. Carlos abre o PR (template em `.github/`), confere checklist, pede revisão cruzada, faz merge e move o cartão no Project.
4. Issue só vai para **Concluído** depois do merge e da revisão.
5. **As datas dos commits são as reais**; nada de reescrever histórico.

## Regras fixas (resumo; o detalhe está em `PROMPT_BASE.md`)

Java 17 · Gradle Wrapper · domínio sem `com.badlogic` · tempo e `Random` como parâmetro · DTOs na API · senha com hash · nenhum segredo no repo · não copiar o código do projeto-base do professor · cada fase é uma pasta independente que compila sozinha.
