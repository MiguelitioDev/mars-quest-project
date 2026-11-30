# Relatório Técnico — Resgate Orbital

**Disciplina:** Projetos de Arquiteturas de Sistemas — **Grupo 04 (2026)**
**Integrantes:** Carlos Levir (`@carloslevi00-lang`), Lucas Bandeira (`@LucasBandeiraa`) e Miguel (`@MiguelitioDev`)
**Repositório:** https://github.com/MiguelitioDev/mars-quest-project
**Quadro Kanban:** https://github.com/users/carloslevi00-lang/projects/1
**Baixar e jogar:** https://github.com/MiguelitioDev/mars-quest-project/releases/tag/jogar

---

## 1. Arquitetura e decisões técnicas

O projeto evoluiu o jogo **Missão Marte Unifor** para **Resgate Orbital** em 8 fases independentes
(`fases/fase-0-console` a `fases/fase-7-evolucao-livre`), cada uma compilável isoladamente em **Java 17**.

As regras puras (`domain` e `application`) ficam separadas de interface (`console`, `gdx`, `lwjgl3`, `android`) e de
persistência e rede (`infrastructure` e `servidor/`):

```text
Console / libGDX (lwjgl3, android) ──► application (SessaoDeJogo, Campanha, portas) ──► domain (regras puras)
                                                │
                                                ▼
                                   infrastructure (JSON local / HttpURLConnection) ──► Servidor Spring Boot (REST + JWT + H2)
```

- **Independência de plataforma:** nenhuma classe de regra importa `com.badlogic.*`; `java tools/Verificar.java` e os
  testes de arquitetura conferem isso.
- **Um código, duas plataformas:** o módulo `core` é o mesmo no PC e no Android. `lwjgl3` abre a janela; `android`
  cria a Activity e liga os controles por toque. Os sombreadores são adaptados em tempo de execução.
- **Cliente HTTP compatível com Android:** `RankingGlobalHttp` usa `HttpURLConnection` em thread própria, com timeout
  de 4 s e retorno por `Gdx.app.postRunnable`, sem travar o desenho.
- **Servidor independente (Fase 5):** Spring Boot 4.1.2 com Gradle Wrapper 9.8.2, H2 em arquivo, senhas em BCrypt,
  JWT sem estado (`jjwt 0.12.6`) com segredo obrigatório em `MISSAOMARTE_JWT_SEGREDO` e DTOs nos controladores.
- **Entrega para jogar:** o GitHub monta a pasta de PC com executável (Java incluído) e o APK, abre o APK em um
  emulador, joga missões por roteiro e só então publica os arquivos.

### Exemplos de código

**1) Strategy no domínio** (`fases/fase-2-gradle/.../domain/ObjetivoDeResgate.java`):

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

**2) Porta para o servidor** (`.../application/RankingGlobal.java`, implementada por `RankingGlobalHttp`):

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

**3) Fronteira REST com DTO e validação** (`.../servidor/controller/PartidaController.java`):

```java
@PostMapping
@ResponseStatus(HttpStatus.CREATED)
public PartidaResponse registrar(@Valid @RequestBody PartidaRequest request, Authentication authentication) {
    return partidaService.registrar(authentication.getName(), request);
}
```

---

## 2. Padrões de projeto e princípios aplicados

| Padrão / princípio | Onde aparece | Problema resolvido |
|---|---|---|
| **Strategy** | `domain/ObjetivoDeResgate` | Condição de vitória por tipo de missão, sem `if` repetido. |
| **State** | `SessaoDeJogo.EstadoDaSessao` | Cada estado do jogador atualiza o que é seu. |
| **Command** | `application/Acao` | Console, teclado e testes enviam o mesmo pedido às regras. |
| **Observer** | `application/EventoJogo`, `aoEvento` | Mensagens e sons reagem sem as regras conhecerem a tela. |
| **Factory** | `SessaoDeJogo.nova` | Criação determinística por semente. |
| **Port & Adapter** | `RankingGlobal`, `RankingRepository`, `ProgressoRepository` | HTTP e arquivo trocáveis, com modo offline. |
| **GRASP / SOLID** | `Arsenal`, `Chefao` (Information Expert); `Jogo` e controladores REST (Controller) | Baixo acoplamento e responsabilidades verificáveis por testes. |

Trechos e limites do desenho: [padroes-aplicados.md](padroes-aplicados.md) e [decisoes.md](decisoes.md).

A **melhoria da equipe** (Fase 7) acrescenta três armas, ciborgues animados, chefão, clima, passageiros subindo a
rampa e abertura e finais animados em 3D: [melhoria.md](melhoria.md).

---

## 3. Testes realizados e resultados (29/11/2026)

Suítes executadas no Windows com Java 17, sem falhas:

| Módulo | Testes |
|---|---:|
| Fase 2 (`fases/fase-2-gradle`) | 99 |
| Fase 3 (`fases/fase-3-libgdx`) | 90 |
| Fase 4 (`fases/fase-4-interface-3d`) | 195 |
| Fase 5, servidor | 23 |
| Fase 5, cliente | 206 |
| Fase 6, cliente Android | 217 |
| Fase 7, cliente | 245 |
| Fase 7, servidor | 23 |
| **Total** | **1.098** |

