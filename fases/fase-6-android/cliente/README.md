# Fase 6: cliente de computador e celular

O jogo da Fase 4 com cadastro, login, envio de partidas e ranking global.

## Rodar cliente e servidor

1. Em um PowerShell, na pasta `fases/fase-5-servidor-ranking/servidor`, defina o segredo (veja o README da fase) e
   inicie o servidor:

```powershell
$env:MISSAOMARTE_JWT_SEGREDO="segredo-ficticio-para-sessao-local-32chars"; .\gradlew.bat bootRun
```

2. Em outro PowerShell, nesta pasta:

```powershell
.\gradlew.bat lwjgl3:run
```

Para outro endereço: `.\gradlew.bat lwjgl3:run "-Dresgate.servidor=http://192.168.0.10:8080"`, ou edite o campo na
tela "Conta e servidor".

## Fluxo

Tela inicial → **Conta e servidor** → criar conta ou entrar → concluir um capítulo → **Ranking** → **Ranking global**.
Sem conta, o jogo segue como convidado e grava só o ranking local. Com o servidor fora do ar, aparece um aviso e o
ranking local continua funcionando.

## Rede

- Porta `application/RankingGlobal`; adaptador `infrastructure/RankingGlobalHttp` com `HttpURLConnection`.
- Chamadas em uma thread própria, com espera máxima de 4 s; a resposta volta por `Gdx.app.postRunnable`.
- O token fica só na memória e cada endereço de servidor tem a sua sessão. A senha é apagada da tela após o login.
- O endereço padrão usa HTTP, próprio para a rede local. Em servidor publicado, use `https://`.
- O servidor não executa o jogo, então não confere se a pontuação enviada é legítima.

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
