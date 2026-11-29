import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Sintetiza os efeitos, os loops e as vozes do jogo, sem bibliotecas externas.
 * Uso, na raiz do repositório: java tools/audio/GeradorDeSons.java [pasta de saída]
 */
public final class GeradorDeSons {
    private static final int TAXA = 22050;
    private static final double DOIS_PI = 2.0 * Math.PI;

    private GeradorDeSons() {
    }

    public static void main(String[] args) throws IOException {
        Path saida = Path.of(args.length > 0 ? args[0] : "assets/audio");
        Files.createDirectories(saida);

        Map<String, double[]> efeitos = new LinkedHashMap<>();
        efeitos.put("pulo.wav", pulo());
        efeitos.put("resgate.wav", resgate());
        efeitos.put("dano.wav", dano());
        efeitos.put("decolagem.wav", decolagem());
        efeitos.put("pouso.wav", pouso());
        efeitos.put("coleta.wav", coleta());
        efeitos.put("alerta.wav", alerta());
        efeitos.put("vitoria.wav", vitoria());
        efeitos.put("derrota.wav", derrota());
        efeitos.put("voz_professor.wav", voz(0.068, 235.0, 255.0, "triangulo", 0.55, 0.0));
        efeitos.put("voz_engenheiro.wav", voz(0.054, 320.0, 310.0, "quadrada", 0.35, 0.0));
        efeitos.put("voz_astronauta.wav", voz(0.048, 440.0, 475.0, "seno", 0.80, 0.0));
        efeitos.put("voz_cientista.wav", voz(0.060, 560.0, 615.0, "serra", 0.45, 28.0));
        efeitos.put("voz_narrador.wav", voz(0.076, 165.0, 160.0, "grave", 0.65, 0.0));
        for (Map.Entry<String, double[]> som : efeitos.entrySet()) {
            gravar(saida.resolve(som.getKey()), comBordasSuaves(som.getValue()));
        }

        // Loops não recebem fade, para não criar um vale na emenda.
        gravar(saida.resolve("motor.wav"), motor());
        gravar(saida.resolve("ambiente.wav"), ambiente());
        gravar(saida.resolve("ambiente_noite.wav"), ambienteNoite());
        System.out.println("Sons gerados em " + saida.toAbsolutePath());
    }

    // ---------- ondas e filtros ----------

    private static double seno(double fase) {
        return Math.sin(DOIS_PI * fase);
    }

    private static double triangulo(double fase) {
        double parte = fase - Math.floor(fase);
        if (parte < 0.25) {
            return 4.0 * parte;
        }
        if (parte < 0.75) {
            return 2.0 - 4.0 * parte;
        }
        return 4.0 * parte - 4.0;
    }

    private static double quadrada(double fase) {
        return fase - Math.floor(fase) < 0.5 ? 1.0 : -1.0;
    }

    private static double serra(double fase) {
        return 2.0 * (fase - Math.floor(fase)) - 1.0;
    }

    private static double envelope(int indice, int total, double ataque, double decaimento) {
        double t = indice / (double) TAXA;
        double duracao = total / (double) TAXA;
        if (ataque > 0.0 && t < ataque) {
            return t / ataque;
        }
        double restante = duracao - t;
        if (decaimento > 0.0 && restante < decaimento) {
            return Math.max(0.0, restante / decaimento);
        }
        return 1.0;
    }

    private static double[] passaBaixa(double[] amostras, double alfa) {
        double[] saida = new double[amostras.length];
        double anterior = 0.0;
        for (int i = 0; i < amostras.length; i++) {
            anterior = anterior + alfa * (amostras[i] - anterior);
            saida[i] = anterior;
        }
        return saida;
    }

    private static double[] ruidoBranco(int total, long semente) {
        Sorteio sorteio = new Sorteio(semente);
        double[] ruido = new double[total];
        for (int i = 0; i < total; i++) {
            ruido[i] = -1.0 + 2.0 * sorteio.proximo();
        }
        return ruido;
    }