- **Console (Fases 0 a 2):** os roteiros de exemplo das três fases produzem a mesma saída esperada.
- **Android:** o fluxo `jogar` do GitHub instala os APKs das Fases 6 e 7 em um emulador (API 30), joga missões por
  roteiro e confere que o jogo abre e desenha. Na [execução 46331128463](https://github.com/MiguelitioDev/mars-quest-project/actions/runs/46331128463) (29/11/2026), o APK da Fase 6 concluiu o capítulo 1, o da Fase 7 concluiu os capítulos 1 e 4, e os dois abriram sem erro.
- **Servidor:** os testes cobrem cadastro, hash BCrypt, conflito (`409`), validação (`400`), JWT (`401`), histórico
  isolado por usuário, ordenação e limite do ranking e não vazamento de senhas.
- **Auditoria:** buscas por segredos, dependências indevidas e entidades expostas em [auditoria.md](auditoria.md).

### Falhas encontradas pelos testes e corrigidas

| Onde | Falha | Como apareceu |
|---|---|---|
| Fases 0 a 2 | Pulo quase nulo (menor nas luas), jogador flutuando sobre o terreno, giro invertido, nave atravessando o chão, sem sair de novo da nave, golpe atingindo um só alien, Deimos sem cientista, ranking corrompido derrubando o console | Revisão por comportamento; 12 testes novos |
| Fases 6 e 7 | APK fechava ao abrir: expressão regular recusada pelo Android e efeito gráfico sem a extensão exigida | Emulador no GitHub |
| Fase 6 e 7 | Aspas e reticências viravam quadrados no celular | Capturas com a fonte do celular |
| Fase 7 | Carro preso em paredes invisíveis nas ladeiras; oxigênio insuficiente em um capítulo | Jogo por roteiro |

---

## 4. Dificuldades, limitações e melhorias futuras

### Principais dificuldades
- Três frentes em paralelo (console, cliente 3D e servidor) em prazo curto, o que exigiu contratos explícitos
  (`CONTRATO_DOMINIO.md` e `CONTRATO_API.md`).
- Padronização do repositório em Java e erro temporário `429` do Maven Central no CI, resolvido repetindo a execução.
- Sem Android SDK nos computadores: o APK compilava no GitHub, mas ninguém o abria. Só o teste em emulador mostrou
  que ele fechava.

### Limitações conhecidas
1. **Dois conjuntos de regras:** o jogo 3D usa `domain/{mundo,jogo,historia}`; `SessaoDeJogo` não comanda a tela e se
   liga ao 3D pelo ranking (`PonteDoRanking`). As correções do console não foram levadas para as cópias de
   `SessaoDeJogo` das Fases 3 a 7.
2. **Celular físico:** os APKs foram testados em emulador, não em aparelho. No celular ainda aparecem dicas de
   teclado e não há botão para mudar o clima.
3. **Sem proteção contra trapaça:** o servidor valida autenticação, tipos e faixas, não a partida.
4. **Servidor não publicado:** roda no computador da equipe.
5. **Prazo:** boa parte dos commits e merges ocorreu em 28 e 29/11, vários sem aprovação formal registrada.

### Melhorias futuras
- Unificar o jogo 3D sobre as regras de `SessaoDeJogo`.
- Ajustar o toque e o desempenho em aparelhos reais.
- Publicar o servidor e guardar o cache do Gradle no CI.

---

## 5. Participação dos integrantes

Dados de `git shortlog -sn --no-merges` em 29/11/2026 (commit `708b1f3`, antes dos commits de documentação):

| Integrante | Commits | Entregas |
|---|---:|---|
| **Miguel** | 59 | Assets 3D e retratos (#15, #16), Fases 3 e 4 (#18 a #26), cliente HTTP (#32), Android e toque (#33, #34), Fase 7 (#36 a #38). No fechamento: executável de PC e APK publicados, correções de Android, correções do console nas Fases 0 a 2 e documentos da auditoria (#39). |
| **Carlos Levir** | 29 | Gestão, Kanban e backlog (#1, #2), áudio (#17), padronização em Java, servidor Spring Boot, testes e API (#27 a #31), CI do APK (#35), documentação de entrega (#14, #40 a #42), retrospectiva e checklist. |
| **Lucas Bandeira** | 7 | Fase 0, núcleo e sistemas (#3 a #8), camadas, padrões e `decisoes.md` (#9 a #11), Gradle e a primeira suíte JUnit (#12, #13); merge dos PRs finais. |

## 6. Créditos de terceiros

- **"Astronauta"** — Duvan-R (CC BY 4.0, alterado: esqueleto de 15 ossos, máscara de cor e versão leve).
- **Músicas "Starfire", "Aurora" e "Eyes In The Void"** — Scott Buckley (`https://www.scottbuckley.com.au`, CC BY 4.0).
- Demais modelos, texturas e efeitos em CC0 (Kenney, Quaternius, KayKit, ambientCG):
  [ASSETS.md](ASSETS.md) e [ASSETS_AUDIO.md](ASSETS_AUDIO.md).
