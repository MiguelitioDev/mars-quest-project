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


def normalizar(amostras, pico=0.85):
    maior = max((abs(s) for s in amostras), default=0.0)
    if maior < 1e-9:
        return amostras
    fator = pico / maior
    return [limitar(s * fator) for s in amostras]


def salvar_wav(nome_arquivo, amostras):
    os.makedirs(DIRETORIO_SAIDA, exist_ok=True)
    caminho = os.path.join(DIRETORIO_SAIDA, nome_arquivo)
    com_fade = list(amostras)
    borda = min(32, len(com_fade) // 8)
    for i in range(borda):
        ganho = i / float(borda)
        com_fade[i] *= ganho
        com_fade[-(i + 1)] *= ganho
    dados = bytearray()
    for s in com_fade:
        inteiro = int(round(limitar(s) * 32767.0))
        dados.extend(struct.pack("<h", inteiro))
    with wave.open(caminho, "wb") as arquivo:
        arquivo.setnchannels(1)
        arquivo.setsampwidth(2)
        arquivo.setframerate(TAXA_AMOSTRAGEM)
        arquivo.writeframes(bytes(dados))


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


if __name__ == "__main__":
    main()
