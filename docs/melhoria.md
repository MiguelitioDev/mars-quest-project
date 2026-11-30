# Melhoria da equipe (Fase 7)

A melhoria escolhida transforma o resgate em uma aventura com combate, clima e história animada. O código está em
`fases/fase-7-evolucao-livre/cliente`.

## O que foi acrescentado

| Melhoria | Regras | Testes |
|---|---|---|
| Três armas que atiram onde a cruz aponta (pistola, espalhador e canhão de íons) | `domain/jogo/Arsenal` | `ArsenalTest` |
| Ciborgues animados como inimigos, com barra de vida; vida do astronauta | `domain/jogo/{Zelador,Recursos}`, `gdx/render/Ciborgue` | `ArsenalTest`, `ChefaoEClimaTest` |
| Chefão em Olympus Mons no capítulo 4, que avisa o golpe e fica furioso na metade da vida | `domain/jogo/Chefao` | `ChefaoEClimaTest` |
| Clima: redemoinho, chuva de meteoros, tempestade solar e neve | `domain/jogo/{Clima,Fenomenos}` | `ChefaoEClimaTest` |
| Passageiros sobem a rampa atrás do astronauta | `domain/jogo/Equipe` | `EmbarqueTest` |
| Abertura animada em 3D e um final animado para cada escolha | `gdx/{Animacao,CenasDaHistoria,PalcoView}` | `AnimacaoTest` |
| Missões mais longas, com balizas e registros | `core/assets/historia.json` | `HistoriaEMissaoTest`, `CampanhaDaHistoriaTest` |
| Oficina apenas nos terminais das pistas e na bancada da nave pousada | `domain/mundo/PontoDaOficina` | `PontoDaOficinaTest` |
| Carro sem paredes invisíveis nas ladeiras, com rodas que giram e esterçam | `domain/jogo/Veiculo` | `VeiculoTest` |

## Como se encaixa na arquitetura

As novidades de jogo são classes de domínio, sem libGDX. A tela (`gdx/Jogo`, `gdx/Cena3D`) lê o estado delas e
desenha. O ranking continua passando pela mesma `PonteDoRanking`, então cliente e servidor não mudaram de contrato.

## Comportamentos alterados de propósito

- Os antigos robôs Zeladores viraram ciborgues (a classe continua com o nome `Zelador`).
- A oficina deixou de abrir em qualquer lugar.
- A abertura em cartões virou uma animação; "Continuar" vai direto ao jogo.
- Derrubar o chefão não soma pontos: a pontuação do ranking é a mesma de antes.

## Como demonstrar

1. "Modo apresentação" libera os capítulos sem apagar a campanha salva.
2. Capítulo 4: combate e chefão em Olympus Mons; `1`, `2`, `3` trocam de arma (no celular, o botão "Arma").
3. Tecla `Y` muda o clima (só no PC).
4. "Nova campanha" mostra a abertura animada. **Isso apaga o progresso salvo.**

## Limitações

- As cenas têm legenda, sem narração por voz; o final secreto continua em cartões de texto.
- Os ciborgues derrubados voltam depois de um tempo.
- No celular, as dicas de teclado continuam aparecendo na tela e não há botão para mudar o clima.
- A melhoria foi testada por testes automáticos, por roteiros no PC e em emulador Android; falta aparelho físico.
