# Miguel — Jogo 3D, interface e visual (entra depois da base)

Você é o líder e fica com o que **dá cara ao jogo**: libGDX 3D, terreno, personagens, nave, câmera, HUD, Android com toque e a parte visual da melhoria. Parte da base que o Lucas (domínio/testes) e o Carlos (repo/servidor) entregam.

| Sprint | Arquivo | Começa quando |
|---|---|---|
| M0 | [M0-assets-blender.md](M0-assets-blender.md) | **agora** |
| M1 | [M1-fase3-libgdx-base.md](M1-fase3-libgdx-base.md) | L3 e M0 mergeados |
| M2 | [M2-fase4a-cena-3d.md](M2-fase4a-cena-3d.md) | M1 mergeado |
| M3 | [M3-fase4b-movimento-e-voo.md](M3-fase4b-movimento-e-voo.md) | M2 mergeado |
| M4 | [M4-fase4c-resgate-hud-audio.md](M4-fase4c-resgate-hud-audio.md) | M3 e C3b mergeados |
| M4b | [M4b-fase4d-dialogos-campanha.md](M4b-fase4d-dialogos-campanha.md) | M4 mergeado |
| M5 | [M5-fase5-cliente-servidor.md](M5-fase5-cliente-servidor.md) | M4b e C3 mergeados |
| M6 | [M6-fase6-android-toque.md](M6-fase6-android-toque.md) | M5 mergeado |
| M7 | [M7-fase7-visual-melhoria.md](M7-fase7-visual-melhoria.md) | L4 mergeado |

Leia primeiro [REGRAS.md](REGRAS.md), [../REGRAS_COMUNS.md](../REGRAS_COMUNS.md) e `docs/DESIGN_DO_JOGO.md`. Em cada sessão: cole `../PROMPT_BASE.md` e depois o prompt da sprint. A Ficha de cada arquivo manda mais que o prompt.

## Decisões técnicas para o 3D (valem para M1 a M7)
- **libGDX 1.12.1**, Gradle 8.7, 3D com `ModelBatch`, `Environment`, `PerspectiveCamera`; **`AssetManager`** para carregar e liberar.
- Referências de estilo e todo o design: `docs/DESIGN_DO_JOGO.md`.
- Modelos em **OBJ** (+ MTL) exportados do Blender; sem Bullet (pesado no Android). Colisão simples por **altura do terreno** + caixas/esferas.
- **Terreno low-poly** desenhado a partir de `TerrenoPorSemente` do domínio (nunca ruído próprio); paleta por local. Planeta esférico fica fora da primeira versão.
- Visual: poucas cores por local, luz direcional forte + ambiente suave, céu em cor sólida/gradiente simples, névoa para dar profundidade. Nada de gradiente excessivo ou efeito gratuito.
- **Desempenho:** poucos polígonos, instâncias reaproveitadas, sem alocação por frame no `render`, sombras só se sobrar tempo.
- A tela **nunca** contém regra: ela lê `SessaoDeJogo`, converte entrada em `Acao` e eventos em som/efeito/HUD.

Commits pequenos e com as mensagens exatas das Fichas.