    /** Ruído filtrado cuja emenda não estala: o filtro começa no estado em que terminaria. */
    private static double[] ruidoCircular(int total, double alfa, long semente) {
        double[] bruto = ruidoBranco(total, semente);
        double anterior = passaBaixa(bruto, alfa)[total - 1];
        double[] saida = new double[total];
        for (int i = 0; i < total; i++) {
            anterior = anterior + alfa * (bruto[i] - anterior);
            saida[i] = anterior;
        }
        return saida;
    }

    private static double limitar(double valor) {
        return Math.max(-1.0, Math.min(1.0, valor));
    }

    private static double[] normalizar(double[] amostras, double pico) {
        double maior = 0.0;
        for (double amostra : amostras) {
            maior = Math.max(maior, Math.abs(amostra));
        }
        if (maior < 1e-9) {
            return amostras;
        }
        double fator = pico / maior;
        double[] saida = new double[amostras.length];
        for (int i = 0; i < amostras.length; i++) {
            saida[i] = limitar(amostras[i] * fator);
        }
        return saida;
    }

    // ---------- efeitos ----------

    private static double[] pulo() {
        int total = (int) (0.25 * TAXA);
        double[] amostras = new double[total];
        double fase = 0.0;
        for (int i = 0; i < total; i++) {
            double progresso = i / (double) total;
            double frequencia = 190.0 + 360.0 * Math.pow(progresso, 0.75);
            fase += frequencia / TAXA;
            double sinal = 0.75 * seno(fase) + 0.25 * triangulo(fase * 2.0);
            amostras[i] = sinal * envelope(i, total, 0.01, 0.14);
        }
        return normalizar(amostras, 0.80);
    }

    private static double[] resgate() {
        double[][] notas = {{523.25, 0.14}, {659.25, 0.14}, {783.99, 0.30}};
        double[] amostras = new double[duracaoTotal(notas)];
        int posicao = 0;
        for (double[] nota : notas) {
            double f = nota[0];
            int total = (int) (nota[1] * TAXA);
            for (int i = 0; i < total; i++) {
                double t = i / (double) TAXA;
                double env = envelope(i, total, 0.01, nota[1] * 0.75);
                double sinal = 0.65 * seno(f * t) + 0.25 * triangulo(f * 2.0 * t) + 0.10 * seno(f * 3.0 * t);
                amostras[posicao++] = sinal * env;
            }
        }
        return normalizar(amostras, 0.85);
    }

    private static double[] dano() {
        int total = (int) (0.35 * TAXA);
        double[] ruido = passaBaixa(ruidoBranco(total, 101), 0.22);
        double[] amostras = new double[total];
        double fase = 0.0;
        for (int i = 0; i < total; i++) {
            double progresso = i / (double) total;
            double frequencia = 165.0 - 115.0 * progresso;
            fase += frequencia / TAXA;
            double env = Math.pow(1.0 - progresso, 1.6);
            amostras[i] = (0.55 * serra(fase) + 0.45 * ruido[i]) * env;
        }
        return normalizar(amostras, 0.88);
    }

    private static double[] decolagem() {
        int total = (int) (1.60 * TAXA);
        double[] ruido = passaBaixa(ruidoBranco(total, 202), 0.12);
        double[] amostras = new double[total];
        double fase = 0.0;
        for (int i = 0; i < total; i++) {
            double progresso = i / (double) total;
            double frequencia = 55.0 + 185.0 * Math.pow(progresso, 1.4);
            fase += frequencia / TAXA;
            double sinal = 0.45 * seno(fase) + 0.20 * triangulo(fase * 1.5) + 0.55 * ruido[i];
            amostras[i] = sinal * envelope(i, total, 0.20, 0.35);
        }
        return normalizar(amostras, 0.85);
    }

    private static double[] pouso() {
        int total = (int) (0.70 * TAXA);
        double[] ruido = passaBaixa(ruidoBranco(total, 303), 0.10);
        double[] amostras = new double[total];
        double fase = 0.0;
        for (int i = 0; i < total; i++) {
            double progresso = i / (double) total;
            double frequencia = 140.0 * Math.exp(-3.2 * progresso) + 38.0;
            fase += frequencia / TAXA;
            double env = envelope(i, total, 0.015, 0.55) * Math.exp(-2.2 * progresso);
            amostras[i] = (0.65 * seno(fase) + 0.35 * ruido[i]) * env;
        }
        return normalizar(amostras, 0.85);
    }

