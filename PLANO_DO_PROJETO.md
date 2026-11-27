# Plano do Projeto — Missão Marte: evolução estilo "No Man's Sky" (low-poly 3D)

Grupo04-2026-Memento · Miguel, Carlos, Lucas · Entrega no AVA até **03/12/2026 (quinta, 00:00)** · Apresentação ao vivo 30/11–03/12 (10 a 15 min)

> **Atualização 27/11:** as ideias da equipe estão em `docs/DESIGN_DO_JOGO.md` e substituem as seções 2, 3, 5 e 7 deste plano (nomes, planetas e ordem). Vale o que está em `equipe/` e `docs/`.

> Documento de planejamento. Nenhum código do jogo foi escrito. O que já foi preparado no PC está na seção 9.

---

## 1. Resumo do enunciado (o que o professor pede)

**Atividade:** "Projeto Integrador — Evolução do Missão Marte Unifor". Evoluir o jogo em etapas, sem reescrever do zero: console Java → Gradle → libGDX → jogo gráfico → servidor de ranking → Android → melhoria própria.

| Fase | O que é | Entrega mínima |
|---|---|---|
| 0 | Projeto inicial (console) | Rodar e documentar como o jogo funciona |
| 1 | Refatoração | Domínio / aplicação / entrada / apresentação separados, regras preservadas, SOLID e GRASP |
| 2 | Gradle | Wrapper, JUnit 5, build e testes reproduzíveis |
| 3 | libGDX | Ciclo de vida, telas, módulos `core` + `lwjgl3`; domínio testável sem janela |
| 4 | Interface gráfica | Entrada, estado visual, HUD, imagens e áudio liberados corretamente |
| 5 | Servidor | Spring Boot + REST + JPA/H2 + senha com hash + token + validação + ranking global; cliente não trava a UI; modo convidado e ranking local mantidos |
| 6 | Android | Módulo `android` reaproveitando o `core`, controles por toque, endereço do servidor configurável, APK debug (ou evidência da limitação) |
| 7 | Evolução livre | Uma melhoria própria, integrada à arquitetura e **testada** |

**Organização exigida:** repositório público do grupo, todos com escrita; GitHub Project (Kanban: Backlog / Em andamento / Em revisão / Concluído); issues com responsável, sprint/etapa e critérios de aceite; milestones; commits pequenos e descritivos; **o histórico precisa mostrar a contribuição de cada pessoa**; nenhum segredo no repo.

**Entregáveis no AVA:** link do repositório (código por fase, instruções de execução, comandos de build/teste, doc dos endpoints), link do GitHub Project, relatório técnico (PDF/MD, 2 a 4 páginas: arquitetura, padrões aplicados, testes, dificuldades, participação) e demo ao vivo.

**Nota (100 pts):** evolução funcional 20 · arquitetura/qualidade 20 · servidor e integração 15 · testes 15 · Android 10 · evolução livre 10 · gestão/documentação/apresentação 10.

**Penalidades que vamos evitar:** regra de negócio dentro de tela/controller; senha/token versionados ou em log; entidade JPA exposta direto na API (usar DTO); Kanban sem histórico real; contribuição não identificável; melhoria que quebra comportamento anterior sem teste; sistema que não roda pelo README.

**Regras técnicas:** Java 17, Gradle Wrapper, domínio sem dependência de libGDX, cliente e servidor independentes, não apagar fases anteriores (cada fase é pasta/projeto independente), commits frequentes, rodar testes antes de fechar entrega. **"Use o código existente apenas como referência; não copie o código."**

## 2. Nossa ideia de jogo

Nome provisório: **Missão Marte: Resgate Orbital** (trocar quando o grupo decidir).

Jogo de exploração e resgate em 3D low-poly. O jogador pousa num planeta, **sai da nave**, anda a pé, resgata o **professor** (e engenheiros/astronautas) enquanto desvia ou enfrenta **aliens**, **volta para a nave**, **decola e pilota** até outro planeta. Cada planeta tem **gravidade própria** (afeta pulo, queda e voo). Interface com HUD: combustível, vida, passageiros, bússola/objetivo.

