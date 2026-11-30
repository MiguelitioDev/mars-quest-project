# Fase 7: evolução livre

Cópia da Fase 6 (`cliente/`) e do servidor da Fase 5 (`servidor/`, sem alteração), com as melhorias abaixo.

## Comandos (em `cliente/`, com JDK 17)

```powershell
.\gradlew.bat build
```

```powershell
.\gradlew.bat lwjgl3:run
```

## O que mudou

| Melhoria | Onde |
|---|---|
| Três armas que atiram onde a cruz aponta: pistola, espalhador e canhão | `domain/jogo/Arsenal`, `ArsenalTest` |
| Ciborgues animados no lugar dos Zeladores, com barra de vida; barra de vida do astronauta | `domain/jogo/{Zelador,Recursos}`, `gdx/render/Ciborgue` |
| Chefão em Olympus Mons, passo do capítulo 4: avisa antes do golpe e fica furioso na metade | `domain/jogo/Chefao`, `ChefaoEClimaTest` |
| Clima: redemoinho, chuva de meteoros, tempestade solar e neve | `domain/jogo/{Clima,Fenomenos}` |
| Passageiros sobem a rampa atrás do astronauta | `domain/jogo/Equipe`, `EmbarqueTest` |
| Abertura animada em 3D (7 planos) ao começar uma campanha nova; "Continuar" não repete | `gdx/{Animacao,CenasDaHistoria,PalcoView}`, `AnimacaoTest` |
| Um final animado para cada ordem: "Podem descansar" e "Plantem conosco" | `gdx/CenasDaHistoria`, `core/assets/historia.json` |
| História nova: ciborgues que criaram emoções e um vírus que os deixou hostis | `core/assets/historia.json` |
| Missões mais longas: três balizas e dois registros em cada capítulo | `core/assets/historia.json` |
| Oficina só nos terminais ao lado das pistas e na bancada da nave pousada | `domain/mundo/PontoDaOficina`, `gdx/Jogo` |
| Carro sem paredes invisíveis nas ladeiras; rodas giram, esterçam e borram em alta velocidade | `domain/jogo/Veiculo`, `gdx/Cena3D` |
| Estação orbital com anel habitado, tanques, torres e painéis em células | `gdx/render/CenarioView` |
| Tela cheia sem borda (F11 alterna) e câmera pelo mouse sem clicar | `lwjgl3`, `gdx/Entrada` |

## Controles novos

| Tecla | Ação |
|---|---|
| Mouse | girar a câmera a pé, dentro da nave, no carro e na nave pousada |
| Alt (segurar) | soltar o cursor para clicar nos botões |
| F10 | deixar o mouse sempre visível, para apresentar (arraste para olhar, R atira) |
| Botão esquerdo ou R | atirar, a pé |
| 1, 2, 3 | escolher a arma |
| Y | mudar o clima (demonstração) |
| F11 | alternar entre tela cheia e janela |

## Limitações

- Os ciborgues derrubados voltam depois de um tempo; guardiões e aliados não são alvo.
- As cenas têm legenda, mas não têm narração por voz. O final secreto continua em cartões de texto.
- A classe dos ciborgues ainda se chama `Zelador` no código. O robô Faísca continua na história.
- As rodas borradas são uma versão do modelo com a cor média por anel, não um efeito de tela.
- No celular há só o botão "Tiro": não há troca de arma nem de clima.
- O ranking continua com a mesma pontuação: derrubar o chefão não soma pontos.
