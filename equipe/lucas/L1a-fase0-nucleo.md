# L1a — Fase 0: núcleo do jogo em console

**Objetivo:** uma missão completa jogável em modo texto: locais, terreno, jogador, nave, 5 etapas, passageiros, aliens e ranking.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `feat/fase-00-nucleo`
- **Issues:** 03, 04, 05
- **Entradas:** repositório clonado (com `equipe/` guardado, ver `LEIA-ME-EQUIPE.md`); JDK 17 (`java -version`).
- **Saídas exatas:**
  - `fases/fase-0-console/src/br/unifor/resgateorbital/**` com `Main` em `br.unifor.resgateorbital.Main`; opções `--semente <n>`, `--local <Local>`, `--missao TRANSPORTE|RESGATE|EVACUACAO`, `--dificuldade <D>`, `--imprevistos sim|nao` (sem efeito até o L1b)
  - `fases/fase-0-console/exemplos/entrada-nucleo.txt` e `saida-nucleo.txt` (missão RESGATE na BASE_ARES, semente 42, NORMAL, do início ao resultado)
  - `fases/fase-0-console/README.md` (compilar, rodar, comandos, regras, fluxo)
- **Só pode mexer em:** `fases/fase-0-console/`.
- **Verificação (rodar e colar a saída real):** `javac -encoding UTF-8 -d out <todos os .java>` · rodar duas vezes com `entrada-nucleo.txt` e comparar com `saida-nucleo.txt` (idêntico) · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh lucas`
- **Parar e avisar se:** o JDK não for 17.
- **Commits (mensagens exatas, nesta ordem):**
  1. `docs(fase-0): descreve regras, comandos e fluxo da missão`
  2. `feat(dominio): adiciona locais com gravidade e terreno por semente`
  3. `feat(dominio): adiciona jogador, nave e estados`
  4. `feat(dominio): adiciona passageiros e condições`
  5. `feat(missao): adiciona etapas da missão e tipos de missão`
  6. `feat(dominio): adiciona voo, asteroides e pouso`
  7. `feat(dominio): adiciona aliens e ataque`
  8. `feat(console): adiciona loop, mapa textual e comandos`
  9. `feat(ranking): persiste Top 5 em ranking.json`

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/lucas/L1a-fase0-nucleo.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Crie o jogo "Resgate Orbital" em modo texto, Java 17, sem Gradle, em fases/fase-0-console/.

Regras: use os números das tabelas de docs/CONTRATO_DOMINIO.md (seção "Regras numéricas" e "Estados e etapas") e o fluxo de docs/DESIGN_DO_JOGO.md. Nesta sprint implemente SOMENTE o núcleo: os 8 locais com seus parâmetros e terreno por semente; jogador e nave; as 5 etapas da missão; os 3 tipos de missão; passageiros (Professor, Engenheiro, Astronauta, Cientista) que acompanham o jogador após o resgate; voo com combustível e asteroides no deslocamento; pouso com dano; aliens e ataque; pontuação; ranking Top 5 local. Oxigênio, energia, noite, ancoragem, imprevistos, geradores, rovers, créditos e melhorias ficam para o L1b: deixe o código organizado para recebê-los.

Simulação: posições contínuas em metros, passo fixo de 0,05 s; o mapa textual é só uma projeção arredondada. Cada comando avança passos fixos (mover = 10 passos; pular = até pousar; em voo, cada comando = 1 s).
Comandos: w a s d mover (em voo: w sobe, s desce, a/d giram) · r liga/desliga corrida · j pular · e entrar/sair da nave · f decolar/pousar · i <0..1> impulso · c resgatar · x atacar · g interagir · k ancorar · q abortar.
Mesmo nesta fase, separe regras de entrada/saída; o domínio não lê teclado, não imprime e não usa relógio; Random é injetado. Gere os arquivos de exemplo rodando o programa e confira que a saída se repete.
```
