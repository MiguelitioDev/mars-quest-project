# M7 — Fase 7: parte visual da melhoria e polimento (issue 31, visual)

**Quando:** após o L4 do Lucas (regras da melhoria) e o M6. Mesma pasta que o Lucas usou: `fases/fase-7-evolucao-livre/`. Branch: `feat/fase-07-visual`. Faça `git pull` da branch de regras do Lucas antes.

## Prompt
```text
Tarefa (Fase 7, Sprint M7): em fases/fase-7-evolucao-livre/ (já com as regras da melhoria feitas pelo Lucas; NÃO alterar fases anteriores), implementar a parte visual da melhoria: [chefão alienígena | segundo planeta].

Faça:
1. Modelo(s) novos adaptados no Blender (script em tools/blender/, registrado em docs/ASSETS.md) e carregados via AssetManager.
2. Renderizar o novo comportamento lendo o estado do domínio (a tela NÃO decide regra): barra de vida do chefão no HUD, telegrafar ataques (aviso visual antes do golpe), feedback de dano; ou a nova paleta/gravidade/inimigos do planeta novo.
3. Polimento com propósito: partículas simples (poeira ao pousar, fogo do motor, faísca de dano), tremor curto de câmera em impactos fortes, transição de decolagem. Sem efeitos gratuitos; tudo fluido e leve.
4. Verificar que o modo anterior continua igual (mesmos controles, mesmas telas) e nenhuma regra foi movida para a tela.
5. Teste manual documentado (checklist) dos cenários antigos e do novo, mais testes sem OpenGL para a lógica pura adicionada.
6. docs/melhoria-visual.md: o que mudou na apresentação e o que ficou sem verificar.
Rode build/test, jogue as duas versões e relate honestamente o que verificou. Commits pequenos.
```

## Commits (usar estas mensagens exatas, nesta ordem)
1. `feat(assets): modelo(s) da melhoria adaptados no Blender`
2. `feat(gdx): renderiza novo comportamento a partir do domínio`
3. `feat(gdx): HUD da melhoria (vida do chefão / info do planeta)`
4. `feat(gdx): telegrafia de ataque e feedback de dano`
5. `feat(gdx): partículas de poeira, motor e dano`
6. `docs(fase-7): melhoria visual e checklist de verificação`

## Critérios de aceite
- [ ] Melhoria visível e integrada; comportamento anterior preservado.
- [ ] Nenhuma regra na tela; testes passam.
- [ ] Checklist manual feito e documentado.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Entradas:** **L4 mergeado** (`fases/fase-7-evolucao-livre/` com regras e eventos novos descritos em `docs/CONTRATO_DOMINIO.md` seção "Extensões da Fase 7") e M6 mergeado.
- **Saídas exatas:** em `fases/fase-7-evolucao-livre/cliente/core/src/main/java/.../gdx/`: renderização e HUD da melhoria, `Particulas`, `TremorDeCamera`; modelos novos em `assets/modelos/obj/` e `core/assets/modelos/` com script em `tools/blender/` (atualizando `docs/ASSETS.md`); testes sem OpenGL; `docs/melhoria-visual.md` (com checklist manual do modo antigo e do novo).
- **Verificação (colar saída):** `cd cliente && ./gradlew test` · `./gradlew :lwjgl3:run --console=plain` jogando o cenário antigo e o novo (descrever) · `bash tools/verificar.sh`.
- **Só pode mexer em:** `fases/fase-7-evolucao-livre/` (`gdx/`, assets, testes `gdx`), `assets/`, `tools/blender/`, `docs/ASSETS.md`, `docs/melhoria-visual.md`.
- **Parar e avisar se:** o L4 não estiver mergeado.
- **Branch:** `feat/fase-07-visual`
