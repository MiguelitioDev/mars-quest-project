# L4 — Fase 7: regras e testes da melhoria (issues 31 parte regras, 32)

**Quando começar:** depois do jogo 3D jogável (M4 mergeado). Pasta: `fases/fase-7-evolucao-livre/` (cópia da Fase 6). Branch: `feat/fase-07-regras`.

**Melhoria sugerida (combinar com o grupo, uma só e bem feita):** *Chefão alienígena* (várias vidas, padrão de ataque em fases) **ou** *segundo planeta com gravidade diferente e inimigos novos*. A escolha cabe ao grupo; o Miguel faz a parte visual (M7).

## Prompt
```text
Tarefa (Fase 7, Sprint L4): em fases/fase-7-evolucao-livre/ (cópia da fase 6, sem build/.gradle/local.properties/ranking.json; NÃO alterar fases anteriores), implementar apenas as REGRAS da melhoria escolhida: [chefão alienígena | segundo planeta].

Faça:
1. Usar os pontos de extensão existentes (MovimentoDoAlien, Acao, EventoJogo, PlanetaFactory); só criar mecanismo novo se não houver alternativa.
2. Regras no domain/application, sem com.badlogic; tempo como parâmetro; Random injetado.
3. Novos eventos para a apresentação reagir (ex.: ChefaoAtacou, ChefaoDerrotado).
4. Testes JUnit 5: regra nova (normal, bordas, o que não deve acontecer), integração com a sessão (eventos, pontuação), e COMPATIBILIDADE: a mesma semente nos modos/cenários antigos gera o mesmo resultado de antes.
5. docs/melhoria.md: o que mudou, o que poderia ter quebrado, o que ficou sem verificação.
Rode ./gradlew test e mostre o resultado real. Commits pequenos.
```

## Commits (usar estas mensagens exatas, nesta ordem)
1. `chore(fase-7): copia fase 6 como ponto de partida`
2. `feat(dominio): adiciona regras da melhoria [nome]`
3. `feat(aplicacao): emite eventos da melhoria`
4. `test(dominio): cobre regra nova e bordas`
5. `test(aplicacao): cobre integração com a sessão`
6. `test(compatibilidade): mesma semente preserva comportamento antigo`
7. `docs(fase-7): documenta melhoria e limitações`

## Critérios de aceite
- [ ] Regra testada (normal, borda, negativo) e comportamento antigo preservado por teste.
- [ ] Sem `com.badlogic` nas camadas de regra.
- [ ] `docs/melhoria.md` honesto sobre o que não foi verificado.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Entradas:** **M6 mergeado** (`fases/fase-6-android/cliente`) e `fases/fase-6-android/servidor` (Carlos, C4) mergeado; `docs/CONTRATO_DOMINIO.md`. (A Fase 7 é cópia da Fase 6; por isso o L4 vem depois do M6, não do M4.)
- **Saídas exatas:**
  - `fases/fase-7-evolucao-livre/{cliente,servidor}/` copiados **integralmente** da Fase 6 (sem `build/`, `.gradle/`, `local.properties`, `ranking.json`); o `servidor` não é alterado
  - em `cliente/core/src/main/java/.../{domain,application}/`: só as regras da melhoria escolhida; **novos tipos de evento e visão são adicionados ao contrato** em `docs/CONTRATO_DOMINIO.md` no mesmo PR (seção "Extensões da Fase 7")
  - testes em `cliente/core/src/test/java/...`: `MelhoriaRegrasTest`, `MelhoriaIntegracaoSessaoTest`, `CompatibilidadeComFase6Test`
  - `docs/melhoria.md` · `fases/fase-7-evolucao-livre/README.md`
- **Verificação (colar saída):** `cd cliente && ./gradlew test` · `bash tools/verificar.sh`.
- **Só pode mexer em:** `fases/fase-7-evolucao-livre/` (domain/application/testes) e `docs/melhoria.md`, `docs/CONTRATO_DOMINIO.md`.
- **Parar e avisar se:** a Fase 6 não estiver mergeada.
- **Branch:** `feat/fase-07-regras`
- **Depois do merge:** avisar Miguel (destrava o M7).
