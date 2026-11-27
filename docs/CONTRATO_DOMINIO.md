# Contrato do domínio e da aplicação (Lucas implementa, Miguel consome)

**Os nomes abaixo são obrigatórios e exatos** (pacote, classe, método, campo). Podem existir classes internas extras, mas o que está aqui é a única superfície que o 3D usa. Mudou algo → abrir issue, avisar os dois, atualizar este arquivo no mesmo PR.

Pacote raiz: `br.unifor.resgateorbital` · subpacotes `domain`, `application`, `infrastructure` (Lucas), `console` (Lucas, só nas fases 0 a 2), `gdx` (Miguel, fases 3+).

## Convenções físicas
- Unidades: **metros, segundos, graus**. `y` é a altura; `x` e `z` formam o plano. Mapa quadrado de **200 m**, centro em (0, 0), limites ±100.
- `orientacaoGraus` gira em torno de `y`; **0° olha para −Z**; positivo = anti-horário visto de cima (convenção do libGDX).
- A simulação avança só por `atualizar(deltaSegundos)`. O console usa passo fixo de **0,05 s**; o 3D usa o `delta` do frame (limitado a 0,05 s por chamada).

## domain
```java
public record Vetor3(float x, float y, float z) {
    public static final Vetor3 ZERO = new Vetor3(0, 0, 0);
    public Vetor3 mais(Vetor3 o); public Vetor3 menos(Vetor3 o); public Vetor3 vezes(float k);
    public float comprimento(); public float distancia(Vetor3 o);
}
public enum TipoPlaneta { LUA(1.6f), MARTE(3.7f), GIGANTE(14.0f); public float gravidade(); }   // m/s²
public enum Dificuldade { FACIL, NORMAL, DIFICIL }
public enum EstadoJogador { A_PE, NA_NAVE, PILOTANDO, POUSADO }
public enum TipoPassageiro { PROFESSOR(100), ENGENHEIRO(50), ASTRONAUTA(30); public int pontos(); }
public interface Terreno { float alturaEm(float x, float z); float tamanho(); }                  // tamanho() = 200
public final class TerrenoPorSemente implements Terreno { public TerrenoPorSemente(long semente, TipoPlaneta planeta); }
```
`TerrenoPorSemente` é **determinístico** (mesma semente + planeta = mesma altura) e é a **única** fonte de altura do chão; o 3D desenha a partir dele. Amplitude do relevo: LUA 0–6 m, MARTE 0–10 m, GIGANTE 0–4 m.

## application
```java
public sealed interface Acao {
    record Mover(float frente, float lateral) implements Acao {}   // -1..1
    record Girar(float graus) implements Acao {}
    record Pular() implements Acao {}
    record AlternarNave() implements Acao {}                        // entrar/sair (perto da nave)
    record DecolarOuPousar() implements Acao {}
    record Resgatar() implements Acao {}
    record Atacar() implements Acao {}                              // golpe corpo a corpo, só A_PE
    record Impulso(float intensidade) implements Acao {}            // 0..1, só pilotando
}
public sealed interface EventoJogo {
    record PassageiroResgatado(int id, TipoPassageiro tipo) implements EventoJogo {}
    record JogadorDanificado(int dano, int vidaRestante) implements EventoJogo {}
    record AlienDerrotado(int id) implements EventoJogo {}
    record EstadoMudou(EstadoJogador de, EstadoJogador para) implements EventoJogo {}
    record NaveDecolou() implements EventoJogo {}
    record NavePousou() implements EventoJogo {}
    record SemCombustivel() implements EventoJogo {}
    record MissaoConcluida(int pontuacao) implements EventoJogo {}
    record MissaoFalhou(String motivo) implements EventoJogo {}
}
public enum StatusPartida { EM_ANDAMENTO, VITORIA, DERROTA, ABORTADA }
public record JogadorVisao(Vetor3 posicao, Vetor3 velocidade, float orientacaoGraus, EstadoJogador estado,
                           int vida, int vidaMaxima, int passageirosNaMochila) {}
public record NaveVisao(Vetor3 posicao, float orientacaoGraus, float combustivel, float combustivelMaximo) {}
public record PassageiroVisao(int id, TipoPassageiro tipo, Vetor3 posicao, boolean resgatado) {}
public record AlienVisao(int id, Vetor3 posicao, float orientacaoGraus, int vida, boolean vivo) {}
public record VisaoDaPartida(TipoPlaneta planeta, Dificuldade dificuldade, long semente, JogadorVisao jogador,
                             NaveVisao nave, List<PassageiroVisao> passageiros, List<AlienVisao> aliens,
                             int pontuacao, float tempoDecorrido, StatusPartida status) {}   // listas imutáveis
public final class SessaoDeJogo {
    public static SessaoDeJogo nova(TipoPlaneta planeta, Dificuldade dificuldade, long semente);
    public SessaoDeJogo(TipoPlaneta planeta, Dificuldade dificuldade, long semente, java.util.Random random); // testes
    public void executar(Acao acao);
    public void atualizar(float deltaSegundos);
    public VisaoDaPartida visao();            // snapshot imutável; a tela NUNCA altera estado
    public Terreno terreno();
    public void aoEvento(java.util.function.Consumer<EventoJogo> ouvinte);
    public void abortar();
}
public interface RankingRepository { List<EntradaRanking> top(int limite); void registrar(EntradaRanking entrada); }
public record EntradaRanking(String jogador, int pontuacao, Dificuldade dificuldade, TipoPlaneta planeta, java.time.Instant registradaEm) {}
```

