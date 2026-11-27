# Backlog de issues (ordem = ordem dos commits/PRs)

Responsável: **M** Miguel · **L** Lucas · **C** Carlos. Cada issue tem 1 responsável, milestone da fase e critérios de aceite. Labels: `tipo:analise`, `tipo:desenvolvimento`, `tipo:teste`, `tipo:documentacao`. PR sempre aberto/mergeado pelo Carlos; commits na identidade de quem fez.

| # | Fase | Issue | Resp. | Tipo | Critérios de aceite (resumo) |
|---|---|---|---|---|---|
| 01 | Gestão | Criar repositório público, Project (Kanban), milestones, labels, templates | C | docs | Todos com escrita; colunas Backlog/Em andamento/Em revisão/Concluído; `.gitignore` sem segredos |
| 02 | Gestão | Cadastrar backlog e atribuir responsáveis | C | docs | Todas as issues com responsável, milestone e critérios |
| 03 | 0 | Mapear a base e definir o escopo do nosso jogo (planetas, gravidade, nave, resgate, aliens) | L | analise | Fluxo da partida descrito; lista de regras; diagrama atual |
| 04 | 0 | Projeto inicial em console com as regras do nosso jogo | L | dev | Roda por terminal; regras de gravidade, resgate, entrar/sair da nave; ranking Top 5 |
| 05 | 1 | Separar domínio / aplicação / entrada / apresentação | L | dev | Mesmo comportamento da Fase 0; sem E/S dentro do domínio |
| 06 | 1 | Aplicar Strategy (alien), State (jogador), Factory | L | dev | Cada padrão com motivo registrado |
| 07 | 1 | Registrar decisões e comparar antes/depois | L | docs | ADRs + diagrama |
| 08 | 2 | Migrar para Gradle (wrapper, Java 17) e JUnit 5 | L | dev | `gradlew build` e `gradlew test` passam |
| 09 | 2 | Testes de domínio (gravidade, resgate, estados, ranking) | L | teste | Casos normais, bordas e o que não deve acontecer |
| 10 | 3 | Módulos `core` + `lwjgl3`, janela e ciclo de vida libGDX | M | dev | Janela abre; domínio sem `com.badlogic`; teste do domínio sem janela |
| 11 | 3 | Explicar ciclo de vida e módulos | M | docs | Tutorial curto no repo |
| 12 | 4 | Cena 3D: câmera, luz, terreno low-poly por semente | M | dev | Terreno renderiza; semente reproduzível |
| 13 | 4 | Carregar modelos (astronauta, nave, alien, rochas) e liberar recursos | M | dev | `dispose` correto; licenças em `docs/ASSETS.md` |
| 14 | 4 | Locomoção a pé + gravidade por planeta ligada ao domínio | M+L* | dev | Pulo/queda mudam com a gravidade; regra no domínio |
| 15 | 4 | Entrar/sair da nave e pilotar | M | dev | Estados A_PE/NA_NAVE/PILOTANDO funcionando; evento no domínio |
| 16 | 4 | Resgatar o professor/engenheiros e levar à nave | M | dev | Pontuação e fim de missão |
| 17 | 4 | Aliens com Strategy (patrulha/perseguição) e dano | L | dev | Aliens testados com semente e tempo simulado |
| 18 | 4 | HUD (vida, combustível, passageiros, objetivo) e áudio | M | dev | Sem regra de jogo na tela |
| 19 | 4 | Testes de apresentação lógica (câmera, conversões) | L | teste | Sem OpenGL nos testes |
| 20 | 5 | Servidor Spring Boot: modelo, JPA/H2, DTOs, validação, erros padronizados | C | dev | Sem entidade exposta; erros padronizados |
| 21 | 5 | Cadastro e login com senha em hash e token | C | dev | Sem senha em texto/log; token validado no servidor |
| 22 | 5 | Registro de partidas, histórico e ranking global | C | dev | Endpoints documentados |
| 23 | 5 | Testes do servidor | C | teste | Casos felizes e de erro |
| 24 | 5 | Cliente HTTP assíncrono + modo convidado + ranking local | M | dev | UI não trava; servidor fora do ar tratado |
| 25 | 5 | Documentar API (endpoints, variáveis de ambiente, porta, health) | C | docs | README do servidor |
| 26 | 6 | Módulo Android reaproveitando o `core` | M | dev | Desktop continua rodando |
| 27 | 6 | Controles por toque (andar, pular, entrar/sair, voar) | M | dev | Modo toque testável no desktop |
| 28 | 6 | Endereço do servidor configurável (sem segredo no app) | C | dev | Configuração documentada |
| 29 | 6 | APK debug ou evidência da limitação do ambiente | C | docs | APK ou justificativa com prova |
| 30 | 6 | Servidor publicável (env vars, porta, health, persistência) | C | docs | `DEPLOY.md` |
| 31 | 7 | Escolher e implementar a melhoria (sugestão: chefão alienígena ou 2º planeta com gravidade diferente) | L+M | dev | Usa pontos de extensão; comportamento antigo preservado |
| 32 | 7 | Testes da melhoria e de compatibilidade | L | teste | Mesma semente = mesmo cenário antigo |
| 33 | Final | README testado em outra máquina | C | docs | Comandos funcionam do zero |
| 34 | Final | Relatório técnico (2 a 4 páginas) com participação de cada um | C | docs | Arquitetura, padrões, testes, limitações |
| 35 | Final | Ensaio da demo (10 a 15 min) e retrospectiva | todos | docs | Roteiro e Kanban encerrado |
| 36 | Assets | Adaptar modelos do Space Kit no Blender (script + modelos) | M | dev | Arquivos da Ficha M0; `docs/ASSETS.md` preenchido |
| 37 | Apoio | Pacote de áudio sintetizado por script | C | dev | 8 sons em `assets/audio/`, sem terceiros |
| 38 | Apoio | Checklist de QA, diagramas e dados de teste | L | docs | Nomes conferidos com os contratos |

\* Issue 14 tem 1 responsável (Miguel); Lucas entrega a parte de regra no domínio em issue irmã, para cada um ficar com a autoria clara.
