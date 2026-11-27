# M3 — Fase 4 (b): movimento elástico, nave e voo

**Objetivo:** andar, correr, pular com a gravidade de cada local, tropeçar; sair, ancorar, entrar, decolar, atravessar asteroides e pousar.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `feat/fase-04-jogabilidade`
- **Issues:** 21, 22
- **Entradas:** M2 mergeado.
- **Saídas exatas:**
  - em `core/src/main/java/br/unifor/resgateorbital/gdx/`: `EntradaDeTeclado` (WASD `Mover`, setas/mouse `Girar`, Shift `Correr`, Espaço `Pular`, E `AlternarNave`, F `DecolarOuPousar`, K `Ancorar`, G `Interagir`, C `Resgatar`, X `Atacar`, Q `Impulso`), `RenderizadorDaPartida`, `AnimacaoElastica` (achatar, esticar, balanço, tropeço), `CenaDeVoo` (deslocamento e retorno com asteroides), `CameraDeVoo`
  - testes `EntradaDeTecladoTest`, `AnimacaoElasticaTest`, `RenderizadorDaPartidaTest`
- **Só pode mexer em:** `fases/fase-4-interface-3d/` (`gdx/`, assets, testes `gdx`).
- **Verificação (rodar e colar a saída real):** `./gradlew test` · `./gradlew :lwjgl3:run --console=plain` (descrever o que apareceu; anexar print) com uma missão completa em Base Ares, Fobos e Polo Sul · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh miguel`
- **Parar e avisar se:** faltar nome no contrato (abrir issue para o Lucas).
- **Commits (mensagens exatas, nesta ordem):**
  1. `feat(gdx): entrada de teclado convertida em ações`
  2. `feat(gdx): personagem anda, corre e acompanha o terreno`
  3. `feat(gdx): animação elástica de pulo, pouso e tropeço`
  4. `feat(gdx): sair, ancorar e entrar na nave`
  5. `feat(gdx): decolagem e voo com asteroides`
  6. `feat(gdx): pouso com dano e câmera de voo`
  7. `test(gdx): entrada, animação e renderização`

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/miguel/M3-fase4b-movimento-e-voo.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Ligue a cena à SessaoDeJogo: a tela cria Acao e desenha VisaoDaPartida; física, colisão, inércia, gelo e tropeço vêm do domínio. Movimento divertido e elástico, mais leve que um jogo de obstáculos (são astronautas): achatar e esticar no pulo e no pouso, inclinar ao virar, cambalear quando cambaleando for verdadeiro; poeira no pouso. Em voo: nave balança, rastro do motor, asteroides visíveis com antecedência e barra de distância. Sem alocação por frame.
```
