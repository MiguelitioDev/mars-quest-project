import math
import os
import random
import struct
import wave

TAXA_AMOSTRAGEM = 22050
DIRETORIO_SAIDA = os.path.normpath(
    os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "assets", "audio")
)


def limitar(valor):
    if valor > 1.0:
        return 1.0
    if valor < -1.0:
        return -1.0
    return valor


def onda_seno(fase):
    return math.sin(2.0 * math.pi * fase)


def onda_triangulo(fase):
    frac = fase - math.floor(fase)
    if frac < 0.25:
        return 4.0 * frac
    if frac < 0.75:
        return 2.0 - 4.0 * frac
    return 4.0 * frac - 4.0


def onda_quadrada(fase):
    return 1.0 if (fase - math.floor(fase)) < 0.5 else -1.0


def onda_serra(fase):
    return 2.0 * (fase - math.floor(fase)) - 1.0


def envelope_ad(indice, total, ataque_seg, decaimento_seg):
    t = indice / TAXA_AMOSTRAGEM
    duracao = total / TAXA_AMOSTRAGEM
    if ataque_seg > 0.0 and t < ataque_seg:
        return t / ataque_seg
    restante = duracao - t
    if decaimento_seg > 0.0 and restante < decaimento_seg:
        return max(0.0, restante / decaimento_seg)
    return 1.0


def aplicar_passa_baixa(amostras, alfa):
    saida = []
    anterior = 0.0
    for s in amostras:
        anterior = anterior + alfa * (s - anterior)
        saida.append(anterior)
    return saida


def ruido_circular(total, alfa, semente):
    rng = random.Random(semente)
    bruto = [rng.uniform(-1.0, 1.0) for _ in range(total)]
    filtrado = aplicar_passa_baixa(bruto, alfa)
    anterior = filtrado[-1]
    saida = []
    for s in bruto:
        anterior = anterior + alfa * (s - anterior)
        saida.append(anterior)
    return saida


def normalizar(amostras, pico=0.85):
    maior = max((abs(s) for s in amostras), default=0.0)
    if maior < 1e-9:
        return amostras
    fator = pico / maior
    return [limitar(s * fator) for s in amostras]


def gravar_pcm(nome_arquivo, amostras):
    os.makedirs(DIRETORIO_SAIDA, exist_ok=True)
    caminho = os.path.join(DIRETORIO_SAIDA, nome_arquivo)
    dados = struct.pack(f"<{len(amostras)}h", *(int(round(limitar(s) * 32767.0)) for s in amostras))
    with wave.open(caminho, "wb") as arquivo:
        arquivo.setnchannels(1)
        arquivo.setsampwidth(2)
        arquivo.setframerate(TAXA_AMOSTRAGEM)
        arquivo.writeframes(dados)


