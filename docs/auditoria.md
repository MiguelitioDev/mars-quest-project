# Auditoria final (29/11/2026)

Verificações feitas no computador (Windows, Java 17) sobre a branch `jogar/entrega-final`.

## Resultados

| Verificação | Como | Resultado |
|---|---|---|
| Classes de regra sem libGDX | busca por `com.badlogic` em `domain/`, `application/` e `infrastructure/` | nenhum arquivo |
| Regra de jogo em controlador REST | leitura dos quatro controladores | delegam aos serviços |
| Entidade JPA na API | busca por import de entidade em `*Controller.java` | nenhuma; respostas usam records de `dto/` |
| Senhas no servidor | leitura de `AuthService` e `ConfiguracaoSeguranca` | `BCryptPasswordEncoder` (`encode` e `matches`) |
| Segredo do token | `application.properties` | vem de `MISSAOMARTE_JWT_SEGREDO`, sem valor padrão |
| Segredos no histórico | busca por atribuições de senha, token e chave em `git log --all -p` | só senhas fictícias em testes e exemplos do contrato |
| Arquivos sensíveis versionados | busca no histórico por `.env`, `local.properties`, bancos H2, chaveiros e `ranking.json` | nenhum |
| Senha ou token em log | busca em `*.java` fora dos testes | nenhum |
| Aleatoriedade e relógio nas regras da Fase 7 | busca por `new Random()`, `Instant.now()` e `currentTimeMillis` em `domain/` e `application/` | nenhum |
| Regras comuns | `java tools/Verificar.java` | `OK: verificações estáticas passaram.` |

## Testes

| Módulo | Testes | Falhas |
|---|---:|---:|
| Fase 2 | 99 | 0 |
| Fase 3 | 90 | 0 |
| Fase 4 | 195 | 0 |
| Fase 5, servidor | 23 | 0 |
| Fase 5, cliente | 206 | 0 |
| Fase 6, cliente | 217 | 0 |
| Fase 7, cliente | 245 | 0 |
| Fase 7, servidor | 23 | 0 |

Comando usado em cada pasta: `./gradlew cleanTest test`.

## Falhas de arquitetura ou comportamento encontradas

- Nove falhas de jogo no console (Fases 0 a 2), corrigidas com testes em `CorrecoesDeJogoTest`.
- APKs das Fases 6 e 7 fechavam ao abrir; corrigidos e testados em emulador.

## Pendências e o que não foi verificado

- `java tools/Verificar.java propriedade miguel` **falha**: o fechamento alterou arquivos que pertencem às outras
  frentes (console, documentos e CI).
- As cópias de `SessaoDeJogo` nas Fases 3 a 7 mantêm o comportamento antigo; elas não comandam o jogo 3D.
- Servidor não executado nesta auditoria além dos testes automáticos.
- Nenhum teste em celular físico.