## Regras numéricas (iguais em todas as fases; ficam em constantes nomeadas no domínio)
| Item | Valor |
|---|---|
| Velocidade a pé | 5 m/s (×1,6 com corrida) |
| Pulo | velocidade vertical inicial 4,5 m/s; gravidade do planeta puxa para baixo |
| Vida do jogador | 100 |
| Alcance de resgate / de entrar na nave | 2,5 m / 4 m |
| Combustível máximo da nave | 100 |
| Custo de decolar | `gravidade × 2` (LUA 3,2 · MARTE 7,4 · GIGANTE 28) |
| Voo (PILOTANDO) | sem gravidade; `Impulso` define velocidade à frente até 25 m/s; `Mover.frente` sobe/desce até 8 m/s; `Mover.lateral` gira até 60°/s; consome 1,0/s × intensidade; altura entre terreno+3 m e 120 m |
| Pousar | `DecolarOuPousar` com altura ≤ terreno+3 m e velocidade ≤ 8 m/s → `POUSADO` |
| Aliens (quantidade) | FACIL 3 · NORMAL 5 · DIFICIL 8 |
| Alien (dano / recarga / vida) | 10 por contato (≤ 1,5 m), 1 s entre danos, 30 de vida |
| Ataque do jogador | `Atacar`: 15 de dano a todo alien a ≤ 2,5 m, recarga de 0,6 s; alien com vida 0 gera `AlienDerrotado` (+10 pontos) |
| Passageiros | 1 Professor + (FACIL 2 · NORMAL 3 · DIFICIL 4) alternando Engenheiro e Astronauta |
| Pontuação | soma dos `pontos()` dos resgatados + 10 por alien derrotado + `floor(combustível)` − `floor(tempo/10)`, mínimo 0 |

## Transições de estado (única fonte de verdade)
```
A_PE --AlternarNave (a ≤ 4 m da nave)--> NA_NAVE        NA_NAVE --AlternarNave--> A_PE
NA_NAVE|POUSADO --DecolarOuPousar--> PILOTANDO (gasta combustível; sem combustível: SemCombustivel e nada acontece)
   exceção: com o Professor na mochila, DecolarOuPousar a partir de NA_NAVE|POUSADO => VITORIA + MissaoConcluida
PILOTANDO --DecolarOuPousar (perto do chão e lento)--> POUSADO     POUSADO --AlternarNave--> A_PE
vida 0 => DERROTA + MissaoFalhou("vida")     abortar() => ABORTADA
```
Ação inválida no estado atual **não muda nada e não lança exceção**.

## Fora do contrato
Aleatoriedade sempre via `Random` injetado (o `nova(...)` cria `new Random(semente)` na borda). Strategy, State, Factory etc. ficam livres dentro do domínio, mas devem aparecer com motivo em `docs/decisoes.md`.

## Extensões da Fase 7
_(a preencher pelo Lucas no L4, no mesmo PR das regras: novos eventos, novos campos de visão e novas constantes da melhoria escolhida. O Miguel só consome o que estiver aqui.)_
