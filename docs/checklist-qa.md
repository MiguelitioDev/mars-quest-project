# Checklist de QA — Resgate Orbital

Registro de verificação por fase até o fechamento de **29/11/2026** (`main` em `441eba8`, execução de CI
[46305808114](https://github.com/MiguelitioDev/mars-quest-project/actions/runs/46305808114)). Somente itens realmente
executados estão marcados como `OK`; o que não foi executado está explicitamente registrado como `Não testado`.

## Fechamento após as correções (29/11/2026, branch `jogar/entrega-final`)

As tabelas por fase abaixo registram a rodada anterior (`441eba8`). Esta seção registra o que foi repetido depois.

| # | Verificação | Resultado | Quem testou |
|---|---|---|---|
| F.1 | `./gradlew cleanTest test` nas Fases 2 a 7 e nos dois servidores, no Windows | OK, 1.098 testes, 0 falhas | Miguel |
| F.2 | Roteiros de núcleo e campanha das Fases 0, 1 e 2 | OK, saída igual à esperada | Miguel |
| F.3 | `java tools/Verificar.java` | OK | Miguel |
| F.4 | APKs das Fases 6 e 7 em emulador Android (API 30), com missões por roteiro | OK: Fase 6 concluiu o capítulo 1 e Fase 7 os capítulos 1 e 4, sem exceção fatal ([46331128463](https://github.com/MiguelitioDev/mars-quest-project/actions/runs/46331128463)) | GitHub Actions |
| F.5 | Capturas da Fase 7 em proporção de celular (abertura, base, voo, estação, ciborgues, clima) | OK | Miguel |
| F.6 | Efeitos gráficos compilados na placa de vídeo do PC e em GLSL ES 1.00 | OK | Miguel |
| F.7 | APK em celular físico | **Não testado** | — |

## Fase 0 e Fase 1 — Console e refatoração em camadas

| # | Verificação | Resultado esperado | Resultado | Data | Quem testou |
|---|---|---|---|---|---|
| 0.1 | Roteiro de núcleo (`BASE_ARES`, `RESGATE`, `NORMAL`, semente 42) | Coincide com `exemplos/saida-nucleo.txt` | OK (coberto na Fase 1/2 conforme `docs/decisoes.md` e `docs/gradle.md`) | 28/11/2026 | Lucas Bandeira |
| 0.2 | Roteiro de campanha (`DIFICIL`, semente 73, com imprevistos) | Coincide com `exemplos/saida-campanha.txt` | OK (coberto na Fase 1/2 conforme `docs/decisoes.md` e `docs/gradle.md`) | 28/11/2026 | Lucas Bandeira |
| 0.3 | 8 locais, 10 imprevistos, melhorias, vitória (8 locais) e derrota (3 fracassos) | Regras preservadas conforme `CONTRATO_DOMINIO.md` | OK (validado via 87 testes JUnit da Fase 2) | 29/11/2026 | Carlos Levir / CI |

## Fase 2 — Gradle e verificações estáticas

| # | Verificação | Resultado esperado | Resultado | Data | Quem testou |
|---|---|---|---|---|---|
| 2.1 | `./gradlew test` em `fases/fase-2-gradle` | 87 testes passando sem janela nem rede | OK (87 testes, 0 falhas) | 29/11/2026 | Carlos Levir (local) e CI (`46305808114`) |
| 2.2 | `java tools/Verificar.java` na raiz | `OK: verificações estáticas passaram.` | OK | 29/11/2026 | Carlos Levir (local) e CI (`46305808114`) |
| 2.3 | `java tools/Verificar.java propriedade carlos` | `OK: só há arquivos permitidos para carlos.` | OK | 29/11/2026 | Carlos Levir (local) |

## Fase 3 e Fase 4 — libGDX e interface 3D

| # | Verificação | Resultado esperado | Resultado | Data | Quem testou |
|---|---|---|---|---|---|
| 3.1 | `./gradlew test` em `fases/fase-3-libgdx` (90 testes) | Testes da base libGDX e domínio passam | OK no CI (`46305808114`); **Não testado localmente no Windows** (caminho com acento gera `ClassNotFoundException` no `TestWorker` do Gradle 8.7) | 29/11/2026 | CI GitHub Actions |
| 4.1 | `./gradlew test` em `fases/fase-4-interface-3d` (195 testes) | Testes do domínio 3D e arquitetura passam | OK no CI (`46305808114`); **Não testado localmente no Windows** (mesma limitação de caminho com acento) | 29/11/2026 | CI GitHub Actions |
| 4.2 | Execução gráfica interativa (`lwjgl3:run`) das Fases 3 e 4 nesta máquina | Nave, pouso, caminhada, carro e pausa funcionando | Não testado nesta sessão (validado nas entregas do Miguel) | — | — |

## Fase 5 — Servidor Spring Boot e cliente integrado

| # | Verificação | Resultado esperado | Resultado | Data | Quem testou |
|---|---|---|---|---|---|
| 5.1 | Subir servidor **sem** `MISSAOMARTE_JWT_SEGREDO` | Falha clara no startup (`PlaceholderResolutionException`) | OK (`exit code 1`) | 28/11/2026 | Carlos Levir |
| 5.2 | Subir servidor **com** `MISSAOMARTE_JWT_SEGREDO` e `GET /api/saude` | `200 {"status":"ok"}` | OK em `PORT=18080` (**Não testado na porta padrão `8080`**, ocupada localmente) | 28/11/2026 | Carlos Levir |
| 5.3 | Fluxo `curl` `POST /api/auth/registro` (`201`) e `POST /api/auth/login` (`200` com JWT) | Cadastro sem vazar senha e emissão de token válido | OK em `PORT=18080` | 28/11/2026 | Carlos Levir |
| 5.4 | Fluxo `curl` `POST /api/partidas` (`201`), `GET /api/partidas/minhas` (`200`) e `GET /api/ranking?limite=10&dificuldade=NORMAL` (`200`) | Partida gravada e retornada no histórico e no ranking global | OK em `PORT=18080` | 28/11/2026 | Carlos Levir |
| 5.5 | `./gradlew test` em `fases/fase-5-servidor-ranking/servidor` (23 testes) | Cobre auth, JWT, partidas, ranking e não vazamento de senha | OK (23 testes, 0 falhas) | 28–29/11/2026 | Carlos Levir (local) e CI (`46305808114`) |
| 5.6 | `./gradlew test` em `fases/fase-5-servidor-ranking/cliente` (206 testes) | Testes do cliente HTTP e domínio passam | OK no CI (`46305808114`); **Não testado localmente no Windows** (caminho com acento) | 29/11/2026 | CI GitHub Actions |

## Fase 6 — Android e controles por toque

| # | Verificação | Resultado esperado | Resultado | Data | Quem testou |
|---|---|---|---|---|---|
| 6.1 | `./gradlew test` em `fases/fase-6-android/cliente` (216 testes) | Testes (inclui `ControlesDeToqueTest` e `LayoutResponsivoTest`) passam | OK no CI (`46305808114`); **Não testado localmente no Windows** (caminho com acento) | 29/11/2026 | CI GitHub Actions |
| 6.2 | `./gradlew android:assembleDebug` no CI e download do artefato `apk-debug` | Gera `android-debug.apk` (~22,1 MB / 23.181.106 bytes) | OK (CI `46303292755` e `46305808114`; baixado fora do Git) | 29/11/2026 | Carlos Levir / CI |
| 6.3 | Instalação e execução do `android-debug.apk` em celular físico ou emulador Android | Jogo abre em paisagem com controles por toque e conexão ao servidor | **Não testado** (sem celular/emulador configurado na sessão) | — | — |

## Fase 7 — Evolução livre

| # | Verificação | Resultado esperado | Resultado | Data | Quem testou |
|---|---|---|---|---|---|
| 7.1 | `./gradlew test` em `fases/fase-7-evolucao-livre/cliente` (236 testes) | Testes de armas, chefão, clima, embarque e regressão passam | OK no CI (`46305808114`); **Não testado localmente no Windows** (caminho com acento) | 29/11/2026 | CI GitHub Actions |
| 7.2 | Execução gráfica manual da Fase 7 (abertura, oficina, armas, chefão, tecla `Y`) nesta máquina | Fluxo da demonstração validado ao vivo | Não testado nesta máquina pelo Carlos (validado no PR `#58` pelo Miguel) | — | — |

---

## Resumo do que ainda NÃO foi testado

1. **Instalação e execução do APK em celular físico ou emulador Android** (apenas a compilação e empacotamento do `android-debug.apk` no CI e o download do artefato foram verificados).
2. **`bootRun` local na porta padrão `8080`** (a porta `8080` estava ocupada nesta máquina; todo o fluxo `curl` foi verificado em `PORT=18080`).
3. **Testes locais multi-módulo Gradle 8.7 no Windows sob caminho com acento** (`3º Semestre/último_jogo`, onde o `TestWorker` falha com `ClassNotFoundException` — todas as fases de 2 a 7 passaram no Linux do CI na execução `46305808114`).
4. **Execução gráfica interativa (`lwjgl3:run`) das Fases 3 a 7 nesta sessão** (as verificações desta máquina focaram no console Fase 2, no servidor Fase 5, nos scripts `Verificar.java` e nas execuções completas do CI).
