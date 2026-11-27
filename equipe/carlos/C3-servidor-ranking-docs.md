# C3 — Servidor: partidas, ranking e documentação

**Objetivo:** completar e documentar a API.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `feat/fase-05-servidor-ranking`
- **Issues:** 29, 30, 31
- **Entradas:** C2 mergeado.
- **Saídas exatas:**
  - `Partida`, `PartidaRepository`, `PartidaController`, `PartidaService`, `RankingController`, `RankingService`, `PartidaRequest`, `PartidaResponse`, `PartidaResumo`, `EntradaDoRanking`, enums `Dificuldade`, `Local`, `TipoMissao` (mesmos valores do contrato, **cópia própria do servidor**)
  - testes `PartidaControllerTest`, `RankingControllerTest`, `RespostaNaoVazaSenhaTest`
  - `fases/fase-5-servidor-ranking/docs/API.md` (curl fictício, variáveis, limitação: não valida a pontuação)
- **Só pode mexer em:** `fases/fase-5-servidor-ranking/` exceto `cliente/`.
- **Verificação (rodar e colar a saída real):** `./gradlew test` · `curl`: registro → login → `POST /api/partidas` (com `local` e `tipoMissao`) → `GET /api/ranking` · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh carlos`
- **Parar e avisar se:** o contrato precisar mudar.
- **Commits (mensagens exatas, nesta ordem):**
  1. `feat(servidor): adiciona entidade partida e repositório`
  2. `feat(servidor): registro de partida autenticado`
  3. `feat(servidor): histórico do jogador`
  4. `feat(servidor): ranking global com filtros`
  5. `test(servidor): cobre partidas e ranking`
  6. `docs(servidor): documenta API, variáveis e limitações`
- **Depois do merge:** avisar o Miguel (destrava o M5).

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/carlos/C3-servidor-ranking-docs.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Implemente partidas e ranking conforme docs/CONTRATO_API.md (valide enums dificuldade, local e tipoMissao; pontuação e passageiros >= 0; duração > 0; ranking limitado a 50, ordenado por pontuação com desempate por data).
```
