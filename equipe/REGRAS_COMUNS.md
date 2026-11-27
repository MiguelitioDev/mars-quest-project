# REGRAS COMUNS — valem para Lucas (Codex), Carlos (Antigravity) e Miguel (Claude)

Objetivo: três IAs diferentes entregam **o mesmo padrão**, em qualquer ordem, e o PR pode ser aceito **sem reescrita**. Em caso de conflito vale esta ordem: **Ficha de entrega da sprint > este arquivo > `docs/CONTRATO_*.md` (contratos) > prompt > suas skills/hábitos da ferramenta.**

## 1. Skills, plugins e hábitos da ferramenta
- Podem ajudar, mas **não mudam estrutura, nomes, dependências ou estilo**. Se uma skill sugerir algo diferente do que está aqui, ignore a sugestão.
- **Proibido** gerar projeto por assistente (gdx-liftoff, Spring Initializr em formato diferente, `gradle init` com layout próprio etc.). A estrutura é montada à mão conforme a Ficha e a seção 3.
- Não criar arquivos fora da Ficha (nada de `NOTES.md`, `PLAN.md`, scripts extras, pastas de cache, `.idea`).
- Não reformatar nem renomear código que você não precisa tocar. Diff pequeno e limitado ao escopo da sprint.

## 2. Quem pode mexer em quê (propriedade de arquivos)
| Caminho | Dono |
|---|---|
| `fases/fase-0-console`, `fase-1-refatoracao`, `fase-2-gradle` | Lucas |
| `fases/fase-3-libgdx`, `fase-4-interface-3d` | Miguel (domain/application/infrastructure chegam **copiados** da Fase 2, sem alteração) |
| `fases/fase-5-servidor-ranking/servidor` | Carlos |
| `fases/fase-5-servidor-ranking/cliente` | Miguel |
| `fases/fase-6-android/cliente` | Miguel · `fases/fase-6-android/servidor` e `docs/android.md` | Carlos |
| `fases/fase-7-evolucao-livre`: criação da pasta (cópia da Fase 6), `domain/`, `application/`, testes de regra | Lucas |
| `fases/fase-7-evolucao-livre`: `gdx/`, `core/assets/`, `tools/blender/` | Miguel |
| `docs/ASSETS.md`, `docs/DESIGN_DO_JOGO.md`, `assets/modelos/`, `assets/retratos/`, `tools/blender/` | Miguel (mudança de número ou regra no design: combinar com o Lucas) |
| `assets/audio/`, `tools/audio/`, `docs/ASSETS_AUDIO.md`, `docs/{checklist-qa,diagramas,dados-de-teste}.md` | Carlos |
| `docs/CONTRATO_DOMINIO.md`, `docs/decisoes.md`, `docs/padroes-aplicados.md`, `docs/perguntas-apresentacao.md` | Lucas |
| `docs/CONTRATO_API.md`, `README.md` raiz, `docs/relatorio.md`, `docs/roteiro-demo.md`, `docs/retrospectiva.md`, `.github/`, `equipe/`, `tools/verificar*.sh` | Carlos |

- Exceção do M5: o Miguel cria `RankingGlobal` e o adaptador HTTP em `application`/`infrastructure` do **cliente** da Fase 5.
- Fotos reais e o material de `assets-candidatos/` nunca vão para o Git. Rosto do professor só com autorização dele.
- Tocar em arquivo de outro dono só com issue aberta para ele. **Exceção:** correção de bug de domínio descoberta depois da Fase 2 é feita **pelo Lucas** (issue `tipo:desenvolvimento`, título `[Correção domínio] ...`, com teste) e entra na fase mais recente; as demais fases não são alteradas.
- Antes de abrir PR rode: `bash tools/verificar-propriedade.sh <seunome>` (lucas, carlos ou miguel).

