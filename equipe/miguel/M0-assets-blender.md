# M0 — Modelos, personagens e retratos (pode começar AGORA)

**Objetivo:** todos os modelos 3D e retratos pixelados do jogo, a partir do Space Kit e de modelagem própria no Blender.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `feat/assets-blender`
- **Issues:** 15, 16
- **Entradas:** `assets-candidatos/kenney/kenney_space-kit/` (local); Blender (`C:\Program Files\Blender Foundation\Blender 5.3\blender.exe` ou MCP do Blender); fotos dos devs em `assets-candidatos/fotos/` (local, **nunca no Git**).
- **Saídas exatas:**
  - `tools/blender/*.py` (geram e exportam os modelos) · `assets/modelos/fonte/*.blend`
  - em `assets/modelos/obj/` (.obj + .mtl): `astronauta_miguel`, `astronauta_carlos`, `astronauta_lucas`, `professor`, `engenheiro`, `astronauta`, `cientista`, `alien`, `chefao`, `nave`, `nave_interior`, `painel_missoes`, `estacao_orbital`, `satelite`, `fobos`, `deimos`, `marte`, `gerador_co2`, `rover`, `asteroide`, `rocha`, `rocha_gelo`, `cristal`
  - `assets/retratos/{miguel,carlos,lucas,professor,engenheiro,astronauta,cientista}.png` (pixelados, 64×64)
  - `docs/ASSETS.md` com a tabela modelo → base → alterações
- **Só pode mexer em:** `tools/blender/`, `assets/modelos/`, `assets/retratos/`, `docs/ASSETS.md`.
- **Verificação (rodar e colar a saída real):** rodar os scripts · listar arquivos com tamanho e contagem de triângulos · renderizar uma imagem de conferência de todos os modelos · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh miguel`
- **Parar e avisar se:** faltarem as fotos (use rosto genérico e avise) ou o professor não tiver autorizado o uso do rosto (mantenha visual genérico).
- **Commits (mensagens exatas, nesta ordem):**
  1. `feat(assets): scripts do Blender para adaptar e exportar modelos`
  2. `feat(assets): astronautas dos devs e profissionais`
  3. `feat(assets): alien e chefão`
  4. `feat(assets): nave por fora e por dentro com painel`
  5. `feat(assets): estação, satélites, Marte, Fobos e Deimos irregulares`
  6. `feat(assets): objetos de cenário, gerador e rover`
  7. `feat(assets): retratos pixelados dos personagens`
  8. `docs(assets): registra origem, alterações e licenças`

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/miguel/M0-assets-blender.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Gere os modelos e retratos da Ficha. Visual (docs/DESIGN_DO_JOGO.md §1): formas arredondadas e "gordinhas" como em jogos de exploração espacial coloridos, paleta suave, poucos polígonos; sem copiar personagens ou assets de outros jogos. Astronautas com capacete de visor grande que mostra o rosto estilizado; os três devs reconhecíveis por cabelo, tom de pele, óculos e barba. Fobos e Deimos são corpos irregulares com crateras. Interior da nave: sala onde se anda, painel de missões na frente, área do Professor, espaço de pouso dos passageiros. Origem nos pés (personagens) e no centro da base (objetos), escala em metros (personagem ≈ 1,8), 1 material por parte, OBJ nomeado exatamente como na Ficha. Não envie fotos originais para o Git.
```
