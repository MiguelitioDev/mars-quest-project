# Fase 1 — Regras em camadas

Refatoração da Fase 0 com Java 17. Os dois exemplos mantêm a mesma entrada e saída.

## Organização

- `domain`: valores e regras físicas independentes de interface e arquivos.
- `application`: sessão, campanha, ações, eventos, visões e portas de persistência.
- `infrastructure`: implementações locais de ranking e progresso em JSON.
- `console`: entrada, saída, apresentação e criação dos adaptadores.
- `Main`: ponto de entrada compatível com as fases anteriores.

Os tipos públicos seguem os pacotes e as assinaturas de [CONTRATO_DOMINIO.md](../../docs/CONTRATO_DOMINIO.md). As decisões são descritas em [decisoes.md](../../docs/decisoes.md).

## Compilar e jogar

No Git Bash, nesta pasta, com Java 17 no PATH:

```bash
javac -encoding UTF-8 -d out $(find src/main/java -name '*.java')
java -Dfile.encoding=UTF-8 -cp out br.unifor.resgateorbital.Main --semente 42 --local BASE_ARES --missao RESGATE --dificuldade NORMAL --imprevistos nao
```

No PowerShell:

```powershell
$fontes = Get-ChildItem src/main/java -Recurse -Filter *.java | ForEach-Object FullName
javac -encoding UTF-8 -d out $fontes
java '-Dfile.encoding=UTF-8' -cp out br.unifor.resgateorbital.Main --campanha
```

## Conferir equivalência

No Git Bash:

```bash
java -Dfile.encoding=UTF-8 -cp out br.unifor.resgateorbital.Main --semente 42 --local BASE_ARES --missao RESGATE --dificuldade NORMAL --imprevistos nao < exemplos/entrada-nucleo.txt > nucleo-real.txt
diff exemplos/saida-nucleo.txt nucleo-real.txt
java -Dfile.encoding=UTF-8 -cp out br.unifor.resgateorbital.Main --campanha --reiniciar-campanha --semente 73 --dificuldade DIFICIL --imprevistos sim < exemplos/entrada-campanha.txt > campanha-real.txt
diff exemplos/saida-campanha.txt campanha-real.txt
```

O exemplo de campanha reinicia `progresso.json`. Use uma pasta de execução separada para preservar seu jogo salvo. Ranking e progresso são escritos na pasta em que o comando é executado.

## Controles

`ajuda` lista os comandos. `andar FRENTE LADO`, `virar GRAUS`, `correr on|off` e `pular` movem o jogador; `decolar`, `pousar`, `impulso 0..1` e `avancar SEGUNDOS` controlam a nave e o tempo. Na superfície: `ancorar`, `sair`, `entrar`, `resgatar`, `interagir`, `atacar`, `mapa` e `objetos`. Na campanha: `jogar ID`, `comprar MELHORIA`, `ofertas`, `status` e `fim`.

A simulação avança apenas com `atualizar` (acionado por `avancar` ou pelo roteiro). As regras de jogabilidade são preservadas da Fase 0; esta fase reorganiza responsabilidades e a API. Ranking online e apresentação 3D pertencem a fases posteriores.

Na raiz do repositório:

```bash
bash tools/verificar.sh
bash tools/verificar-propriedade.sh lucas
```