## 3. Padrões técnicos fixos
- **Versões fixas** (não trocar nem adicionar dependência fora desta lista; precisando de outra, abra issue): Java 17 (toolchain) · Gradle Wrapper 8.7 no cliente · libGDX 1.12.1 · JUnit Jupiter 5.10.x · Android Gradle Plugin 8.6.x, plataforma 35 · servidor: Spring Boot 4.1.2 + Gradle Wrapper 9.8.2 (versões do material do professor; confirme que compilam) · JWT: `io.jsonwebtoken:jjwt` 0.12.x · BCrypt do Spring Security · H2 gerenciado pelo Spring Boot. Cliente HTTP: `java.net.HttpURLConnection` (o `java.net.http` não existe no Android). Android `minSdk 26`. Sem pattern matching em `switch` (use `instanceof`). JSON no cliente: `com.badlogic.gdx.utils.Json` apenas na camada `gdx`, ou `JsonValue` manual; **sem** Jackson/Gson no cliente.
- **Pacote** `br.unifor.resgateorbital`; servidor `br.unifor.resgateorbital.servidor`. Classes em português, **sem acentos nos identificadores**; textos para o jogador e documentos **com acentos**. Código comentado só onde o porquê não é óbvio (em português).
- **Estilo:** `.editorconfig` do repositório (UTF-8, LF, 4 espaços, linhas até 120). Sem emojis no código. Sem `System.out.println` fora da camada `console` e de `main`. Sem `TODO` sem número de issue.
- **Estrutura de cada fase Gradle:** `settings.gradle`, `build.gradle`, wrapper, `core/` (`src/main/java`, `src/test/java`, `assets/`), `lwjgl3/` (+ `android/` na Fase 6). Servidor: projeto próprio com `src/main` e `src/test`. Cada fase tem `README.md` com: requisitos, `./gradlew build`, `./gradlew test`, como executar.
- **Testes:** JUnit 5; nomes `deveFazerXQuandoY`; sem janela, OpenGL, rede real, relógio real, `Thread.sleep`, nem dependência de ordem. Semente fixa para o que for aleatório.
- **Segredos:** nunca no código, no histórico, em log ou print. Só variável de ambiente (`MISSAOMARTE_JWT_SEGREDO`, `MISSAOMARTE_DADOS`). Testes usam valores fictícios definidos no próprio teste.
- **Não versionar:** `build/`, `.gradle/`, `out/`, `local.properties`, `ranking.json`, `*.db`, `*.mv.db`, `.env`.

## 4. Git, commits e PR (idêntico para todos)
- Branch: a que está na Ficha. Commits: **as mensagens exatas da Ficha, na ordem**; se precisar de commit extra, use `tipo(escopo): descrição` em português, no imperativo, até 72 caracteres, sem ponto final. Um commit = uma ideia, sempre compilando.
- Identidade: cada pessoa commita com o próprio `user.name`/`user.email`. A IA **não** faz push nem abre PR e **não** acrescenta coautor de ferramenta nem rodapé "gerado por" nas mensagens (padroniza o histórico). Se a sua ferramenta insistir, remova antes do commit.
- Sem `--no-verify`, sem reescrever histórico publicado, datas reais.

## 5. Definição de pronto (o PR só está pronto se TUDO for verdade)
1. Todos os comandos de verificação da Ficha foram executados e passaram; a saída real foi colada no corpo do PR.
2. `bash tools/verificar.sh` e `bash tools/verificar-propriedade.sh <seunome>` passam.
3. Só existem os arquivos listados em "Saídas" da Ficha (e testes/README correspondentes).
4. O que não deu para verificar está escrito no PR em "Não verificado" (nunca omitir).
5. O PR segue `.github/PULL_REQUEST_TEMPLATE.md` com `Closes #N`.

## 6. Independência de ordem
- Cada Ficha lista **Entradas** (arquivos que já devem existir). Se faltar uma entrada, **pare e avise** em vez de inventar o que falta; nunca crie stub fora do contrato.
- Se o outro lado ainda não entregou, **trabalhe contra o contrato** (`docs/CONTRATO_*.md`) com nomes exatos; a integração depois é só trocar a implementação.
- Arquivos compartilhados têm dono único (seção 2); por isso a ordem dos merges não gera conflito.
