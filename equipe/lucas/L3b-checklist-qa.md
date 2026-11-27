# L3b — Checklist de QA e diagramas de arquitetura (apoio; evita ficar ocioso enquanto o Miguel faz o 3D)

**Objetivo:** documentos que o grupo usa para verificar cada fase e apresentar a arquitetura. Fora das pastas de fase. Pode começar depois do L3. Issue: nova (`[Apoio] Checklist de QA e diagramas`).

## FICHA DE ENTREGA
- **Entradas:** L3 mergeado; `docs/CONTRATO_DOMINIO.md`, `docs/CONTRATO_API.md`, `docs/decisoes.md`.
- **Saídas exatas:**
  - `docs/checklist-qa.md`: por fase (0 a 7), lista de passos manuais com resultado esperado (ex.: "Fase 4, Lua: pulo mais alto que em Marte"), comandos exatos e campo "Resultado / data / quem testou"
  - `docs/diagramas.md`: Mermaid de camadas, de estados do jogador (a partir do contrato), de sequência do fluxo cadastro → login → partida → ranking, e de dependência entre sprints
  - `docs/dados-de-teste.md`: usuários e partidas **fictícios** para a demo (nenhuma credencial real)
- **Verificação (colar saída):** conferir cada nome de classe/rota citado contra o contrato (listar divergências, se houver) · `bash tools/verificar.sh`.
- **Só pode mexer em:** `docs/{checklist-qa,diagramas,dados-de-teste}.md`.
- **Branch:** `docs/qa-e-diagramas`
- **Commits (mensagens exatas, nesta ordem):**
  1. `docs(qa): checklist de testes manuais por fase`
  2. `docs(arquitetura): diagramas de camadas, estados e sequência`
  3. `docs(demo): dados de teste fictícios`

## Prompt
```text
Tarefa (sprint L3b): seguindo a Ficha de equipe/lucas/L3b-checklist-qa.md, produzir docs/checklist-qa.md, docs/diagramas.md e docs/dados-de-teste.md usando SOMENTE nomes que existem em docs/CONTRATO_DOMINIO.md e docs/CONTRATO_API.md e no código mergeado. Não invente funcionalidades. Os dados de teste devem ser claramente fictícios. Faça os 3 commits da Ficha.
```
