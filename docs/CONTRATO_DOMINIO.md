# Contrato do domínio e da aplicação (Lucas implementa, Miguel consome)

**Os nomes abaixo são obrigatórios e exatos** (pacote, tipo, método, campo, valor de enum). Classes internas extras são livres; o que está aqui é a única superfície que o 3D usa. Regras e números do jogo: `DESIGN_DO_JOGO.md` + tabela "Regras numéricas". Mudou algo → issue, aviso aos dois e atualização deste arquivo no mesmo PR.

Pacote raiz: `br.unifor.resgateorbital` · subpacotes `domain`, `application`, `infrastructure` (Lucas), `console` (Lucas, fases 0 a 2), `gdx` (Miguel, fases 3+).

## Convenções físicas
- Unidades **metros, segundos, graus**; `y` é altura. Mapa de superfície quadrado de **200 m** (±100). `orientacaoGraus` em torno de `y`: 0° olha para −Z, positivo = anti-horário visto de cima.
- A simulação só avança por `atualizar(deltaSegundos)`. Console: passo fixo 0,05 s. 3D: `delta` do frame limitado a 0,05 s por chamada.

## domain
```java
public record Vetor3(float x, float y, float z) {
    public static final Vetor3 ZERO = new Vetor3(0, 0, 0);
    public Vetor3 mais(Vetor3 o); public Vetor3 menos(Vetor3 o); public Vetor3 vezes(float k);
    public float comprimento(); public float distancia(Vetor3 o);
}
public enum TipoDeLocal { REGIAO_MARTE, LUA, ESTACAO }
public enum Local {
    BASE_ARES, OLYMPUS_MONS, VALLES_MARINERIS, POLO_SUL, PLANICIE_HELLAS, FOBOS, DEIMOS, ESTACAO_ORBITAL;
    public TipoDeLocal tipo(); public String nomeExibicao();
    public float gravidade(); public float velocidadeDePulo(); public float atrito(); public float arrastoDaNave();
    public float distanciaDeViagem(); public boolean exigeAncoragem(); public boolean oxigenioIlimitadoDosResgatados();
}
public enum Dificuldade { FACIL, NORMAL, DIFICIL }
public enum EstadoJogador { A_PE, NA_NAVE, PILOTANDO, POUSADO }
public enum TipoPassageiro { PROFESSOR(100), ENGENHEIRO(50), ASTRONAUTA(30), CIENTISTA(60); public int pontos(); }
public enum CondicaoPassageiro { BEM, FERIDO, HIPOTERMIA, SEM_OXIGENIO }
public enum SituacaoPassageiro { AGUARDANDO, ACOMPANHANDO, A_BORDO, PERDIDO }
public enum TipoMissao { TRANSPORTE, RESGATE, EVACUACAO }
public enum EtapaDaMissao { DECOLAGEM, DESLOCAMENTO, ATERRISSAGEM, EMBARQUE, RETORNO }
public enum Imprevisto {
    FALHA_NO_MOTOR, TEMPESTADE_DE_POEIRA, CHUVA_DE_ASTEROIDES, POEIRA_NOS_SENSORES, QUEDA_DE_ROCHAS,
    DESLIZAMENTO, PERDA_DE_COMUNICACAO, VAZAMENTO_DE_COMBUSTIVEL, PASSAGEIRO_FERIDO, FRIO_EXTREMO
}
public enum Melhoria { TANQUE, CASCO, TREM_DE_POUSO, AQUECEDOR; public int custo(int proximoNivel); }
public enum TipoDeObjeto { GERADOR_CO2, ROVER, ASTEROIDE, ROCHA }
public interface Terreno { float alturaEm(float x, float z); float tamanho(); }                 // tamanho() = 200
public final class TerrenoPorSemente implements Terreno { public TerrenoPorSemente(long semente, Local local); }
```
`TerrenoPorSemente` é determinístico e é a **única** fonte de altura do chão. Relevo (m): Base Ares 0–5, Olympus Mons 0–18, Valles Marineris 0–14, Polo Sul 0–6, Hellas 0–4, Fobos 0–8 (crateras), Deimos 0–6 (crateras), Estação 0 (plano).

