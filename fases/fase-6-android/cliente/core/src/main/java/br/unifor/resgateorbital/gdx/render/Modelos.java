package br.unifor.resgateorbital.gdx.render;

import br.unifor.resgateorbital.domain.geo.Vetor3;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.FloatArray;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Le os arquivos OBJ + MTL e aplica a paleta do jogo. */
public final class Modelos {
    /** Vertices de um modelo, prontos para copiar para uma malha, com a caixa que os envolve. */
    public static final class Peca {
        public final float[] vertices;
        public final Vetor3 minimo;
        public final Vetor3 maximo;

        private Peca(float[] vertices, Vetor3 minimo, Vetor3 maximo) {
            this.vertices = vertices;
            this.minimo = minimo;
            this.maximo = maximo;
        }
    }

    /* Materiais dos modelos do Space Kit, recolorido para combinar com o jogo. */
    private static final Map<String, Integer> PALETA = Map.of("metal", 0xd9d2c4, "metalDark", 0x8b8580,
            "metalRed", 0xd9661a, "dark", 0x41424c, "_defaultMat", 0x9fb8c8, "rock", 0x9c4a28, "rockDark", 0x70301a,
            "rockTrack", 0xa8552f, "crystal", 0x35e09a, "bone", 0xd8cfb8);
    /* Materiais que emitem luz: quanto cada um brilha. */
    private static final Map<String, Float> BRILHOS = Map.of("motor_luz", 2.6f, "vidro", 0.7f, "tela", 2.0f,
            "luz", 2.2f, "luz_verde", 2.0f, "olho", 4.0f, "lanterna", 3.0f, "crystal", 0.8f);

    private final Map<String, Peca> guardadas = new HashMap<>();
    private final JsonValue pivos = new JsonReader().parse(Gdx.files.internal("modelos/pivos.json"));

    /** Ponto de giro de uma parte animada, em relacao ao modelo inteiro. */
    public Vetor3 pivo(String nome) {
        float[] p = pivos.get(nome).asFloatArray();
        return new Vetor3(p[0], p[1], p[2]);
    }

    public Peca carregar(String nome) {
        return carregar(nome, Map.of(), nome);
    }

    /**
     * Carrega um modelo trocando as cores de alguns materiais.
     *
     * @param trocas material para cor em RGB; cor negativa apaga o brilho do material
     * @param chave identificacao desta variante, para guardar
     */
    public Peca carregar(String nome, Map<String, Integer> trocas, String chave) {
        Peca pronta = guardadas.get(chave);
        if (pronta != null) {
            return pronta;
        }
        FileHandle obj = Gdx.files.internal("modelos/" + nome + ".obj");
        Map<String, Cor> cores = lerMateriais(Gdx.files.internal("modelos/" + nome + ".mtl"));
        List<Vetor3> posicoes = new ArrayList<>();
        List<Vetor3> normais = new ArrayList<>();
        // Cor propria de cada vertice, quando o arquivo traz ("v x y z r g b").
        List<Cor> pintados = new ArrayList<>();
        FloatArray dados = new FloatArray();
        Vetor3 minimo = new Vetor3(1e9, 1e9, 1e9);
        Vetor3 maximo = new Vetor3(-1e9, -1e9, -1e9);
        Cor cor = Cor.de(0xcccccc);
        float brilho = 0;
        for (String linha : obj.readString("UTF-8").split("\\r?\\n")) {
            String[] p = linha.trim().split("\\s+");
            if (p[0].equals("v")) {
                posicoes.add(vetor(p));
                pintados.add(p.length > 6
                        ? new Cor(Float.parseFloat(p[4]), Float.parseFloat(p[5]), Float.parseFloat(p[6])) : null);
            } else if (p[0].equals("vn")) {
                normais.add(vetor(p));
            } else if (p[0].equals("usemtl")) {
                String material = p.length > 1 ? p[1] : "";
                Integer troca = trocas.get(material);
                // Os modelos convertidos marcam com "e_" o que emite luz.
                brilho = BRILHOS.getOrDefault(material, material.startsWith("e_") ? 2f : 0f);
                if (troca != null) {
                    cor = Cor.de(Math.abs(troca));
                    if (troca < 0) {
                        brilho = 0;
                    }
                } else if (PALETA.containsKey(material)) {
                    cor = Cor.de(PALETA.get(material));
                } else {
                    cor = cores.getOrDefault(material, Cor.de(0xcccccc));
                }
            } else if (p[0].equals("f")) {
                for (int i = 2; i + 1 < p.length; i++) {
                    int[] indices = {1, i, i + 1};
                    Vetor3[] v = new Vetor3[3];
                    Vetor3[] n = new Vetor3[3];
                    Cor[] doVertice = new Cor[3];
                    for (int k = 0; k < 3; k++) {
                        String[] partes = p[indices[k]].split("/");
                        int vertice = indice(partes[0], posicoes.size());
                        v[k] = posicoes.get(vertice);
                        doVertice[k] = pintados.get(vertice);
                        if (partes.length > 2 && !partes[2].isEmpty()) {
                            n[k] = normais.get(indice(partes[2], normais.size()));
                        }
                    }
                    Vetor3 plana = v[1].copia().subtrair(v[0]).vetorial(v[2].copia().subtrair(v[0])).normalizar();
                    for (int k = 0; k < 3; k++) {
                        Vetor3 normal = n[k] != null ? n[k] : plana;
                        dados.add((float) v[k].x, (float) v[k].y, (float) v[k].z);
                        dados.add((float) normal.x, (float) normal.y, (float) normal.z);
                        Cor usada = doVertice[k] != null ? doVertice[k] : cor;
                        dados.add(usada.r, usada.g, usada.b);
                        dados.add(brilho);
                        minimo.set(Math.min(minimo.x, v[k].x), Math.min(minimo.y, v[k].y), Math.min(minimo.z, v[k].z));
                        maximo.set(Math.max(maximo.x, v[k].x), Math.max(maximo.y, v[k].y), Math.max(maximo.z, v[k].z));
                    }
                }
            }
        }
        Peca peca = new Peca(dados.toArray(), minimo, maximo);
        guardadas.put(chave, peca);
        return peca;
    }

    private static int indice(String texto, int total) {
        int i = Integer.parseInt(texto);
        return i < 0 ? total + i : i - 1;
    }

    private static Vetor3 vetor(String[] p) {
        return new Vetor3(Double.parseDouble(p[1]), Double.parseDouble(p[2]), Double.parseDouble(p[3]));
    }

    private static Map<String, Cor> lerMateriais(FileHandle arquivo) {
        Map<String, Cor> cores = new HashMap<>();
        if (!arquivo.exists()) {
            return cores;
        }
        String nome = "";
        for (String linha : arquivo.readString("UTF-8").split("\\r?\\n")) {
            String[] p = linha.trim().split("\\s+");
            if (p[0].equals("newmtl")) {
                nome = p[1];
            } else if (p[0].equals("Kd")) {
                // O Blender ja grava as cores em espaco linear.
                cores.put(nome, new Cor(Float.parseFloat(p[1]), Float.parseFloat(p[2]), Float.parseFloat(p[3])));
            }
        }
        return cores;
    }
}
