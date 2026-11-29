package br.unifor.resgateorbital.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Disposable;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/** Efeitos, musicas com troca suave, motor e o vento da tempestade (gerado por codigo). */
public final class Som implements Disposable {
    private final Map<String, Sound> efeitos = new HashMap<>();
    private final Map<String, Music> musicas = new HashMap<>();
    private final Map<String, Float> volumes = new HashMap<>();
    private Sound motor;
    private long idMotor = -1;
    private Sound vento;
    private long idVento = -1;
    public boolean ligado = true;
    private Sound chiado;
    private Sound sopro;
    private long idSopro = -1;
    private boolean soproNoVazio;

    /** O barulho da mochila: ronco do fogo em Marte, chiado de gas onde nao ha ar. */
    public void jato(boolean ligadoAgora, boolean comAr) {
        boolean querer = ligado && ligadoAgora;
        if (idSopro != -1 && (!querer || soproNoVazio == comAr)) {
            sopro.stop(idSopro);
            idSopro = -1;
        }
        if (querer && idSopro == -1) {
            if (comAr) {
                sopro = efeito("thrusterFire_000");
            } else {
                if (chiado == null) {
                    chiado = Gdx.audio.newSound(gerarChiado());
                }
                sopro = chiado;
            }
            soproNoVazio = !comAr;
            idSopro = sopro.loop(comAr ? 0.28f : 0.32f, comAr ? 1.25f : 1, 0);
        }
    }

    /** Chiado de gas escapando: ruido agudo com leve tremor, feito para repetir sem estalo. */
    private static FileHandle gerarChiado() {
        int taxa = 22050;
        int amostras = taxa;
        float[] v = new float[amostras];
        Random r = new Random(23);
        float anterior = 0;
        float agudo = 0;
        for (int i = 0; i < amostras; i++) {
            float ruido = r.nextFloat() * 2 - 1;
            // So o que muda depressa passa: tira o grave.
            agudo = 0.62f * (agudo + ruido - anterior);
            anterior = ruido;
            double rajada = 0.75 + 0.25 * Math.sin(2 * Math.PI * i / amostras * 9);
            v[i] = (float) (agudo * rajada * 0.55);
        }
        return wav("resgate-orbital-gas.wav", v, taxa);
    }

    public void tocar(String nome, float volume, float tom) {
        // Carrega mesmo com o som desligado: assim um nome errado aparece nos testes automaticos.
        Sound som = efeito(nome);
        if (ligado) {
            som.play(volume, Math.max(0.5f, Math.min(2f, tom)), 0);
        }
    }

    public void tocar(String nome, float volume) {
        tocar(nome, volume, 1);
    }

    private Sound efeito(String nome) {
        return efeitos.computeIfAbsent(nome, n -> Gdx.audio.newSound(Gdx.files.internal("audio/" + n + ".ogg")));
    }

    /**
     * @param clima espaco, marte, tempestade ou vazio
     */
    public void atualizar(float dt, String clima, float volumeDoMotor, float tomDoMotor, float ventania) {
        String[][] faixas = {{"espaco", "Starfire"}, {"marte", "Aurora"}, {"tempestade", "EyesInTheVoid"}};
        for (String[] f : faixas) {
            float querer = ligado && f[0].equals(clima) ? 0.42f : 0;
            float atual = volumes.getOrDefault(f[1], 0f);
            if (querer == 0 && atual == 0) {
                continue;
            }
            atual += (querer - atual) * Math.min(1, dt * 1.2f);
            Music m = musicas.computeIfAbsent(f[1], n -> Gdx.audio.newMusic(Gdx.files.internal("audio/" + n + ".mp3")));
            if (querer == 0 && atual < 0.01f) {
                atual = 0;
                m.pause();
            } else {
                m.setLooping(true);
                m.setVolume(atual);
                if (!m.isPlaying()) {
                    m.play();
                }
            }
            volumes.put(f[1], atual);
        }
        if (motor == null) {
            motor = efeito("spaceEngineLow_000");
        }
        float vm = ligado ? volumeDoMotor : 0;
        if (idMotor == -1 && vm > 0.01f) {
            idMotor = motor.loop(vm);
        }
        if (idMotor != -1) {
            motor.setVolume(idMotor, vm);
            motor.setPitch(idMotor, Math.max(0.5f, Math.min(2f, tomDoMotor)));
        }
        float vv = ligado ? ventania : 0;
        if (vv > 0.01f && vento == null) {
            vento = Gdx.audio.newSound(gerarVento());
        }
        if (vento != null) {
            if (idVento == -1 && vv > 0.01f) {
                idVento = vento.loop(vv);
            }
            if (idVento != -1) {
                vento.setVolume(idVento, vv);
            }
        }
    }

