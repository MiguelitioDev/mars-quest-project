# M1 — Fase 3: libGDX, nave por dentro e tela inicial

**Objetivo:** janela libGDX; o jogo começa dentro da nave, com o jogador andando até o painel; aba Tutorial.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `feat/fase-03-libgdx`
- **Issues:** 18, 19
- **Entradas:** L3 mergeado; M0 mergeado (ao menos `nave_interior`, `painel_missoes` e um astronauta).
- **Saídas exatas:**
  - `fases/fase-3-libgdx/` com módulos `core` e `lwjgl3` (Gradle 8.7, libGDX 1.12.1); `domain`, `application`, `infrastructure` e testes **idênticos** à Fase 2
  - em `core/src/main/java/br/unifor/resgateorbital/gdx/`: `JogoResgateOrbital`, `TelaInicialNave` (sala andável), `ColisaoDoInterior` (lógica pura), `PainelPrincipal` (Missões, Melhorias, Tutorial, Ranking, Servidor), `TelaTutorial` (movimento, nave, recursos, perigos, teclado e toque), `SelecaoDePersonagem`, `CarregadorDeModelos`
  - `lwjgl3/.../Lwjgl3Launcher.java` · `core/assets/` com cópia do que for usado
  - testes `ColisaoDoInteriorTest` · `docs/ciclo-de-vida-libgdx.md` · `README.md` da fase
- **Só pode mexer em:** `fases/fase-3-libgdx/`, `docs/ciclo-de-vida-libgdx.md`.
- **Verificação (rodar e colar a saída real):** `./gradlew clean build` · `./gradlew test` · `./gradlew :lwjgl3:run --console=plain` (descrever o que apareceu; anexar print) · `diff -r` das camadas de regra contra a Fase 2 · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh miguel`
- **Parar e avisar se:** o L3 não estiver mergeado.
- **Commits (mensagens exatas, nesta ordem):**
  1. `chore(fase-3): copia fase 2 como ponto de partida`
  2. `build(libgdx): estrutura core e lwjgl3`
  3. `feat(gdx): ciclo de vida e carregamento de modelos`
  4. `feat(gdx): interior da nave andável`
  5. `feat(gdx): painel principal e seleção de personagem`
  6. `feat(gdx): aba de tutorial`
  7. `test(gdx): colisão do interior`
  8. `docs(fase-3): ciclo de vida e assets`

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/miguel/M1-fase3-libgdx-base.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Crie fases/fase-3-libgdx/ a partir de fases/fase-2-gradle/ (não altere a fase 2). A tela inicial é o interior da nave em 3D: o jogador escolhe o astronauta, anda (WASD) e interage (G) com o painel para abrir Missões, Melhorias, Tutorial, Ranking e Servidor; as opções ainda sem jogo mostram aviso claro de "em construção" ligado a uma issue. Movimento com aceleração suave e leve balanço. Tutorial escrito em português, completo, conforme docs/DESIGN_DO_JOGO.md. AssetManager, dispose completo, sem alocação por frame. Nenhuma regra de jogo na tela.
```
