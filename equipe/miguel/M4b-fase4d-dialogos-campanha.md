# M4b — Fase 4 (d): diálogos, Professor, missões e melhorias

**Objetivo:** o Professor oferece missões com retrato pixelado e voz; melhorias e progresso funcionando na nave.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `feat/fase-04-dialogos`
- **Issues:** 25, 26
- **Entradas:** M4 mergeado.
- **Saídas exatas:**
  - em `core/src/main/java/br/unifor/resgateorbital/gdx/`: `CaixaDeDialogo` (retrato, nome, texto letra a letra, bip de voz por personagem, avançar/pular), `Falas` (textos por `chave`), `TelaMissoes` (ofertas de `Campanha`), `TelaMelhorias`, `TelaFimDeCampanha`; fluxo completo nave → missão → resultado → nave com progresso salvo
  - testes `CaixaDeDialogoTest` (tempo de digitação), `FalasTest` (toda chave emitida tem texto)
- **Só pode mexer em:** `fases/fase-4-interface-3d/` (`gdx/`, assets, testes `gdx`).
- **Verificação (rodar e colar a saída real):** `./gradlew test` · `./gradlew :lwjgl3:run --console=plain` (descrever o que apareceu; anexar print) jogando duas missões seguidas, comprando uma melhoria e reabrindo o jogo · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh miguel`
- **Parar e avisar se:** alguma chave de fala emitida pelo domínio não existir no contrato.
- **Commits (mensagens exatas, nesta ordem):**
  1. `feat(gdx): caixa de diálogo com retrato pixelado e voz`
  2. `feat(gdx): falas dos profissionais e do professor`
  3. `feat(gdx): tela de missões e mapa`
  4. `feat(gdx): tela de melhorias e créditos`
  5. `feat(gdx): fim de campanha e progresso salvo`
  6. `test(gdx): diálogo e falas`
- **Depois do merge:** a Fase 4 está completa; avisar o grupo.

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/miguel/M4b-fase4d-dialogos-campanha.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Implemente a caixa de diálogo no estilo de jogos retrô (texto aparecendo letra a letra com um bip curto e um tom diferente por personagem, usando os sons voz_*.wav; retrato pixelado ao lado). Use-a para o Professor oferecer missões (EventoJogo.Fala e chaveFala das ofertas) e para falar com os profissionais resgatados. Ligue Campanha e ProgressoLocalJson à nave. Textos originais nossos, com humor leve.
```
