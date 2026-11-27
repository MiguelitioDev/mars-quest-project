# L2 — Fase 1: refatoração arquitetural (issues 05, 06, 07)

**Objetivo:** mesmo comportamento da Fase 0, com camadas separadas e padrões aplicados com motivo. Pasta: `fases/fase-1-refatoracao/` (cópia da fase 0, sem `out/` nem `ranking.json`). Branch: `feat/fase-01-camadas`.

## Estrutura-alvo
```
domain/          regras puras (Planeta, Jogador, Nave, Passageiro..., Alien, Missao, Dificuldade, Vetor3 próprio)
application/     SessaoDeJogo, Acao (Command), EventoJogo (Observer), portas RankingRepository e RelogioPort
infrastructure/  RankingLocalJson
console/         entrada (parser de comandos) e apresentação (renderizador do mapa)
```

## Padrões esperados (com motivo registrado em `docs/decisoes.md`)
Strategy (`MovimentoDoAlien`, `ModoDeLocomocao`) · State (estado do jogador) · Command (`Acao`) · Observer (`EventoJogo`) · Factory (`PassageiroFactory`, `AlienFactory`, `PlanetaFactory`) · Port & Adapter (ranking). GRASP: Information Expert (gravidade em `Planeta`), Controller (`SessaoDeJogo`), Creator, Low Coupling, Polymorphism.

## Prompt
```text
Tarefa (Fase 1, Sprint L2): criar fases/fase-1-refatoracao/ a partir de fases/fase-0-console/ (copiar sem out/ e sem ranking.json; NÃO alterar a fase 0) e refatorar sem mudar o comportamento observável.

Faça:
1. Separar em domain, application, infrastructure e console (entrada e apresentação), conforme a estrutura em equipe/lucas/L2-fase1-refatoracao.md. O domain não faz E/S nem lê relógio; o tempo vira parâmetro; Random é injetado.
2. Introduzir Command (Acao), Observer (EventoJogo), Strategy (MovimentoDoAlien, ModoDeLocomocao), State (estado do jogador), Factory e Port & Adapter do ranking. Use cada padrão só onde resolve um problema real.
3. Criar um Vetor3 próprio no domínio (sem libGDX), pensando no 3D futuro: posição (x, y, z) e velocidade, com y como altura.
4. Garantir que uma partida com a mesma semente produza resultado idêntico ao da Fase 0 (script de comparação ou teste manual documentado).
5. Escrever docs/decisoes.md: para cada padrão/princípio, onde aparece, qual problema resolveu e o que ficou pior; incluir um diagrama (Mermaid) antes/depois.
6. README da fase com o comando para compilar e rodar.
Commits pequenos (um por padrão ou por camada). No fim, rode a comparação com a Fase 0 e me diga honestamente o que não conseguiu comparar.
```

## Commits (usar estas mensagens exatas, nesta ordem)
1. `chore(fase-1): copia fase 0 como ponto de partida`
2. `refactor(dominio): isola regras sem E/S e sem relógio`
3. `refactor(aplicacao): introduz SessaoDeJogo, Acao e EventoJogo`
4. `refactor(dominio): aplica Strategy ao movimento do alien`
5. `refactor(dominio): aplica State aos estados do jogador`
6. `refactor(dominio): adiciona factories de passageiro, alien e planeta`
7. `refactor(infra): ranking atrás da porta RankingRepository`
8. `docs(fase-1): registra decisões e diagrama antes/depois`

## Critérios de aceite
- [ ] Mesma semente = mesma partida da Fase 0 (ou diferença documentada).
- [ ] Nenhuma E/S no domínio; `com.badlogic` não aparece.
- [ ] `docs/decisoes.md` com cada padrão justificado e diagrama.
- [ ] Fase 0 intacta.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Entradas:** L1 mergeado (`fases/fase-0-console/` com `exemplos/saida-semente42.txt`); `docs/CONTRATO_DOMINIO.md`.
- **Saídas exatas:**
  - `fases/fase-1-refatoracao/src/main/java/br/unifor/resgateorbital/{domain,application,infrastructure,console}/**` implementando **com os nomes e assinaturas exatos** de `docs/CONTRATO_DOMINIO.md` (`Vetor3`, `TipoPlaneta`, `Dificuldade`, `EstadoJogador`, `TipoPassageiro`, `Terreno`, `TerrenoPorSemente`, `Acao`, `EventoJogo`, `StatusPartida`, `*Visao`, `VisaoDaPartida`, `SessaoDeJogo`, `RankingRepository`, `EntradaRanking`); `infrastructure/RankingLocalJson`; `console/` com parser de comandos e renderizador do mapa; `Main` igual ao da Fase 0
  - `fases/fase-1-refatoracao/exemplos/` copiado da Fase 0 (mesmos arquivos)
  - `docs/decisoes.md` (cada padrão: onde, problema resolvido, o que ficou pior; diagrama Mermaid antes/depois)
  - `fases/fase-1-refatoracao/README.md`
- **Equivalência:** a mesma partida da Fase 0 (`--semente 42 --planeta MARTE --dificuldade NORMAL` com `exemplos/entrada-semente42.txt`) deve gerar saída **byte a byte igual** a `exemplos/saida-semente42.txt`. Se uma diferença for inevitável, documente linha a linha em `docs/decisoes.md` (não esconder).
- **Verificação (colar saída):** `javac -encoding UTF-8 -d out <todos os .java>` · rodar a partida e `diff` com a saída esperada · `bash tools/verificar.sh`.
- **Só pode mexer em:** `fases/fase-1-refatoracao/` e `docs/decisoes.md`.
- **Parar e avisar se:** a Fase 0 não tiver o arquivo de saída esperada.
- **Branch:** `feat/fase-01-camadas`
