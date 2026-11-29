# Ciclo de vida da aplicação libGDX

## Módulos

| Módulo | Papel |
|---|---|
| `core` | regras (`domain`, `application`, `infrastructure`) e telas (`gdx`); não conhece a plataforma |
| `lwjgl3` | lançador de computador: cria a janela e entrega a aplicação |
| `android` (Fase 6) | lançador de celular |

## Chamadas

| Método | Quando | No jogo |
|---|---|---|
| `create()` | uma vez, com o OpenGL pronto | cria `SpriteBatch` e fonte e mostra o menu |
| `resize()` | na abertura e quando a janela muda | ajusta câmera e projeção |
| `render()` | a cada quadro | lê o teclado, avança no máximo 0,05 s e desenha |
| `pause()` e `resume()` | janela minimizada ou aplicativo em segundo plano | da Fase 4 em diante, pausa a partida |
| `dispose()` | no encerramento | libera telas, lote, fonte, malhas e sombreadores |

## Telas

`ResgateOrbital` estende `Game` e troca de `Screen` conforme `Navegacao` (menu, nave e tutorial). Ao trocar, a tela
antiga é descartada: `setScreen` não chama `dispose()` sozinho. A tela da nave cria o `InteriorDaNave` (malha e
sombreador) e o libera no próprio `dispose()`.

## Regra e apresentação

A tela não decide colisão nem alcance: pede à classe `Sala` para mover o jogador e perguntar o que há por perto.
Por isso os testes rodam sem janela e sem OpenGL.
