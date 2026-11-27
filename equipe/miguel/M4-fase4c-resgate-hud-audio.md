# M4 — Fase 4 (c): resgate, perigos, HUD e áudio

**Objetivo:** passageiros, rovers, geradores, aliens, imprevistos visíveis, HUD, resultado e som.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `feat/fase-04-hud`
- **Issues:** 23, 24, 26
- **Entradas:** M3 mergeado; C3b mergeado (`assets/audio/*.wav`).
- **Saídas exatas:**
  - em `core/src/main/java/br/unifor/resgateorbital/gdx/`: `RenderizadorDePassageiros`, `RenderizadorDeAliens`, `RenderizadorDeObjetos`, `EfeitosDeImprevisto` (um efeito por `Imprevisto`), `Hud` (vida, oxigênio, combustível, casco, energia, etapa, objetivo, bússola, dia/noite, avisos), `FormatadorDoHud`, `TelaPausa`, `TelaResultado`, `GerenciadorDeAudio` (mudo e `-Dresgate.semaudio=true`)
  - testes `FormatadorDoHudTest`, `EfeitosDeImprevistoTest` · `docs/tutorial-interface-3d.md`
- **Só pode mexer em:** `fases/fase-4-interface-3d/` (`gdx/`, assets, testes `gdx`), `docs/tutorial-interface-3d.md`.
- **Verificação (rodar e colar a saída real):** `./gradlew test` · `./gradlew :lwjgl3:run --console=plain` (descrever o que apareceu; anexar print) forçando cada imprevisto com sementes diferentes · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh miguel`
- **Parar e avisar se:** faltar o áudio do C3b (não baixar sons de terceiros).
- **Commits (mensagens exatas, nesta ordem):**
  1. `feat(gdx): passageiros que acompanham e embarcam`
  2. `feat(gdx): geradores, rovers e mapa revelado`
  3. `feat(gdx): aliens, ataque e dano`
  4. `feat(gdx): HUD de recursos, etapa e bússola`
  5. `feat(gdx): efeitos visuais dos imprevistos`
  6. `feat(gdx): pausa e resultado da missão`
  7. `feat(audio): efeitos, motor e música ambiente`
  8. `test(gdx): HUD e efeitos`
  9. `docs(fase-4): tutorial da interface 3D`

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/miguel/M4-fase4c-resgate-hud-audio.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Complete a missão na tela: tudo lido de VisaoDaPartida e dos EventoJogo. HUD limpo, legível, poucas cores, hierarquia clara (recursos críticos piscam só quando baixos). Cada imprevisto precisa ser percebido: névoa na tempestade, tremor e pedras na queda de rochas, estática nos sensores, objetivo oculto sem comunicação, geada no frio extremo etc. Resultado mostra pontuação e créditos. Sem regra de jogo na tela.
```
