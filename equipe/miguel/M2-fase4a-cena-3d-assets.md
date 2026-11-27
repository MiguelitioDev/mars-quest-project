# M2 — Fase 4 (a): cena 3D e terreno (issue 12; assets vêm do M0)

**Objetivo:** planeta low-poly desenhado a partir do `Terreno` do domínio, com luz, câmera e os modelos do M0. Pasta: `fases/fase-4-interface-3d/` (cópia da Fase 3).

## Ficha de entrega
- **Entradas:** `fases/fase-3-libgdx/` mergeada (M1); `assets/modelos/obj/*.obj|.mtl` (M0) mergeado; `docs/CONTRATO_DOMINIO.md` (usar `Terreno`, `TerrenoPorSemente`, `TipoPlaneta`, `SessaoDeJogo`, `VisaoDaPartida` exatamente).
- **Saídas exatas:**
  - `fases/fase-4-interface-3d/` copiada da Fase 3 (sem `build/`, `.gradle/`, `ranking.json`), com `domain/application/infrastructure` **idênticos** aos da Fase 3
  - no pacote `gdx`: `CenaDoPlaneta` (monta e desenha), `MalhaDoTerreno` (constrói a malha **a partir de `Terreno.alturaEm`**, chunks, sombreamento flat), `PaletaDoPlaneta` (cores por `TipoPlaneta`: LUA cinza-azulado, MARTE ocre/vermelho, GIGANTE verde/roxo), `CameraTerceiraPessoa`, `CarregadorDeModelos` (AssetManager), `GameScreen` atualizada
  - modelos copiados de `assets/modelos/obj/` para `core/assets/modelos/`
  - testes em `core/src/test/java/.../gdx/`: `PaletaDoPlanetaTest`, `CameraTerceiraPessoaTest` (lógica pura)
  - `README.md` da fase com comandos
- **Regras:** o terreno **não** é recalculado na camada `gdx` (nada de ruído próprio); a altura vem sempre de `Terreno.alturaEm`. Sem alocação por frame no `render`. `dispose` libera tudo.
- **Verificação (rodar e colar a saída):** `./gradlew clean build` · `./gradlew test` · `./gradlew :lwjgl3:run --console=plain` (abrir a janela e dizer o que apareceu nos 3 planetas).
- **Só pode mexer em:** `fases/fase-4-interface-3d/`.
- **Parar e avisar se:** `TerrenoPorSemente` não existir no domínio (é do Lucas, L2/L3) ou os OBJ do M0 não existirem.
- **Branch:** `feat/fase-04-cena-3d`
- **Commits (mensagens exatas, nesta ordem):**
  1. `chore(fase-4): copia fase 3 como ponto de partida`
  2. `feat(gdx): malha low-poly do terreno a partir do domínio`
  3. `feat(gdx): paleta e luz por planeta`
  4. `feat(gdx): carrega modelos do jogo com AssetManager`
  5. `feat(gdx): rochas e cristais posicionados por semente`
  6. `feat(gdx): câmera de terceira pessoa suavizada`
  7. `test(gdx): paleta e câmera`

## Prompt
```text
Tarefa (Fase 4, sprint M2): seguindo a Ficha de equipe/miguel/M2-fase4a-cena-3d-assets.md, criar fases/fase-4-interface-3d/ a partir de fases/fase-3-libgdx/ (NÃO alterar a fase 3) e implementar a cena 3D do planeta.

Pontos-chave: a malha do terreno é construída com MeshBuilder em chunks usando SOMENTE Terreno.alturaEm (o domínio é a fonte de verdade da altura); sombreamento flat e cores por planeta; luz direcional forte + ambiente suave, névoa leve e fundo sólido; carregar os modelos do M0 (professor, engenheiro, astronauta, alien, nave, rocha, cristal) com AssetManager; rochas e cristais posicionados por semente a partir de uma lista determinística (mesma semente = mesma cena); câmera em terceira pessoa com suavização seguindo a nave parada por enquanto. Sem alocação por frame; dispose completo. Testes sem OpenGL para paleta e câmera. Use exatamente os nomes de classe da Ficha. Faça os 7 commits da Ficha, rode os 3 comandos de verificação e relate o que viu e o que não conseguiu verificar.
```
