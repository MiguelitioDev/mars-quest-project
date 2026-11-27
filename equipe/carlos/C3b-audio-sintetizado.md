# C3b — Pacote de áudio sintetizado por script (apoio ao Miguel; sem downloads, sem licença de terceiros)

**Objetivo:** gerar os efeitos e a música ambiente por código, para o Miguel só usar no M4. Fica fora das pastas de fase. Pode ser feito a qualquer momento depois do C1. Issue: nova (`[Apoio] Pacote de áudio`).

## FICHA DE ENTREGA
- **Entradas:** Python 3 (já instalado); nada de bibliotecas externas (só `wave`, `math`, `struct`, `random`).
- **Saídas exatas:** `tools/audio/gerar_sons.py` · `assets/audio/{pulo,resgate,dano,motor,decolagem,vitoria,derrota,ambiente}.wav` (mono, 22050 Hz, 16 bits; efeitos ≤ 2 s; `motor.wav` e `ambiente.wav` com loop sem estalo; `ambiente.wav` ≈ 30 s) · `docs/ASSETS_AUDIO.md` (lista, duração, como foram gerados; autoria do grupo, sem licença de terceiros).
- **Verificação (colar saída):** `python tools/audio/gerar_sons.py` · listar os arquivos com tamanho e duração calculada (módulo `wave`) · `bash tools/verificar.sh`.
- **Só pode mexer em:** `tools/audio/`, `assets/audio/`, `docs/ASSETS_AUDIO.md`.
- **Branch:** `feat/audio-sintetizado`
- **Commits (mensagens exatas, nesta ordem):**
  1. `feat(audio): script que sintetiza efeitos sonoros`
  2. `feat(audio): música ambiente e motor em loop`
  3. `docs(audio): documenta origem e duração dos sons`

## Prompt
```text
Tarefa (sprint C3b): seguindo a Ficha de equipe/carlos/C3b-audio-sintetizado.md, criar tools/audio/gerar_sons.py que sintetiza com a biblioteca padrão do Python os 8 sons da Ficha (pulo: sweep curto ascendente; resgate: dois tons agradáveis; dano: ruído curto grave; motor: ruído filtrado em loop; decolagem: sweep ascendente longo com ruído; vitoria: arpejo maior; derrota: arpejo menor descendente; ambiente: pad de acordes lentos com loop). Evite estalos (envelope de ataque/decaimento e loop com cruzamento em zero). Gere os arquivos em assets/audio/, documente em docs/ASSETS_AUDIO.md e faça os 3 commits da Ficha. Não use downloads nem bibliotecas externas.
```
