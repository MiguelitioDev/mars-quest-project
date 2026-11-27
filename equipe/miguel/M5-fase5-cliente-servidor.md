# M5 — Fase 5: cliente integrado ao servidor

**Objetivo:** cadastro, login, envio de partidas e ranking global sem travar o jogo; convidado preservado.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `feat/fase-05-cliente`
- **Issues:** 32
- **Entradas:** M4b e C3 mergeados; `docs/CONTRATO_API.md`.
- **Saídas exatas:**
  - `fases/fase-5-servidor-ranking/cliente/` copiado da Fase 4
  - `application/RankingGlobal` (porta assíncrona com `CompletableFuture`: `cadastrar`, `entrar`, `registrar`, `top`), `infrastructure/RankingGlobalHttp` (**`java.net.HttpURLConnection`**, funciona no Android; thread própria; timeouts curtos; JSON manual), `infrastructure/SessaoDeUsuario` (token só em memória)
  - em `core/src/main/java/br/unifor/resgateorbital/gdx/`: `TelaEntrada`, `TelaRankingGlobal`
  - testes `RankingGlobalHttpTest` (servidor falso `com.sun.net.httpserver`: sucesso, 400, 401, 409, timeout, fora do ar) · `cliente/README.md`
- **Só pode mexer em:** `fases/fase-5-servidor-ranking/cliente/`.
- **Verificação (rodar e colar a saída real):** `./gradlew test` · servidor e cliente juntos: cadastro → login → missão → ranking · repetir com o servidor desligado · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh miguel`
- **Parar e avisar se:** a API divergir do contrato.
- **Commits (mensagens exatas, nesta ordem):**
  1. `chore(fase-5): copia fase 4 como cliente`
  2. `feat(infra): cliente HTTP do ranking atrás de porta`
  3. `feat(gdx): chamadas assíncronas sem travar a interface`
  4. `feat(gdx): tela de cadastro, login e convidado`
  5. `feat(gdx): envio de partida e ranking global`
  6. `feat(gdx): aviso e ranking local quando o servidor cai`
  7. `test(infra): cliente HTTP com servidor falso`
  8. `docs(fase-5): como rodar cliente e servidor`

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/miguel/M5-fase5-cliente-servidor.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Integre o cliente à API de docs/CONTRATO_API.md. Esta é a única exceção em que você cria classes em application e infrastructure (as da Ficha). Rede sempre fora da thread de desenho; resultado volta com Gdx.app.postRunnable. Token só em memória; senha e token nunca em log. URL configurável (-Dresgate.servidor=... e pela tela).
```
