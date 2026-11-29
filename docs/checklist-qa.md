# Checklist de QA — Resgate Orbital

Lista de verificação manual por fase para validação antes da entrega final. Preencha `Resultado`, `Data` e `Quem testou`
apenas para os itens efetivamente executados.

## Fase 0 e Fase 1 — Console e refatoração em camadas

| # | Verificação | Resultado esperado | Resultado | Data | Quem testou |
|---|---|---|---|---|---|
| 0.1 | Executar roteiro de núcleo (semente 42, `BASE_ARES`, `RESGATE`, `NORMAL`, sem imprevistos) | Percorre `DECOLAGEM → DESLOCAMENTO → ATERRISSAGEM → EMBARQUE → RETORNO` e coincide com `exemplos/saida-nucleo.txt` | | | |
| 0.2 | Executar roteiro de campanha (semente 73, `DIFICIL`, com imprevistos) | Testa créditos, melhorias, vitória/derrota e coincide com `exemplos/saida-campanha.txt` | | | |
| 0.3 | Conferir os 8 locais (`BASE_ARES`, `OLYMPUS_MONS`, `VALLES_MARINERIS`, `POLO_SUL`, `PLANICIE_HELLAS`, `FOBOS`, `DEIMOS`, `ESTACAO_ORBITAL`) | Gravidade, atrito, arrasto, ancoragem em luas/estação e oxigênio limitado nos passageiros funcionam conforme contrato | | | |
| 0.4 | Conferir os 10 imprevistos (`FALHA_NO_MOTOR` a `FRIO_EXTREMO`) | Cada imprevisto aplica o efeito esperado e encerra após duração ou ação de conserto | | | |
| 0.5 | Comprar melhorias (`TANQUE`, `CASCO`, `TREM_DE_POUSO`, `AQUECEDOR`) | Desconta 150 (nível 1) e 300 (nível 2) créditos; recusa sem crédito ou no nível máximo | | | |
| 0.6 | Condições de vitória (8 locais concluídos) e derrota (3 missões fracassadas) | `Campanha.status()` muda para `VITORIA` ou `DERROTA` respectivamente | | | |

## Fase 2 — Gradle e testes unitários

| # | Verificação | Resultado esperado | Resultado | Data | Quem testou |
|---|---|---|---|---|---|
| 2.1 | `./gradlew test` em `fases/fase-2-gradle` | Todos os testes (87) passam sem depender de janela ou rede | | | |
| 2.2 | `java tools/Verificar.java` na raiz | `OK: verificações estáticas passaram.` (sem `com.badlogic` em `domain`/`application`) | | | |

## Fase 3 e Fase 4 — libGDX e interface 3D

| # | Verificação | Resultado esperado | Resultado | Data | Quem testou |
|---|---|---|---|---|---|
| 3.1 | `./gradlew lwjgl3:run` em `fases/fase-3-libgdx` | Abre menu, entra na nave (`Enter`), anda com `WASD`, abre tutorial (`T`) e fecha sem erro | | | |
| 4.1 | `./gradlew lwjgl3:run` em `fases/fase-4-interface-3d` | Pilota a nave, pousa (`E`), desce a pé (`G`), chama carro (`V`), conclui missão e grava ranking local | | | |
| 4.2 | Alternar noite (`N`) e tempestade (`T`) e pausar (`Esc`) | Visual, iluminação e pausa respondem corretamente e recursos são liberados ao sair (`dispose`) | | | |

## Fase 5 — Servidor Spring Boot e cliente integrado

| # | Verificação | Resultado esperado | Resultado | Data | Quem testou |
|---|---|---|---|---|---|
| 5.1 | Subir servidor **sem** `MISSAOMARTE_JWT_SEGREDO` | Falha clara no startup recusando iniciar sem segredo | | | |
| 5.2 | Subir servidor **com** `MISSAOMARTE_JWT_SEGREDO` e chamar `GET /api/saude` | Retorna `200 {"status":"ok"}` | | | |
| 5.3 | Cadastro (`POST /api/auth/registro`) e login (`POST /api/auth/login`) | Retorna `201` (sem senha/hash) e `200` com token JWT; duplicado retorna `409 CONFLITO`; senha < 8 retorna `400 VALIDACAO` | | | |
| 5.4 | `POST /api/partidas`, `GET /api/partidas/minhas` e `GET /api/ranking` | Protegidas exigem `Bearer` (`401` sem token); ranking público ordena por pontuação desc e desempata por data | | | |
| 5.5 | Cliente 3D com servidor ligado e desligado | Online envia partida e exibe ranking global; offline exibe aviso sem travar a UI e mantém ranking local | | | |

## Fase 6 — Android e controles por toque

| # | Verificação | Resultado esperado | Resultado | Data | Quem testou |
|---|---|---|---|---|---|
| 6.1 | `./gradlew test` em `fases/fase-6-android/cliente` | Testes (incluindo `ControlesDeToqueTest` e `LayoutResponsivoTest`) passam | | | |
| 6.2 | Build do APK de depuração (`./gradlew android:assembleDebug` no CI) | Gera artefato `apk-debug` no GitHub Actions ou registra evidência real da limitação em `docs/android.md` | | | |

## Fase 7 — Evolução livre

| # | Verificação | Resultado esperado | Resultado | Data | Quem testou |
|---|---|---|---|---|---|
| 7.1 | Nova campanha com abertura e oficina na pista | Abertura narrada aparece e oficina funciona nos terminais da pista e bancada da nave | | | |
| 7.2 | Armas (`1`, `2`, `3` e tiro) e chefão no Modo apresentação → capítulo 4 | Três armas funcionam contra aliens e chefão em Olympus Mons entra em fúria na metade da vida | | | |
| 7.3 | Tecla `Y` (clima) e `./gradlew test` em `fases/fase-7-evolucao-livre/cliente` | Alterna os 4 climas ao vivo e toda a suíte de testes passa | | | |
