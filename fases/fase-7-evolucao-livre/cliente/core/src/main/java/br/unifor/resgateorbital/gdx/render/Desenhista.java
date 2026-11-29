package br.unifor.resgateorbital.gdx.render;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.mundo.Relevo;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Disposable;

/** Desenha ceu, malhas solidas e o interior da nave. */
public final class Desenhista implements Disposable {
    public static final int OBJETO = 0;
    public static final int TERRENO = 1;
    public static final int ASTEROIDE = 2;

    private final ShaderProgram solido = Sombreadores.solido();
    private final ShaderProgram personagem = Sombreadores.personagem();
    private final ShaderProgram interior = Sombreadores.interior();
    private final ShaderProgram sombra = Sombreadores.sombra();
    private final ShaderProgram sombraDePersonagem = Sombreadores.sombraDePersonagem();
    private Sombras sombras;
    /** Verdadeiro enquanto os solidos sao gravados no mapa de sombras. */
    private boolean gravandoSombra;
    private final ShaderProgram ceu = Sombreadores.ceu();
    private final Texture detalhe = new Texture(Gdx.files.internal("texturas/terreno.jpg"), true);
    private boolean textura = true;
    private final Construtor.Malha tela;
    private final Matrix4 modelo = new Matrix4();
    private Vista vista;
    private Ambiente ambiente;
    private ShaderProgram atual;
    private int estiloAtual = -1;
    public int chamadas;
    public int triangulos;

    /** Os graficos leves trocam a textura do terreno por um granulado calculado. */
    public void texturas(boolean ligadas) {
        textura = ligadas;
    }

    public Desenhista() {
        detalhe.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
        detalhe.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        Construtor c = new Construtor();
        Cor branco = new Cor(1, 1, 1);
        c.triangulo(new Vetor3(-1, -1, 0), new Vetor3(3, -1, 0), new Vetor3(-1, 3, 0), branco, 0);
        tela = c.construir();
    }

    /** Triangulo que cobre a tela inteira. */
    public void cobrirTela(ShaderProgram programa) {
        tela.desenhar(programa);
    }

    public void comecar(Vista v, Ambiente a) {
        vista = v;
        ambiente = a;
        atual = null;
        estiloAtual = -1;
        chamadas = 0;
        triangulos = 0;
    }

    /** Comeca a gravar no mapa de sombras: ate {@link #terminarSombras} nada vai para a tela. */
    public void comecarSombras(Sombras mapa, Vetor3 foco, double alcance) {
        sombras = mapa;
        sombras.comecar(vista.posicao, foco, alcance, ambiente.sol);
        gravandoSombra = true;
        atual = null;
    }

    public void terminarSombras() {
        sombras.terminar();
        gravandoSombra = false;
        atual = null;
    }

    public boolean gravandoSombra() {
        return gravandoSombra;
    }

    public void semSombras() {
        if (sombras != null) {
            sombras.desligar();
        }
    }

    public void ceu(double tempo) {
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glDisable(GL20.GL_CULL_FACE);
        Gdx.gl.glDisable(GL20.GL_BLEND);
        ceu.bind();
        atual = ceu;
        double t = vista.meiaAltura();
        vetor(ceu, "u_frente", vista.frente());
        vetor(ceu, "u_direita", vista.direita());
        vetor(ceu, "u_topo", vista.topo());
        ceu.setUniformf("u_abertura", (float) (t * vista.largura / vista.altura), (float) t);
        ceu.setUniformf("u_aspecto", (float) vista.largura / vista.altura);
        vetor(ceu, "u_sol", ambiente.sol);
        vetor(ceu, "u_cima", ambiente.cima);
        vetor(ceu, "u_camMarte", vista.posicao);
        vetor(ceu, "u_tempDir", ambiente.tempestade);
        ceu.setUniformf("u_atm", (float) ambiente.atm);
        ceu.setUniformf("u_dia", (float) ambiente.dia);
        ceu.setUniformf("u_po", (float) ambiente.po);
        ceu.setUniformf("u_raio", (float) (ambiente.raio * 0.5));
        ceu.setUniformf("u_tempo", (float) tempo);
        ceu.setUniformf("u_exposicao", (float) ambiente.exposicao);
        cor(ceu, "u_horizonte", ambiente.horizonte);
        cor(ceu, "u_alto", ambiente.alto);
        tela.desenhar(ceu);
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glDepthFunc(GL20.GL_LEQUAL);
        Gdx.gl.glEnable(GL20.GL_CULL_FACE);
        Gdx.gl.glCullFace(GL20.GL_BACK);
    }