    /** Ruido grave que da a volta sem estalo: o pacote de sons nao tem vento gravado. */
    private static FileHandle gerarVento() {
        int taxa = 22050;
        int amostras = taxa * 4;
        int emenda = taxa / 2;
        float[] bruto = new float[amostras + emenda];
        Random r = new Random(7);
        float acumulado = 0;
        float filtrado = 0;
        for (int i = 0; i < bruto.length; i++) {
            acumulado = (acumulado + (r.nextFloat() * 2 - 1) * 0.08f) / 1.02f;
            filtrado += (acumulado - filtrado) * 0.35f;
            double onda = 0.7 + 0.3 * Math.sin(2 * Math.PI * i / amostras * 3);
            bruto[i] = (float) (filtrado * 2.4 * onda);
        }
        float[] pronto = new float[amostras];
        for (int i = 0; i < amostras; i++) {
            float v = bruto[i];
            if (i < emenda) {
                float k = (float) i / emenda;
                v = v * k + bruto[amostras + i] * (1 - k);
            }
            pronto[i] = v;
        }
        return wav("resgate-orbital-vento.wav", pronto, taxa);
    }

    /** Grava amostras entre -1 e 1 num WAV temporario. */
    private static FileHandle wav(String nome, float[] amostras, int taxa) {
        int total = amostras.length;
        ByteBuffer b = ByteBuffer.allocate(44 + total * 2).order(ByteOrder.LITTLE_ENDIAN);
        b.put("RIFF".getBytes()).putInt(36 + total * 2).put("WAVEfmt ".getBytes()).putInt(16);
        b.putShort((short) 1).putShort((short) 1).putInt(taxa).putInt(taxa * 2).putShort((short) 2).putShort((short) 16);
        b.put("data".getBytes()).putInt(total * 2);
        for (float v : amostras) {
            b.putShort((short) (Math.max(-1, Math.min(1, v)) * 30000));
        }
        FileHandle arquivo = Gdx.files.absolute(System.getProperty("java.io.tmpdir") + "/" + nome);
        arquivo.writeBytes(b.array(), false);
        return arquivo;
    }

    /** Abre todos os arquivos de audio sem tocar, para conferir que existem e decodificam. */
    int conferir() {
        int abertos = 0;
        for (FileHandle f : Gdx.files.internal("audio").list()) {
            if (f.extension().equals("ogg")) {
                efeito(f.nameWithoutExtension());
            } else {
                musicas.computeIfAbsent(f.nameWithoutExtension(), n -> Gdx.audio.newMusic(f));
            }
            abertos++;
        }
        Sound teste = Gdx.audio.newSound(gerarVento());
        teste.dispose();
        teste = Gdx.audio.newSound(gerarChiado());
        teste.dispose();
        return abertos + 2;
    }

    /** Silencia tudo quando a janela perde o foco. */
    public void calar() {
        for (Music m : musicas.values()) {
            m.pause();
        }
        for (Sound s : efeitos.values()) {
            s.stop();
        }
        if (vento != null) {
            vento.stop();
        }
        idMotor = -1;
        idVento = -1;
        idSopro = -1;
        if (chiado != null) {
            chiado.stop();
        }
    }

    @Override
    public void dispose() {
        efeitos.values().forEach(Sound::dispose);
        musicas.values().forEach(Music::dispose);
        if (vento != null) {
            vento.dispose();
        }
        if (chiado != null) {
            chiado.dispose();
        }
    }
}
