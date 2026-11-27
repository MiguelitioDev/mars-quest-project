# M5 — Fase 5: cliente integrado ao servidor (issue 24)

**Quando:** M4 mergeado **e** C3 (servidor completo) mergeado. Pasta: `fases/fase-5-servidor-ranking/cliente/` (cópia da Fase 4; o servidor do Carlos fica em `servidor/`). Branch: `feat/fase-05-cliente`. Contrato: `docs/CONTRATO_API.md`.

## Prompt
```text
Tarefa (Fase 5, Sprint M5): criar fases/fase-5-servidor-ranking/cliente/ a partir de fases/fase-4-interface-3d/ (NÃO alterar a fase 4) e integrar à API descrita em docs/CONTRATO_API.md (servidor do Carlos em ../servidor).

Faça:
1. Porta RankingRemoto no application e adaptador no infrastructure usando java.net.http.HttpClient (sem libGDX no infrastructure). Todas as chamadas em outra thread (ExecutorService); o resultado volta à tela via Gdx.app.postRunnable. A interface NUNCA trava esperando rede; timeouts curtos.
2. Tela de entrada: cadastro, login e "jogar como convidado". Modo convidado sempre disponível e preservado, com ranking local (Top 5) funcionando sem servidor.
3. Ao fim da partida, se logado, enviar a partida (POST /api/partidas); se o servidor estiver indisponível, mostrar aviso claro e manter o ranking local, sem travar nem perder a pontuação. Tela de ranking global (GET /api/ranking) com estado de carregando/erro.
4. Token SOMENTE em memória; nunca em arquivo, log ou print. Senha nunca é registrada. URL do servidor configurável (-Dresgate.servidor=http://localhost:8080) e pela tela.
5. Testes sem rede: adaptador remoto testado com um servidor falso/stub local (ex.: com.sun.net.httpserver em porta efêmera dentro do teste) ou com HttpClient injetado; casos: sucesso, 401, 409, 400 com campos, timeout, servidor fora do ar.
6. README da fase: rodar servidor e cliente em dois terminais, variáveis de ambiente, dados de teste fictícios.
Rode servidor + cliente de verdade e faça o fluxo cadastro → login → partida → ranking; relate o que verificou. Commits pequenos.
```

## Commits (usar estas mensagens exatas, nesta ordem)
1. `chore(fase-5): copia fase 4 como cliente`
2. `feat(infra): cliente HTTP do ranking atrás de porta`
3. `feat(gdx): chamadas assíncronas sem travar a interface`
4. `feat(gdx): tela de cadastro, login e convidado`
5. `feat(gdx): envio de partida e ranking global`
6. `feat(gdx): aviso e fallback quando o servidor está fora do ar`
7. `test(infra): cliente HTTP com servidor falso`
8. `docs(fase-5): como rodar cliente e servidor`

## Critérios de aceite
- [ ] Cadastro, login, partida e ranking funcionam de ponta a ponta.
- [ ] UI não bloqueia; servidor fora do ar tratado; modo convidado e ranking local preservados.
- [ ] Token só em memória; nenhum segredo em log; testes sem rede real.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Entradas:** M4 e **C3 mergeados**; `docs/CONTRATO_API.md`.
- **Saídas exatas:** `fases/fase-5-servidor-ranking/cliente/` (cópia da Fase 4 sem alterar domain/application/infrastructure de regra); em `application/`: porta `RankingGlobal` (métodos assíncronos com `CompletableFuture`: `registrar`, `entrar`, `cadastrar`, `top`); em `infrastructure/`: `RankingGlobalHttp` (`java.net.http`, thread própria, timeouts curtos, JSON manual sem bibliotecas novas) e `SessaoDeUsuario` (token só em memória); em `gdx/`: `TelaEntrada` (cadastro/login/convidado), `TelaRankingGlobal`; testes `RankingGlobalHttpTest` (servidor falso com `com.sun.net.httpserver` em porta efêmera: sucesso, 401, 409, 400, timeout, fora do ar); `fases/fase-5-servidor-ranking/cliente/README.md` (cliente: requisitos, comandos, como rodar junto com o servidor).
- **Verificação (colar saída):** `./gradlew test` · servidor e cliente rodando juntos com o fluxo cadastro → login → partida → ranking (descrever) · jogar com o servidor desligado e mostrar o aviso e o ranking local · `bash tools/verificar.sh`.
- **Só pode mexer em:** `fases/fase-5-servidor-ranking/cliente/`.
- **Parar e avisar se:** a API real divergir do contrato.
- **Branch:** `feat/fase-05-cliente`
