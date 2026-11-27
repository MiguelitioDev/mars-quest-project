# C3 — Servidor: partidas, ranking, testes e documentação (issues 22, 23, 25)

**Objetivo:** completar a API e documentá-la. Mesma pasta do C2. Branch: `feat/fase-05-servidor-ranking`. **Quando mergear, avise o Miguel (M5 depende disto).**

## Prompt
```text
Tarefa (Fase 5, Sprint C3): no servidor de fases/fase-5-servidor-ranking/servidor/, implementar partidas e ranking conforme docs/CONTRATO_API.md.

Faça:
1. Entidade Partida (usuário, dificuldade, planeta, pontuação, passageiros resgatados, duração, data/hora em UTC) + repositório JPA.
2. POST /api/partidas (autenticado, valida: pontuação >= 0, passageiros >= 0, duração > 0, enums válidos), GET /api/partidas/minhas, GET /api/ranking?limite&dificuldade (público; limite máx. 50; ordenar por pontuação desc, desempate por data).
3. DTOs para tudo; nunca expor entidade. Erros no formato do contrato.
4. Testes: envio de partida (ok, sem token, dados inválidos), histórico só do próprio usuário, ranking ordenado/limitado/filtrado, desempate. Incluir um teste que garante que a resposta do ranking não contém senha nem hash.
5. docs/API.md em fases/fase-5-servidor-ranking/: endpoints com exemplos curl (com dados de teste fictícios), variáveis de ambiente (MISSAOMARTE_JWT_SEGREDO, MISSAOMARTE_DADOS, porta), como rodar e testar, e a LIMITAÇÃO: o servidor não executa a lógica do jogo e não verifica se a pontuação é legítima.
6. README da fase com os comandos.
Rode ./gradlew test e mostre o resultado real. Commits pequenos.
```

## Commits (usar estas mensagens exatas, nesta ordem)
1. `feat(servidor): adiciona entidade Partida e repositório`
2. `feat(servidor): endpoint de registro de partida autenticado`
3. `feat(servidor): endpoint de histórico do jogador`
4. `feat(servidor): endpoint de ranking global com filtros`
5. `test(servidor): cobre partidas e ranking`
6. `docs(servidor): documenta API, variáveis de ambiente e limitações`

## Critérios de aceite
- [ ] Contrato respeitado ponto a ponto (o Miguel integra sem adivinhar).
- [ ] Ranking público, partidas autenticadas, histórico só do dono.
- [ ] `docs/API.md` com exemplos e limitação documentada.
- [ ] `./gradlew test` passa.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Entradas:** C2 mergeado; `docs/CONTRATO_API.md`.
- **Saídas exatas:** no servidor da Fase 5: `Partida`, `PartidaRepository`, `PartidaController`, `PartidaService`, `RankingController`, `RankingService`, `PartidaRequest`, `PartidaResponse`, `PartidaResumo`, `EntradaDoRanking`; testes `PartidaControllerTest`, `RankingControllerTest`, `RespostaNaoVazaSenhaTest`; `fases/fase-5-servidor-ranking/docs/API.md` (endpoints com `curl` fictício, variáveis, limitação do servidor não validar pontuação); `fases/fase-5-servidor-ranking/README.md`.
- **Verificação (colar saída):** `./gradlew test` · fluxo `curl` registro → login → `POST /api/partidas` → `GET /api/ranking` · `bash tools/verificar.sh`.
- **Só pode mexer em:** `fases/fase-5-servidor-ranking/servidor/`, `fases/fase-5-servidor-ranking/docs/`, `fases/fase-5-servidor-ranking/README.md`.
- **Parar e avisar se:** o contrato precisar mudar.
- **Branch:** `feat/fase-05-servidor-ranking`
- **Depois do merge:** avisar Miguel (destrava o M5).
