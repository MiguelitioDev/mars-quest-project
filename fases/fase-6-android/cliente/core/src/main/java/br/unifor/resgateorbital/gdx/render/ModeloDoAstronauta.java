package br.unifor.resgateorbital.gdx.render;

import br.unifor.resgateorbital.domain.anim.Esqueleto;
import br.unifor.resgateorbital.domain.anim.Osso;
import br.unifor.resgateorbital.domain.geo.Vetor3;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.GdxRuntimeException;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;

/** Conteudo de personagem/astronauta.bin, gerado por ferramentas/preparar_astronauta.py. */
public final class ModeloDoAstronauta {
    /** Posicao, normal, textura, quatro ossos e quatro pesos. */
    static final int FLOATS_POR_VERTICE = 16;

    public final Esqueleto esqueleto;
    /** Vertices de cada nivel de detalhe: 0 completo, 1 leve. */
    final float[][] vertices;
    final short[][] indices;

    private ModeloDoAstronauta(Esqueleto esqueleto, float[][] vertices, short[][] indices) {
        this.esqueleto = esqueleto;
        this.vertices = vertices;
        this.indices = indices;
    }

    public static ModeloDoAstronauta ler(FileHandle arquivo) {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(arquivo.read()))) {
            if (in.readInt() != 0x41535452 || in.readInt() != 1 || in.readInt() != Osso.values().length) {
                throw new GdxRuntimeException("Arquivo do astronauta em formato inesperado: " + arquivo);
            }
            Vetor3[] juntas = new Vetor3[Osso.values().length];
            for (Osso o : Osso.values()) {
                String nome = in.readUTF();
                int pai = in.readInt();
                if (!o.name().equals(nome) || o.pai() != pai) {
                    throw new GdxRuntimeException("Osso fora de ordem no arquivo do astronauta: " + nome);
                }
                juntas[o.ordinal()] = ponto(in);
            }
            Vetor3[] solas = {ponto(in), ponto(in), ponto(in), ponto(in)};
            Vetor3[] bocais = {ponto(in), ponto(in)};
            int niveis = in.readInt();
            float[][] vertices = new float[niveis][];
            short[][] indices = new short[niveis][];
            for (int n = 0; n < niveis; n++) {
                vertices[n] = new float[in.readInt() * FLOATS_POR_VERTICE];
                for (int i = 0; i < vertices[n].length; i++) {
                    vertices[n][i] = in.readFloat();
                }
                indices[n] = new short[in.readInt()];
                for (int i = 0; i < indices[n].length; i++) {
                    indices[n][i] = in.readShort();
                }
            }
            return new ModeloDoAstronauta(new Esqueleto(juntas, solas, bocais), vertices, indices);
        } catch (IOException e) {
            throw new GdxRuntimeException("Nao foi possivel ler " + arquivo, e);
        }
    }

    private static Vetor3 ponto(DataInputStream in) throws IOException {
        return new Vetor3(in.readFloat(), in.readFloat(), in.readFloat());
    }
}
