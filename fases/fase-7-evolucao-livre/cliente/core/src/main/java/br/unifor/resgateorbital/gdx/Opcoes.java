package br.unifor.resgateorbital.gdx;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

/** Escolhas do jogador que valem para qualquer campanha: graficos e cor do traje. */
public final class Opcoes {
    private static final int[] TRAJES = {-1, 0x2f7ed8, 0x2fae66, 0xe9ecf2, 0x8e5bd0, 0xd23b3b};
    private static final String[] NOMES = {"laranja", "azul", "verde", "branco", "roxo", "vermelho"};

    private static final int[] PINTURAS = {-1, 0xc8202c, 0x1f6fe0, 0x23a05a, 0xdfe3ea, 0x7b3fc4};
    private static final String[] NOMES_DAS_PINTURAS = {"de fábrica", "vermelha", "azul", "verde", "branca", "roxa"};

    private static final String[] CASCOS = {"nave_casco", "casco_falcao", "casco_arraia", "casco_libelula",
            "casco_besouro"};
    private static final String[] NOMES_DOS_CASCOS = {"Jangada", "Falcão", "Arraia", "Libélula", "Besouro"};

    private final Preferences guardado;
    private int casco;
    private int pintura;
    private int traje;
    private boolean altos;

    public Opcoes(String nome) {
        guardado = Gdx.app.getPreferences(nome);
        traje = Math.floorMod(guardado.getInteger("traje", 0), TRAJES.length);
        pintura = Math.floorMod(guardado.getInteger("pintura", 0), PINTURAS.length);
        casco = Math.floorMod(guardado.getInteger("casco", 0), CASCOS.length);
        // Celular comeca nos graficos leves.
        altos = guardado.getBoolean("graficosAltos", Gdx.app.getType() == Application.ApplicationType.Desktop);
    }

    /** Cor do traje do jogador, ou -1 para o laranja da propria textura. */
    public int corDoTraje() {
        return TRAJES[traje];
    }

    public String nomeDoTraje() {
        return NOMES[traje];
    }

    public void proximoTraje() {
        traje = (traje + 1) % TRAJES.length;
        guardado.putInteger("traje", traje);
        guardado.flush();
    }

    /** Cor das faixas da nave, ou -1 para a de fabrica. */
    public int corDaNave() {
        return PINTURAS[pintura];
    }

    public String nomeDaPintura() {
        return NOMES_DAS_PINTURAS[pintura];
    }

    public void proximaPintura() {
        pintura = (pintura + 1) % PINTURAS.length;
        guardado.putInteger("pintura", pintura);
        guardado.flush();
    }

    /** Arquivo do modelo do casco escolhido. */
    public String casco() {
        return CASCOS[casco];
    }

    public String nomeDoCasco() {
        return NOMES_DOS_CASCOS[casco];
    }

    public void proximoCasco() {
        casco = (casco + 1) % CASCOS.length;
        guardado.putInteger("casco", casco);
        guardado.flush();
    }

    public boolean graficosAltos() {
        return altos;
    }

    public void alternarGraficos() {
        altos = !altos;
        guardado.putBoolean("graficosAltos", altos);
        guardado.flush();
    }
}
