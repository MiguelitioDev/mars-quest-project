# M6 — Fase 6: Android e toque

**Objetivo:** o mesmo jogo no celular, com controles por toque e layout adaptável.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `feat/fase-06-android`
- **Issues:** 33, 34
- **Entradas:** M5 mergeado.
- **Saídas exatas:**
  - `fases/fase-6-android/cliente/` com módulo `android` (AGP 8.6.x, SDK 35, minSdk 26), **ignorado se não houver SDK**
  - em `core/src/main/java/br/unifor/resgateorbital/gdx/`: `ControlesDeToque` (joystick, botões contextuais, arrastar câmera), `LayoutResponsivo`, `TelaConfiguracaoServidor`; opções `-Dresgate.toque=true` e `-Dresgate.janela=LxA`
  - testes `ControlesDeToqueTest`, `LayoutResponsivoTest` · `docs/android-toque.md` · `fases/fase-6-android/README.md`
- **Só pode mexer em:** `fases/fase-6-android/cliente/`, `fases/fase-6-android/README.md`, `docs/android-toque.md`.
- **Verificação (rodar e colar a saída real):** `./gradlew clean build` · `./gradlew test` · `./gradlew :lwjgl3:run -Dresgate.toque=true -Dresgate.janela=540x1000` · `./gradlew :android:assembleDebug` se houver SDK · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh miguel`
- **Parar e avisar se:** precisar instalar o Android SDK (combinar com o Carlos, C4).
- **Commits (mensagens exatas, nesta ordem):**
  1. `chore(fase-6): copia fase 5 como ponto de partida`
  2. `build(android): adiciona módulo android reutilizando o core`
  3. `feat(gdx): joystick virtual e botões contextuais`
  4. `feat(gdx): câmera por gesto de arrastar`
  5. `feat(gdx): layout responsivo retrato e paisagem`
  6. `feat(gdx): configuração do endereço do servidor`
  7. `test(gdx): toque e layout`
  8. `docs(fase-6): controles por toque e verificações`
- **Depois do merge:** avisar o Carlos (C4).

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/miguel/M6-fase6-android-toque.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Adicione Android reutilizando o core. Botões mudam conforme o estado (a pé, na nave, pilotando) para não lotar a tela; alvos grandes; HUD e diálogos legíveis em retrato e paisagem. Reduza distância de desenho no celular se precisar. Só afirme sobre APK ou aparelho o que executar.
```
