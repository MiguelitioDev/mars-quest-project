# Assets de terceiros e licenças

Regra: nada entra no jogo sem estar listado aqui com fonte e licença. Candidatos ficam em `assets-candidatos/` (fora do Git até serem aprovados).

## Créditos obrigatórios (CC BY 4.0)

Estes dois créditos precisam aparecer no README, no relatório e na tela de créditos do jogo.

| Obra | Autor | Licença | Uso e alterações |
|---|---|---|---|
| [Astronauta](https://sketchfab.com/3d-models/astronauta-b9bb15662ee648999aa79aae2fb65e25) | Duvan-R | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) | Personagem dos jogadores e passageiros. Alterado: esqueleto de 15 ossos, pesos, máscara de cor do traje e versão com menos triângulos. |
| "Starfire", "Aurora" e "Eyes In The Void" | Scott Buckley ([scottbuckley.com.au](https://www.scottbuckley.com.au)) | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) | Músicas, recomprimidas para 112 kbps. **Ainda não estão no repositório** (`assets/audio/`). |

## Pacotes de domínio público (CC0)

| Pacote | Autor | Usado em |
|---|---|---|
| [Space Kit 2.0](https://kenney.nl/assets/space-kit) | Kenney | peças de base, máquinas, rochas com cristal, meteoro, rover e alienígena do cenário |
| [Particle Pack](https://kenney.nl/assets/particle-pack) | Kenney | `efeitos/particulas.png` (chamas, fumaça e pedriscos, montados em uma folha) |
| [Ultimate Space Kit](https://quaternius.com/packs/ultimatespacekit.html) | Quaternius | quatro cascos de nave, rochas, carro de Marte e o alien (cópia obtida no OpenGameArt) |
| Animated Mech Pack (março de 2021, cópia do OpenGameArt) | Quaternius | chefão (robô "Leela") |
| [Universal Animation Library](https://quaternius.com/packs/universalanimationlibrary.html) | Quaternius | movimentos do astronauta (`personagem/clipes.bin`), adaptados ao esqueleto do jogo |
| [Space Base Bits](https://github.com/KayKit-Game-Assets/KayKit-Space-Base-Bits-1.0) | Kay Lousberg | construções das bases |
| [ambientCG](https://ambientcg.com): Ground054 e Rock030 | ambientCG | `texturas/terreno.jpg` (detalhe do terreno) |

## Modelos em `assets/modelos/`

Os gráficos vêm do protótipo jogável da própria equipe ("jogo espelho") e foram copiados **sem alteração de conteúdo** (29/11/2026).

| Arquivos | Base | Alterações |
|---|---|---|
| `personagem/astronauta.{bin,png}` | Astronauta (Duvan-R, CC BY 4.0) | ver créditos obrigatórios; a cor do traje é trocada pelo jogo |
| `personagem/clipes.bin` | Universal Animation Library | convertido para o esqueleto do astronauta |
| `obj/nave_casco`, `obj/nave_trem` | modelagem própria | nave Jangada (casco e trem de pouso) |
| `obj/interior`, `obj/interior_porta` | modelagem própria | interior da nave, com o painel de comando, e porta |
| `obj/zelador_*` (5) | modelagem própria | robô Zelador, em peças animadas pelo jogo |
| `obj/f_*` (7) | modelagem própria | robô Faísca, em peças animadas pelo jogo |
| `obj/casco_{falcao,arraia,libelula,besouro}` | Ultimate Space Kit | cascos alternativos, convertidos para cor por vértice e reescalados |
| `obj/q_pedra1` a `q_pedra5`, `obj/q_rover` | Ultimate Space Kit | convertidos para cor por vértice |
| `obj/k_*` (12) | Space Base Bits | convertidos para cor por vértice; pás da turbina separadas |
| `obj/alien` | Ultimate Space Kit, "Enemy Small" | pose de repouso, 1,2 m de altura, cor da textura gravada por vértice |
| `obj/chefao` | Animated Mech Pack, "Leela" | pose de repouso, 3,2 m de altura, textura gravada por vértice |
| `obj/alien_visitante` | Space Kit, `alien` | só renomeado, para o nome `alien` ficar com o inimigo |
| `obj/{bones,craft_cargoA,craft_miner,craterLarge,gate_complex}` | Space Kit | cópia; o jogo troca as cores pela paleta própria |
| `obj/{hangar_largeA,hangar_roundGlass,machine_barrelLarge,machine_generator}` | Space Kit | idem |
| `obj/{machine_generatorLarge,machine_wireless,meteor_detailed,monorail_trackSupport}` | Space Kit | idem |
| `obj/{rock_crystalsLargeA,rock_crystalsLargeB,rocket_fuelA,rover}` | Space Kit | idem |
| `obj/{satelliteDish_detailed,satelliteDish_large,structure_detailed,supports_high,turret_single}` | Space Kit | idem |
| `obj/pivos.json` | modelagem própria | ponto de giro das peças animadas |
| `fonte/{nave_resgate,interior_nave,zelador}.blend` | modelagem própria | fontes do Blender, regravadas sem interface nem caminhos locais |
| `assets/retratos/*.png` (64×64) | modelagem própria | mesmo desenho em pixels do jogo espelho |

### Como ler os modelos

- Eixos: x para a direita, y para cima, frente em −z.
- As cores `Kd` e por vértice (`v x y z r g b`) estão em espaço linear, e alguns materiais são recoloridos ou brilham por regra do jogo. O carregador `ObjLoader` padrão da libGDX **não** reproduz isso: use o carregador do jogo (portado nas sprints do 3D).
- O astronauta usa formato binário próprio, com esqueleto, e não OBJ.
- Cada modelo tem a escala do pacote de origem; o jogo aplica o tamanho final no código.
- Marte, Fobos, Deimos, a estação orbital e o terreno **não têm arquivo**: são gerados por código.

### Retratos

| Arquivo | Personagem da história |
|---|---|
| `miguel`, `carlos`, `lucas`, `professor` | Miguel, Carlos, Lucas, Professor |
| `engenheiro` | Bento |
| `astronauta` | Comandante Elisa |
| `cientista` | Noor |

## Pendências

- **Animação do alien e do chefão:** os modelos estão parados; os movimentos dos pacotes ainda serão convertidos.
- **Regras do chefão:** não estão no design; pertencem à Fase 7.
- **Outros inimigos baixados e sem uso:** "Enemy Large", "Enemy Flying" e os robôs George, Mike e Stan.
- **Sons e músicas** do jogo espelho (Kenney CC0 e Scott Buckley CC BY 4.0): entram em `assets/audio/`, que é área do Carlos.

## Decisão da equipe (27/11/2026)
- Usaremos assets CC0 (Kenney). Interpretação do grupo: a regra "não copie de terceiros" do material do professor trata de cópia de projetos/código de outras equipes, não de assets de domínio público com licença registrada aqui.
- **Pendente (recomendado):** mensagem curta ao professor confirmando isso, pois a referência da Fase 7 diz "sem imagens ou sons de terceiros". Plano B: formas geradas por código ou modelagem própria no Blender.
- Em 29/11/2026 entraram também assets **CC BY 4.0** (astronauta e músicas), que exigem crédito. Incluir os dois na confirmação com o professor.

## Fluxo de adaptação (decisão do Miguel, 27/11/2026)
- Modelos de terceiros são aceitos **desde que editáveis**.
- Guardar o original em `assets-candidatos/` e o que o jogo usa em `assets/modelos/`.

## Rostos e fotos
- O astronauta usa capacete fechado: os personagens se diferenciam pela cor do traje e pelo retrato em pixels.
- Fotos reais ficam só no computador, nunca no Git.
- Rosto do professor no personagem das missões: **pedir autorização a ele antes**; até lá o visual é genérico.
