# M1 — Fase 3: libGDX base (issues 10, 11)

**Objetivo:** janela libGDX funcionando, ciclo de vida entendido, domínio do Lucas ligado e testável sem janela. Pasta: `fases/fase-3-libgdx/` (copia a Fase 2). Branch: `feat/fase-03-libgdx`.

## Prompt
```text
Tarefa (Fase 3, Sprint M1): criar fases/fase-3-libgdx/ a partir de fases/fase-2-gradle/ (sem build/.gradle/ranking.json; NÃO alterar a fase 2) e transformá-la em projeto libGDX 1.12.1 com módulos core e lwjgl3 (Gradle 8.x, Java 17).

Faça:
1. Módulos: core (domain, application, infrastructure copiados da fase 2 SEM alterar regras, mais pacote gdx com telas) e lwjgl3 (lançador desktop). Domínio, aplicação e infraestrutura NÃO importam com.badlogic; mantenha o teste de arquitetura da fase 2 passando.
2. Classe de jogo (Game) com ciclo de vida create/render/resize/pause/resume/dispose; MenuScreen simples (novo jogo, ranking local, sair) e uma GameScreen provisória.
3. Prova de pipeline 3D: carregar um modelo OBJ de nave (de assets-candidatos/kenney/kenney_space-kit, copiando só o necessário para core/assets/ e registrando em docs/ASSETS.md) com ModelBatch, Environment e PerspectiveCamera, girando devagar, liberando recursos no dispose via AssetManager.
4. Os testes do domínio da fase 2 continuam passando sem abrir janela.
5. docs/ciclo-de-vida-libgdx.md curto: ciclo de vida, papel de cada módulo (core/lwjgl3) e onde ficam as regras vs. a apresentação.
6. README da fase: ./gradlew build, ./gradlew test, ./gradlew :lwjgl3:run --console=plain; requisito OpenGL 2.0+.
Rode build, test e abra a janela para confirmar (me avise se não conseguir verificar visualmente). Commits pequenos.
```

## Commits (usar estas mensagens exatas, nesta ordem)
1. `chore(fase-3): copia fase 2 como ponto de partida`
2. `build(libgdx): estrutura core + lwjgl3 com libGDX 1.12.1`
3. `feat(gdx): jogo com ciclo de vida e MenuScreen`
4. `feat(gdx): carrega modelo OBJ da nave com AssetManager`
5. `feat(gdx): câmera e luz básicas da cena 3D`
6. `docs(fase-3): ciclo de vida do libGDX e assets`

## Critérios de aceite
- [ ] Janela abre pelo Gradle; modelo da nave aparece e gira.
- [ ] `./gradlew test` passa sem janela; nenhum `com.badlogic` fora de gdx/lwjgl3.
- [ ] Recursos liberados no `dispose`; licença do modelo registrada.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Entradas:** L3 mergeado (`fases/fase-2-gradle/`); M0 mergeado (para o modelo `assets/modelos/obj/nave.obj`).
- **Saídas exatas:** `fases/fase-3-libgdx/{settings.gradle, build.gradle, gradlew, gradlew.bat, gradle/wrapper/*}` (Gradle 8.7, libGDX 1.12.1) com módulos `core` e `lwjgl3`; `core/src/main/java/br/unifor/resgateorbital/{domain,application,infrastructure}/**` **idênticos** aos da Fase 2; `.../gdx/{JogoResgateOrbital, MenuScreen, GameScreen, CarregadorDeModelos}`; `lwjgl3/src/main/java/.../Lwjgl3Launcher.java`; `core/assets/modelos/nave.obj|.mtl`; `core/src/test/java/**` com os testes da Fase 2 (incluindo `ArquiteturaTest`); `docs/ciclo-de-vida-libgdx.md`; `fases/fase-3-libgdx/README.md`.
- **Verificação (colar saída):** `./gradlew clean build` · `./gradlew test` · `./gradlew :lwjgl3:run --console=plain` (dizer o que apareceu na janela) · `diff -r` entre `domain/application/infrastructure` da Fase 2 e da Fase 3 sem diferenças · `bash tools/verificar.sh`.
- **Só pode mexer em:** `fases/fase-3-libgdx/` e `docs/ciclo-de-vida-libgdx.md`.
- **Parar e avisar se:** o L3 não estiver mergeado ou o `ArquiteturaTest` falhar.
- **Branch:** `feat/fase-03-libgdx`
