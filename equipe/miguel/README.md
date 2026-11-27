# Miguel — Jogo 3D, interface e visual (entra depois da base)

Você é o líder e fica com o que **dá cara ao jogo**: libGDX 3D, terreno, personagens, nave, câmera, HUD, Android com toque e a parte visual da melhoria. Parte da base que o Lucas (domínio/testes) e o Carlos (repo/servidor) entregam.

| Sprint | Arquivo | Fase | Issues | Pode começar quando |
|---|---|---|---|---|
| M0 | [M0-assets-blender.md](M0-assets-blender.md) | Assets | 13 (modelos) | **agora** |
| M1 | [M1-fase3-libgdx-base.md](M1-fase3-libgdx-base.md) | 3 | 10, 11 | **L3 mergeado** |
| M2 | [M2-fase4a-cena-3d-assets.md](M2-fase4a-cena-3d-assets.md) | 4 | 12 | M1 e M0 |
| M3 | [M3-fase4b-personagem-gravidade-nave.md](M3-fase4b-personagem-gravidade-nave.md) | 4 | 14, 15, 16 | M2 |
| M4 | [M4-fase4c-aliens-hud-audio.md](M4-fase4c-aliens-hud-audio.md) | 4 | 17 (visual), 18, 19 | M3 e C3b (áudio) |
| M5 | [M5-fase5-cliente-servidor.md](M5-fase5-cliente-servidor.md) | 5 | 24 | M4 e **C3 mergeado** |
| M6 | [M6-fase6-android-toque.md](M6-fase6-android-toque.md) | 6 | 26, 27 | M5 |
| M7 | [M7-fase7-visual-melhoria.md](M7-fase7-visual-melhoria.md) | 7 | 31 (visual) | L4 (que depende de M6 e C4) |

Leia também [REGRAS.md](REGRAS.md) e [../REGRAS_COMUNS.md](../REGRAS_COMUNS.md). **Antes de começar:** `equipe/PROMPT_BASE.md` colado primeiro, depois o prompt da sprint.

**Enquanto espera a base** (sem mexer nas fases): estudar os modelos em `assets-candidatos/kenney/kenney_space-kit` no Blender 5.3 e decidir o visual (paleta por planeta, silhueta do professor/engenheiro/alien).

## Decisões técnicas para o 3D (valem para M1 a M7)
- **libGDX 1.12.1**, Gradle 8.7, 3D com `ModelBatch`, `Environment`, `PerspectiveCamera`; **`AssetManager`** para carregar e liberar.
- Modelos em **OBJ** (+ MTL) exportados do Blender; sem Bullet (pesado no Android). Colisão simples por **altura do terreno** + caixas/esferas.
- **Terreno low-poly por semente** (heightmap com ruído de valor, sombreamento "flat", paleta por planeta). Planeta esférico só como extra, depois do plano estar rodando.
- Visual: poucas cores por planeta, luz direcional forte + ambiente suave, céu em cor sólida/gradiente simples, névoa para dar profundidade. Nada de gradiente excessivo ou efeito gratuito.
- **Desempenho:** poucos polígonos, instâncias reaproveitadas, sem alocação por frame no `render`, sombras só se sobrar tempo.
- A tela **nunca** contém regra: ela lê `SessaoDeJogo`, converte entrada em `Acao` e eventos em som/efeito/HUD.

Meta de commits: 12 a 16, **pequenos** (um modelo, um comportamento ou um ajuste de câmera por commit), para o histórico refletir o esforço real do trabalho visual.
