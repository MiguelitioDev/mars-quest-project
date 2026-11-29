# Relatório Técnico — Resgate Orbital

**Disciplina:** Projetos de Arquiteturas de Sistemas — **Grupo 04 (2026)**
**Integrantes:** Carlos Levir (`@carloslevi00-lang`), Lucas Bandeira (`@LucasBandeiraa`) e Miguel (`@MiguelitioDev`)
**Repositório:** https://github.com/MiguelitioDev/mars-quest-project
**Quadro Kanban:** https://github.com/users/carloslevi00-lang/projects/1

---

## 1. Arquitetura e decisões técnicas

O projeto evoluiu o jogo **Missão Marte Unifor** para **Resgate Orbital** de forma incremental em 8 fases
independentes (`fases/fase-0-console` a `fases/fase-7-evolucao-livre`), todas integradas na branch `main`
(`441eba8`) e compiláveis isoladamente em **Java 17**.

A separação em camadas isola as regras puras (`domain` e `application`) de detalhes de interface (`console`, `gdx`,
`lwjgl3`, `android`) e de persistência/rede (`infrastructure` e `servidor/`):

```text
Console / libGDX (lwjgl3, android) ──► application (SessaoDeJogo, Campanha, portas) ──► domain (regras puras)
                                                │
                                                ▼
                                   infrastructure (JSON local / HttpURLConnection) ──► Servidor Spring Boot (REST + JWT + H2)
```

- **Independência de plataforma:** nenhum arquivo em `domain/`, `application/` ou `infrastructure/` importa
  `com.badlogic.*`, validado automaticamente por `java tools/Verificar.java` e por `ArquiteturaTest`.
- **Cliente HTTP compatível com Android:** `RankingGlobalHttp` utiliza `java.net.HttpURLConnection` em thread própria
  com timeout de 4 s e retorno via `Gdx.app.postRunnable`, evitando travar a renderização e mantendo compatibilidade com
  Android (`minSdk 26`).
- **Servidor independente (Fase 5):** aplicação Spring Boot 4.1.2 com Gradle Wrapper 9.8.2, H2 em arquivo
  (`MISSAOMARTE_DADOS`), senhas em hash BCrypt, autenticação JWT stateless (`jjwt 0.12.6`) com segredo obrigatório via
  `MISSAOMARTE_JWT_SEGREDO` (sem valor padrão) e DTOs em todos os controllers (entidades JPA nunca saem na API).

### Exemplos de código da arquitetura

**1) Strategy no domínio puro** (`fases/fase-2-gradle/.../domain/ObjetivoDeResgate.java`):

```java
public enum ObjetivoDeResgate {
    AO_MENOS_UM {
        @Override public boolean cumprido(long aBordo, int total) { return aBordo > 0; }
    },
    TODOS {
        @Override public boolean cumprido(long aBordo, int total) { return aBordo > 0 && aBordo == total; }
    };

    public abstract boolean cumprido(long aBordo, int total);

    public static ObjetivoDeResgate para(TipoMissao tipo) {
        return tipo == TipoMissao.EVACUACAO ? TODOS : AO_MENOS_UM;
    }
}
```

**2) Port & Adapter para integração assíncrona com o servidor** (`fases/fase-5-servidor-ranking/cliente/.../application/RankingGlobal.java`):

```java
public interface RankingGlobal {
    CompletableFuture<Void> cadastrar(String usuario, String senha);
    CompletableFuture<Void> entrar(String usuario, String senha);
    boolean autenticado();
    void sair();
    CompletableFuture<Void> registrar(EntradaRanking entrada, int passageirosResgatados, int duracaoSegundos);
    CompletableFuture<List<PosicaoGlobal>> top(int limite);
}
```

**3) Fronteira REST com DTO e validação no servidor** (`fases/fase-5-servidor-ranking/servidor/.../controller/PartidaController.java`):

```java
@PostMapping
@ResponseStatus(HttpStatus.CREATED)
public PartidaResponse registrar(@Valid @RequestBody PartidaRequest request, Authentication authentication) {
    return partidaService.registrar(authentication.getName(), request);
}
```

---

## 2. Padrões de projeto e princípios aplicados

Com base nas decisões documentadas em [docs/decisoes.md](decisoes.md) e na evolução das Fases 1 a 7:

