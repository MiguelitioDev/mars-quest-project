package br.unifor.resgateorbital.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

/**
 * As fontes da interface. No computador o lancador as gera a partir das fontes do sistema; sem elas, vale a
 * fonte que acompanha a libGDX.
 */
public final class Fontes implements Disposable {
    /** Os arquivos sao gerados maiores e reduzidos, para as letras ficarem nitidas. */
    public static final float AMPLIACAO = 1.5f;

    public final BitmapFont pequena;
    public final BitmapFont media;
    public final BitmapFont texto;
    public final BitmapFont titulo;
    public final BitmapFont grande;
    public final BitmapFont enorme;

    public Fontes(String pasta) {
        pequena = criar(pasta, "pequena", 13);
        media = criar(pasta, "media", 15);
        texto = criar(pasta, "texto", 18);
        titulo = criar(pasta, "titulo", 21);
        grande = criar(pasta, "grande", 34);
        enorme = criar(pasta, "enorme", 62);
    }

    private static BitmapFont criar(String pasta, String nome, int tamanho) {
        BitmapFont f;
        FileHandle arquivo = pasta == null ? null : Gdx.files.absolute(pasta + "/" + nome + ".fnt");
        if (arquivo != null && arquivo.exists()) {
            Texture textura = new Texture(Gdx.files.absolute(pasta + "/" + nome + ".png"));
            textura.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            f = new BitmapFont(arquivo, new TextureRegion(textura), false);
            f.getData().setScale(1 / AMPLIACAO);
        } else {
            f = new BitmapFont();
            f.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            f.getData().setScale(tamanho / 15f);
        }
        f.setUseIntegerPositions(false);
        return f;
    }

    @Override
    public void dispose() {
        for (BitmapFont f : new BitmapFont[] {pequena, media, texto, titulo, grande, enorme}) {
            f.dispose();
        }
    }
}
