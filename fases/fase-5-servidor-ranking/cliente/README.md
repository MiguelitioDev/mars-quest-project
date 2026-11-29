# Fase 4: interface 3D

Resgate Orbital jogável no computador, em Java 17 e libGDX 1.12.1.

## Requisitos

JDK 17. O Gradle Wrapper 8.7 baixa as bibliotecas na primeira execução.

## Comandos

Nesta pasta, no PowerShell (no Linux ou macOS, use `./gradlew`):

```powershell
.\gradlew.bat build
```

```powershell
.\gradlew.bat test
```

```powershell
.\gradlew.bat lwjgl3:run
```

Roteiro automático com capturas de tela (abre a janela, sem som e com salvamento separado):

```powershell
.\gradlew.bat lwjgl3:run -Proteiro="C:/caminho/roteiro.txt" -Pcapturas="C:/caminho/imagens"
```

## Controles

| Tecla | Ação |
|---|---|
| Mouse ou setas, W, S, A, D, Shift | Pilotar |
| E | Pousar, ancorar, decolar ou interagir |
| F | Andar na nave ou voltar a pilotar |
| G | Descer da nave ou embarcar |
| P | Piloto automático até o objetivo |
| WASD, Shift, Espaço | Andar, correr e jato |
| Q | Pulso do robô Faísca |
| V | Chamar o carro de Marte, dirigir ou sair |
| M | Diário de missões |
| N, T | Noite e tempestade |
| Enter, Esc | Avançar falas e pausar |

## Organização

| Pasta em `core/src/main/java/br/unifor/resgateorbital` | Conteúdo |
|---|---|
| `domain` (arquivos diretos) | Contrato do domínio da Fase 2 |
| `domain/{geo,anim,mundo,jogo,historia}` | Regras do jogo 3D: mundo, nave, caminhada, equipe, carro e campanha |
| `application` | Sessão, campanha e portas do contrato; `PonteDoRanking` liga a história ao contrato |
| `infrastructure` | Ranking e progresso em JSON |
| `gdx`, `gdx/render` | Telas, entrada, som, sombreadores e modelos |
| `lwjgl3` | Lançador de computador |

`domain` não usa libGDX: a tarefa `dominioSemGdx` e o `ArquiteturaTest` falham se usar.

## Ciclo de vida

`ResgateOrbital` cria os recursos em `create()`, atualiza e desenha em `render()`, ajusta a tela em `resize()`,
pausa ao perder o foco e libera malhas, texturas, fontes e sons em `dispose()`.

## Ranking

Cada capítulo concluído vira uma `EntradaRanking` gravada em `.resgate-orbital/` na pasta do usuário.
Pontos: 30 por passageiro, mais o combustível restante, menos 1 a cada 10 segundos.

## Limitações

- O jogo 3D roda com as regras em `domain/{mundo,jogo,historia}`. As regras de `SessaoDeJogo` (console) estão no
  projeto e testadas, mas ainda não comandam a tela; a união entre as duas passa hoje pelo ranking.
- A dificuldade registrada no ranking é sempre `NORMAL`.
- Os aliens usam um modelo parado, com movimento de salto feito no código.
- Sombreadores em GLSL 1.20, só para computador.

## Créditos

Ver `docs/ASSETS.md`. Atribuição obrigatória (CC BY 4.0): "Astronauta", de Duvan-R (alterado: esqueleto, máscara
de cor e versão leve); músicas "Starfire", "Aurora" e "Eyes In The Void", de Scott Buckley
(www.scottbuckley.com.au).
