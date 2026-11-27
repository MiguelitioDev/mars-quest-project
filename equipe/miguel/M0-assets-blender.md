# M0 — Assets adaptados no Blender (pode começar AGORA; não depende de ninguém)

**Objetivo:** gerar os modelos do nosso jogo a partir do Kenney Space Kit. Fica fora das pastas de fase, então não conflita com o Lucas nem com o Carlos. Branch: `feat/assets-blender`. Issue: 13 (parte de modelos).

## Ficha de entrega
- **Entradas:** `assets-candidatos/kenney/kenney_space-kit/` (local, fora do Git); Blender em `C:\Program Files\Blender Foundation\Blender 5.3\blender.exe`.
- **Saídas exatas (só estes arquivos):**
  - `tools/blender/adaptar_modelos.py`
  - `assets/modelos/fonte/*.blend` (um por modelo final)
  - `assets/modelos/obj/professor.obj|.mtl`, `engenheiro.obj|.mtl`, `astronauta.obj|.mtl`, `alien.obj|.mtl`, `nave.obj|.mtl`, `rocha.obj|.mtl`, `cristal.obj|.mtl`
  - `docs/ASSETS.md` com a tabela "Modelo final | Base | Alterações" preenchida
- **Convenções dos modelos:** poucos polígonos; origem nos pés (personagens) e no centro da base (nave); escala em metros (personagem ≈ 1,8 u; nave ≈ 4 u de comprimento); 1 material por parte; nomes de arquivo exatamente como acima, em minúsculas e sem acento.
- **Verificação:** rodar o script e listar os arquivos gerados com tamanho; abrir cada OBJ num visualizador (ou importar no Blender) e informar o que foi visto.
- **Só pode mexer em:** `tools/blender/`, `assets/`, `docs/ASSETS.md`.
- **Parar e avisar se:** algum modelo exigir ajuste manual no Blender que o script não consiga fazer.
- **Commits (mensagens exatas, nesta ordem):**
  1. `feat(assets): script Blender que adapta modelos do Space Kit`
  2. `feat(assets): modelos de personagens adaptados (professor, engenheiro, astronauta, alien)`
  3. `feat(assets): modelos de nave, rocha e cristal adaptados`
  4. `docs(assets): registra alterações e licenças dos modelos`
- **Branch:** `feat/assets-blender`

## Prompt
```text
Tarefa (sprint M0, assets): criar tools/blender/adaptar_modelos.py, um script Python do Blender (modo background: blender --background --python tools/blender/adaptar_modelos.py) que, a partir dos GLB/OBJ de assets-candidatos/kenney/kenney_space-kit, gera as variações do nosso jogo e exporta OBJ+MTL em assets/modelos/obj/ e o .blend de cada um em assets/modelos/fonte/, exatamente com os nomes da Ficha de equipe/miguel/M0-assets-blender.md:
- professor e engenheiro: a partir de astronautA/astronautB, mudando cores/materiais e acrescentando um acessório simples (óculos e prancheta para o professor; capacete amarelo e ferramenta para o engenheiro); astronauta: astronautA com cor própria;
- alien: a partir do modelo alien, ajuste de cor e escala;
- nave: a partir de um craft_* (escolha o que combina com o visual low-poly e diga qual);
- rocha e cristal: a partir de rock_largeA e rock_crystalsLargeA.
Regras: poucos polígonos, origem nos pés (personagens) e no centro da base (nave), escala em metros, 1 material por parte. Rode o script, liste os arquivos gerados e preencha a tabela de docs/ASSETS.md. Faça os 4 commits da Ficha. Diga com honestidade o que não pôde verificar visualmente.
```
