package br.unifor.resgateorbital.gdx.render;

import br.unifor.resgateorbital.domain.geo.Vetor3;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Disposable;

/** Malha do interior da nave com uma luz simples; cria e libera os próprios recursos de vídeo. */
public final class InteriorDaNave implements Disposable {
    private static final String VERTICE = """
            #version 120
            attribute vec3 a_pos; attribute vec3 a_nor; attribute vec4 a_cor;
            uniform mat4 u_projVista;
            varying vec3 vN; varying vec4 vCor;
            void main() { vN = a_nor; vCor = a_cor; gl_Position = u_projVista * vec4(a_pos, 1.0); }
            """;
    private static final String FRAGMENTO = """
            #version 120
            varying vec3 vN; varying vec4 vCor;
            void main() {
                vec3 n = normalize(vN);
                float luz = 0.45 + 0.45 * max(dot(n, normalize(vec3(0.3, 1.0, 0.4))), 0.0)
                        + 0.25 * max(dot(n, normalize(vec3(-0.5, 0.2, -0.8))), 0.0);
                // vCor.a guarda o brilho proprio de telas e lampadas.
                vec3 c = vCor.rgb * (luz + vCor.a);
                gl_FragColor = vec4(pow(c, vec3(1.0 / 2.2)), 1.0);
            }
            """;

    private final ShaderProgram programa;
    private final Construtor.Malha malha;

    public InteriorDaNave() {
        programa = new ShaderProgram(VERTICE, FRAGMENTO);
        if (!programa.isCompiled()) {
            throw new IllegalStateException("Sombreador do interior não compilou:\n" + programa.getLog());
        }
        Construtor construtor = new Construtor();
        construtor.copiar(new Modelos().carregar("interior").vertices, 1, null, new Vetor3());
        malha = construtor.construir();
    }

    public void desenhar(Matrix4 projecaoEVista) {
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        programa.bind();
        programa.setUniformMatrix("u_projVista", projecaoEVista);
        malha.desenhar(programa);
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
    }

    @Override
    public void dispose() {
        malha.dispose();
        programa.dispose();
    }
}
