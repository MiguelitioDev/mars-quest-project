# M2 — Fase 4 (a): os 8 locais em 3D

**Objetivo:** cada local com terreno, cores, céu e perigos visuais próprios; mapa com Marte, bases em órbita e luas irregulares.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `feat/fase-04-cena-3d`
- **Issues:** 20
- **Entradas:** M1 e M0 mergeados.
- **Saídas exatas:**
  - `fases/fase-4-interface-3d/` copiada da Fase 3
  - em `core/src/main/java/br/unifor/resgateorbital/gdx/`: `CenaDoLocal`, `MalhaDoTerreno` (**somente** `Terreno.alturaEm`), `PaletaDoLocal`, `CeuDoLocal` (dia/noite), `CameraTerceiraPessoa`, `MapaEstelar` (Marte, estação e satélites em órbita, Fobos e Deimos irregulares)
  - testes `PaletaDoLocalTest`, `CameraTerceiraPessoaTest`, `MapaEstelarTest` · `README.md` da fase
- **Só pode mexer em:** `fases/fase-4-interface-3d/`.
- **Verificação (rodar e colar a saída real):** `./gradlew test` · `./gradlew :lwjgl3:run --console=plain` (descrever o que apareceu; anexar print) nos 8 locais · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh miguel`
- **Parar e avisar se:** `TerrenoPorSemente` ou os modelos do M0 não existirem.
- **Commits (mensagens exatas, nesta ordem):**
  1. `chore(fase-4): copia fase 3 como ponto de partida`
  2. `feat(gdx): malha low-poly do terreno a partir do domínio`
  3. `feat(gdx): paleta, luz e céu das regiões de marte`
  4. `feat(gdx): cenas de fobos, deimos e estação orbital`
  5. `feat(gdx): mapa estelar com órbitas e luas irregulares`
  6. `feat(gdx): câmera de terceira pessoa suavizada`
  7. `test(gdx): paleta, câmera e mapa`

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/miguel/M2-fase4a-cena-3d.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Crie fases/fase-4-interface-3d/ a partir da fase 3 e implemente a cena de cada Local: Base Ares ocre-avermelhada com poeira; Olympus Mons íngreme; Valles Marineris com cânions; Polo Sul branco-azulado com gelo; Hellas alaranjada com névoa densa; Fobos e Deimos cinzentos com crateras, céu escuro e Marte ao fundo; Estação plana com módulos e vista orbital. Noite escurece e esfria a paleta. Malha em chunks, sombreamento flat, altura sempre do domínio. MapaEstelar usado na escolha de missão.
```