## application
```java
public sealed interface Acao {
    record Mover(float frente, float lateral) implements Acao {}    // -1..1
    record Girar(float graus) implements Acao {}
    record Correr(boolean ativo) implements Acao {}
    record Pular() implements Acao {}
    record AlternarNave() implements Acao {}                         // entrar/sair, perto da nave
    record DecolarOuPousar() implements Acao {}
    record Impulso(float intensidade) implements Acao {}             // 0..1, pilotando
    record Ancorar() implements Acao {}                              // luas e estação
    record Resgatar() implements Acao {}
    record Atacar() implements Acao {}                               // golpe corpo a corpo, A_PE
    record Interagir() implements Acao {}                            // gerador, rover, conserto, NPC
}
public sealed interface EventoJogo {
    record EtapaMudou(EtapaDaMissao etapa) implements EventoJogo {}
    record EstadoMudou(EstadoJogador de, EstadoJogador para) implements EventoJogo {}
    record NaveDecolou() implements EventoJogo {}
    record NavePousou(int dano) implements EventoJogo {}
    record NaveAncorada() implements EventoJogo {}
    record NaveNaoAncorada() implements EventoJogo {}
    record NaveDanificada(int dano, int casco) implements EventoJogo {}
    record SemCombustivel() implements EventoJogo {}
    record CombustivelColetado(float quantidade) implements EventoJogo {}
    record DadosColetados(int roverId) implements EventoJogo {}
    record PassageiroResgatado(int id, TipoPassageiro tipo) implements EventoJogo {}
    record PassageiroPerdido(int id) implements EventoJogo {}
    record JogadorDanificado(int dano, int vidaRestante) implements EventoJogo {}
    record JogadorCambaleou() implements EventoJogo {}
    record AlienDerrotado(int id) implements EventoJogo {}
    record ImprevistoIniciado(Imprevisto imprevisto) implements EventoJogo {}
    record ImprevistoEncerrado(Imprevisto imprevisto) implements EventoJogo {}
    record Anoiteceu() implements EventoJogo {}
    record Amanheceu() implements EventoJogo {}
    record Fala(String personagem, String chave) implements EventoJogo {}   // texto fica na apresentação
    record MissaoConcluida(int pontuacao, int creditos) implements EventoJogo {}
    record MissaoFalhou(String motivo) implements EventoJogo {}      // "vida", "casco", "combustivel", "evacuacao"
}
public enum StatusPartida { EM_ANDAMENTO, VITORIA, DERROTA, ABORTADA }
public record JogadorVisao(Vetor3 posicao, Vetor3 velocidade, float orientacaoGraus, EstadoJogador estado,
                           int vida, int vidaMaxima, float oxigenio, boolean cambaleando) {}
public record NaveVisao(Vetor3 posicao, Vetor3 velocidade, float orientacaoGraus, float combustivel,
                        float combustivelMaximo, int casco, int cascoMaximo, float energia, boolean ancorada,
                        float distanciaRestante) {}
public record PassageiroVisao(int id, TipoPassageiro tipo, Vetor3 posicao, CondicaoPassageiro condicao,
                              SituacaoPassageiro situacao, float oxigenio) {}          // oxigenio -1 = ilimitado
public record AlienVisao(int id, Vetor3 posicao, float orientacaoGraus, int vida, boolean vivo) {}
public record ObjetoVisao(int id, TipoDeObjeto tipo, Vetor3 posicao, boolean ativo) {}
public record VisaoDaPartida(Local local, Dificuldade dificuldade, long semente, TipoMissao tipoMissao,
                             EtapaDaMissao etapa, JogadorVisao jogador, NaveVisao nave,
                             List<PassageiroVisao> passageiros, List<AlienVisao> aliens, List<ObjetoVisao> objetos,
                             Set<Imprevisto> imprevistos, boolean noite, boolean mapaRevelado,
                             int pontuacao, float tempoDecorrido, StatusPartida status) {}   // coleções imutáveis
public record OfertaDeMissao(int id, TipoMissao tipo, Local local, int creditos, String chaveFala) {}
public record ResultadoDaMissao(StatusPartida status, int pontuacao, int creditos, int resgatados,
                                float duracaoSegundos) {}
public final class SessaoDeJogo {
    public static SessaoDeJogo nova(OfertaDeMissao oferta, Dificuldade dificuldade, Map<Melhoria,Integer> melhorias, long semente);
    public SessaoDeJogo(OfertaDeMissao oferta, Dificuldade dificuldade, Map<Melhoria,Integer> melhorias, long semente,
                        java.util.Random random);                    // testes
    public void executar(Acao acao);
    public void atualizar(float deltaSegundos);
    public VisaoDaPartida visao();            // snapshot imutável; a tela NUNCA altera estado
    public ResultadoDaMissao resultado();     // só com status diferente de EM_ANDAMENTO
    public Terreno terreno();
    public void aoEvento(java.util.function.Consumer<EventoJogo> ouvinte);
    public void abortar();
}
public enum StatusCampanha { EM_ANDAMENTO, VITORIA, DERROTA }
public record ProgressoDaCampanha(int creditos, Map<Melhoria,Integer> melhorias, Set<Local> locaisConcluidos,
                                  int missoesFracassadas) {}
public final class Campanha {
    public Campanha(ProgressoRepository repositorio);
    public ProgressoDaCampanha progresso();
    public StatusCampanha status();
    public List<OfertaDeMissao> ofertas();                      // determinístico para o mesmo progresso
    public boolean comprar(Melhoria melhoria);                  // false se faltar crédito ou nível máximo
    public void concluir(OfertaDeMissao oferta, ResultadoDaMissao resultado);
    public void reiniciar();
}
// infrastructure (Lucas): RankingLocalJson(java.io.File) implements RankingRepository
//                         ProgressoLocalJson(java.io.File) implements ProgressoRepository
public interface ProgressoRepository { ProgressoDaCampanha carregar(); void salvar(ProgressoDaCampanha progresso); }
public interface RankingRepository { List<EntradaRanking> top(int limite); void registrar(EntradaRanking entrada); }
public record EntradaRanking(String jogador, int pontuacao, Dificuldade dificuldade, Local local, TipoMissao tipoMissao,
                             java.time.Instant registradaEm) {}
```

