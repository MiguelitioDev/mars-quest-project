package br.unifor.resgateorbital.gdx.render;

import br.unifor.resgateorbital.domain.anim.Animador;
import br.unifor.resgateorbital.domain.anim.Osso;
import br.unifor.resgateorbital.domain.anim.Postura;
import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Mat;
import br.unifor.resgateorbital.domain.geo.Vetor3;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.utils.Disposable;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;

/** Astronautas (malha com esqueleto), ciborgues (pecas com clipes) e o Faisca (animado por codigo). */
public final class Bonecos implements Disposable {
    private final Modelos modelos;
    private final Map<String, Construtor.Malha> malhas = new HashMap<>();

    private final ModeloDoAstronauta modelo;
    private final Mesh[] niveis;
    private final Texture pele = new Texture(Gdx.files.internal("personagem/astronauta.png"), true);
    private final float[] ossos = new float[Osso.values().length * 12];
    private final Map<Integer, Cor> trajes = new HashMap<>();
    private final Map<String, Ciborgue> ciborgues = new HashMap<>();
    private static final Cor OLHO_APAGADO = Cor.de(0x11161c);

    public Bonecos(Modelos modelos, ModeloDoAstronauta modelo) {
        this.modelos = modelos;
        this.modelo = modelo;
        pele.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        niveis = new Mesh[modelo.vertices.length];
        for (int n = 0; n < niveis.length; n++) {
            niveis[n] = new Mesh(true, modelo.vertices[n].length / ModeloDoAstronauta.FLOATS_POR_VERTICE,
                    modelo.indices[n].length, new VertexAttribute(Usage.Position, 3, "a_pos"),
                    new VertexAttribute(Usage.Normal, 3, "a_nor"),
                    new VertexAttribute(Usage.TextureCoordinates, 2, "a_uv"),
                    new VertexAttribute(Usage.Generic, 4, "a_osso"), new VertexAttribute(Usage.Generic, 4, "a_peso"));
            niveis[n].setVertices(modelo.vertices[n]);
            niveis[n].setIndices(modelo.indices[n]);
        }
    }

    private Construtor.Malha malha(String arquivo, Map<String, Integer> trocas, String chave) {
        return malhas.computeIfAbsent(chave, k -> {
            Construtor c = new Construtor();
            c.copiar(modelos.carregar(arquivo, trocas, chave).vertices, 1, null, new Vetor3());
            return c.construir();
        });
    }

    private void parte(Desenhista d, Construtor.Malha m, Vetor3 raiz, Giro giro, Vetor3 pivo, Giro membro,
            double escala, double tempo) {
        Vetor3 p = giro.girar(pivo.copia().escalar(escala)).somar(raiz);
        d.solido(m, p, membro == null ? giro : giro.copia().vezes(membro), escala, Desenhista.OBJETO, 1, tempo);
    }

    /**
     * Astronauta com os pes em "posicao".
     *
     * @param cor cor do traje, ou um numero negativo para o laranja original
     * @param leve usa a versao com menos triangulos (longe da camera ou graficos leves)
     */
    public void astronauta(Desenhista d, Vetor3 posicao, Giro giro, int cor, Animador animador, boolean leve,
            double tempo) {
        Postura postura = animador.postura();
        for (Osso o : Osso.values()) {
            Giro q = postura.giro(o);
            Vetor3 repouso = modelo.esqueleto.junta(o);
            // Matriz que gira em torno da junta em repouso e leva ate onde ela esta agora.
            Vetor3 t = q.girar(repouso.copia().escalar(-1)).somar(postura.junta(o));
            linha(o.ordinal() * 12, 1 - 2 * (q.y * q.y + q.z * q.z), 2 * (q.x * q.y - q.z * q.w),
                    2 * (q.x * q.z + q.y * q.w), t.x);
            linha(o.ordinal() * 12 + 4, 2 * (q.x * q.y + q.z * q.w), 1 - 2 * (q.x * q.x + q.z * q.z),
                    2 * (q.y * q.z - q.x * q.w), t.y);
            linha(o.ordinal() * 12 + 8, 2 * (q.x * q.z - q.y * q.w), 2 * (q.y * q.z + q.x * q.w),
                    1 - 2 * (q.x * q.x + q.y * q.y), t.z);
        }
        Cor traje = cor < 0 ? null : trajes.computeIfAbsent(cor, Cor::de);
        d.personagem(niveis[leve ? niveis.length - 1 : 0], pele, ossos, acima(posicao, giro), giro, traje, tempo);
    }

    private void linha(int i, double a, double b, double c, double d) {
        ossos[i] = (float) a;
        ossos[i + 1] = (float) b;
        ossos[i + 2] = (float) c;
        ossos[i + 3] = (float) d;
    }