Mapeamento para o domínio original (classes do projeto-base como referência de conceitos): `Passageiro` → `Astronauta`, `Engenheiro`, `Professor` · `Inimigo` → `Alien` · `Asteroide` → `Meteoro` · `Nave` · `Missao` · `Dificuldade` · `Ranking Top 5`.

### Decisão importante de escopo (Miguel decide)
- **Opção A — recomendada:** terreno low-poly gerado por semente (chunk plano com relevo) e **gravidade vertical por planeta** (Lua/Marte/Gigante). Entrega o "sentir" de No Man's Sky, com risco baixo.
- **Opção B — extra se sobrar tempo:** planeta esférico com gravidade radial. Visualmente mais fiel, mas mexe em câmera, controle e colisão; só depois de A funcionando.

Faltam **7 dias** até a entrega. Ver riscos na seção 8.

## 3. Arquitetura-alvo (SOLID + GRASP + padrões)

Camadas (nada de `com.badlogic` fora de `gdx`/`lwjgl3`/`android`; o relógio entra como parâmetro `delta`; `Random` injetado para testes com semente):

```
domain/          regras puras: Missao, Jogador(estado), Nave, Planeta(gravidade), Passageiro (Astronauta/Engenheiro/Professor), Alien, Dificuldade, Vetor3 próprio
application/     casos de uso: SessaoDeJogo, Acao (Command), EventoJogo (Observer), portas RankingRepository / RelogioPort
infrastructure/  adaptadores: RankingLocalJson, RankingRemotoHttp (cliente da API)
gdx/             telas, câmera 3D, ModelBatch, HUD, áudio, entrada  (traduz entrada em Acao e evento em som/efeito)
lwjgl3/ android/ lançadores de plataforma
servidor/        Spring Boot independente (controller → service → repository; DTOs; JWT; H2)
```

| Princípio / padrão | Onde aparece no jogo |
|---|---|
| **Strategy** | `MovimentoDoAlien` (patrulha, perseguição, fuga); `ModoDeLocomocao` (a pé, pilotando) |
| **State** | Estado do jogador: `A_PE` → `NA_NAVE` → `PILOTANDO` → `POUSADO` (sair/entrar na nave) |
| **Command** | `Acao` (mover, pular, entrar, sair, resgatar, atirar) vinda de teclado ou toque |
| **Observer** | `EventoJogo` (resgate, dano, pouso, game over) → som, HUD, efeitos |
| **Factory** | `PassageiroFactory`, `AlienFactory`, `PlanetaFactory` (por semente/dificuldade) |
| **Port & Adapter** | Ranking local vs. servidor atrás da mesma interface (modo convidado preservado) |
| **Information Expert / Low Coupling** (GRASP) | Regras de gravidade em `Planeta`; resgate em `Missao`; telas sem regra |
| **Controller / Creator / Polymorphism** (GRASP) | `SessaoDeJogo` como controller de caso de uso; factories como creators; Alien/Passageiro polimórficos |

Modelos 3D: o libGDX carrega **OBJ nativamente** (o Kenney já traz OBJ+MTL). GLB exigiria a biblioteca `gdx-gltf`. Começar com OBJ, sem dependência extra.

## 4. Divisão da equipe

| Pessoa | Papel | Fases | Foco |
|---|---|---|---|
| **Miguel** | **Jogo visual / 3D** | 3, 4, 6 (UI de toque), 7 (parte visual) | libGDX 3D, câmera, terreno, personagem e nave, HUD, entrar/sair da nave, efeitos, assets, controles de toque |
| **Lucas** | **Domínio e arquitetura** | 0, 1, 2, 7 (regras) | Regras do jogo (gravidade, resgate, aliens, estados), SOLID/GRASP, JUnit 5, Gradle, testes do cliente |
| **Carlos** | **Integrador: PR, Kanban e servidor** | 5, 6 (build/deploy), docs | Dono de todos os pull requests (abre, revisa, aprova, faz merge), GitHub Project, issues e milestones, servidor Spring Boot, README, relatório, preparar demo |

