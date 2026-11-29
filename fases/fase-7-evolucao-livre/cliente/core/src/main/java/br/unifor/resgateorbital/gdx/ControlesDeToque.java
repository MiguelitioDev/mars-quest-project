package br.unifor.resgateorbital.gdx;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;

/**
 * Alavanca e botões na tela do celular. Cada dedo que cai sobre um controle vira teclas para o jogo; os
 * outros dedos seguem para o destino (botões da interface e giro da câmera). Coordenadas em pixels, com a
 * origem no canto superior esquerdo.
 */
public final class ControlesDeToque extends InputAdapter {
    /** Um botão redondo que mantém uma tecla apertada. */
    public record Botao(String rotulo, int tecla, float x, float y, float raio) {
        boolean contem(float px, float py) {
            return Math.hypot(px - x, py - y) <= raio;
        }
    }

    private static final float ZONA_MORTA = 0.3f;

    private final InputProcessor destino;
    private final BooleanSupplier ativo;
    private final Map<Integer, Botao> dedosEmBotoes = new HashMap<>();
    private final Set<Integer> teclasDaAlavanca = new HashSet<>();
    private List<Botao> botoes = List.of();
    private int dedoDaAlavanca = -1;
    private float alavancaX;
    private float alavancaY;
    private float raio;

    public ControlesDeToque(InputProcessor destino, BooleanSupplier ativo) {
        this.destino = destino;
        this.ativo = ativo;
    }

    /** Reposiciona os controles; chamado quando a tela muda de tamanho. */
    public void redimensionar(int largura, int altura) {
        soltar();
        raio = Math.min(largura, altura) * 0.16f;
        alavancaX = raio * 1.35f;
        alavancaY = altura - raio * 1.9f;
        float r = raio * 0.48f;
        float x = largura - r * 1.4f;
        float y = altura - r * 4.2f;
        botoes = List.of(new Botao("Jato", Keys.SPACE, x, y, r),
                new Botao("Turbo", Keys.SHIFT_LEFT, x - r * 2.3f, y, r),
                new Botao("+", Keys.W, x, y - r * 2.3f, r),
                new Botao("-", Keys.S, x - r * 2.3f, y - r * 2.3f, r),
                new Botao("Tiro", Keys.R, x - r * 4.6f, y, r),
                new Botao("Arma", Keys.TAB, x - r * 4.6f, y - r * 2.3f, r));
    }

    public List<Botao> botoes() {
        return botoes;
    }

    public float alavancaX() {
        return alavancaX;
    }

    public float alavancaY() {
        return alavancaY;
    }

    public float raioDaAlavanca() {
        return raio;
    }

    public boolean visivel() {
        return ativo.getAsBoolean();
    }

    @Override
    public boolean touchDown(int x, int y, int dedo, int botao) {
        if (ativo.getAsBoolean()) {
            if (dedoDaAlavanca < 0 && Math.hypot(x - alavancaX, y - alavancaY) <= raio) {
                dedoDaAlavanca = dedo;
                mover(x, y);
                return true;
            }
            for (Botao b : botoes) {
                if (b.contem(x, y)) {
                    dedosEmBotoes.put(dedo, b);
                    destino.keyDown(b.tecla());
                    return true;
                }
            }
        }
        return destino.touchDown(x, y, dedo, botao);
    }

    @Override
    public boolean touchDragged(int x, int y, int dedo) {
        if (dedo == dedoDaAlavanca) {
            mover(x, y);
            return true;
        }
        return dedosEmBotoes.containsKey(dedo) || destino.touchDragged(x, y, dedo);
    }

    @Override
    public boolean touchUp(int x, int y, int dedo, int botao) {
        if (dedo == dedoDaAlavanca) {
            dedoDaAlavanca = -1;
            ajustar(new HashSet<>());
            return true;
        }
        Botao solto = dedosEmBotoes.remove(dedo);
        if (solto != null) {
            destino.keyUp(solto.tecla());
            return true;
        }
        return destino.touchUp(x, y, dedo, botao);
    }

    @Override
    public boolean touchCancelled(int x, int y, int dedo, int botao) {
        return touchUp(x, y, dedo, botao);
    }

    @Override
    public boolean keyDown(int tecla) {
        return destino.keyDown(tecla);
    }

    @Override
    public boolean keyUp(int tecla) {
        return destino.keyUp(tecla);
    }

    @Override
    public boolean keyTyped(char caractere) {
        return destino.keyTyped(caractere);
    }

    /** Solta tudo o que estiver apertado. */
    public void soltar() {
        dedoDaAlavanca = -1;
        ajustar(new HashSet<>());
        for (Botao b : dedosEmBotoes.values()) {
            destino.keyUp(b.tecla());
        }
        dedosEmBotoes.clear();
    }

    private void mover(float x, float y) {
        float dx = (x - alavancaX) / raio;
        float dy = (y - alavancaY) / raio;
        Set<Integer> novas = new HashSet<>();
        if (dx > ZONA_MORTA) {
            novas.add(Keys.RIGHT);
        } else if (dx < -ZONA_MORTA) {
            novas.add(Keys.LEFT);
        }
        if (dy < -ZONA_MORTA) {
            novas.add(Keys.UP);
        } else if (dy > ZONA_MORTA) {
            novas.add(Keys.DOWN);
        }
        ajustar(novas);
    }

    private void ajustar(Set<Integer> novas) {
        for (int tecla : new HashSet<>(teclasDaAlavanca)) {
            if (!novas.contains(tecla)) {
                destino.keyUp(tecla);
                teclasDaAlavanca.remove(tecla);
            }
        }
        for (int tecla : novas) {
            if (teclasDaAlavanca.add(tecla)) {
                destino.keyDown(tecla);
            }
        }
    }
}