    private static double[] coleta() {
        double[][] notas = {{880.0, 0.10}, {1318.51, 0.20}};
        double[] amostras = new double[duracaoTotal(notas)];
        int posicao = 0;
        for (double[] nota : notas) {
            double f = nota[0];
            int total = (int) (nota[1] * TAXA);
            for (int i = 0; i < total; i++) {
                double t = i / (double) TAXA;
                double env = envelope(i, total, 0.005, nota[1] * 0.8);
                amostras[posicao++] = (0.70 * seno(f * t) + 0.30 * triangulo(f * 2.0 * t)) * env;
            }
        }
        return normalizar(amostras, 0.80);
    }

    private static double[] alerta() {
        int total = (int) (0.80 * TAXA);
        double[] amostras = new double[total];
        for (int i = 0; i < total; i++) {
            double t = i / (double) TAXA;
            double ciclo = t % 0.40;
            if (ciclo < 0.28) {
                double f = ciclo < 0.14 ? 880.0 : 660.0;
                double env = envelope((int) (ciclo * TAXA), (int) (0.28 * TAXA), 0.01, 0.04);
                amostras[i] = (0.65 * seno(f * t) + 0.35 * quadrada(f * t) * 0.45) * env;
            }
        }
        return normalizar(amostras, 0.82);
    }

    private static double[] vitoria() {
        double[][] notas = {{523.25, 0.18}, {659.25, 0.18}, {783.99, 0.20}, {1046.50, 0.94}};
        double[] amostras = new double[duracaoTotal(notas)];
        int posicao = 0;
        for (int n = 0; n < notas.length; n++) {
            double f = notas[n][0];
            int total = (int) (notas[n][1] * TAXA);
            for (int i = 0; i < total; i++) {
                double t = i / (double) TAXA;
                double env = envelope(i, total, 0.012, notas[n][1] * 0.82);
                double sinal = n == 3
                        ? 0.45 * seno(f * t) + 0.30 * seno(523.25 * t) + 0.25 * seno(659.25 * t)
                                + 0.15 * triangulo(783.99 * t)
                        : 0.70 * seno(f * t) + 0.30 * triangulo(f * 2.0 * t);
                amostras[posicao++] = sinal * env;
            }
        }
        return normalizar(amostras, 0.85);
    }

    private static double[] derrota() {
        double[][] notas = {{329.63, 0.32}, {293.66, 0.32}, {220.00, 0.76}};
        double[] amostras = new double[duracaoTotal(notas)];
        int posicao = 0;
        for (double[] nota : notas) {
            double f = nota[0];
            int total = (int) (nota[1] * TAXA);
            for (int i = 0; i < total; i++) {
                double t = i / (double) TAXA;
                double env = envelope(i, total, 0.02, nota[1] * 0.85);
                amostras[posicao++] = (0.65 * triangulo(f * t) + 0.35 * seno(f * 0.5 * t)) * env;
            }
        }
        return normalizar(amostras, 0.82);
    }

    private static int duracaoTotal(double[][] notas) {
        int total = 0;
        for (double[] nota : notas) {
            total += (int) (nota[1] * TAXA);
        }
        return total;
    }

    // ---------- loops ----------

    private static double[] motor() {
        int total = (int) (2.0 * TAXA);
        double[] ruido = ruidoCircular(total, 0.08, 404);
        double passo = 1.0 / TAXA;
        double[] amostras = new double[total];
        for (int i = 0; i < total; i++) {
            double t = i * passo;
            double oscilacao = 0.88 + 0.12 * Math.sin(DOIS_PI * 2.0 * t);
            amostras[i] = (0.40 * Math.sin(DOIS_PI * 55.0 * t)
                    + 0.25 * Math.sin(DOIS_PI * 110.0 * t)
                    + 0.12 * Math.sin(DOIS_PI * 165.0 * t)
                    + 0.30 * ruido[i]) * oscilacao;
        }
        return normalizar(amostras, 0.65);
    }

