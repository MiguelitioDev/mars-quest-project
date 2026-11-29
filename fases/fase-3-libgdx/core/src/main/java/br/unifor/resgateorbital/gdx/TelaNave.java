package br.unifor.resgateorbital.gdx;

import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.jogo.Sala;
import br.unifor.resgateorbital.gdx.render.InteriorDaNave;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.ScreenUtils;

/** O jogador anda por dentro da nave. A tela só lê o teclado e desenha; a colisão é regra de {@link Sala}. */
final class TelaNave extends ScreenAdapter {
    private static final double PASSO_MAXIMO = 0.05;

    private final ResgateOrbital jogo;
    private final Sala sala = new Sala();
    private final InteriorDaNave interior = new InteriorDaNave();
    private final PerspectiveCamera camera = new PerspectiveCamera(68, 1280, 760);
    private final Matrix4 projecao = new Matrix4();

    TelaNave(ResgateOrbital jogo) {
        this.jogo = jogo;
        sala.colocar(Sala.SAIDA.copia(), 0);
    }

    @Override
    public void resize(int largura, int altura) {
        camera.viewportWidth = largura;
        camera.viewportHeight = altura;
        projecao.setToOrtho2D(0, 0, largura, altura);
    }

    @Override
    public void render(float delta) {
        double dt = Math.min(delta, PASSO_MAXIMO);
        double giro = tecla(Keys.A, Keys.LEFT) - tecla(Keys.D, Keys.RIGHT);
        double frente = tecla(Keys.W, Keys.UP) - tecla(Keys.S, Keys.DOWN);
        sala.angulo += giro * 2.2 * dt;
        double dx = -Math.sin(sala.angulo);
        double dz = -Math.cos(sala.angulo);
        double olhar = sala.angulo;
        sala.mover(dt, new Vetor3(dx * frente * 2.6, 0, dz * frente * 2.6));
        // Em primeira pessoa quem manda no olhar é o jogador, também ao andar para trás.
        sala.angulo = olhar;

        camera.position.set((float) sala.posicao.x, 1.6f, (float) sala.posicao.z);
        camera.direction.set((float) -Math.sin(olhar), -0.06f, (float) -Math.cos(olhar)).nor();
        camera.up.set(0, 1, 0);
        camera.near = 0.05f;
        camera.far = 60;
        camera.update();
        ScreenUtils.clear(0.01f, 0.02f, 0.05f, 1, true);
        interior.desenhar(camera.combined);

        Sala.Ponto perto = sala.pontoPerto();
        jogo.lote().setProjectionMatrix(projecao);
        jogo.lote().begin();
        jogo.fonte().getData().setScale(1.5f);
        jogo.fonte().draw(jogo.lote(), "Dentro da nave   [Esc] Menu   [T] Tutorial", 20, 40);
        if (perto != null) {
            String texto = perto == Sala.Ponto.MAPA ? "Missões: disponíveis na Fase 4" : perto.rotulo;
            jogo.fonte().draw(jogo.lote(), texto, 20, 80);
        }
        jogo.fonte().getData().setScale(1);
        jogo.lote().end();

        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            jogo.voltar();
        } else if (Gdx.input.isKeyJustPressed(Keys.T)) {
            jogo.abrir(Navegacao.Tela.TUTORIAL);
        }
    }

    private static int tecla(int primeira, int segunda) {
        return Gdx.input.isKeyPressed(primeira) || Gdx.input.isKeyPressed(segunda) ? 1 : 0;
    }

    @Override
    public void dispose() {
        interior.dispose();
    }
}