def salvar_wav(nome_arquivo, amostras):
    com_fade = list(amostras)
    borda = min(32, len(com_fade) // 8)
    for i in range(borda):
        ganho = i / float(borda)
        com_fade[i] *= ganho
        com_fade[-(i + 1)] *= ganho
    gravar_pcm(nome_arquivo, com_fade)


def salvar_wav_loop(nome_arquivo, amostras):
    gravar_pcm(nome_arquivo, amostras)


def gerar_pulo():
    duracao = 0.25
    total = int(duracao * TAXA_AMOSTRAGEM)
    amostras = []
    fase = 0.0
    for i in range(total):
        progresso = i / float(total)
        freq = 190.0 + 360.0 * (progresso ** 0.75)
        fase += freq / TAXA_AMOSTRAGEM
        env = envelope_ad(i, total, 0.01, 0.14)
        sinal = 0.75 * onda_seno(fase) + 0.25 * onda_triangulo(fase * 2.0)
        amostras.append(sinal * env)
    return normalizar(amostras, 0.80)


def gerar_resgate():
    notas = [(523.25, 0.14), (659.25, 0.14), (783.99, 0.30)]
    amostras = []
    for freq, duracao in notas:
        total = int(duracao * TAXA_AMOSTRAGEM)
        for i in range(total):
            t = i / float(TAXA_AMOSTRAGEM)
            env = envelope_ad(i, total, 0.01, duracao * 0.75)
            sinal = (
                0.65 * onda_seno(freq * t)
                + 0.25 * onda_triangulo(freq * 2.0 * t)
                + 0.10 * onda_seno(freq * 3.0 * t)
            )
            amostras.append(sinal * env)
    return normalizar(amostras, 0.85)


def gerar_dano():
    duracao = 0.35
    total = int(duracao * TAXA_AMOSTRAGEM)
    rng = random.Random(101)
    ruido = aplicar_passa_baixa([rng.uniform(-1.0, 1.0) for _ in range(total)], 0.22)
    amostras = []
    fase = 0.0
    for i in range(total):
        progresso = i / float(total)
        freq = 165.0 - 115.0 * progresso
        fase += freq / TAXA_AMOSTRAGEM
        env = (1.0 - progresso) ** 1.6
        sinal = 0.55 * onda_serra(fase) + 0.45 * ruido[i]
        amostras.append(sinal * env)
    return normalizar(amostras, 0.88)


def gerar_decolagem():
    duracao = 1.60
    total = int(duracao * TAXA_AMOSTRAGEM)
    rng = random.Random(202)
    ruido = aplicar_passa_baixa([rng.uniform(-1.0, 1.0) for _ in range(total)], 0.12)
    amostras = []
    fase = 0.0
    for i in range(total):
        progresso = i / float(total)
        freq = 55.0 + 185.0 * (progresso ** 1.4)
        fase += freq / TAXA_AMOSTRAGEM
        env = envelope_ad(i, total, 0.20, 0.35)
        sinal = 0.45 * onda_seno(fase) + 0.20 * onda_triangulo(fase * 1.5) + 0.55 * ruido[i]
        amostras.append(sinal * env)
    return normalizar(amostras, 0.85)


def gerar_pouso():
    duracao = 0.70
    total = int(duracao * TAXA_AMOSTRAGEM)
    rng = random.Random(303)
    ruido = aplicar_passa_baixa([rng.uniform(-1.0, 1.0) for _ in range(total)], 0.10)
    amostras = []
    fase = 0.0
    for i in range(total):
        progresso = i / float(total)
        freq = 140.0 * math.exp(-3.2 * progresso) + 38.0
        fase += freq / TAXA_AMOSTRAGEM
        env = envelope_ad(i, total, 0.015, 0.55) * math.exp(-2.2 * progresso)
        sinal = 0.65 * onda_seno(fase) + 0.35 * ruido[i]
        amostras.append(sinal * env)
    return normalizar(amostras, 0.85)


def gerar_coleta():
    notas = [(880.0, 0.10), (1318.51, 0.20)]
    amostras = []
    for freq, duracao in notas:
        total = int(duracao * TAXA_AMOSTRAGEM)
        for i in range(total):
            t = i / float(TAXA_AMOSTRAGEM)
            env = envelope_ad(i, total, 0.005, duracao * 0.8)
            sinal = 0.70 * onda_seno(freq * t) + 0.30 * onda_triangulo(freq * 2.0 * t)
            amostras.append(sinal * env)
    return normalizar(amostras, 0.80)


def gerar_alerta():
    duracao = 0.80
    total = int(duracao * TAXA_AMOSTRAGEM)
    amostras = []
    for i in range(total):
        t = i / float(TAXA_AMOSTRAGEM)
        ciclo = t % 0.40
        if ciclo < 0.28:
            freq = 880.0 if ciclo < 0.14 else 660.0
            env = envelope_ad(int(ciclo * TAXA_AMOSTRAGEM), int(0.28 * TAXA_AMOSTRAGEM), 0.01, 0.04)
            sinal = 0.65 * onda_seno(freq * t) + 0.35 * onda_quadrada(freq * t) * 0.45
            amostras.append(sinal * env)
        else:
            amostras.append(0.0)
    return normalizar(amostras, 0.82)


def gerar_vitoria():
    notas = [(523.25, 0.18), (659.25, 0.18), (783.99, 0.20), (1046.50, 0.94)]
    amostras = []
    for idx, (freq, duracao) in enumerate(notas):
        total = int(duracao * TAXA_AMOSTRAGEM)
        for i in range(total):
            t = i / float(TAXA_AMOSTRAGEM)
            env = envelope_ad(i, total, 0.012, duracao * 0.82)
            if idx == 3:
                sinal = (
                    0.45 * onda_seno(freq * t)
                    + 0.30 * onda_seno(523.25 * t)
                    + 0.25 * onda_seno(659.25 * t)
                    + 0.15 * onda_triangulo(783.99 * t)
                )
            else:
                sinal = 0.70 * onda_seno(freq * t) + 0.30 * onda_triangulo(freq * 2.0 * t)
            amostras.append(sinal * env)
    return normalizar(amostras, 0.85)


def gerar_derrota():
    notas = [(329.63, 0.32), (293.66, 0.32), (220.00, 0.76)]
    amostras = []
    for freq, duracao in notas:
        total = int(duracao * TAXA_AMOSTRAGEM)
        for i in range(total):
            t = i / float(TAXA_AMOSTRAGEM)
            env = envelope_ad(i, total, 0.02, duracao * 0.85)
            sinal = 0.65 * onda_triangulo(freq * t) + 0.35 * onda_seno(freq * 0.5 * t)
            amostras.append(sinal * env)
    return normalizar(amostras, 0.82)


def gerar_motor():
    duracao = 2.0
    total = int(duracao * TAXA_AMOSTRAGEM)
    ruido = ruido_circular(total, 0.08, 404)
    dois_pi = 2.0 * math.pi
    inv_taxa = 1.0 / TAXA_AMOSTRAGEM
    amostras = []
    for i in range(total):
        t = i * inv_taxa
        lfo = 0.88 + 0.12 * math.sin(dois_pi * 2.0 * t)
        sinal = (
            0.40 * math.sin(dois_pi * 55.0 * t)
            + 0.25 * math.sin(dois_pi * 110.0 * t)
            + 0.12 * math.sin(dois_pi * 165.0 * t)
            + 0.30 * ruido[i]
        ) * lfo
        amostras.append(sinal)
    return normalizar(amostras, 0.65)


def gerar_ambiente():
    duracao = 30.0
    total = int(duracao * TAXA_AMOSTRAGEM)
    vento = ruido_circular(total, 0.025, 505)
    dois_pi = 2.0 * math.pi
    inv_taxa = 1.0 / TAXA_AMOSTRAGEM
    amostras = [0.0] * total
    for i in range(total):
        t = i * inv_taxa
        respiracao = 0.72 + 0.28 * math.sin(dois_pi * (t / 15.0))
        brilho = 0.50 + 0.50 * math.sin(dois_pi * (t / 10.0) + 1.2)
        pad = (
            0.34 * math.sin(dois_pi * 73.5 * t)
            + 0.26 * math.sin(dois_pi * 110.0 * t)
            + 0.20 * math.sin(dois_pi * 147.0 * t)
            + 0.14 * brilho * math.sin(dois_pi * 185.0 * t)
            + 0.10 * brilho * math.sin(dois_pi * 220.0 * t)
        ) * respiracao
        amostras[i] = pad + 0.18 * vento[i]
    eventos = [
        (3.0, 294.0, 2.6),
        (7.5, 370.0, 2.8),
        (12.0, 440.0, 3.0),
        (17.0, 370.0, 2.5),
        (21.5, 330.0, 2.6),
        (25.0, 294.0, 2.4),
    ]
    for inicio, freq, dur in eventos:
        ini_idx = int(inicio * TAXA_AMOSTRAGEM)
        qtd = int(dur * TAXA_AMOSTRAGEM)
        for j in range(qtd):
            idx = ini_idx + j
            if idx >= total:
                break
            lt = j * inv_taxa
            env = math.sin(math.pi * (j / float(qtd))) ** 2
            amostras[idx] += 0.16 * env * (
                0.75 * math.sin(dois_pi * freq * lt) + 0.25 * math.sin(dois_pi * freq * 2.0 * lt)
            )
    return normalizar(amostras, 0.55)


def gerar_ambiente_noite():
    duracao = 30.0
    total = int(duracao * TAXA_AMOSTRAGEM)
    vento = ruido_circular(total, 0.015, 606)
    dois_pi = 2.0 * math.pi
    inv_taxa = 1.0 / TAXA_AMOSTRAGEM
    amostras = [0.0] * total
    for i in range(total):
        t = i * inv_taxa
        pulso = 0.65 + 0.35 * math.sin(dois_pi * (t / 30.0))
        camada = 0.50 + 0.50 * math.sin(dois_pi * (t / 15.0) + 0.8)
        pad = (
            0.38 * math.sin(dois_pi * 55.0 * t)
            + 0.24 * math.sin(dois_pi * 82.5 * t)
            + 0.18 * camada * math.sin(dois_pi * 131.0 * t)
            + 0.12 * camada * math.sin(dois_pi * 165.0 * t)
        ) * pulso
        amostras[i] = pad + 0.24 * vento[i]
    eventos = [
        (4.0, 523.0, 2.8),
        (10.5, 392.0, 3.0),
        (16.5, 440.0, 2.6),
        (22.5, 329.5, 3.2),
    ]
    for inicio, freq, dur in eventos:
        ini_idx = int(inicio * TAXA_AMOSTRAGEM)
        qtd = int(dur * TAXA_AMOSTRAGEM)
        for j in range(qtd):
            idx = ini_idx + j
            if idx >= total:
                break
            lt = j * inv_taxa
            env = math.sin(math.pi * (j / float(qtd))) ** 2
            amostras[idx] += 0.12 * env * math.sin(dois_pi * freq * lt)
    return normalizar(amostras, 0.50)


def gerar_bip_voz(duracao, freq_inicio, freq_fim, forma, filtro=1.0, vibrato_hz=0.0):
    total = int(round(duracao * TAXA_AMOSTRAGEM))
    amostras = []
    fase = 0.0
    for i in range(total):
        progresso = i / float(max(1, total - 1))
        t = i / float(TAXA_AMOSTRAGEM)
        freq = freq_inicio + (freq_fim - freq_inicio) * progresso
        if vibrato_hz > 0.0:
            freq *= 1.0 + 0.025 * math.sin(2.0 * math.pi * vibrato_hz * t)
        fase += freq / TAXA_AMOSTRAGEM
        if forma == "triangulo":
            base = 0.75 * onda_triangulo(fase) + 0.25 * onda_seno(fase * 2.0)
        elif forma == "quadrada":
            base = 0.70 * onda_quadrada(fase) + 0.30 * onda_seno(fase)
        elif forma == "serra":
            base = 0.65 * onda_serra(fase) + 0.35 * onda_triangulo(fase)
        elif forma == "grave":
            base = 0.65 * onda_seno(fase) + 0.25 * onda_seno(fase * 0.5) + 0.10 * onda_triangulo(fase)
        else:
            base = 0.80 * onda_seno(fase) + 0.20 * onda_triangulo(fase * 2.0)
        env = envelope_ad(i, total, 0.006, duracao * 0.35)
        amostras.append(base * env)
    if filtro < 1.0:
        amostras = aplicar_passa_baixa(amostras, filtro)
    return normalizar(amostras, 0.78)


def main():
    efeitos = {
        "pulo.wav": gerar_pulo(),
        "resgate.wav": gerar_resgate(),
        "dano.wav": gerar_dano(),
        "decolagem.wav": gerar_decolagem(),
        "pouso.wav": gerar_pouso(),
        "coleta.wav": gerar_coleta(),
        "alerta.wav": gerar_alerta(),
        "vitoria.wav": gerar_vitoria(),
        "derrota.wav": gerar_derrota(),
    }
    for nome, amostras in efeitos.items():
        salvar_wav(nome, amostras)
    loops = {
        "motor.wav": gerar_motor(),
        "ambiente.wav": gerar_ambiente(),
        "ambiente_noite.wav": gerar_ambiente_noite(),
    }
    for nome, amostras in loops.items():
        salvar_wav_loop(nome, amostras)
    vozes = {
        "voz_professor.wav": gerar_bip_voz(0.068, 235.0, 255.0, "triangulo", 0.55),
        "voz_engenheiro.wav": gerar_bip_voz(0.054, 320.0, 310.0, "quadrada", 0.35),
        "voz_astronauta.wav": gerar_bip_voz(0.048, 440.0, 475.0, "seno", 0.80),
        "voz_cientista.wav": gerar_bip_voz(0.060, 560.0, 615.0, "serra", 0.45, 28.0),
        "voz_narrador.wav": gerar_bip_voz(0.076, 165.0, 160.0, "grave", 0.65),
    }
    for nome, amostras in vozes.items():
        salvar_wav(nome, amostras)


if __name__ == "__main__":
    main()