    private static double[] ambiente() {
        int total = (int) (30.0 * TAXA);
        double[] vento = ruidoCircular(total, 0.025, 505);
        double passo = 1.0 / TAXA;
        double[] amostras = new double[total];
        for (int i = 0; i < total; i++) {
            double t = i * passo;
            double respiracao = 0.72 + 0.28 * Math.sin(DOIS_PI * (t / 15.0));
            double brilho = 0.50 + 0.50 * Math.sin(DOIS_PI * (t / 10.0) + 1.2);
            double base = (0.34 * Math.sin(DOIS_PI * 73.5 * t)
                    + 0.26 * Math.sin(DOIS_PI * 110.0 * t)
                    + 0.20 * Math.sin(DOIS_PI * 147.0 * t)
                    + 0.14 * brilho * Math.sin(DOIS_PI * 185.0 * t)
                    + 0.10 * brilho * Math.sin(DOIS_PI * 220.0 * t)) * respiracao;
            amostras[i] = base + 0.18 * vento[i];
        }
        double[][] sinos = {{3.0, 294.0, 2.6}, {7.5, 370.0, 2.8}, {12.0, 440.0, 3.0},
                {17.0, 370.0, 2.5}, {21.5, 330.0, 2.6}, {25.0, 294.0, 2.4}};
        for (double[] sino : sinos) {
            int inicio = (int) (sino[0] * TAXA);
            int quantidade = (int) (sino[2] * TAXA);
            for (int j = 0; j < quantidade && inicio + j < total; j++) {
                double t = j * passo;
                double env = Math.pow(Math.sin(Math.PI * (j / (double) quantidade)), 2);
                amostras[inicio + j] += 0.16 * env * (0.75 * Math.sin(DOIS_PI * sino[1] * t)
                        + 0.25 * Math.sin(DOIS_PI * sino[1] * 2.0 * t));
            }
        }
        return normalizar(amostras, 0.55);
    }

    private static double[] ambienteNoite() {
        int total = (int) (30.0 * TAXA);
        double[] vento = ruidoCircular(total, 0.015, 606);
        double passo = 1.0 / TAXA;
        double[] amostras = new double[total];
        for (int i = 0; i < total; i++) {
            double t = i * passo;
            double pulso = 0.65 + 0.35 * Math.sin(DOIS_PI * (t / 30.0));
            double camada = 0.50 + 0.50 * Math.sin(DOIS_PI * (t / 15.0) + 0.8);
            double base = (0.38 * Math.sin(DOIS_PI * 55.0 * t)
                    + 0.24 * Math.sin(DOIS_PI * 82.5 * t)
                    + 0.18 * camada * Math.sin(DOIS_PI * 131.0 * t)
                    + 0.12 * camada * Math.sin(DOIS_PI * 165.0 * t)) * pulso;
            amostras[i] = base + 0.24 * vento[i];
        }
        double[][] notas = {{4.0, 523.0, 2.8}, {10.5, 392.0, 3.0}, {16.5, 440.0, 2.6}, {22.5, 329.5, 3.2}};
        for (double[] nota : notas) {
            int inicio = (int) (nota[0] * TAXA);
            int quantidade = (int) (nota[2] * TAXA);
            for (int j = 0; j < quantidade && inicio + j < total; j++) {
                double t = j * passo;
                double env = Math.pow(Math.sin(Math.PI * (j / (double) quantidade)), 2);
                amostras[inicio + j] += 0.12 * env * Math.sin(DOIS_PI * nota[1] * t);
            }
        }
        return normalizar(amostras, 0.50);
    }

    // ---------- vozes ----------

    private static double[] voz(double duracao, double inicial, double fim, String forma, double filtro,
                                double vibrato) {
        int total = (int) Math.rint(duracao * TAXA);
        double[] amostras = new double[total];
        double fase = 0.0;
        for (int i = 0; i < total; i++) {
            double progresso = i / (double) Math.max(1, total - 1);
            double t = i / (double) TAXA;
            double frequencia = inicial + (fim - inicial) * progresso;
            if (vibrato > 0.0) {
                frequencia *= 1.0 + 0.025 * Math.sin(DOIS_PI * vibrato * t);
            }
            fase += frequencia / TAXA;
            double base = switch (forma) {
                case "triangulo" -> 0.75 * triangulo(fase) + 0.25 * seno(fase * 2.0);
                case "quadrada" -> 0.70 * quadrada(fase) + 0.30 * seno(fase);
                case "serra" -> 0.65 * serra(fase) + 0.35 * triangulo(fase);
                case "grave" -> 0.65 * seno(fase) + 0.25 * seno(fase * 0.5) + 0.10 * triangulo(fase);
                default -> 0.80 * seno(fase) + 0.20 * triangulo(fase * 2.0);
            };
            amostras[i] = base * envelope(i, total, 0.006, duracao * 0.35);
        }
        if (filtro < 1.0) {
            amostras = passaBaixa(amostras, filtro);
        }
        return normalizar(amostras, 0.78);
    }

