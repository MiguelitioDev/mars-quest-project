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
| Três armas: pistola de pulso, espalhador e canhão de íons | `domain/jogo/Arsenal`, teste `ArsenalTest` |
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
| Botão esquerdo ou R | atirar, a pé |
| 1, 2, 3 | escolher a arma |
| Y | mudar o clima (demonstraÃ§Ã£o) |
| F11 | alternar entre tela cheia e janela |

## Limitações

- As armas desligam os alienígenas por um tempo; guardiões e aliados não são alvo.
- As rodas borradas são uma versão do modelo com a cor média por anel, não um efeito de tela.
- Os controles novos de toque se limitam ao botão "Tiro"; não há troca de arma no celular.
- O chefão ainda não está no jogo.
