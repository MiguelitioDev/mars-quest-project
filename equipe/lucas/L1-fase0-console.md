# L1 — Fase 0: jogo em console (issues 03 e 04)

**Objetivo:** ter o jogo funcionando em modo texto, com todas as regras que o 3D vai usar depois. Pasta: `fases/fase-0-console/`. Branch: `feat/fase-00-console`.

## Regras do jogo (valem para todas as fases)
- **Planeta:** nome, gravidade (LUA 1,6 · MARTE 3,7 · GIGANTE 14,0 m/s²), mapa em grade gerado por semente.
- **Jogador:** estados `A_PE`, `NA_NAVE`, `PILOTANDO`, `POUSADO`; vida; mochila com passageiros.
- **Nave:** combustível, posição; decolar gasta `gravidade × fator`; sem combustível não decola.
- **Passageiros (herança):** `Professor` (100 pts, objetivo principal), `Engenheiro` (50), `Astronauta` (30).
- **Alien:** dano por contato; movimento por estratégia (patrulha, perseguição).
- **Missão:** resgatar o Professor, voltar à nave e decolar. **Dificuldade:** FACIL, NORMAL, DIFICIL (muda número de aliens, combustível, vida).
- **Pontuação:** passageiros + bônus de combustível restante − tempo; **Ranking Top 5** em `ranking.json`.
- **Comandos:** `w a s d` mover · `j` pular (altura depende da gravidade) · `e` entrar/sair da nave · `c` resgatar · `f` decolar/pousar · `q` abortar.

## Prompt
```text
Tarefa (Fase 0, Sprint L1): criar em fases/fase-0-console/ o jogo "Resgate Orbital" em modo texto (terminal), em Java 17, SEM Gradle ainda (compilar com javac), com estas regras: [colar a seção "Regras do jogo" de equipe/lucas/L1-fase0-console.md].

Faça:
1. Classes de domínio simples e coesas (Planeta, Jogador, Nave, Passageiro e subclasses Professor/Engenheiro/Astronauta, Alien, Missao, Dificuldade, Ranking) em pacote br.unifor.resgateorbital.
2. Mapa textual com jogador, nave, passageiros, aliens e obstáculos; turno a turno.
3. Gravidade afetando altura do pulo e custo de combustível para decolar.
4. Ranking Top 5 persistido em ranking.json (formato simples, sem biblioteca externa).
5. Encerramento seguro quando a entrada do terminal acabar.
6. Um README.md em fases/fase-0-console/ com como compilar/rodar e o fluxo de uma partida.
Não crie testes nem Gradle (vêm na L3). Mantenha tudo em português nos textos e sem acentos nos identificadores. Antes de codar, resuma o plano em 5 linhas. No fim, compile, rode uma partida de teste (semente fixa) e me mostre a saída. Faça commits pequenos conforme a lista abaixo.
```

## Commits (usar estas mensagens exatas, nesta ordem)
1. `docs(fase-0): descreve regras e fluxo da partida` (também fecha a issue 03, mapeamento)
2. `feat(dominio): adiciona Planeta com gravidade e geração de mapa por semente`
3. `feat(dominio): adiciona Jogador, Nave e estados`
4. `feat(dominio): adiciona Passageiro, Professor, Engenheiro e Astronauta`
5. `feat(dominio): adiciona Alien com movimento de patrulha e perseguição`
6. `feat(missao): adiciona Missao, Dificuldade e pontuação`
7. `feat(console): adiciona loop de turnos e entrada de comandos`
8. `feat(ranking): persiste Top 5 em ranking.json`

## Critérios de aceite
- [ ] Roda por terminal com `javac` + `java`; semente fixa reproduz a mesma partida.
- [ ] Gravidade muda pulo e combustível; entrar/sair da nave e resgatar funcionam.
- [ ] Ranking Top 5 persiste; Ctrl+D não corrompe nada.
- [ ] README da fase explica como rodar e o fluxo da partida.
- [ ] Nada do código do projeto-base foi copiado.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Entradas:** repositório clonado com `equipe/`, `docs/CONTRATO_DOMINIO.md`; JDK 17 (`java -version`).
- **Números oficiais:** os da tabela de `docs/CONTRATO_DOMINIO.md` (prevalecem sobre o texto de regras acima). Comando extra `x` = atacar (golpe corpo a corpo).
- **Modelo de simulação:** posições **contínuas em metros** com `Terreno` por semente e gravidade do planeta; o mapa textual é só uma projeção arredondada; cada comando avança passos fixos de 0,05 s (mover = 10 passos, pular = até pousar). Nomes de classe livres em português nesta fase (os nomes do contrato valem a partir do L2), mas o código já deve separar regras de entrada/saída.
- **Saídas exatas:**
  - `fases/fase-0-console/src/br/unifor/resgateorbital/**` com `Main` em `br.unifor.resgateorbital.Main` (aceita `--semente <n>`, `--planeta LUA|MARTE|GIGANTE`, `--dificuldade FACIL|NORMAL|DIFICIL`)
  - `fases/fase-0-console/exemplos/entrada-semente42.txt` (roteiro de comandos de uma partida completa: sai da nave, resgata o Professor, volta, decola) e `fases/fase-0-console/exemplos/saida-semente42.txt` (saída esperada; serve de **referência de comportamento** para L2 e L3)
  - `fases/fase-0-console/README.md` (como compilar, rodar, fluxo da partida, regras)
- **Verificação (colar saída):** compilar com `javac -encoding UTF-8 -d out <todos os .java>` · `java -cp out br.unifor.resgateorbital.Main --semente 42 --planeta MARTE --dificuldade NORMAL < exemplos/entrada-semente42.txt` e confirmar que a saída é idêntica ao arquivo `saida-semente42.txt` (rodar duas vezes).
- **Só pode mexer em:** `fases/fase-0-console/`.
- **Parar e avisar se:** o JDK não for 17.
- **Branch:** `feat/fase-00-console`