    // ---------- arquivo WAV (PCM mono de 16 bits) ----------

    private static double[] comBordasSuaves(double[] amostras) {
        double[] saida = amostras.clone();
        int borda = Math.min(32, saida.length / 8);
        for (int i = 0; i < borda; i++) {
            double ganho = i / (double) borda;
            saida[i] *= ganho;
            saida[saida.length - 1 - i] *= ganho;
        }
        return saida;
    }

    private static void gravar(Path arquivo, double[] amostras) throws IOException {
        int bytesDeDados = amostras.length * 2;
        ByteBuffer wav = ByteBuffer.allocate(44 + bytesDeDados).order(ByteOrder.LITTLE_ENDIAN);
        wav.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(36 + bytesDeDados);
        wav.put("WAVE".getBytes(StandardCharsets.US_ASCII));
        wav.put("fmt ".getBytes(StandardCharsets.US_ASCII)).putInt(16);
        wav.putShort((short) 1).putShort((short) 1).putInt(TAXA).putInt(TAXA * 2);
        wav.putShort((short) 2).putShort((short) 16);
        wav.put("data".getBytes(StandardCharsets.US_ASCII)).putInt(bytesDeDados);
        for (double amostra : amostras) {
            wav.putShort((short) Math.rint(limitar(amostra) * 32767.0));
        }
        Files.write(arquivo, wav.array());
    }

    /**
     * Mersenne Twister (MT19937) com a mesma inicialização do gerador original, para que o ruído dos
     * sons já versionados seja reproduzido sem alteração.
     */
    private static final class Sorteio {
        private final int[] estado = new int[624];
        private int indice = 624;

        Sorteio(long semente) {
            estado[0] = 19650218;
            for (int i = 1; i < 624; i++) {
                estado[i] = 1812433253 * (estado[i - 1] ^ (estado[i - 1] >>> 30)) + i;
            }
            int i = 1;
            for (int k = 624; k > 0; k--) {
                estado[i] = (estado[i] ^ ((estado[i - 1] ^ (estado[i - 1] >>> 30)) * 1664525)) + (int) semente;
                i++;
                if (i >= 624) {
                    estado[0] = estado[623];
                    i = 1;
                }
            }
            for (int k = 623; k > 0; k--) {
                estado[i] = (estado[i] ^ ((estado[i - 1] ^ (estado[i - 1] >>> 30)) * 1566083941)) - i;
                i++;
                if (i >= 624) {
                    estado[0] = estado[623];
                    i = 1;
                }
            }
            estado[0] = 0x80000000;
        }

        private int proximoInteiro() {
            if (indice >= 624) {
                for (int i = 0; i < 624; i++) {
                    int y = (estado[i] & 0x80000000) | (estado[(i + 1) % 624] & 0x7fffffff);
                    estado[i] = estado[(i + 397) % 624] ^ (y >>> 1) ^ ((y & 1) != 0 ? 0x9908b0df : 0);
                }
                indice = 0;
            }
            int y = estado[indice++];
            y ^= y >>> 11;
            y ^= (y << 7) & 0x9d2c5680;
            y ^= (y << 15) & 0xefc60000;
            return y ^ (y >>> 18);
        }

        /** Número em [0, 1) com 53 bits. */
        double proximo() {
            long alto = (proximoInteiro() >>> 5) & 0xffffffffL;
            long baixo = (proximoInteiro() >>> 6) & 0xffffffffL;
            return (alto * 67108864.0 + baixo) / 9007199254740992.0;
        }
    }
}