| Padrão / Princípio | Onde aparece | Problema resolvido |
|---|---|---|
| **Strategy** | `domain/ObjetivoDeResgate.java` | Separa a condição de vitória de `EVACUACAO` (todos a bordo) dos demais tipos (ao menos um) sem `if/else` espalhado. |
| **State** | `application/SessaoDeJogo.java` (`EstadoDaSessao`) | Encaminha atualização física e comandos conforme o jogador está `A_PE`, `NA_NAVE`, `PILOTANDO` ou `POUSADO`. |
| **Command** | `application/Acao.java` (`sealed interface` de records) | Desacopla entradas de console, teclado e toque da simulação. |
| **Observer** | `application/EventoJogo.java` (`aoEvento`) | Notifica eventos de partida sem acoplar o domínio a texto, HUD ou áudio. |
| **Factory** | `SessaoDeJogo.nova(...)` | Centraliza criação determinística com `new Random(semente)`, mantendo construtor injetável para testes. |
| **Port & Adapter** | `ProgressoRepository`, `RankingRepository`, `RankingGlobal` | Isola a aplicação de JSON local e HTTP remoto, preservando o modo convidado/offline. |
| **GRASP / SOLID** | `Local`, `TipoPassageiro`, `Melhoria` (Information Expert); `SessaoDeJogo` e `Campanha` (Controller); snapshots imutáveis (`VisaoDaPartida`, DTOs no servidor) | Baixo acoplamento, responsabilidade única e fronteiras verificáveis por testes de arquitetura. |

---

## 3. Fechamento, testes e resultados (29/11/2026)

