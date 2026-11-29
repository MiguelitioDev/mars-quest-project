package br.unifor.resgateorbital.gdx;

import br.unifor.resgateorbital.domain.historia.ProgressoRepository;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

import java.util.HashMap;
import java.util.Map;

/** Guarda a campanha nas preferencias da libGDX (funciona no computador e no Android). */
public final class ProgressoEmPreferencias implements ProgressoRepository {
    private final String nome;

    public ProgressoEmPreferencias(String nome) {
        this.nome = nome;
    }

    @Override
    public Map<String, String> carregar() {
        Map<String, String> saida = new HashMap<>();
        Preferences p = Gdx.app.getPreferences(nome);
        for (Map.Entry<String, ?> e : p.get().entrySet()) {
            saida.put(e.getKey(), String.valueOf(e.getValue()));
        }
        return saida;
    }

    @Override
    public void salvar(Map<String, String> dados) {
        Preferences p = Gdx.app.getPreferences(nome);
        p.clear();
        dados.forEach(p::putString);
        p.flush();
    }
}
