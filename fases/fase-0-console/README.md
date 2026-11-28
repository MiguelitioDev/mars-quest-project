# Fase 0 — Resgate Orbital no console

Missão em texto para Java 17. O fluxo usa cinco etapas: decolagem, deslocamento, aterrissagem, embarque e retorno.

## Compilar

Abra um terminal na pasta `fases/fase-0-console`:

```sh
javac -encoding UTF-8 -d out $(find src -name '*.java')
```

No PowerShell:

```powershell
$arquivos = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object FullName
javac -encoding UTF-8 -d out $arquivos
```

## Iniciar

```sh
java -cp out br.unifor.resgateorbital.Main \
  --semente 42 --local BASE_ARES --missao RESGATE \
  --dificuldade NORMAL --imprevistos nao
```

Opções: `--semente <n>`, `--local <Local>`, `--missao TRANSPORTE|RESGATE|EVACUACAO`, `--dificuldade FACIL|NORMAL|DIFICIL`, `--imprevistos sim|nao`, `--roteiro` (executa a missão de exemplo sem interação) e `--campanha` (abre o menu de campanha). Imprevistos começam ativos por padrão; use `--imprevistos nao` para uma partida sem eventos aleatórios.

## Comandos

- `status`: mostra etapa, estado e recursos atuais; `objetos` mostra geradores, rover e aliens; `mapa` mostra passageiros depois de recuperar os dados do rover.
- `andar FRENTE LADO`, `virar GRAUS`, `correr on|off`, `pular`: controlam o astronauta.
- `decolar`, `pousar`, `impulso 0..1`, `avancar SEGUNDOS`: controlam o voo e o tempo da simulação.
- `sair`, `entrar`, `resgatar`, `atacar`, `interagir`, `ancorar`: ações na nave e na superfície.
- `ranking`: mostra os melhores resultados locais em `ranking.json`.
- `roteiro`: executa a missão RESGATE de exemplo; `ajuda` lista comandos; `fim` encerra.
- `interagir` dentro da nave: corrige poeira nos sensores e vazamento de combustível; na Base Ares ou Estação Orbital também reabastece e repara.
- No menu de campanha: `jogar ID`, `comprar TANQUE|CASCO|TREM_DE_POUSO|AQUECEDOR`, `ofertas`, `status` e `fim`.

## Regras e fluxo

O jogador começa dentro da nave. O terreno depende da semente e do local. A nave precisa completar o deslocamento até o destino, pousar e embarcar pelo menos um passageiro nas missões Transporte/Resgate; Evacuação exige todos. O retorno conclui a missão. Ações inválidas para o estado atual não alteram a sessão. A camada de apresentação lê `visao()`, um snapshot imutável.

Combustível é gasto no voo e recuperado em geradores de CO₂. Oxigênio do jogador diminui fora da nave e se recupera dentro dela. Em Fobos, Deimos e na estação, passageiros aguardando também têm reserva de oxigênio. À noite, o aquecimento consome energia; sem energia, o jogador exposto perde vida. A energia recarrega durante o dia quando a nave está pousada, exceto na Planície de Hellas. Em luas e na estação, ancore antes de sair da nave.

As dez ocorrências possíveis são falha no motor, tempestade de poeira, chuva de asteroides, poeira nos sensores, queda de rochas, deslizamento, perda de comunicação, vazamento de combustível, passageiro ferido e frio extremo. A chance por etapa é 20% no Fácil, 35% no Normal e 50% no Difícil; cada local favorece os eventos listados para ele no design, e frio extremo só pode ocorrer à noite no Polo Sul. Eventos temporários encerram sozinhos; vazamento e sensores precisam de `interagir` de dentro da nave.

Ao recuperar um rover, o mapa de passageiros é revelado e a recompensa inclui 50 créditos. A campanha oferece três tipos de missão por local. Vitórias pagam créditos e registram o local; visitar todos os oito locais conclui a campanha. Três missões fracassadas encerram a campanha. Melhorias custam 150 créditos no nível 1 e 300 no nível 2. Tanque e casco aumentam 25 pontos por nível; trem de pouso e aquecedor reduzem o dano e o consumo de energia pela metade a cada nível. O progresso fica em `progresso.json`; `ranking.json` guarda pontuações locais no diretório de execução.

Vitórias são gravadas localmente no ranking JSON. A API online de ranking não faz parte desta etapa.

## Roteiro reproduzível

Na pasta `fases/fase-0-console`:

```sh
java -cp out br.unifor.resgateorbital.Main \
  --semente 42 --local BASE_ARES --missao RESGATE \
  --dificuldade NORMAL --imprevistos nao < exemplos/entrada-nucleo.txt
```

O comando pressupõe que você compilou para `out` conforme a seção anterior. A saída esperada está em `exemplos/saida-nucleo.txt`.

## Campanha

Compile na pasta `fases/fase-0-console` e inicie:

```sh
java -cp out br.unifor.resgateorbital.Main --campanha --reiniciar-campanha --semente 73 --dificuldade DIFICIL --imprevistos sim < exemplos/entrada-campanha.txt
```

O arquivo de entrada demonstra a escolha de missão, compra de melhoria após receber créditos e uma missão com imprevistos. O progresso é salvo automaticamente em `progresso.json` no diretório atual.

## Verificações

Na raiz do repositório:

```sh
bash tools/verificar.sh
bash tools/verificar-propriedade.sh lucas
```

O verificador de propriedade compara commits com a branch base; não inclui alterações ainda não commitadas.
