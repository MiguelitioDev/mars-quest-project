# L1b — Fase 0: recursos, imprevistos e campanha

**Objetivo:** completar a primeira versão do jogo em console: gerenciamento de recursos, 10 imprevistos, geradores, rovers, créditos, melhorias e vitória/derrota.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `feat/fase-00-sistemas`
- **Issues:** 06, 07, 08
- **Entradas:** L1a mergeado.
- **Saídas exatas:**
  - em `fases/fase-0-console/src/**`: oxigênio, energia, casco, dia/noite, ancoragem, O₂ dos passageiros; os 10 imprevistos; geradores de CO₂ e rovers; ofertas de missão do Professor; créditos, melhorias e campanha com salvamento em `progresso.json`
  - `exemplos/entrada-nucleo.txt` e `saida-nucleo.txt` atualizados (rodar com `--imprevistos nao`) e novos `exemplos/entrada-campanha.txt` e `saida-campanha.txt` (menu, escolha de missão, compra de melhoria, uma missão com imprevistos)
  - `fases/fase-0-console/README.md` atualizado
- **Só pode mexer em:** `fases/fase-0-console/`.
- **Verificação (rodar e colar a saída real):** compilar · rodar os dois roteiros duas vezes cada e comparar com as saídas esperadas · uma partida mostrando derrota (casco 0) e uma mostrando vitória · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh lucas`
- **Parar e avisar se:** o L1a não estiver mergeado, ou alguma regra do contrato for contraditória (abra issue).
- **Commits (mensagens exatas, nesta ordem):**
  1. `feat(dominio): adiciona oxigênio do jogador e dos passageiros`
  2. `feat(dominio): adiciona energia, dia e noite e frio`
  3. `feat(dominio): adiciona casco, ancoragem e peso por gravidade`
  4. `feat(dominio): adiciona os dez imprevistos por etapa`
  5. `feat(dominio): adiciona geradores de combustível e rovers`
  6. `feat(campanha): adiciona ofertas, créditos e melhorias`
  7. `feat(campanha): adiciona vitória, derrota e salvamento do progresso`
  8. `feat(console): adiciona menu de campanha`
  9. `docs(fase-0): atualiza regras e roteiros de exemplo`
- **Depois do merge:** avisar o grupo: as regras do jogo estão completas.

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/lucas/L1b-fase0-sistemas.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Complete o jogo de fases/fase-0-console/ com os sistemas da primeira versão, exatamente como em docs/DESIGN_DO_JOGO.md (§5 a §8) e docs/CONTRATO_DOMINIO.md (Regras numéricas). Não altere os números; se algo for impossível ou contraditório, pare e avise.

Implemente: oxigênio do jogador; oxigênio dos passageiros (ilimitado em regiões de Marte, limitado nas luas e na estação); energia com ciclo dia/noite e frio; casco, reparo na base e na estação; ancoragem obrigatória em luas e estação; custo de decolagem pelo peso e gravidade; os 10 imprevistos com etapa, local, chance por dificuldade e efeito; 3 geradores e 1 rover (revela o mapa e dá créditos); ofertas de missão (determinísticas pelo progresso), créditos, 4 melhorias em 2 níveis, condições de sucesso e fracasso, vitória (8 locais) e derrota (3 fracassos). Salve o progresso em progresso.json (formato manual, sem bibliotecas) e trate arquivo ausente ou corrompido.
No console, o Professor oferece as missões no menu, com falas curtas em português.
Regrave os roteiros de exemplo e diga o que mudou em relação ao L1a.
```
