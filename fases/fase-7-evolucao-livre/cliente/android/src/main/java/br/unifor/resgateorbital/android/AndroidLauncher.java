package br.unifor.resgateorbital.android;

import android.os.Bundle;

import br.unifor.resgateorbital.gdx.ResgateOrbital;

import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;

/** Abre o jogo no celular, com controles por toque. */
public class AndroidLauncher extends AndroidApplication {
    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        // 10.0.2.2 e o computador visto pelo emulador; no aparelho, troque na tela "Conta e servidor".
        if (System.getProperty("resgate.servidor") == null) {
            System.setProperty("resgate.servidor", "http://10.0.2.2:8080");
        }
        AndroidApplicationConfiguration configuracao = new AndroidApplicationConfiguration();
        configuracao.useImmersiveMode = true;
        configuracao.depth = 24;
        // Sem pasta de fontes geradas: o jogo usa a fonte que acompanha a libGDX.
        initialize(new ResgateOrbital(null, null).comToque(), configuracao);
    }
}
