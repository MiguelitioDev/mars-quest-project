package br.unifor.resgateorbital.android;

import android.content.pm.ApplicationInfo;
import android.os.Bundle;

import br.unifor.resgateorbital.gdx.ResgateOrbital;

import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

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
        initialize(new ResgateOrbital(null, roteiroDeTeste()).comToque(), configuracao);
    }

    /**
     * Somente no APK de depuração: o teste automático manda comandos separados por ponto e vírgula
     * ("am start ... --es roteiro 'nova;pular'").
     */
    private String roteiroDeTeste() {
        String comandos = getIntent().getStringExtra("roteiro");
        boolean depuracao = (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        if (comandos == null || !depuracao) {
            return null;
        }
        File arquivo = new File(getFilesDir(), "roteiro.txt");
        try (FileOutputStream saida = new FileOutputStream(arquivo)) {
            saida.write(comandos.replace(';', '\n').getBytes(StandardCharsets.UTF_8));
        } catch (IOException erro) {
            throw new IllegalStateException("Não foi possível gravar o roteiro de teste.", erro);
        }
        return arquivo.getAbsolutePath();
    }
}
