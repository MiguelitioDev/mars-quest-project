# L4 — Fase 7: regras e testes da melhoria

**Objetivo:** melhoria própria da equipe (sugestão: **chefão alienígena em Olympus Mons**), só regras e testes.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `feat/fase-07-regras`
- **Issues:** 36, 38
- **Entradas:** M6 e C4 mergeados (a Fase 7 é cópia da Fase 6).
- **Saídas exatas:**
  - `fases/fase-7-evolucao-livre/{cliente,servidor}/` copiados da Fase 6 (sem build/, .gradle/, local.properties, arquivos salvos); servidor sem alteração
  - regras novas em `cliente/core/src/main/java/.../{domain,application}/`; tipos novos descritos em `docs/CONTRATO_DOMINIO.md` §Extensões da Fase 7
  - testes `MelhoriaRegrasTest`, `MelhoriaIntegracaoSessaoTest`, `CompatibilidadeComFase6Test`
  - `docs/melhoria.md` · `fases/fase-7-evolucao-livre/README.md`
- **Só pode mexer em:** `fases/fase-7-evolucao-livre/` (domain, application, testes), `docs/melhoria.md`, `docs/CONTRATO_DOMINIO.md`.
- **Verificação (rodar e colar a saída real):** `cd cliente && ./gradlew test` · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh lucas`
- **Parar e avisar se:** a Fase 6 não estiver mergeada.
- **Commits (mensagens exatas, nesta ordem):**
  1. `chore(fase-7): copia fase 6 como ponto de partida`
  2. `feat(dominio): adiciona regras do chefão alienígena`
  3. `feat(aplicacao): emite eventos da melhoria`
  4. `test(dominio): cobre regra nova e bordas`
  5. `test(aplicacao): cobre integração com a sessão`
  6. `test(compatibilidade): mesma semente preserva comportamento anterior`
  7. `docs(fase-7): documenta melhoria e limitações`
- **Depois do merge:** avisar o Miguel (destrava o M7).

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/lucas/L4-fase7-regras-testes.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Implemente apenas as REGRAS da melhoria (combine com o grupo; padrão: chefão alienígena em Olympus Mons, com várias vidas, fases de ataque e aviso antes do golpe). Use os pontos de extensão existentes; mesma semente deve gerar o mesmo resultado nos cenários antigos. Registre tipos novos no contrato no mesmo PR. Se escolherem outra melhoria, ajuste os nomes das mensagens de commit apenas no trecho que cita o chefão.
```
