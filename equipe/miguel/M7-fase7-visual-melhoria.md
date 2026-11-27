# M7 — Fase 7: visual da melhoria e polimento

**Objetivo:** o chefão (ou a melhoria escolhida) na tela e acabamento final.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `feat/fase-07-visual`
- **Issues:** 37
- **Entradas:** L4 mergeado.
- **Saídas exatas:**
  - em `fases/fase-7-evolucao-livre/cliente/core/src/main/java/br/unifor/resgateorbital/gdx/`: renderização e HUD da melhoria, `Particulas`, `TremorDeCamera`
  - testes sem OpenGL · `docs/melhoria-visual.md` com checklist manual do antigo e do novo
- **Só pode mexer em:** `fases/fase-7-evolucao-livre/` (`gdx/`, assets, testes `gdx`), `assets/`, `tools/blender/`, `docs/ASSETS.md`, `docs/melhoria-visual.md`.
- **Verificação (rodar e colar a saída real):** `cd cliente && ./gradlew test` · jogar cenário antigo e novo · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh miguel`
- **Parar e avisar se:** o L4 não estiver mergeado.
- **Commits (mensagens exatas, nesta ordem):**
  1. `feat(gdx): renderiza o chefão a partir do domínio`
  2. `feat(gdx): barra de vida e aviso de ataque`
  3. `feat(gdx): partículas e tremor de câmera`
  4. `docs(fase-7): melhoria visual e checklist`

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/miguel/M7-fase7-visual-melhoria.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Implemente a apresentação da melhoria usando só o que está em docs/CONTRATO_DOMINIO.md §Extensões da Fase 7: telegrafar ataques, feedback de dano, partículas com propósito. O restante do jogo continua igual.
```