## Regras numéricas (em constantes nomeadas no domínio)
| Item | Valor |
|---|---|
| `Local` (gravidade; pulo; atrito; arrasto; viagem; ancora; O₂ ilimitado) | BASE_ARES 3,7; 4,5; 1,0; 0,8; 300; não; sim · OLYMPUS_MONS 3,7; 4,5; 1,0; 0,8; 600; não; sim · VALLES_MARINERIS 3,7; 4,5; 1,0; 0,8; 600; não; sim · POLO_SUL 3,7; 4,5; 0,35; 0,8; 700; não; sim · PLANICIE_HELLAS 3,7; 4,5; 1,0; 0,8; 600; não; sim · FOBOS 1,0; 2,8; 0,8; 0,1; 900; sim; não · DEIMOS 0,7; 2,4; 0,8; 0,1; 1500; sim; não · ESTACAO_ORBITAL 0,5; 2,0; 0,9; 0,05; 750; sim; não |
| Andar | máx 5 m/s (×1,6 correndo); chega ao máximo em 0,25 s × (1/atrito); freia no mesmo ritmo |
| Tropeço | pousar com velocidade vertical > 6 m/s: 0,8 s sem comando (`cambaleando`) |
| Passageiro ferido acompanhando | velocidade do jogador × 0,7 |
| Vida / oxigênio do jogador | 100 / 100; fora da nave O₂ −0,5/s; sem O₂ vida −5/s; dentro da nave O₂ +10/s |
| O₂ dos passageiros (luas e estação) | 180 s; ao chegar a 0: `SEM_OXIGENIO`; 60 s depois: `PERDIDO` |
| Alcance resgatar / interagir / entrar na nave | 2,5 m / 3 m / 4 m |
| Combustível / casco / energia máximos | 100 / 100 / 100 (+25 por nível de TANQUE e de CASCO) |
| Decolagem | custa `(10 + 0,5 × pessoasABordo) × gravidade × 0,2` |
| Voo | sem gravidade; `Impulso` acelera até 25 m/s; `Mover.frente` sobe/desce 8 m/s; `Mover.lateral` gira 60°/s; consome 1,0/s × intensidade; velocidade ×(1 − arrasto × delta); altura terreno+3 a 120 m |
| DESLOCAMENTO e RETORNO | `distanciaRestante` começa em `distanciaDeViagem()`, diminui com a velocidade; chega a 0 → próxima etapa. Asteroides: a cada 2 s (1 s na chuva); colisão −10 casco |
| Pousar | `DecolarOuPousar` com altura ≤ terreno+3 m; velocidade ≤ 8 m/s sem dano; acima: dano `(v − 8) × 4` (×0,5/nível de TREM_DE_POUSO); Polo Sul limite 5 m/s |
| Ancorar | luas/estação: sem `Ancorar`, `AlternarNave` para sair gera `NaveNaoAncorada` e nada acontece |
| Dia e noite | ciclo 240 s (150 dia, 90 noite); noite em região de Marte: energia −1/s; Polo Sul: −0,5/s sempre; AQUECEDOR ×0,5/nível; sem energia fora da nave: vida −3/s; de dia, pousada: +0,5/s |
| Geradores / rovers | 3 geradores (+25 combustível, recarga 30 s); 1 rover (revela mapa, +50 créditos) |
| Aliens | FACIL 3 · NORMAL 5 · DIFICIL 8 em superfície (Estação 0); dano 10 por contato (≤ 1,5 m), recarga 1 s, vida 30 |
| `Atacar` | 15 de dano a aliens ≤ 2,5 m, recarga 0,6 s; derrotado: +10 pontos |
| Passageiros | TRANSPORTE 2 · RESGATE 3 · EVACUACAO 5 (inclui 1 Professor em RESGATE; Cientistas obrigatórios em DEIMOS) |
| Imprevistos | chance por etapa FACIL 20% · NORMAL 35% · DIFICIL 50%; no máximo 1 ativo por etapa; efeitos em `DESIGN_DO_JOGO.md` §7 |
| Fracasso | vida 0, casco 0, sem combustível sem gerador alcançável, ou EVACUACAO com passageiro `PERDIDO` |
| Sucesso | no fim do RETORNO com todos os obrigatórios a bordo (TRANSPORTE/RESGATE: ao menos 1; EVACUACAO: todos) |
| Pontuação | soma dos `pontos()` a bordo + 10 por alien + `floor(combustível)` − `floor(tempo/10)`, mínimo 0 |
| Créditos | base do tipo (100/150/200) + pontos dos passageiros ÷ 2 + 50 por rover; fracasso: 0 |
| Campanha | créditos iniciais 100; melhorias nível 1 = 150, nível 2 = 300; vitória: os 8 locais concluídos; derrota: 3 fracassos; reparo é automático na base |

