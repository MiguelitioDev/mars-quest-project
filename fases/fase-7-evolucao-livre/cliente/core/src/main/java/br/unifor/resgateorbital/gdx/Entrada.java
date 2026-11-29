package br.unifor.resgateorbital.gdx;

import br.unifor.resgateorbital.domain.geo.Mat;
import br.unifor.resgateorbital.domain.jogo.Nave;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Teclado e mouse reunidos numa leitura so. As teclas de acao sao eventos (apertar uma vez), e botoes da
 * tela nunca guardam foco: assim o espaco do jato nao aperta um botao sem querer.
 */
public final class Entrada extends InputAdapter {
    private final Set<Integer> seguradas = new HashSet<>();
    private final List<Integer> apertadas = new ArrayList<>();
    private final List<int[]> cliques = new ArrayList<>();
    private double arrastoX;
    private double arrastoY;
    private int ultimoX;
    private int ultimoY;
    private boolean arrastando;
    private boolean mouseNaJanela;
    private int mouseX;
    private int mouseY;
    /** Verdadeiro enquanto o ponteiro esta sobre um botao ou painel. */
    public boolean sobreInterface;
    /** Nos testes automaticos o mouse de verdade nao pode pilotar. */
    public boolean ignorarMouse;
    /** No celular o dedo na tela nao mira a nave: quem pilota e a alavanca. */
    public boolean semMira;

    @Override
    public boolean keyDown(int tecla) {
        seguradas.add(tecla);
        apertadas.add(tecla);
        return true;
    }

    private final StringBuilder digitado = new StringBuilder();

    @Override
    public boolean keyTyped(char caractere) {
        digitado.append(caractere);
        return true;
    }

    /** O que foi digitado desde a ultima leitura. */
    public String textoDigitado() {
        String texto = digitado.toString();
        digitado.setLength(0);
        return texto;
    }

    @Override
    public boolean keyUp(int tecla) {
        seguradas.remove(tecla);
        return true;
    }

    private boolean capturado;
    private boolean semReferencia;

    /** Com o cursor preso, qualquer movimento do mouse vira giro de camera. */
    public void capturar(boolean preso) {
        if (preso != capturado) {
            capturado = preso;
            semReferencia = true;
            arrastando = false;
        }
    }

    @Override
    public boolean touchDown(int x, int y, int dedo, int botao) {
        if (capturado) {
            // O cursor esta escondido: o clique atira em vez de acertar um botao que o jogador nao ve.
            if (botao == Buttons.LEFT) {
                seguradas.add(Keys.BUTTON_R1);
            }
            return true;
        }
        cliques.add(new int[] {x, y});
        arrastando = true;
        ultimoX = x;
        ultimoY = y;
        return true;
    }

    @Override
    public boolean touchUp(int x, int y, int dedo, int botao) {
        arrastando = false;
        seguradas.remove(Keys.BUTTON_R1);
        return true;
    }

    @Override
    public boolean touchDragged(int x, int y, int dedo) {
        if (capturado) {
            return mouseMoved(x, y);
        }
        if (arrastando && !ignorarMouse) {
            arrastoX += x - ultimoX;
            arrastoY += y - ultimoY;
        }
        ultimoX = x;
        ultimoY = y;
        return mouseMoved(x, y);
    }

    @Override
    public boolean mouseMoved(int x, int y) {
        if (capturado) {
            if (!semReferencia && !ignorarMouse) {
                arrastoX += x - ultimoX;
                arrastoY += y - ultimoY;
            }
            semReferencia = false;
            ultimoX = x;
            ultimoY = y;
        }
        mouseX = x;
        mouseY = y;
        mouseNaJanela = true;
        return true;
    }

    /** Esquece tudo o que estava apertado: ao trocar de modo ou perder o foco nada fica "preso". */
    public void soltarTudo() {
        seguradas.clear();
        apertadas.clear();
        cliques.clear();
        digitado.setLength(0);
        arrastando = false;
        arrastoX = 0;
        arrastoY = 0;
        mouseNaJanela = false;
    }

    /** Zera a mira do mouse ate ele se mexer de novo. */
    public void centralizarMira() {
        mouseNaJanela = false;
    }

    public List<Integer> teclasApertadas() {
        List<Integer> copia = new ArrayList<>(apertadas);
        apertadas.clear();
        return copia;
    }

    public List<int[]> cliques() {
        List<int[]> copia = new ArrayList<>(cliques);
        cliques.clear();
        return copia;
    }

    public double[] arrasto() {
        double[] r = {arrastoX, arrastoY};
        arrastoX = 0;
        arrastoY = 0;
        return r;
    }

    public int mouseX() {
        return mouseX;
    }

    public int mouseY() {
        return mouseY;
    }

    public boolean segurando(int tecla) {
        return seguradas.contains(tecla);
    }

    private int par(int mais, int menos) {
        return (segurando(mais) ? 1 : 0) - (segurando(menos) ? 1 : 0);
    }

    private static double zonaMorta(double v) {
        return Math.signum(v) * Math.max(0, Math.abs(v) - 0.14) / 0.86;
    }

    public Nave.Comando voo() {
        Nave.Comando c = new Nave.Comando();
        double setaX = par(Keys.RIGHT, Keys.LEFT);
        double setaY = par(Keys.UP, Keys.DOWN);
        double miraX = 0;
        double miraY = 0;
        if (mouseNaJanela && !sobreInterface && !ignorarMouse && !semMira) {
            double raio = Math.min(Gdx.graphics.getWidth(), Gdx.graphics.getHeight()) * 0.42;
            miraX = zonaMorta(Mat.limitar((mouseX - Gdx.graphics.getWidth() / 2.0) / raio, -1, 1));
            miraY = zonaMorta(Mat.limitar(-(mouseY - Gdx.graphics.getHeight() / 2.0) / raio, -1, 1));
        }
        c.x = setaX != 0 ? setaX : miraX;
        c.y = setaY != 0 ? setaY : miraY;
        c.rolar = par(Keys.D, Keys.A);
        c.acelerar = par(Keys.W, Keys.S);
        c.turbo = segurando(Keys.SHIFT_LEFT) || segurando(Keys.SHIFT_RIGHT);
        return c;
    }

    /** Direcao de caminhada: {lado, frente}, com tamanho no maximo 1. */
    public double[] passo() {
        double x = Mat.limitar(par(Keys.D, Keys.A) + par(Keys.RIGHT, Keys.LEFT), -1, 1);
        double y = Mat.limitar(par(Keys.W, Keys.S) + par(Keys.UP, Keys.DOWN), -1, 1);
        double n = Math.hypot(x, y);
        return n > 1 ? new double[] {x / n, y / n} : new double[] {x, y};
    }

    public boolean correr() {
        return segurando(Keys.SHIFT_LEFT) || segurando(Keys.SHIFT_RIGHT);
    }

    /** Botao esquerdo com o cursor preso, ou a tecla R. */
    public boolean atirando() {
        return segurando(Keys.R) || segurando(Keys.BUTTON_R1);
    }

    public boolean jato() {
        return segurando(Keys.SPACE);
    }

    /** O jogador assumiu o controle (usado para desligar o piloto automatico). */
    public boolean mexeuNoManche() {
        return par(Keys.D, Keys.A) != 0 || par(Keys.W, Keys.S) != 0 || par(Keys.RIGHT, Keys.LEFT) != 0
                || par(Keys.UP, Keys.DOWN) != 0 || segurando(Keys.SHIFT_LEFT) || segurando(Keys.SHIFT_RIGHT);
    }
}