- Regra combinada com o professor: **uma pessoa concentra os pull requests** (Carlos). Cada um faz **commit com a própria identidade** (`git config user.name/email` de cada um) em branch própria; Carlos abre o PR, revisa e faz merge. Assim o histórico mostra quem fez cada coisa e o PR fica centralizado.
- Para a regra "revisado antes de concluir": Lucas e Miguel comentam/aprovam o PR do trabalho do outro quando possível (Carlos não pode aprovar PR aberto por ele mesmo). Se preferirem, Carlos só revisa e Lucas/Miguel abrem os próprios PRs. **Confirmem com o professor que a divisão está registrada nas issues** (cada issue com 1 responsável).
- Se a carga do Carlos pesar (PRs + servidor + docs), trocar: Lucas assume o servidor depois da Fase 2.

## 5. Ordem de execução e paralelismo

Sem datas por sprint (não funcionaram); só a ordem e o que roda em paralelo.

1. **Carlos (início):** criar repositório público, adicionar Lucas e Miguel, criar GitHub Project, milestones, labels e importar o backlog (`BACKLOG_ISSUES.md`; o repositório-base tem um importador em `tools/github-issues-importer`). `.gitignore`, templates, branch `main` protegida.
2. **Em paralelo:**
   - Lucas: Fases 0 → 1 → 2 (domínio, refatoração, Gradle + JUnit).
   - Carlos: esqueleto do servidor (Fase 5) só com o contrato de DTOs, independente do cliente.
   - Miguel: protótipo visual 3D isolado (carregar OBJ, câmera, terreno, silhueta de nave e astronauta) em branch de estudo, **sem tocar nas fases**, para ganhar tempo.
3. **Fase 3 e 4 (Miguel + Lucas):** libGDX ligado ao domínio do Lucas; jogo 3D jogável (andar, pular, gravidade, entrar/sair da nave, resgate, alien, HUD).
4. **Fase 5 (Carlos + Miguel):** cadastro/login/ranking e integração assíncrona no cliente.
5. **Fase 6 (Miguel + Carlos):** módulo Android, toque, endereço do servidor configurável, APK ou evidência.
6. **Fase 7 (todos):** uma melhoria pequena e bem testada (sugestão: chefão alienígena ou segundo planeta com gravidade diferente).
7. **Final:** congelar funcionalidades, README testado em outra máquina, relatório, ensaio da demo.

## 6. Estrutura do repositório

```
/
├─ README.md                   como rodar cliente e servidor, requisitos, endpoints
├─ docs/                       decisões (ADRs), relatório técnico, diagramas, prints, ASSETS.md
├─ .github/                    PULL_REQUEST_TEMPLATE.md, templates de issue
├─ fases/
│  ├─ fase-0-console/
│  ├─ fase-1-refatoracao/
│  ├─ fase-2-gradle/
│  ├─ fase-3-libgdx/
│  ├─ fase-4-interface-3d/
│  ├─ fase-5-servidor-ranking/ ├─ servidor/  └─ cliente/
│  ├─ fase-6-android/
│  └─ fase-7-evolucao-livre/
```

Cada fase é pasta independente que compila sozinha, copiando a anterior sem `build/`, `.gradle/`, `local.properties`, `ranking.json`. Isso é o que permite **commits e PRs separados na ordem do projeto**, mesmo com o jogo sendo feito rápido.

## 7. Estratégia de commits, issues e PRs