    private static Vetor3 acima(Vetor3 posicao, Giro giro) {
        return giro.cima().escalar(0.01).somar(posicao);
    }

    /**
     * Onde sai o fogo da mochila.
     *
     * @param lado 0 para o bocal esquerdo, 1 para o direito
     */
    public static Vetor3 bocal(Vetor3 posicao, Giro giro, Animador animador, int lado) {
        return giro.girar(animador.postura().bocal(lado)).somar(acima(posicao, giro));
    }

    /** Como o Faisca esta se sentindo: muda o jeito de olhar e de se mexer. */
    public static final class Humor {
        /** Metros por segundo. */
        public double rapidez;
        /** Segredo por perto, de 0 a 1: olhos arregalados e maos agitadas. */
        public double alerta;
        /** Volta que ele da ao soltar o pulso, de 0 a 1. */
        public double rodopio = 1;
    }

    /** Faisca, o robo companheiro, flutuando: corpo, olhos, propulsores, maos e a argola de baixo. */
    public void faisca(Desenhista d, Vetor3 posicao, Giro giro, Humor humor, double tempo, double escala) {
        double corrida = Mat.limitar(humor.rapidez / 8, 0, 1);
        double volta = Mat.rampa(0, 1, humor.rodopio) * Math.PI * 2;
        // Inclina para a frente ao voar e balanca de leve quando parado.
        Giro corpo = giro.copia()
                .vezes(new Giro().deEixo(0, 1, 0, volta))
                .vezes(new Giro().deEixo(1, 0, 0, -corrida * 0.38 + Math.sin(tempo * 1.7) * 0.05))
                .vezes(new Giro().deEixo(0, 0, 1, Math.sin(tempo * 1.1) * 0.07));
        Vetor3 raiz = corpo.cima().escalar(Math.sin(tempo * 2.6) * 0.035 * escala).somar(posicao);
        parte(d, malhaDoFaisca("f_corpo"), raiz, corpo, new Vetor3(), null, escala, tempo);

        // Pisca de tempos em tempos; de vez em quando, duas vezes seguidas.
        double ciclo = tempo % 7.3;
        double fechado = Math.max(piscada(ciclo - 2.1), Math.max(piscada(ciclo - 5.2), piscada(ciclo - 5.45)));
        double aberto = (1 + humor.alerta * 0.3) * (1 - 0.9 * fechado);
        Vetor3 olhos = corpo.girar(modelos.pivo("f_olhos").escalar(escala)).somar(raiz);
        d.esticado(malhaDoFaisca("f_olhos"), olhos, corpo, escala * (1 + humor.alerta * 0.18), escala * aberto, escala,
                1, tempo);

        for (int lado = -1; lado <= 1; lado += 2) {
            String letra = lado < 0 ? "e" : "d";
            Giro empuxo = new Giro().deEixo(1, 0, 0, -corrida * 0.9 + Math.sin(tempo * 3.1 + lado) * 0.12);
            parte(d, malhaDoFaisca("f_propulsor_" + letra), raiz, corpo, modelos.pivo("f_propulsor_" + letra),
                    empuxo, escala, tempo);
            // As maos flutuam soltas, fora de compasso; em alerta, acenam.
            double pressa = 2.2 + humor.alerta * 7;
            Vetor3 mao = modelos.pivo("f_mao_" + letra);
            mao.y += Math.sin(tempo * pressa + lado * 1.6) * (0.025 + humor.alerta * 0.05);
            mao.z += corrida * 0.14;
            Giro aceno = new Giro().deEixo(0, 0, 1,
                    Math.sin(tempo * pressa * 1.3 + lado) * (0.15 + humor.alerta * 0.5));
            parte(d, malhaDoFaisca("f_mao_" + letra), raiz, corpo, mao, aceno, escala, tempo);
        }
        parte(d, malhaDoFaisca("f_anel"), raiz, corpo, modelos.pivo("f_anel"),
                new Giro().deEixo(0, 1, 0, tempo * (2.4 + corrida * 6)), escala, tempo);
    }

    private Construtor.Malha malhaDoFaisca(String nome) {
        return malha(nome, Map.of(), nome);
    }

    /** 1 no meio de uma piscada de 0,14 s, 0 fora dela. */
    private static double piscada(double t) {
        return t < 0 || t > 0.14 ? 0 : Math.sin(Math.PI * t / 0.14);
    }

    /** O que um inimigo esta fazendo, para escolher o movimento dele. */
    public enum Gesto { PARADO, ANDANDO, ATACANDO, CAIDO }

