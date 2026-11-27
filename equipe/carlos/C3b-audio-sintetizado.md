# C3b — Áudio e vozes sintetizados por script

**Objetivo:** efeitos, música e bips de fala criados por código (sem downloads nem licença de terceiros).

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `feat/audio-sintetizado`
- **Issues:** 17
- **Entradas:** Python 3 (só biblioteca padrão).
- **Saídas exatas:**
  - `tools/audio/gerar_sons.py`
  - `assets/audio/`: `pulo, resgate, dano, motor, decolagem, pouso, coleta, alerta, vitoria, derrota, ambiente, ambiente_noite` (.wav)
  - `assets/audio/`: `voz_professor, voz_engenheiro, voz_astronauta, voz_cientista, voz_narrador` (.wav, bip de 40 a 80 ms, um timbre por personagem)
  - `docs/ASSETS_AUDIO.md`
- **Só pode mexer em:** `tools/audio/`, `assets/audio/`, `docs/ASSETS_AUDIO.md`.
- **Verificação (rodar e colar a saída real):** `python tools/audio/gerar_sons.py` · listar arquivos com duração (módulo `wave`) · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh carlos`
- **Parar e avisar se:** algo exigir biblioteca externa.
- **Commits (mensagens exatas, nesta ordem):**
  1. `feat(audio): script que sintetiza efeitos sonoros`
  2. `feat(audio): música ambiente e motor em loop`
  3. `feat(audio): bips de fala por personagem`
  4. `docs(audio): documenta origem e duração dos sons`

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/carlos/C3b-audio-sintetizado.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Sintetize os sons da Ficha (mono, 22050 Hz, 16 bits; efeitos até 2 s; motor e ambientes em loop sem estalo; ambientes com cerca de 30 s). As vozes são bips curtos no estilo de diálogos retrô, originais, com altura e forma de onda diferentes por personagem. Não use áudio de nenhum jogo.
```
