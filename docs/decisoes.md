# Decisões da Fase 1

## Objetivo e evidência

Separar entrada/saída, coordenação do jogo, valores do domínio e arquivos locais, preservando o comportamento observado na Fase 0. Esta fase não altera o contrato publicado em `CONTRATO_DOMINIO.md`: implementa os pacotes que ele já define.

Validação executada com Java 17: todos os fontes compilados, 33 tipos públicos carregados nos pacotes do contrato e assinaturas de sessão, campanha e adaptadores conferidas. Os exemplos de núcleo (semente 42, NORMAL, sem imprevistos) e campanha (semente 73, DIFÍCIL, com imprevistos) foram executados duas vezes; cada saída coincide com o arquivo copiado da Fase 0.

Essa evidência cobre os roteiros e a superfície pública; não representa uma prova de todas as combinações de regra, dificuldade, local e evento. Os números de jogabilidade herdados continuam sendo os da implementação da Fase 0. Os testes da Fase 2 devem explicitar os casos que protegem.

## Antes

```mermaid
flowchart LR
    Entrada[Terminal] --> Main[Main: opções, console, campanha e arquivos]
    Main --> Sessao[SessaoDeJogo: comandos e simulação]
    Main --> Json[Arquivos JSON]
    Sessao --> Valores[domain: valores e alguns DTOs e portas]
```

## Depois

```mermaid
flowchart LR
    Main[Main: ponto de entrada] --> Console[console.ConsoleJogo]
    Console --> Aplicacao[application: sessão e campanha]
    Console --> Adaptadores[infrastructure: adaptadores JSON]
    Adaptadores --> Portas[application: portas e DTOs]
    Aplicacao --> Portas
    Aplicacao --> Dominio[domain: valores, terreno e objetivo]
    Adaptadores --> Arquivos[Arquivos locais]
```

O console cria os adaptadores na borda. A campanha depende de `ProgressoRepository`; o domínio não importa aplicação, infraestrutura, console nem libGDX.

## Padrões adotados

Todos os caminhos abaixo ficam sob `fases/fase-1-refatoracao/src/main/java/br/unifor/resgateorbital/`.

| Padrão | Onde aparece | Problema resolvido | Custo e limite |
|---|---|---|---|
| Strategy | `domain/ObjetivoDeResgate.java`, `cumprido`, usado em `SessaoDeJogo.concluir` | Evacuação exige todos; os demais tipos exigem ao menos um. A sessão consulta o objetivo escolhido na criação. | Um enum adicional com duas implementações; sem fábrica genérica ou hierarquia por missão. |
| State | `application/SessaoDeJogo.java`, enum privado `EstadoDaSessao` e `atualizarPasso` | Encaminha cada passo para nave, jogador ou recuperação de O₂ conforme o estado. | Enum interno alinhado aos nomes de `EstadoJogador`; transições continuam na sessão para preservar a API e os eventos. |
| Command | `application/Acao.java` e `SessaoDeJogo.executar` | Interface envia intenções sem alterar diretamente a simulação. | Ações são records imutáveis; o controlador interpreta cada comando. Não há undo nem fila, pois não são requisitos. |
| Observer | `application/EventoJogo.java`, `aoEvento` e `emitir` | Permite apresentar o que aconteceu sem introduzir texto ou dependência de console nas regras. | Notificação síncrona; um ouvinte não deve bloquear nem lançar exceções. Lista é copiada antes de notificar. |
| Factory | `SessaoDeJogo.nova` | Centraliza a criação determinística com `new Random(semente)`; o construtor público recebe Random para testes. | Método estático, sem uma classe de fábrica adicional. |
| Port & Adapter | `application/ProgressoRepository.java`, `RankingRepository.java`, `infrastructure/*LocalJson.java` | Código de campanha e tipos de transferência não dependem do formato de arquivo. | Duas portas justificadas pela fronteira de persistência; adaptadores são criados no console. |

## Princípios e responsabilidades

- **Information Expert:** `Local` conhece seus parâmetros físicos, `TipoPassageiro` conhece seus pontos e `Melhoria` conhece os preços.
- **Controller:** `SessaoDeJogo` coordena comandos, atualização e eventos; `Campanha` coordena progresso e compras.
- **Low Coupling:** `application` não importa console, infraestrutura ou libGDX; persistência e apresentação se conectam por portas, ações, eventos e visões.
- **Polymorphism:** estados e objetivos executam comportamentos por implementação, sem o console decidir regras.
- **DTO:** `VisaoDaPartida` e seus records transportam dados; as listas, mapas e conjuntos públicos são copiados para preservar snapshots.

## Mudanças por responsabilidade

- `Main` delega ao console. Não participa de fórmulas, arquivos ou decisões de partida.
- A antiga lógica de terminal está em `console.ConsoleJogo`, mantendo comandos e textos dos exemplos.
- `OfertaDeMissao`, `ResultadoDaMissao`, `StatusPartida`, `StatusCampanha`, `ProgressoDaCampanha`, `EntradaRanking` e as portas residem em `application`, como exige o contrato.
- Estado e objetivo foram extraídos apenas onde há variação concreta. Entidades internas não ganharam serviços ou interfaces individuais.

## Qualidade estrutural

Comparação da origem Fase 0 com a Fase 1 (somente fontes Java de produção, mesmo comando SCC):

- Origem: 36 arquivos, 1.322 linhas de código, complexidade 418, ULOC 1.042, DRYness 0,73.
- Após refatoração: 38 arquivos, 1.369 linhas de código, complexidade 408, ULOC 1.069, DRYness 0,72.
- A complexidade absoluta diminuiu; o aumento de linhas e arquivos corresponde à separação do ponto de entrada e ao objetivo de resgate. O pequeno decréscimo de DRYness decorre das implementações de estado/objetivo e imports de fronteira, mantidos por clareza.

Comando usado na raiz: `scc --format wide -u -a -m <diretorio-de-fontes>`. Sem alteração dos filtros ou arquivos ignorados para favorecer métricas.

## Como reproduzir

Consulte o README da fase para `javac` e os dois roteiros. Na raiz:

```bash
bash tools/verificar.sh
bash tools/verificar-propriedade.sh lucas
```

A fase não contém Gradle; o Wrapper e JUnit são a atividade seguinte. Ranking e progresso usados na validação foram gravados em diretórios de trabalho separados.
