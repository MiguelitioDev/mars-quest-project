# M3 — Fase 4 (b): personagem, gravidade, entrar/sair da nave e resgate (issues 14, 15, 16)

**Objetivo:** o coração do estilo "No Man's Sky": andar, pular com a gravidade do planeta, entrar/sair da nave, pilotar e resgatar. Mesma pasta da M2. Branch: `feat/fase-04-jogabilidade`.

## Prompt
```text
Tarefa (Fase 4, Sprint M3): em fases/fase-4-interface-3d/, ligar a GameScreen ao domínio (SessaoDeJogo) e implementar a jogabilidade 3D.

Faça:
1. Entrada → Acao: WASD move, Espaço pula, E entra/sai da nave, F decola/pousa, C resgata, Shift acelera, mouse/setas giram a câmera; a tela só cria Acao e entrega à SessaoDeJogo. NENHUMA regra de jogo na tela.
2. Posição, velocidade e gravidade vêm do domínio (Vetor3 e Planeta.gravidade): pular e cair mudam de verdade entre LUA, MARTE e GIGANTE. A tela só aplica o resultado ao ModelInstance. Colisão: altura do terreno (função pura da M2) + esferas para obstáculos; sem Bullet.
3. Estados do jogador (A_PE, NA_NAVE, PILOTANDO, POUSADO) refletidos na câmera e no modelo: a pé = personagem visível; na nave = personagem some; pilotando = câmera atrás da nave, voo livre com empuxo, consumo de combustível vindo do domínio.
4. Resgate: passageiros (professor, engenheiros, astronautas) espalhados por semente; aproximar + C embarca na mochila; levá-los à nave e decolar conclui a missão (professor é o objetivo principal); eventos do domínio (EventoJogo) disparam texto/feedback.
5. Animações simples por código (inclinação ao andar, balanço da nave, brilho no passageiro resgatável), sem alocação por frame e sem animar por animar.
6. Testes sem OpenGL para a lógica pura que ficar na camada gdx (conversão de entrada em Acao, câmera, cálculo de altura).
Rode build/test e jogue um minuto em cada planeta; descreva honestamente o que verificou e o que não conseguiu. Commits pequenos: entrada, andar, pulo/gravidade, entrar/sair, pilotar, resgate.
```

## Commits (usar estas mensagens exatas, nesta ordem)
1. `feat(gdx): entrada de teclado convertida em Acao`
2. `feat(gdx): personagem anda e acompanha o terreno`
3. `feat(gdx): pulo e queda com a gravidade do planeta`
4. `feat(gdx): entrar e sair da nave`
5. `feat(gdx): pilotar a nave com consumo de combustível`
6. `feat(gdx): resgate de passageiros e embarque`
7. `feat(gdx): decolagem encerra a missão`
8. `test(gdx): conversão de entrada em Acao`

## Critérios de aceite
- [ ] Gravidade perceptível e diferente nos três planetas (vem do domínio).
- [ ] Sair, andar, resgatar, voltar, entrar e decolar funcionam em sequência.
- [ ] Nenhuma regra de jogo na tela; testes passam.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Entradas:** M2 mergeado; `docs/CONTRATO_DOMINIO.md`. A jogabilidade usa **somente** `SessaoDeJogo`, `Acao`, `EventoJogo`, `VisaoDaPartida` e `Terreno`.
- **Saídas exatas** (em `fases/fase-4-interface-3d/core/src/main/java/.../gdx/`): `EntradaDeTeclado` (teclas → `Acao`: WASD `Mover`, setas/mouse `Girar`, Espaço `Pular`, E `AlternarNave`, F `DecolarOuPousar`, C `Resgatar`, X `Atacar`, W/Shift em voo `Impulso`), `RenderizadorDaPartida` (aplica `VisaoDaPartida` aos `ModelInstance`), `EfeitosDeMovimento`; testes `EntradaDeTecladoTest` e `RenderizadorDaPartidaTest` (lógica pura, sem OpenGL).
- **Regras:** nenhuma regra de jogo na tela; colisão e queda vêm do domínio (a tela não recalcula física); sem Bullet; sem alocação por frame.
- **Verificação (colar saída):** `./gradlew test` · `./gradlew :lwjgl3:run --console=plain` e uma sessão em cada planeta descrevendo o que viu (pulo mais alto na LUA que em MARTE e quase nulo no GIGANTE) · `bash tools/verificar.sh`.
- **Só pode mexer em:** `fases/fase-4-interface-3d/` (somente `gdx/`, `assets`, testes `gdx`).
- **Parar e avisar se:** precisar de nome/método que não existe no contrato (abrir issue para o Lucas).
- **Branch:** `feat/fase-04-jogabilidade`
