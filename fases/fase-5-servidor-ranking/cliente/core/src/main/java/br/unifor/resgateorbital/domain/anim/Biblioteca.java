package br.unifor.resgateorbital.domain.anim;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** Os movimentos gravados do astronauta, escritos por ferramentas/preparar_animacoes.py. */
public final class Biblioteca {
    private final Map<String, Clipe> clipes = new HashMap<>();

    private Biblioteca() {
    }

    public static Biblioteca ler(InputStream entrada) throws IOException {
        DataInputStream d = new DataInputStream(entrada);
        byte[] marca = new byte[4];
        d.readFully(marca);
        if (marca[0] != 'A' || marca[1] != 'N' || marca[2] != 'M' || marca[3] != '1') {
            throw new IOException("nao e um arquivo de animacoes");
        }
        Biblioteca b = new Biblioteca();
        for (int i = d.readInt(); i > 0; i--) {
            String nome = d.readUTF();
            double duracao = d.readFloat();
            float[][] quadros = new float[d.readInt()][Clipe.FLOATS_POR_QUADRO];
            boolean repete = d.readByte() != 0;
            for (float[] quadro : quadros) {
                for (int k = 0; k < quadro.length; k++) {
                    quadro[k] = d.readFloat();
                }
            }
            b.clipes.put(nome, new Clipe(duracao, repete, quadros));
        }
        return b;
    }

    public Clipe clipe(String nome) {
        Clipe c = clipes.get(nome);
        if (c == null) {
            throw new IllegalArgumentException("movimento desconhecido: " + nome);
        }
        return c;
    }
}