## Estados e etapas (única fonte de verdade)
```
Etapas: DECOLAGEM --decolar--> DESLOCAMENTO --distância 0--> ATERRISSAGEM --pousar--> EMBARQUE
        EMBARQUE --jogador a bordo e DecolarOuPousar--> RETORNO --distância 0--> resultado
A missão começa com o jogador NA_NAVE na base, etapa DECOLAGEM.
NA_NAVE|POUSADO --DecolarOuPousar--> PILOTANDO (gasta combustível; sem combustível: SemCombustivel)
PILOTANDO --DecolarOuPousar (baixo)--> POUSADO (só nas etapas ATERRISSAGEM em diante)
POUSADO|NA_NAVE --AlternarNave--> A_PE (em EMBARQUE; luas e estação exigem ancorar)
A_PE --AlternarNave (≤ 4 m)--> NA_NAVE (acompanhantes embarcam: PassageiroResgatado já emitido no Resgatar)
```
Ação inválida no estado atual **não muda nada e não lança exceção**. Aleatoriedade sempre via `Random` injetado; `nova(...)` cria `new Random(semente)` na borda. Padrões (Strategy, State, Command, Observer, Factory, Port & Adapter) ficam livres dentro do domínio, com motivo em `docs/decisoes.md`.

## Extensões da Fase 7
_(a preencher pelo Lucas no L4, no mesmo PR das regras. O Miguel só consome o que estiver aqui.)_
