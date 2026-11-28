# Assets de Áudio — Resgate Orbital

Todos os arquivos de áudio em `assets/audio/` são **100% originais**, gerados de forma determinística pelo script
`tools/audio/gerar_sons.py` usando exclusivamente a biblioteca padrão do Python 3 (`math`, `os`, `random`, `struct`,
`wave`), sem bibliotecas externas, sem downloads e sem material de terceiros.

## Formato padrão

- **Formato:** WAV PCM linear não comprimido
- **Canais:** 1 (mono)
- **Taxa de amostragem:** 22.050 Hz
- **Profundidade:** 16 bits (signed little-endian)

## Como regenerar os arquivos

Na raiz do repositório:

```bash
python tools/audio/gerar_sons.py
```

## Catálogo de áudios

### Efeitos sonoros

| Arquivo | Duração | Loop | Descrição da síntese |
|---|---:|---|---|
| `pulo.wav` | 0,250 s | não | Varredura ascendente (190 Hz → 550 Hz) com seno e triângulo |
| `resgate.wav` | 0,580 s | não | Arpejo maior em 3 notas (C5, E5, G5) com harmônicos suaves |
| `dano.wav` | 0,350 s | não | Dente-de-serra descendente (165 Hz → 50 Hz) com ruído filtrado |
| `decolagem.wav` | 1,600 s | não | Subida de turbina (55 Hz → 240 Hz) somada a ruído grave filtrado |
| `pouso.wav` | 0,700 s | não | Queda exponencial de frequência (178 Hz → 38 Hz) e impacto amortecido |
| `coleta.wav` | 0,300 s | não | Duas notas agudas (A5 → E6) com ataque rápido |
| `alerta.wav` | 0,800 s | não | Dois pulsos de aviso alternando 880 Hz e 660 Hz |
| `vitoria.wav` | 1,500 s | não | Fanfarra em 4 notas (C5, E5, G5, C6) finalizando em acorde maior |
| `derrota.wav` | 1,400 s | não | Sequência descendente em 3 notas (E4, D4, A3) com decaimento lento |

### Loops contínuos (motor e ambientes)

Todos os loops utilizam ciclos inteiros de frequência e ruído com filtro circular para evitar estalos na emenda.

| Arquivo | Duração | Loop | Descrição da síntese |
|---|---:|---|---|
| `motor.wav` | 2,000 s | sim | Harmônicos graves (55, 110, 165 Hz), LFO em 2 Hz e ruído passa-baixa circular |
| `ambiente.wav` | 30,000 s | sim | Pad harmônico diurno em ciclos exatos, brisa marciana circular e sinos espaçados |
| `ambiente_noite.wav` | 30,000 s | sim | Drone noturno mais grave e contido, vento filtrado circular e notas esparsas |

### Vozes de diálogo (bips retrô)

Bips curtos (48 ms a 76 ms), originais, com altura e forma de onda próprias para cada personagem.

| Arquivo | Duração | Frequência | Forma de onda / timbre |
|---|---:|---|---|
| `voz_professor.wav` | 0,068 s | 235 → 255 Hz | Onda triangular com harmônico suave (tom médio-grave acolhedor) |
| `voz_engenheiro.wav` | 0,054 s | 320 → 310 Hz | Onda quadrada filtrada (tom firme e prático) |
| `voz_astronauta.wav` | 0,048 s | 440 → 475 Hz | Onda senoidal com leve brilho triangular (tom ágil e limpo) |
| `voz_cientista.wav` | 0,060 s | 560 → 615 Hz | Dente-de-serra suavizada com leve vibrato (tom agudo e curioso) |
| `voz_narrador.wav` | 0,076 s | 165 → 160 Hz | Senoide com sub-harmônico (tom grave e estável) |

## Licença e autoria

- **Autor:** equipe do projeto (Carlos Levir), via script `tools/audio/gerar_sons.py`.
- **Origem:** síntese matemática própria (nenhum trecho copiado de jogos ou bancos externos).
