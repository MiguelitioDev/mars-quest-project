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

Opções: `--semente <n>`, `--local <Local>`, `--missao TRANSPORTE|RESGATE|EVACUACAO`, `--dificuldade FACIL|NORMAL|DIFICIL` e `--imprevistos sim|nao`. O parâmetro de imprevistos é aceito, mas os efeitos pertencem à etapa seguinte.

## Comandos

- `status`: mostra etapa, estado, combustível, casco e passageiros a bordo.
- `andar FRENTE LADO`, `virar GRAUS`, `correr on|off`, `pular`: controlam o astronauta.
- `decolar`, `pousar`, `impulso 0..1`, `avancar SEGUNDOS`: controlam o voo e o tempo da simulação.
- `sair`, `entrar`, `resgatar`, `atacar`, `interagir`, `ancorar`: ações na nave e na superfície.
- `ranking`: mostra os melhores resultados locais em `ranking.json`.
- `roteiro`: executa a missão RESGATE de exemplo; `ajuda` lista comandos; `fim` encerra.

## Regras e fluxo

O jogador começa dentro da nave, na base. O terreno depende da semente e do local. A nave precisa completar o deslocamento até o destino, pousar e embarcar pelo menos um passageiro nas missões Transporte/Resgate; Evacuação exige todos. O retorno conclui a missão. Ações inválidas para o estado atual não alteram a sessão. A camada de apresentação lê `visao()`, um snapshot imutável.

Vitórias são gravadas localmente no ranking JSON. A API online de ranking não faz parte desta etapa.

## Roteiro reproduzível

Na pasta `fases/fase-0-console`, a partir da raiz do repositório:

```sh
java -cp out br.unifor.resgateorbital.Main \
  --semente 42 --local BASE_ARES --missao RESGATE \
  --dificuldade NORMAL --imprevistos nao < exemplos/entrada-nucleo.txt
```

O comando pressupõe que você compilou para `out` conforme a seção anterior. A saída esperada está em `exemplos/saida-nucleo.txt`.

## Verificações

Na raiz do repositório:

```sh
bash tools/verificar.sh
bash tools/verificar-propriedade.sh lucas
```

O verificador de propriedade compara commits com a branch base; não inclui alterações ainda não commitadas.
