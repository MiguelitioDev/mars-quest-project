# Assets de terceiros e licenças

Regra: nada entra no jogo sem estar listado aqui com fonte e licença. Candidatos ficam em `assets-candidatos/` (fora do Git até serem aprovados).

| Pacote | Autor | Licença | Local | Conteúdo útil |
|---|---|---|---|---|
| Space Kit 2.0 | Kenney (kenney.nl/assets/space-kit) | CC0 (domínio público) | `assets-candidatos/kenney/kenney_space-kit` (GLB, FBX, OBJ) | `astronautA/B`, `alien`, `rocket_*`, `craft_*`, `rover`, `rock*`, `rock_crystals*`, `meteor*`, `turret_*`, `terrain*`, `hangar_*`, `satelliteDish*` |

## Decisão da equipe (27/11/2026)
- Usaremos assets CC0 (Kenney). Interpretação do grupo: a regra "não copie de terceiros" do material do professor trata de cópia de projetos/código de outras equipes, não de assets de domínio público com licença registrada aqui.
- **Pendente (recomendado):** mensagem curta ao professor confirmando isso, pois a referência da Fase 7 diz "sem imagens ou sons de terceiros". Plano B: formas geradas por código ou modelagem própria no Blender.

## Fluxo de adaptação (decisão do Miguel, 27/11/2026)
- Modelos de terceiros são aceitos **desde que editáveis**: cada um é adaptado no Blender para o nosso jogo (cores, proporções, acessórios, versões de professor/engenheiro/alien, nave).
- Guardar o original em `assets-candidatos/` e o editado em `assets/modelos/` (fonte `.blend` + exportação OBJ para o libGDX). Registrar na tabela abaixo o que foi alterado em cada um.
- Exportar com `gltf-transform` ou direto do Blender; manter poucos polígonos (estilo low-poly).

| Modelo final | Base | Alterações |
|---|---|---|
| (a preencher) | | |

## Rostos e fotos
- Personagens com traços dos devs: autorizado pelos próprios integrantes; as fotos ficam só no computador (`assets-candidatos/fotos/`), nunca no Git.
- Rosto do professor no personagem das missões: **pedir autorização a ele antes**; até lá o visual é genérico.

## Pendente de decisão
- Professor, engenheiro: não há modelo específico; usar `astronautA/B` com cores/acessórios diferentes (ou modelar no Blender).
- Fontes gratuitas seguras para completar, se necessário: Kenney (outros kits), Quaternius (CC0, Ultimate Space Kit), Poly Pizza (checar a licença de cada modelo).
- Áudio: ainda não escolhido (Kenney tem pacotes CC0 de som).
