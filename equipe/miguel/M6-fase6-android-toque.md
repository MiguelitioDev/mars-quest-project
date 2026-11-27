# M6 — Fase 6: Android e controles por toque (issues 26, 27)

**Objetivo:** módulo `android` reaproveitando o `core`, com toque e layout adaptável. Pasta: `fases/fase-6-android/` (cliente + servidor). Branch: `feat/fase-06-android`. O Carlos (C4) cuida do SDK, do build do APK e do deploy.

## Prompt
```text
Tarefa (Fase 6, Sprint M6): criar fases/fase-6-android/ a partir de fases/fase-5-servidor-ranking/ (cliente e servidor; NÃO alterar a fase 5) e adicionar o módulo android ao cliente.

Faça:
1. Módulo android (AGP 8.6.x, plataforma 35) reutilizando o core. O build desktop continua funcionando; se não houver Android SDK, o módulo android é ignorado e o desktop compila (documente). Não coloque local.properties no Git.
2. Controles por toque: joystick virtual (mover), botões pular, entrar/sair, decolar, resgatar, acelerar; gesto de arrastar para girar a câmera. A tela traduz toque em Acao, como o teclado. Opção -Dresgate.toque=true para testar o modo toque com o mouse no desktop.
3. Layout responsivo: retrato e paisagem, vários tamanhos (Viewport adequado, HUD reposicionado, alvos de toque grandes); -Dresgate.janela=LxA simula telas de celular no desktop.
4. Desempenho no celular: reduzir distância de desenho/quantidade de instâncias em Android se preciso, sem alocação por frame.
5. Tela de configuração do endereço do servidor (padrão do emulador 10.0.2.2:8080), sem segredos no app.
6. Testes sem Android/OpenGL para a lógica pura (mapeamento de toque em Acao, cálculo de layout/viewport).
7. docs/android-toque.md: controles, como testar no desktop e no aparelho, e o que NÃO foi verificado (ex.: sem aparelho real).
Rode o desktop e os testes; só afirme sobre o APK/aparelho o que realmente executar. Commits pequenos.
```

## Commits (usar estas mensagens exatas, nesta ordem)
1. `chore(fase-6): copia fase 5 como ponto de partida`
2. `build(android): adiciona módulo android reutilizando o core`
3. `feat(gdx): joystick virtual e botões de ação`
4. `feat(gdx): câmera por gesto de arrastar`
5. `feat(gdx): layout responsivo retrato e paisagem`
6. `feat(gdx): configuração do endereço do servidor`
7. `test(gdx): mapeamento de toque e layout`
8. `docs(fase-6): controles por toque e verificações`

## Critérios de aceite
- [ ] Desktop continua rodando; modo toque simulável com o mouse.
- [ ] Layout funciona em retrato e paisagem.
- [ ] Limitações (sem aparelho/SDK) documentadas com honestidade.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Entradas:** M5 mergeado; `docs/CONTRATO_DOMINIO.md`.
- **Saídas exatas:** `fases/fase-6-android/cliente/` (cópia da Fase 5) com módulo `android` (AGP 8.6.x, SDK 35) que é **ignorado se não houver SDK**; em `gdx/`: `ControlesDeToque` (joystick, botões, gesto de câmera → `Acao`), `LayoutResponsivo`, `TelaConfiguracaoServidor`; opções `-Dresgate.toque=true` e `-Dresgate.janela=LxA`; testes `ControlesDeToqueTest`, `LayoutResponsivoTest`; `docs/android-toque.md`; `fases/fase-6-android/README.md` (visão geral da fase; os comandos do servidor apontam para `servidor/README.md` do Carlos).
- **Verificação (colar saída):** `./gradlew clean build` (desktop) · `./gradlew test` · `./gradlew :lwjgl3:run -Dresgate.toque=true -Dresgate.janela=540x1000 --console=plain` (descrever) · `./gradlew :android:assembleDebug` somente se houver SDK, senão relatar a limitação · `bash tools/verificar.sh`.
- **Só pode mexer em:** `fases/fase-6-android/cliente/`, `fases/fase-6-android/README.md`, `docs/android-toque.md`.
- **Parar e avisar se:** precisar do SDK (o Carlos cuida de instalar/verificar, C4).
- **Branch:** `feat/fase-06-android`
