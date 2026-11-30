# Padrões e princípios aplicados

Cada linha aponta o arquivo e o problema que o padrão resolve. Os caminhos curtos partem de
`.../src/main/java/br/unifor/resgateorbital/` na Fase 2 (console), na Fase 7 (jogo 3D) ou no servidor da Fase 5.

| Padrão ou princípio | Onde | Problema resolvido |
|---|---|---|
| **Strategy** | Fase 2, `domain/ObjetivoDeResgate` | A vitória muda com o tipo de missão (evacuação exige todos). A sessão pergunta ao objetivo, sem `if` repetido. |
| **State** | Fase 2, `application/SessaoDeJogo.EstadoDaSessao` | A pé, na nave, pilotando e pousado atualizam coisas diferentes; cada estado tem o próprio `atualizar`. |
| **Command** | Fase 2, `application/Acao` (interface selada com records) | Console, teclado e testes mandam o mesmo pedido à sessão; a entrada não conhece as regras. |
| **Observer** | Fase 2, `application/EventoJogo` e `SessaoDeJogo.aoEvento` | Quem mostra mensagens ou toca sons reage a eventos sem a sessão conhecer a tela. |
| **Factory** | Fase 2, `SessaoDeJogo.nova` e `ObjetivoDeResgate.para` | Concentra a montagem determinística (mesma semente, mesma partida) e a escolha do objetivo. |
| **Port & Adapter** | Fase 7, `application/RankingGlobal` → `infrastructure/RankingGlobalHttp`; `RankingRepository` → `RankingLocalJson` | O jogo depende de uma interface; HTTP e arquivo podem mudar ou falhar sem tocar nas regras. |
| **Adapter** | Fase 7, `application/PonteDoRanking` | Traduz os nomes da história (texto) para os tipos do contrato de ranking. |
| **Information Expert** | Fase 7, `domain/jogo/Arsenal`, `Chefao`, `Veiculo` | Quem guarda carga, vida ou velocidade é quem decide o que fazer com elas. |
| **Controller** | Fase 7, `gdx/Jogo`; servidor, `controller/*Controller` | Recebem a entrada e delegam: `Jogo` coordena as regras; os controladores REST chamam os serviços. |
| **Low Coupling** | `domain/` e `application/` de todas as fases | Nenhuma classe de regra importa `com.badlogic` (conferido por `tools/Verificar.java`). |
| **Polymorphism** | Fase 2, constantes de `ObjetivoDeResgate` e `EstadoDaSessao` | Cada constante sobrescreve o comportamento, no lugar de um `switch` espalhado. |
| **DTO** | Servidor, `dto/` (records) | A API recebe e devolve records validados; entidades JPA não saem nas respostas. |

## Trechos

**Strategy** (`domain/ObjetivoDeResgate.java`):

```java
public enum ObjetivoDeResgate {
    AO_MENOS_UM {
        @Override public boolean cumprido(long aBordo, int total) { return aBordo > 0; }
    },
    TODOS {
        @Override public boolean cumprido(long aBordo, int total) { return aBordo > 0 && aBordo == total; }
    };

    public abstract boolean cumprido(long aBordo, int total);
}
```

**State** (`application/SessaoDeJogo.java`):

```java
private enum EstadoDaSessao {
    A_PE {
        @Override void atualizar(SessaoDeJogo sessao, float dt) { sessao.atualizarJogador(dt); }
    },
    PILOTANDO {
        @Override void atualizar(SessaoDeJogo sessao, float dt) { sessao.atualizarNave(dt); }
    };
    // NA_NAVE e POUSADO seguem o mesmo formato.
    abstract void atualizar(SessaoDeJogo sessao, float dt);
}
```

**Port** (`application/RankingGlobal.java`):

```java
public interface RankingGlobal {
    CompletableFuture<Void> entrar(String usuario, String senha);
    CompletableFuture<List<PosicaoGlobal>> top(int limite);
    // cadastro, sessão e registro de partida no arquivo completo
}
```

**DTO com validação** (`servidor/dto/PartidaRequest.java`):

```java
public record PartidaRequest(@NotNull Dificuldade dificuldade, @NotNull Local local,
        @NotNull TipoMissao tipoMissao, @NotNull @Min(0) Integer pontuacao,
        @NotNull @Min(0) Integer passageirosResgatados, @NotNull @Min(1) Integer duracaoSegundos) {
}
```

(As mensagens de erro de cada campo foram omitidas no trecho.)

## Onde o desenho ainda pode melhorar

- `SessaoDeJogo` concentra muitas regras em um único arquivo.
- `gdx/Jogo` acumula coordenação, entrada e roteiro das missões.
- O jogo 3D usa as regras de `domain/{mundo,jogo,historia}`; `SessaoDeJogo` não comanda a tela.
