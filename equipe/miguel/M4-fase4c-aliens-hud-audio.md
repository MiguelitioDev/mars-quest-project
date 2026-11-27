# M4 — Fase 4 (c): aliens visuais, HUD, áudio e telas finais (issues 17 parte visual, 18, 19)

**Objetivo:** fechar a Fase 4 com inimigos, interface e som. Mesma pasta. Branch: `feat/fase-04-hud-aliens`. **Ao mergear, o Lucas pode começar a L4.**

## Prompt
```text
Tarefa (Fase 4, Sprint M4): em fases/fase-4-interface-3d/, completar a interface.

Faça:
1. Aliens: renderizar os aliens do domínio (estratégias de patrulha/perseguição já existem; a tela só lê posição e estado) com modelo adaptado, indicador de dano ao tocar o jogador e eventos de dano/morte do domínio. Quantidade e comportamento por dificuldade vêm do domínio.
2. HUD: vida, combustível, passageiros resgatados, objetivo atual, nome e gravidade do planeta, bússola/seta para o professor. Usar Scene2D (Stage) ou SpriteBatch + BitmapFont; visual limpo e legível, com poucas cores e boa hierarquia, sem enfeites. O HUD só LÊ o estado.
3. Telas: Menu (nova missão, escolher dificuldade e planeta, ranking local, sair), Pausa, GameOver/Vitória com pontuação detalhada e Top 5 local (do domínio).
4. Áudio: efeitos para pulo, resgate, dano, motor da nave, decolagem + música ambiente. Prefira sons CC0 (Kenney) ou gerados por código; registre a fonte em docs/ASSETS.md. Botão de mudo e opção -Dresgate.semaudio=true. Liberar todos os recursos.
5. Respeitar prefers de desempenho: sem alocação por frame no render, poucas instâncias novas por segundo.
6. Testes sem OpenGL para a lógica pura (formatação de HUD, conversão de estado em texto, ordenação do Top 5 exibido).
Rode build/test, jogue uma missão completa e descreva honestamente o que verificou. Commits pequenos: aliens, HUD (um por elemento), telas, áudio.
```

## Commits (usar estas mensagens exatas, nesta ordem)
1. `feat(gdx): renderiza aliens e feedback de dano`
2. `feat(gdx): HUD de vida, combustível e passageiros`
3. `feat(gdx): HUD com objetivo e bússola do professor`
4. `feat(gdx): menu com dificuldade e planeta`
5. `feat(gdx): telas de pausa, vitória e game over`
6. `feat(audio): efeitos, motor e música ambiente`
7. `test(gdx): formatação do HUD e Top 5`
8. `docs(fase-4): tutorial da interface 3D`

## Critérios de aceite
- [ ] Missão completa jogável: menu → planeta → resgate → decolagem → resultado.
- [ ] HUD só lê estado; sem regra na tela; áudio com mudo.
- [ ] Recursos liberados; testes passam; licenças de áudio registradas.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Entradas:** M3 mergeado; **áudio do C3b** (`assets/audio/*.wav`) mergeado; `docs/CONTRATO_DOMINIO.md`. Se o áudio faltar, **pare e avise** (não baixe sons de terceiros).
- **Saídas exatas** (em `.../gdx/`): `RenderizadorDeAliens`, `Hud`, `FormatadorDoHud` (lógica pura: textos e proporções), `TelaMenu` (dificuldade e planeta), `TelaPausa`, `TelaResultado` (pontuação detalhada e Top 5 local via `RankingRepository`), `GerenciadorDeAudio` (carrega e libera; mudo; `-Dresgate.semaudio=true`); sons copiados de `assets/audio/` para `core/assets/audio/`; testes `FormatadorDoHudTest`, `TelaResultadoLogicaTest`; `docs/tutorial-interface-3d.md`.
- **Regras:** o HUD e os aliens só LÊEM `VisaoDaPartida`; eventos (`EventoJogo`) disparam som e efeito; sem alocação por frame.
- **Verificação (colar saída):** `./gradlew test` · `./gradlew :lwjgl3:run --console=plain` e uma missão completa (menu → resgate → decolagem → resultado) descrita passo a passo · `bash tools/verificar.sh`.
- **Só pode mexer em:** `fases/fase-4-interface-3d/` (somente `gdx/`, assets, testes `gdx`), `docs/tutorial-interface-3d.md`.
- **Parar e avisar se:** faltar o áudio do C3b.
- **Branch:** `feat/fase-04-hud-aliens`
- **Depois do merge:** avisar o grupo (a Fase 4 está completa).
