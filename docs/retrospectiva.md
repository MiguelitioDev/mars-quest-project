# Retrospectiva do Projeto — Resgate Orbital

**Grupo 04 (2026):** Carlos Levir (`@carloslevi00-lang`), Lucas Bandeira (`@LucasBandeiraa`) e Miguel (`@MiguelitioDev`)
**Período avaliado:** 27/11/2026 a 29/11/2026 (entrega final integrada na `main`, commit `441eba8`).

---

## 1. O que deu certo

### Trabalho em paralelo bem dividido entre os três integrantes
A definição antecipada de contratos públicos ([docs/CONTRATO_DOMINIO.md](CONTRATO_DOMINIO.md) e
[docs/CONTRATO_API.md](CONTRATO_API.md)) e da tabela de propriedade de arquivos validada automaticamente
(`java tools/Verificar.java propriedade <autor>`) permitiu que os três trabalhassem em paralelo quase sem conflitos
de merge:
- **Lucas** desenvolveu e validou as Fases 0, 1 e 2 (núcleo em console, separação em camadas, padrões de projeto,
  Gradle Wrapper 8.7 e 87 testes JUnit).
- **Carlos** estruturou o repositório, o backlog de 42 issues, o GitHub Project `#1`, o áudio sintetizado, o servidor
  Spring Boot completo (autenticação JWT, BCrypt, partidas, ranking, 23 testes e documentação da API), o workflow de
  build do APK no CI e os documentos de entrega.
- **Miguel** entregou os assets 3D/retratos, o cliente libGDX (Fases 3 e 4), a integração HTTP assíncrona da Fase 5, o
  módulo Android com controles por toque da Fase 6 e a evolução livre da Fase 7 (armas, chefão, clima e oficina).

### Padronização 100% Java e automação no CI
- A conversão das ferramentas auxiliares de Shell/Python para **Java 17 puro** (`tools/Verificar.java` e
  `tools/audio/GeradorDeSons.java`, PR `#49`) alinhou o repositório ao padrão da disciplina e eliminou diferenças entre
  Windows e Linux na verificação estática.
- A inclusão da etapa `./gradlew android:assembleDebug` no workflow `.github/workflows/ci.yml` (PR `#59`) permitiu
  gerar e baixar o artefato `android-debug.apk` (~22,1 MB) no GitHub Actions mesmo sem Android SDK instalado nas
  máquinas locais.
- A suíte automatizada fechou com **1.053 testes** passando no CI da `main` (execução `46305808114`).

---

## 2. O que deu errado

### O APK compilava, mas fechava ao abrir
Os testes passavam e o APK era gerado no GitHub, porém ninguém o abria. Quando um emulador entrou no fluxo, apareceram
duas falhas que fechavam o jogo no Android. Compilar não prova que o aplicativo funciona.

### Falhas de jogo no console descobertas tarde
Uma revisão por comportamento encontrou erros de pulo, voo, terreno e embarque que os testes aceitavam, porque eles
descreviam o código e não a regra do contrato. Foram corrigidos com testes novos.

### Erro HTTP 429 do Maven Central no CI do PR `#51`
Durante a execução do CI do PR `#51` (servidor de partidas e ranking), o download de dependências pelo Gradle falhou
temporariamente com erro **HTTP 429 (Too Many Requests)** do Maven Central. O problema não era de código: um **re-run**
do workflow resolveu a falha e confirmou todos os testes verdes. Ainda assim, o episódio evidenciou que rodar o CI sem
cache de dependências Gradle expõe o build a limites de taxa externos em horários de pico.

### Merges diretos sem registro formal do Approve verde
Ao longo do projeto, diversos PRs — incluindo merges feitos diretamente pelo Miguel e pelo Lucas (e os primeiros PRs
`#43` e `#44`) — foram integrados na `main` sem o registro formal do botão verde **Approve** de outro integrante na
interface do GitHub, mesmo havendo validação prévia no grupo de comunicação. Na reta final o fluxo foi reforçado com
saídas reais coladas no corpo dos PRs e seção explícita de "Não verificado", mas o histórico ficou com essa
inconsistência de governança.

### Commits concentrados no final do prazo
Apesar da separação clara por fases e branches, a maior parte dos commits e merges ficou concentrada nos dias **28 e
29/11/2026**. Essa compressão reduziu a margem para testes manuais integrados de ponta a ponta — em especial a
instalação e validação do APK em um aparelho Android físico e a unificação completa do cliente 3D diretamente sobre
`SessaoDeJogo` (mantida por enquanto via `PonteDoRanking`).

### Atritos de ambiente local e privacidade inicial
- A porta padrão `8080` estava ocupada na máquina de testes do servidor, exigindo validar os fluxos `curl` em
  `PORT=18080`.
- O caminho do repositório no Windows continha acentos (`3º Semestre/último_jogo`), provocando `ClassNotFoundException`
  no `TestWorker` do Gradle 8.7 em projetos multi-módulo libGDX (contornado pelo CI em Linux).
- Nos primeiros PRs (`#43` e `#44`) um e-mail pessoal acabou mencionado na descrição antes de ser corrigido e antes da
  configuração do endereço `noreply` do GitHub.

---

## 3. O que faríamos diferente e lições para o próximo projeto

1. **Habilitar cache de Gradle no CI desde o primeiro PR:** usar `gradle/actions/setup-gradle` ou `actions/cache` no
   workflow evita falhas intermitentes como o erro `429` do Maven Central e reduz o tempo de cada execução.
2. **Proteger a branch `main` tecnicamente no GitHub:** ativar *Branch Protection Rules* exigindo CI verde e pelo menos
   **1 aprovação formal (`Approve`)** de outra pessoa antes de liberar o merge, impedindo merges diretos acidentais.
3. **Ritmo contínuo com marcos diários e buffer final:** distribuir os PRs desde o início da semana para evitar
   concentração nos últimos dois dias e reservar ao menos 24 horas para testes em dispositivo físico (Android) e ensaio
   da apresentação.
4. **Checklist de ambiente no dia 1:** padronizar caminho sem acentos no Windows, configurar e-mail `noreply` do GitHub
   antes do primeiro commit e validar a porta padrão `8080` livre antes das baterias de teste.
5. **Manter contratos e propriedade automatizada:** o uso de `CONTRATO_DOMINIO.md`, `CONTRATO_API.md` e
   `tools/Verificar.java` foi o principal fator de produtividade em paralelo e deve ser repetido em projetos futuros.