- **Uma issue por entrega pequena**, com 1 responsável, milestone da fase e critérios de aceite (backlog pronto em `BACKLOG_ISSUES.md`).
- **Uma branch por issue:** `feat/fase-01-separar-camadas`, `fix/...`, `docs/...`. **Um PR por issue** (ou por grupo curto de issues da mesma fase), título `[Fase 1] ...`, corpo com `Closes #N`, como testar, e checklist (testes passam, sem segredos, README atualizado).
- **Commits** pequenos, em português, formato `tipo(escopo): descrição` (`feat(dominio): adiciona gravidade por planeta`, `test(dominio): cobre queda e pulo`, `docs(fase-1): registra decisões`). Um commit = uma ideia. Cada pessoa commita só o que fez, com a própria identidade.
- **Ordem dos merges = ordem das fases** (0 → 7). Dá para finalizar várias fases rápido, mas **as datas dos commits devem ser as reais**: o enunciado diz que o histórico reflete o trabalho realizado e não pode ser produzido só no fim. Não reescrever datas.
- **Kanban real:** mover o cartão ao começar (Em andamento), ao abrir o PR (Em revisão) e só concluir após revisão e merge. Tirar print do quadro em momentos diferentes como evidência.
- **Segredos:** `MISSAOMARTE_JWT_SEGREDO` e afins só por variável de ambiente; nada em arquivo versionado nem em log. Conferir antes de cada PR.

Primeiras issues, na ordem (detalhes em `BACKLOG_ISSUES.md`): configurar repositório e Project → mapear arquitetura base → domínio console → refatorar camadas → Gradle + JUnit → libGDX base → cena 3D → personagem/nave/gravidade → HUD e áudio → servidor → integração → Android → melhoria → docs finais.

## 8. Riscos e pontos a confirmar com o professor

| Risco / dúvida | Por quê importa | Ação |
|---|---|---|
| **Modelos 3D de terceiros** | A referência da Fase 7 diz "novos assets saem de um programa em `tools`... não copie imagens ou sons de terceiros". O enunciado do AVA só pede "recursos gráficos e de áudio de forma controlada". | **Decisão do grupo: usar CC0 (Kenney)**, lendo "terceiros" como projetos de colegas. Recomendado confirmar com o professor em 1 linha. Plano B: gerar formas low-poly por código ou modelar no Blender (já instalado). Registrar licenças em `docs/ASSETS.md`. |
| **Pivot para 3D** | O enunciado exige preservar o comportamento do jogo de console. | Manter as regras no domínio (Fases 0–2) e deixar o 3D como camada de apresentação (3–4). A parte "No Man's Sky" cresce nas Fases 4 e 7. |
| **Prazo de 7 dias** | 3D + servidor + Android é muita coisa. | Cortar escopo antes de estourar: Opção A de planeta, 1 planeta jogável + 1 extra se sobrar, 2 tipos de alien, Android mínimo. "Melhoria menor bem feita vale mais". |
| **Android SDK ausente** | APK debug exige SDK 35 e build-tools 34. | Instalar só as command-line tools (Carlos/Miguel) ou documentar a limitação com evidência, como o enunciado permite. |
| **Java 17** | O PC só tinha Java 8. | JDK 17 em instalação (seção 9). |
| **Todos precisam de escrita no repo** | Exigência do enunciado. | Carlos adiciona Lucas e Miguel já no início. |

## 9. Ambiente preparado neste PC

| Item | Estado |
|---|---|
| Git, Node, Python, `gh` (logado como MiguelitioDev) | Já existiam |
| **Blender 5.3** (modelagem; também há 5.2) | Atualizado via winget |
| **`gltf-transform` 4.5.1** (otimizar/converter GLB, via npm) | Instalado |
| **Pacote Kenney "Space Kit"** (CC0, 153 modelos: astronautas, alien, foguetes, naves, rover, rochas, cristais, torres) | Baixado em `assets-candidatos/kenney/kenney_space-kit` (GLB/FBX/OBJ), sem executáveis |
| Repositório-base (somente leitura, para estudo) | Clonado em `_referencia-base/` (fora do Git do grupo; **não copiar código**) |
| **JDK 17 (Temurin)** | Pedido via winget, **aguardando a confirmação de administrador (UAC)** na tela |
| Android SDK / Android Studio | **Não instalado** (grande; decidir se vale) |
| Outros pacotes de modelos (personagens, mais aliens) | Não baixados: o download automático do site só liberou um arquivo. Ver `docs/ASSETS.md` |