No fechamento de 29/11/2026 foram integrados na branch `main` por `@LucasBandeiraa`:
- **PR `#59`** (`ci/apk-debug`, `Closes #35`, commit `fd6af29`): workflow de CI gerando o APK de depuração
  `android-debug.apk` (~22,1 MB / 23.181.106 bytes) com **CI SUCESSO** ([execução 46303292755](https://github.com/MiguelitioDev/mars-quest-project/actions/runs/46303292755)), artefato baixado e conferido localmente fora do Git.
- **PR `#60`** (`docs/entrega-final`, `Closes #14, #40, #41, #42`, commit `4e567eb`): README final, créditos de áudio,
  relatório técnico, roteiro de demonstração e checklist de QA.
- **PR `#58`** (`feat/fase-07-melhorias`, `Closes #36, #37, #38`, commit `441eba8`): Fase 7 integrada na `main` (armas,
  chefão, clima, oficina na pista e abertura), com CI verde na `main` ([execução 46305808114](https://github.com/MiguelitioDev/mars-quest-project/actions/runs/46305808114)).

| Módulo / Fase na `main` (`441eba8`) | Testes | Status verificado |
|---|---:|---|
| Fase 2 (`fases/fase-2-gradle`) | 87 | Passou (local em Windows + CI `46305808114`) |
| Fase 3 (`fases/fase-3-libgdx`) | 90 | Passou no CI `46305808114` |
| Fase 4 (`fases/fase-4-interface-3d`) | 195 | Passou no CI `46305808114` |
| Fase 5 — Cliente (`fases/fase-5-servidor-ranking/cliente`) | 206 | Passou no CI `46305808114` |
| Fase 5 — Servidor (`fases/fase-5-servidor-ranking/servidor`) | 23 | Passou (local em Windows + CI `46305808114`) |
| Fase 6 — Android/Cliente (`fases/fase-6-android/cliente`) | 216 | Passou no CI `46305808114` + `android-debug.apk` (~22,1 MB) |
| Fase 7 — Evolução livre (`fases/fase-7-evolucao-livre/cliente`) | 236 | Passou no CI `46305808114` |
| **Total na `main`** | **1.053** | **Todas as suítes verdes no CI `46305808114`** |

*(Observação de honestidade técnica: localmente no Windows sob caminho com acento — `3º Semestre/último_jogo` — o
`TestWorker` do Gradle 8.7 em módulos libGDX apresenta `ClassNotFoundException`; no Linux do GitHub Actions todas as
fases de 2 a 7 e o build do APK passam sem falhas.)*

No servidor Spring Boot, `JwtServiceTest`, `AuthControllerTest`, `PartidaControllerTest`, `RankingControllerTest` e
`RespostaNaoVazaSenhaTest` cobrem cadastro, hash BCrypt, conflito (`409`), validação (`400`), autenticação JWT (`401`),
isolamento do histórico `/api/partidas/minhas`, ordenação/desempate/teto de 50 do `/api/ranking` e não vazamento de
senhas ou hashes.

---

## 4. Dificuldades, limitações e melhorias futuras

### Principais dificuldades enfrentadas
- Integração paralela entre três frentes (domínio console, cliente 3D libGDX e servidor Spring Boot 4.1.2/Gradle 9.8.2)
  em prazo curto, exigindo contratos explícitos (`CONTRATO_DOMINIO.md` e `CONTRATO_API.md`).
- Ajuste do repositório para o padrão 100% Java (`tools/Verificar.java` e `tools/audio/GeradorDeSons.java`, PR `#49`)
  e erro temporário `429` do Maven Central no CI do PR `#51` (resolvido via re-run).
- Ausência de Android SDK instalado localmente, superada pela compilação do `android-debug.apk` no GitHub Actions.

### Limitações conhecidas
1. **Desacoplamento parcial entre 3D e `SessaoDeJogo`:** o jogo 3D executa suas regras em `domain/{mundo,jogo,historia}`;
   as regras de `SessaoDeJogo` (console) permanecem no projeto e testadas, mas ainda não comandam a tela — a ligação
   entre as duas hoje acontece pelo ranking (`PonteDoRanking`).
2. **APK não testado em celular:** o `android-debug.apk` (~22,1 MB) foi gerado no CI e baixado, porém não foi instalado
   nem executado em aparelho físico ou emulador Android.
3. **Sem validação anti-trapaça no servidor:** o servidor não executa a simulação do jogo, logo não valida se a
   pontuação enviada pelo cliente corresponde a uma partida legítima (valida apenas autenticação, enums e faixas).
4. **Chefão e aliens sem animação de membros:** os modelos 3D usam pose de repouso com movimento de quique, balanço e
   escala aplicados por código.
5. **Concentração de commits no fim:** grande parte dos commits e merges ocorreu nos dias 28 e 29/11/2026.

### Melhorias futuras
- Unificar o loop de jogabilidade 3D sobre `SessaoDeJogo` para eliminar regras duplicadas.
- Testar e ajustar o APK em dispositivos Android físicos, incluindo seleção de armas e clima da Fase 7.
- Adicionar animações esqueléticas aos aliens e ao chefão, e cache de dependências Gradle no CI.

---

## 5. Participação da equipe e status das issues

Dados extraídos diretamente de `git shortlog -sn --no-merges origin/main` (em 29/11/2026, commit `441eba8`) e das 42
issues do repositório (**41 concluídas e fechadas** no GitHub Project `#1`; **1 em andamento**, `#39`):

| Integrante | Commits (`--no-merges` na `main`) | Issues e entregas registradas |
|---|---:|---|
| **Miguel** (`Miguelitio` / `@MiguelitioDev`) | 44 | Assets 3D e retratos (`#15`, `#16`), Fase 3 libGDX (`#18`, `#19`), Fase 4 3D (`#20`–`#26`), Fase 5 cliente HTTP (`#32`), Fase 6 Android/toque (`#33`, `#34`) e Fase 7 evolução livre (`#36`–`#38`, PR `#58`) — todas fechadas e na `main`. |
| **Carlos Levir** (`Carlos Levir` / `@carloslevi00-lang`) | 26 | Gestão, Kanban, milestones e backlog (`#1`, `#2`), áudio sintetizado (`#17`), padronização 100% Java (`PR #49`), servidor Spring Boot + testes + docs da API (`#27`–`#31`), CI de APK debug (`#35`, PR `#59`) e documentação final (`#14`, `#40`–`#42`, PR `#60`) — todas fechadas e na `main`. |
| **Lucas Bandeira** (`lucas bandeira` / `@LucasBandeiraa`) | 7 | Fase 0 núcleo e sistemas no console (`#3`–`#8`), Fase 1 refatoração em camadas, padrões e `docs/decisoes.md` (`#9`–`#11`) e Fase 2 Gradle Wrapper + 87 testes JUnit (`#12`, `#13`) — fechadas e na `main`; revisou e mergeou os PRs `#58`, `#59` e `#60`; issue `#39` (auditoria final) em andamento. |

## 6. Créditos de terceiros (CC BY 4.0)

- **"Astronauta"** — Duvan-R (CC BY 4.0, alterado: esqueleto de 15 ossos, máscara de cor e versão leve).
- **Músicas "Starfire", "Aurora" e "Eyes In The Void"** — Scott Buckley (`https://www.scottbuckley.com.au`, CC BY 4.0).
- Demais assets em domínio público (CC0 — Kenney, Quaternius, KayKit, ambientCG) listados em [docs/ASSETS.md](ASSETS.md) e [docs/ASSETS_AUDIO.md](ASSETS_AUDIO.md).
