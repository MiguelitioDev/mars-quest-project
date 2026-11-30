# Resgate Orbital

Evolução incremental do projeto **Missão Marte Unifor** para a disciplina de Projetos de Arquiteturas de Sistemas
(**Java 17**, **libGDX 1.12.1**, **Spring Boot 4.1.2**, **H2** e **Android**).

O jogador começa dentro da nave, recebe missões de transporte, resgate e evacuação, decola, atravessa o espaço
desviando de asteroides, pousa em regiões de Marte, luas e na Estação Orbital, resgata profissionais a pé, utiliza
oficinas e melhorias e pode registrar pontuações no ranking local ou no ranking global via servidor REST.

## Baixar e jogar

Sem instalar Java nem usar o terminal: baixe na
[versão "jogar"](https://github.com/MiguelitioDev/mars-quest-project/releases/tag/jogar) o `ResgateOrbital-PC.zip`
(extraia e dê dois cliques em `Resgate Orbital.exe`) ou o `ResgateOrbital.apk` (Android 8 ou mais novo). Passo a passo em
[docs/COMO_JOGAR.md](docs/COMO_JOGAR.md).

## Equipe (Grupo 04 — 2026)

| Integrante | GitHub | Foco principal |
|---|---|---|
| Carlos Levir | [@carloslevi00-lang](https://github.com/carloslevi00-lang) | Gestão, CI, servidor Spring Boot, áudio, build APK e documentação |
| Lucas Bandeira | [@LucasBandeiraa](https://github.com/LucasBandeiraa) | Domínio, refatoração em camadas, Gradle e testes JUnit |
| Miguel | [@MiguelitioDev](https://github.com/MiguelitioDev) | Assets 3D/retratos, libGDX, interface 3D, cliente HTTP, Android e Fase 7 |

- **Quadro Kanban (GitHub Project):** https://github.com/users/carloslevi00-lang/projects/1
- **Contratos e documentação:** [Design do Jogo](docs/DESIGN_DO_JOGO.md) · [Contrato do Domínio](docs/CONTRATO_DOMINIO.md) ·
  [Contrato da API](docs/CONTRATO_API.md) · [Documentação da API do Servidor](fases/fase-5-servidor-ranking/docs/API.md) ·
  [Relatório Técnico](docs/relatorio.md) · [Roteiro de Demonstração](docs/roteiro-demo.md) · [Checklist de QA](docs/checklist-qa.md)
- **Fechamento:** [Auditoria](docs/auditoria.md) · [Padrões aplicados](docs/padroes-aplicados.md) ·
  [Perguntas da apresentação](docs/perguntas-apresentacao.md) · [Melhoria](docs/melhoria.md) ·
  [Retrospectiva](docs/retrospectiva.md)

## Requisitos

- **JDK 17** (`JAVA_HOME` apontando para um JDK 17; `java -version` mostrando 17).
- Gradle não precisa estar instalado globalmente: cada projeto inclui seu próprio **Gradle Wrapper** (8.7 nos clientes
  e Fase 2; 9.8.2 no servidor Spring Boot).
- Para compilar o APK da Fase 6/7 localmente: **Android SDK com plataforma 35** (`ANDROID_HOME` ou `local.properties`
  fora do Git). Sem SDK, o módulo `android` é ignorado automaticamente e a build desktop segue funcionando.

## Estrutura do repositório

```text
/
├─ README.md                       instruções gerais do projeto
├─ docs/                           design, contratos, decisões, assets, relatório, roteiro e QA
├─ assets/                         modelos 3D, retratos e áudios gerados pela equipe
├─ tools/                          Verificar.java e audio/GeradorDeSons.java (100% Java)
├─ .github/                        workflow de CI (ci.yml) e template de PR
└─ fases/
   ├─ fase-0-console/              jogo inicial em console Java
   ├─ fase-1-refatoracao/          camadas (domain, application, infrastructure, console)
   ├─ fase-2-gradle/               Gradle Wrapper 8.7 e suíte JUnit 5
   ├─ fase-3-libgdx/               estrutura base libGDX (core + lwjgl3), nave e tutorial
   ├─ fase-4-interface-3d/         jogo 3D jogável no computador
   ├─ fase-5-servidor-ranking/     servidor/ (Spring Boot) + cliente/ (integrado ao ranking global)
   ├─ fase-6-android/              cliente/ (módulo android + toque) + docs/android-toque.md
   └─ fase-7-evolucao-livre/       melhorias (armas, ciborgues, chefão, clima, oficina e abertura animada)
```

## Build, testes e execução por fase (Fases 2 a 7)

> No Windows (PowerShell), substitua `./gradlew` por `.\gradlew.bat`.

| Fase | Pasta | Build e testes | Executar |
|---|---|---|---|
| **Fase 2** (console + Gradle) | `fases/fase-2-gradle` | `./gradlew build` · `./gradlew test` | `./gradlew run -q --console=plain --args='--campanha'` |
| **Fase 3** (libGDX base) | `fases/fase-3-libgdx` | `./gradlew build` · `./gradlew test` | `./gradlew lwjgl3:run` |
| **Fase 4** (interface 3D) | `fases/fase-4-interface-3d` | `./gradlew build` · `./gradlew test` | `./gradlew lwjgl3:run` |
| **Fase 5 — Servidor** | `fases/fase-5-servidor-ranking/servidor` | `./gradlew build` · `./gradlew test` | Ver seção abaixo (`bootRun` com `MISSAOMARTE_JWT_SEGREDO`) |
| **Fase 5 — Cliente** | `fases/fase-5-servidor-ranking/cliente` | `./gradlew build` · `./gradlew test` | `./gradlew lwjgl3:run` |
| **Fase 6** (Android + desktop) | `fases/fase-6-android/cliente` | `./gradlew build` · `./gradlew test` | `./gradlew lwjgl3:run` · APK: `./gradlew android:assembleDebug` |
| **Fase 7** (evolução livre) | `fases/fase-7-evolucao-livre/cliente` | `./gradlew build` · `./gradlew test` | `./gradlew lwjgl3:run` *(servidor em `fases/fase-7-evolucao-livre/servidor` ou Fase 5)* |

As fases 0 e 1 (sem Gradle) têm instruções de `javac`/`java` nos próprios `README.md`.

### Verificação estática na raiz

```bash
java tools/Verificar.java
```

## Rodar servidor e cliente juntos

### 1. Variáveis de ambiente do servidor

| Variável | Obrigatória | Padrão | Descrição |
|---|---|---|---|
| `MISSAOMARTE_JWT_SEGREDO` | **Sim** | _(nenhum)_ | Segredo HMAC-SHA256 com **mínimo de 32 bytes** para assinar tokens JWT. **Nunca versionar** nem gravar em arquivo do repositório. |
| `MISSAOMARTE_DADOS` | Não | `./dados/resgateorbital` | Caminho base do banco H2 em arquivo (fora do Git). |
| `PORT` | Não | `8080` | Porta HTTP do servidor. |

O servidor recusa iniciar caso `MISSAOMARTE_JWT_SEGREDO` não esteja definida ou tenha menos de 32 bytes.

### 2. Iniciar o servidor (Terminal 1)

Linux / macOS / Git Bash:

```bash
cd fases/fase-5-servidor-ranking/servidor
MISSAOMARTE_JWT_SEGREDO="<segredo-ficticio-com-32-caracteres-ou-mais>" ./gradlew bootRun
```

Windows (PowerShell):

```powershell
cd fases\fase-5-servidor-ranking\servidor
$env:MISSAOMARTE_JWT_SEGREDO="<segredo-ficticio-com-32-caracteres-ou-mais>"
.\gradlew.bat bootRun
```

Confirme a saúde do servidor:

```bash
curl -s http://localhost:8080/api/saude
```

Resposta esperada: `{"status":"ok"}`.

### 3. Iniciar o cliente integrado (Terminal 2)

```bash
cd fases/fase-5-servidor-ranking/cliente
./gradlew lwjgl3:run
```

Para apontar para outro endereço (ou outra porta), passe `-Dresgate.servidor=http://<ip>:<porta>` ou altere o campo
na tela **Conta e servidor** dentro do jogo. Sem servidor ativo, o jogo exibe aviso e continua salvando o ranking local.

### 4. Persistência H2 e contratos da API

- O banco usa **H2 em arquivo** (`jdbc:h2:file:${MISSAOMARTE_DADOS:./dados/resgateorbital}`), mantendo usuários e
  partidas entre reinícios fora do controle de versão (`*.mv.db` e `dados/` estão no `.gitignore`).
- Contrato acordado: [docs/CONTRATO_API.md](docs/CONTRATO_API.md).
- Guia completo de endpoints, exemplos `curl` e limitações: [fases/fase-5-servidor-ranking/docs/API.md](fases/fase-5-servidor-ranking/docs/API.md).

## Publicação do servidor

Para gerar o artefato executável (fat JAR) e executar em uma máquina ou ambiente de hospedagem com JDK 17:

```bash
cd fases/fase-5-servidor-ranking/servidor
./gradlew bootJar
PORT=8080 \
MISSAOMARTE_DADOS="/var/lib/resgateorbital/dados" \
MISSAOMARTE_JWT_SEGREDO="<segredo-ficticio-forte-gerado-no-ambiente>" \
java -jar build/libs/resgate-orbital-servidor-0.1.0.jar
```

Cuidados ao expor em rede:
- Configure um segredo aleatório forte somente via variável de ambiente do provedor/host (nunca em `application.properties` nem no Git).
- Em rede externa/internet, publique atrás de proxy reverso com **HTTPS (TLS)**; o HTTP puro é adequado apenas para demonstração local.
- Aponte `MISSAOMARTE_DADOS` para um volume persistente com backup; verifique disponibilidade via `GET /api/saude`.

## Créditos obrigatórios (CC BY 4.0) e licenças de assets

- **"Astronauta"** — modelo 3D por **Duvan-R** ([Sketchfab](https://sketchfab.com/3d-models/astronauta-b9bb15662ee648999aa79aae2fb65e25)), licença **CC BY 4.0** (alterado pela equipe: esqueleto de 15 ossos, pesos, máscara de cor do traje e versão leve).
- **Músicas "Starfire", "Aurora" e "Eyes In The Void"** — por **Scott Buckley** ([scottbuckley.com.au](https://www.scottbuckley.com.au)), licença **CC BY 4.0** (recomprimidas para 112 kbps).
- Efeitos sonoros e pacotes de modelos em domínio público (**CC0**): **Kenney**, **Quaternius**, **Kay Lousberg (KayKit)** e **ambientCG**, além de modelos próprios e áudios sintetizados pela equipe.

Consulte a lista completa em [docs/ASSETS.md](docs/ASSETS.md) e [docs/ASSETS_AUDIO.md](docs/ASSETS_AUDIO.md).
