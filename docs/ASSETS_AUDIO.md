# Assets de Áudio — Resgate Orbital

Este documento registra a origem e as licenças de todos os arquivos de áudio utilizados no projeto **Resgate Orbital**.

## 1. Áudio utilizado no jogo 3D (`fases/fase-4-interface-3d` a `fase-7-evolucao-livre`)

Os clientes 3D em `core/assets/audio/` utilizam efeitos sonoros da **Kenney (CC0)** e músicas de **Scott Buckley
(CC BY 4.0)**.

### Músicas — crédito obrigatório (CC BY 4.0)

| Arquivo | Obra | Autor | Licença | Alterações |
|---|---|---|---|---|
| `Starfire.mp3` | Starfire | Scott Buckley ([scottbuckley.com.au](https://www.scottbuckley.com.au)) | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) | Recomprimida para 112 kbps |
| `Aurora.mp3` | Aurora | Scott Buckley ([scottbuckley.com.au](https://www.scottbuckley.com.au)) | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) | Recomprimida para 112 kbps |
| `EyesInTheVoid.mp3` | Eyes In The Void | Scott Buckley ([scottbuckley.com.au](https://www.scottbuckley.com.au)) | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) | Recomprimida para 112 kbps |

### Efeitos sonoros — domínio público (CC0)

| Pacote / Origem | Autor | Licença | Arquivos em `core/assets/audio/` |
|---|---|---|---|
| Sci-Fi Sounds / Impact Sounds / Interface Sounds / RPG Audio | [Kenney](https://kenney.nl/assets) | [CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/) | `computerNoise_000.ogg`, `confirmation_001.ogg`, `doorClose_000.ogg`, `doorOpen_000.ogg`, `engineCircular_000.ogg`, `explosionCrunch_000.ogg`, `footstep_concrete_000.ogg`, `footstep_concrete_001.ogg`, `footstep_concrete_002.ogg`, `footstep_snow_000.ogg`, `footstep_snow_001.ogg`, `footstep_snow_002.ogg`, `forceField_000.ogg`, `forceField_001.ogg`, `impactMetal_light_000.ogg`, `impactMetal_light_002.ogg`, `impactPlate_light_001.ogg`, `lowFrequency_explosion_000.ogg`, `select_001.ogg`, `spaceEngineLow_000.ogg`, `thrusterFire_000.ogg`, `tick_001.ogg` |

## 2. Áudios sintetizados pela equipe (`assets/audio/`)

Os 17 arquivos `.wav` em `assets/audio/` são **100% originais**, gerados de forma determinística pelo programa
`tools/audio/GeradorDeSons.java` usando exclusivamente a biblioteca padrão do Java 17 (mono, 22.050 Hz, 16 bits PCM):

```bash
java tools/audio/GeradorDeSons.java
```

| Categoria | Arquivos | Duração |
|---|---|---|
| Efeitos | `pulo.wav` (0,250 s), `coleta.wav` (0,300 s), `dano.wav` (0,350 s), `resgate.wav` (0,580 s), `pouso.wav` (0,700 s), `alerta.wav` (0,800 s), `derrota.wav` (1,400 s), `vitoria.wav` (1,500 s), `decolagem.wav` (1,600 s) | 0,25 s – 1,60 s |
| Loops contínuos | `motor.wav` (2,000 s), `ambiente.wav` (30,000 s), `ambiente_noite.wav` (30,000 s) | 2,00 s – 30,00 s |
| Vozes (bips retrô) | `voz_astronauta.wav` (0,048 s), `voz_engenheiro.wav` (0,054 s), `voz_cientista.wav` (0,060 s), `voz_professor.wav` (0,068 s), `voz_narrador.wav` (0,076 s) | 48 ms – 76 ms |
