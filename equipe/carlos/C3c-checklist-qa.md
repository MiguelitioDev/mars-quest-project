# C3c — Checklist de QA e diagramas (apoio)

**Objetivo:** documentos para o grupo testar cada fase e apresentar a arquitetura.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `docs/qa-e-diagramas`
- **Issues:** 14
- **Entradas:** L3 mergeado.
- **Saídas exatas:**
  - `docs/checklist-qa.md`: por fase, passos manuais com resultado esperado (incluir os 8 locais, os 10 imprevistos, melhorias, vitória e derrota) e campo "resultado / data / quem testou"
  - `docs/diagramas.md`: Mermaid de camadas, estados do jogador, etapas da missão, sequência cadastro → login → partida → ranking
  - `docs/dados-de-teste.md`: usuários e partidas fictícios
- **Só pode mexer em:** `docs/checklist-qa.md`, `docs/diagramas.md`, `docs/dados-de-teste.md`.
- **Verificação (rodar e colar a saída real):** conferir cada nome citado contra os contratos e listar divergências · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh carlos`
- **Parar e avisar se:** faltar a Fase 2.
- **Commits (mensagens exatas, nesta ordem):**
  1. `docs(qa): checklist de testes manuais por fase`
  2. `docs(arquitetura): diagramas de camadas, estados e sequência`
  3. `docs(demo): dados de teste fictícios`

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/carlos/C3c-checklist-qa.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Produza os três documentos da Ficha usando somente nomes e comportamentos que existem nos contratos, em docs/DESIGN_DO_JOGO.md e no código mergeado. Não invente funcionalidade. Dados de teste claramente fictícios.
```