    /**
     * Um ciborgue das missoes. Caido, desaba e fica no chao.
     *
     * @param variante escolhe um dos dois modelos e defasa o movimento, para o grupo nao andar igual
     * @param desdeQueCaiu segundos desde que foi desligado; so vale quando o gesto e CAIDO
     * @param olhos cor dos olhos em RGB, ou negativo para apagados
     * @return onde os olhos ficaram no mundo
     */
    public Vetor3[] inimigo(Desenhista d, Vetor3 posicao, Giro giro, int variante, Gesto gesto, double desdeQueCaiu,
            int olhos, double tempo) {
        boolean george = variante % 2 == 0;
        boolean caido = gesto == Gesto.CAIDO;
        String clipe = caido ? "Death" : gesto == Gesto.ATACANDO ? "Punch"
                : gesto == Gesto.ANDANDO ? "Walk" : "Idle";
        double quando = caido ? desdeQueCaiu : tempo + variante * 0.37;
        // Altura perto de 1,8 m, a mesma area que os tiros acertam.
        return ciborgue(d, george ? "george" : "mike", posicao, giro, george ? 0.7 : 0.84, clipe, quando, !caido,
                olhos, tempo);
    }

    /** O chefao: um ciborgue enorme, que incha e soca o ar antes do golpe. */
    public Vetor3[] chefao(Desenhista d, Vetor3 posicao, Giro giro, boolean preparando, boolean andando, int olhos,
            double tempo) {
        double escala = preparando ? 1.68 + Math.sin(tempo * 30) * 0.06 : 1.58;
        return ciborgue(d, "stan", posicao, giro, escala, preparando ? "Punch" : andando ? "Walk" : "Idle", tempo,
                true, olhos, tempo);
    }

    /** Um ciborgue pronto para desenhar: os dados do arquivo .bin em assets/ciborgues. */
    public Ciborgue ciborgue(String nome) {
        return ciborgues.computeIfAbsent(nome, n -> {
            try (InputStream entrada = Gdx.files.internal("ciborgues/" + n + ".bin").read()) {
                return Ciborgue.ler(entrada);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    /**
     * Desenha um ciborgue com os pes em "posicao".
     *
     * @param olhos cor dos olhos em RGB, ou um numero negativo para apagados
     * @return onde os olhos ficaram no mundo, para quem quiser acender um brilho neles
     */
    public Vetor3[] ciborgue(Desenhista d, String nome, Vetor3 posicao, Giro giro, double escala, String clipe,
            double tempoDoClipe, boolean repetir, int olhos, double tempo) {
        Ciborgue c = ciborgue(nome);
        Giro[] giros = new Giro[c.quantidadeDePecas()];
        Vetor3[] desvios = new Vetor3[c.quantidadeDePecas()];
        c.pose(clipe, tempoDoClipe, repetir, giros, desvios);
        for (int i = 0; i < giros.length; i++) {
            // So a cabeca muda de malha conforme a cor dos olhos.
            int cor = i == c.cabeca() ? olhos : -1;
            String chave = "ciborgue:" + nome + ":" + i + ":" + cor;
            int peca = i;
            Construtor.Malha m = malhas.computeIfAbsent(chave, k -> montar(c, peca, cor));
            Vetor3 p = giro.girar(desvios[i].copia().escalar(escala)).somar(posicao);
            d.solido(m, p, giro.copia().vezes(giros[i]), escala, Desenhista.OBJETO, 1, tempo);
        }
        Vetor3[] pontos = c.olhos(giros, desvios);
        for (Vetor3 p : pontos) {
            giro.girar(p.escalar(escala)).somar(posicao);
        }
        return pontos;
    }

    private static Construtor.Malha montar(Ciborgue c, int peca, int olhos) {
        Construtor m = new Construtor();
        float[] t = c.triangulos(peca);
        for (int j = 0; j < t.length; j += Ciborgue.FLOATS_POR_TRIANGULO) {
            boolean olho = t[j + 12] != 0;
            Cor cor = !olho ? new Cor(t[j + 9], t[j + 10], t[j + 11])
                    : olhos < 0 ? OLHO_APAGADO : Cor.de(olhos);
            m.triangulo(new Vetor3(t[j], t[j + 1], t[j + 2]), new Vetor3(t[j + 3], t[j + 4], t[j + 5]),
                    new Vetor3(t[j + 6], t[j + 7], t[j + 8]), cor, olho && olhos >= 0 ? 3f : 0f);
        }
        return m.construir();
    }

    @Override
    public void dispose() {
        for (Construtor.Malha m : malhas.values()) {
            m.dispose();
        }
        for (Mesh m : niveis) {
            m.dispose();
        }
        pele.dispose();
    }
}