    /** Prepara um programa que usa a luz do mundo (objetos, terreno e personagens). */
    private void usar(ShaderProgram solido, double tempo) {
        if (atual == solido) {
            return;
        }
        atual = solido;
        estiloAtual = -1;
        solido.bind();
        solido.setUniformMatrix("u_projVista", vista.projVista);
        vetor(solido, "u_sol", ambiente.sol);
        cor(solido, "u_solCor", ambiente.solCor);
        cor(solido, "u_ceuCor", ambiente.ceuCor);
        cor(solido, "u_chaoCor", ambiente.chaoCor);
        vetor(solido, "u_cima", ambiente.cima);
        cor(solido, "u_nevoaCor", ambiente.nevoa);
        solido.setUniformf("u_exposicao", (float) ambiente.exposicao);
        for (int i = 0; i < 4; i++) {
            Vetor3 p = ambiente.lampadas[i];
            solido.setUniformf("u_lampPos[" + i + "]", (float) (p.x - vista.posicao.x),
                    (float) (p.y - vista.posicao.y), (float) (p.z - vista.posicao.z));
            cor(solido, "u_lampCor[" + i + "]", ambiente.lampadasCor[i]);
        }
        solido.setUniformf("u_centroMarte", (float) -vista.posicao.x, (float) -vista.posicao.y,
                (float) -vista.posicao.z);
        solido.setUniformf("u_camGrao", (float) (vista.posicao.x % (Relevo.RAIO * 4)),
                (float) (vista.posicao.y % (Relevo.RAIO * 4)), (float) (vista.posicao.z % (Relevo.RAIO * 4)));
        solido.setUniformf("u_limbo", (float) ambiente.limbo);
        solido.setUniformf("u_tempo", (float) tempo);
        vetor(solido, "u_tempDir", ambiente.tempestade);
        solido.setUniformf("u_tempAlta",
                (float) br.unifor.resgateorbital.domain.geo.Mat.rampa(250, 900,
                        vista.posicao.tamanho() - Relevo.RAIO));
        vetor(solido, "u_farolDir", ambiente.farolDirecao);
        solido.setUniformf("u_farol", (float) ambiente.farol);
        boolean comSombra = sombras != null && sombras.prontas();
        solido.setUniformf("u_temSombra", comSombra ? 1 : 0);
        if (comSombra) {
            sombras.ligar(1);
            solido.setUniformi("u_sombra", 1);
            solido.setUniformMatrix("u_luz", sombras.matriz);
        }
        solido.setUniformf("u_contorno", solido == personagem ? 0.55f : 0);
        detalhe.bind(2);
        solido.setUniformi("u_detalhe", 2);
        solido.setUniformf("u_textura", textura ? 1 : 0);
        Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);
    }

    private void usarSombra(ShaderProgram programa) {
        if (atual != programa) {
            atual = programa;
            programa.bind();
            programa.setUniformMatrix("u_projVista", sombras.matriz);
        }
    }

    public void solido(Construtor.Malha malha, Vetor3 posicao, Giro giro, double escala, int estilo, double brilho,
            double tempo) {
        if (gravandoSombra) {
            usarSombra(sombra);
            sombra.setUniformMatrix("u_modelo", matriz(posicao, giro, escala, escala, escala));
            malha.desenhar(sombra);
            chamadas++;
            return;
        }
        usar(solido, tempo);
        if (estilo != estiloAtual) {
            estiloAtual = estilo;
            solido.setUniformi("u_estilo", estilo);
            solido.setUniformf("u_nevoaDens", (float) ambiente.densidade);
        }
        solido.setUniformf("u_brilho", (float) brilho);
        solido.setUniformMatrix("u_modelo", matriz(posicao, giro, escala, escala, escala));
        malha.desenhar(solido);
        chamadas++;
        triangulos += malha.triangulos;
    }

    /** Como um objeto solido, mas esticado de um jeito diferente em cada eixo. */
    public void esticado(Construtor.Malha malha, Vetor3 posicao, Giro giro, double ex, double ey, double ez,
            double brilho, double tempo) {
        ShaderProgram programa;
        if (gravandoSombra) {
            usarSombra(sombra);
            programa = sombra;
        } else {
            usar(solido, tempo);
            if (estiloAtual != OBJETO) {
                estiloAtual = OBJETO;
                solido.setUniformi("u_estilo", OBJETO);
                solido.setUniformf("u_nevoaDens", (float) ambiente.densidade);
            }
            solido.setUniformf("u_brilho", (float) brilho);
            programa = solido;
        }
        programa.setUniformMatrix("u_modelo", matriz(posicao, giro, ex, ey, ez));
        malha.desenhar(programa);
        chamadas++;
    }

    /**
     * Malha que segue um esqueleto.
     *
     * @param ossos doze numeros por osso: as tres primeiras linhas da matriz
     * @param traje cor do tecido, ou nulo para manter a cor da textura
     */
    public void personagem(Mesh malha, Texture pele, float[] ossos, Vetor3 posicao, Giro giro, Cor traje,
            double tempo) {
        if (gravandoSombra) {
            usarSombra(sombraDePersonagem);
            sombraDePersonagem.setUniform4fv("u_ossos", ossos, 0, ossos.length);
            sombraDePersonagem.setUniformMatrix("u_modelo", matriz(posicao, giro, 1, 1, 1));
            malha.render(sombraDePersonagem, GL20.GL_TRIANGLES);
            chamadas++;
            return;
        }
        usar(personagem, tempo);
        if (estiloAtual != OBJETO) {
            estiloAtual = OBJETO;
            personagem.setUniformi("u_estilo", OBJETO);
            personagem.setUniformf("u_nevoaDens", (float) ambiente.densidade);
            personagem.setUniformf("u_brilho", 0);
        }
        pele.bind(0);
        personagem.setUniformi("u_pele", 0);
        personagem.setUniformf("u_pintar", traje == null ? 0 : 1);
        if (traje != null) {
            cor(personagem, "u_traje", traje);
        }
        personagem.setUniform4fv("u_ossos", ossos, 0, ossos.length);
        personagem.setUniformMatrix("u_modelo", matriz(posicao, giro, 1, 1, 1));
        malha.render(personagem, GL20.GL_TRIANGLES);
        chamadas++;
        triangulos += malha.getNumIndices() / 3;
    }

    /** Matriz do objeto em relacao a camera. */
    private Matrix4 matriz(Vetor3 p, Giro g, double ex, double ey, double ez) {
        modelo.idt();
        modelo.translate((float) (p.x - vista.posicao.x), (float) (p.y - vista.posicao.y),
                (float) (p.z - vista.posicao.z));
        if (g != null) {
            modelo.rotate(new com.badlogic.gdx.math.Quaternion((float) g.x, (float) g.y, (float) g.z, (float) g.w));
        }
        return modelo.scale((float) ex, (float) ey, (float) ez);
    }

    /** Malha do interior, com luzes proprias que nao dependem do sol. */
    public void interior(Construtor.Malha malha, Vetor3 posicao, Giro giro, Vetor3 fora, double solFora,
            double tempo) {
        atual = interior;
        interior.bind();
        interior.setUniformMatrix("u_projVista", vista.projVista);
        interior.setUniformMatrix("u_modelo", matriz(posicao, giro, 1, 1, 1));
        interior.setUniformf("u_tempo", (float) tempo);
        vetor(interior, "u_fora", fora);
        interior.setUniformf("u_solFora", (float) solFora);
        interior.setUniformf("u_exposicao", 0.88f);
        malha.desenhar(interior);
        chamadas++;
        triangulos += malha.triangulos;
    }

    private static void vetor(ShaderProgram p, String nome, Vetor3 v) {
        p.setUniformf(nome, (float) v.x, (float) v.y, (float) v.z);
    }

    private static void cor(ShaderProgram p, String nome, Cor c) {
        p.setUniformf(nome, c.r, c.g, c.b);
    }

    @Override
    public void dispose() {
        solido.dispose();
        personagem.dispose();
        sombra.dispose();
        sombraDePersonagem.dispose();
        interior.dispose();
        ceu.dispose();
        tela.dispose();
        detalhe.dispose();
    }
}
