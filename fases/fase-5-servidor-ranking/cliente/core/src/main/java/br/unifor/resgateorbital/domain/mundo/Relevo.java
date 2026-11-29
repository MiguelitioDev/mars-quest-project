package br.unifor.resgateorbital.domain.mundo;

import br.unifor.resgateorbital.domain.geo.Mat;
import br.unifor.resgateorbital.domain.geo.Ruido;
import br.unifor.resgateorbital.domain.geo.Sorte;
import br.unifor.resgateorbital.domain.geo.Vetor3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** O relevo de Marte: planaltos, serras, crateras, o grande canion, o vulcao e as areas planas das bases. */
public final class Relevo {
    public static final double RAIO = 4000;
    public static final int NIVEL_MAXIMO = 7;

    /** Um ponto importante do planeta, com o chao aplanado ao redor. */
    public static final class Sitio {
        public final String id;
        public final String nome;
        public final Vetor3 direcao;
        public final double plano;
        private double altura;
        private final double cosFora;

        Sitio(String id, String nome, Vetor3 direcao, double plano) {
            this.id = id;
            this.nome = nome;
            this.direcao = direcao;
            this.plano = plano;
            this.cosFora = Math.cos(plano * 2.3 / RAIO);
        }

        public double altura() {
            return altura;
        }
    }

    private static final class Cratera {
        private final Vetor3 direcao;
        private final double raio;
        private final double fundo;
        private final double limite;

        private Cratera(Vetor3 direcao, double raio) {
            this.direcao = direcao;
            this.raio = raio;
            this.fundo = Math.min(raio * 0.16, 48);
            this.limite = Math.cos(Math.min(1.5, raio * 1.6 / RAIO));
        }
    }

    private final List<Sitio> sitios = new ArrayList<>();
    private final List<Cratera> crateras = new ArrayList<>();
    private final Vetor3 canionCentro;
    private final Vetor3 canionNormal;
    private final Vetor3 vulcao;
    private final Vetor3 tempestade;
    private final Map<Long, Double> guardadas = new HashMap<>();
    private final Vetor3 temporario = new Vetor3();
    private int resolucao = 20;

    public Relevo() {
        Vetor3 base = new Vetor3(-0.25, 0.35, 0.9).normalizar();
        canionCentro = deslocar(base, -150, 640);
        sitios.add(new Sitio("ares", "Base Ares", base, 82));
        sitios.add(new Sitio("cristais", "Campo de cristais", deslocar(base, 520, 190), 55));
        sitios.add(new Sitio("hellas", "Planície de Hellas", deslocar(base, -880, -640), 80));
        sitios.add(new Sitio("olimpo", "Olympus Mons", deslocar(base, 1650, 520), 58));
        sitios.add(new Sitio("marineris", "Valles Marineris", canionCentro, 44));
        sitios.add(new Sitio("polo", "Polo Sul", new Vetor3(0.04, -0.93, 0.37).normalizar(), 80));
        vulcao = deslocar(sitio("olimpo").direcao, 180, 460);
        tempestade = sitio("hellas").direcao.copia();

        Sorte sorte = new Sorte(2087);
        for (int i = 0; i < 80; i++) {
            Vetor3 d = sorte.direcao();
            novaCratera(d, 40 + Math.pow(sorte.proximo(), 3) * 420);
        }
        for (int i = 0; i < 45; i++) {
            Vetor3 d = deslocar(base, sorte.entre(-1400, 1100), sorte.entre(-1100, 900));
            novaCratera(d, 18 + Math.pow(sorte.proximo(), 2) * 90);
        }
        canionNormal = canionCentro.copia().vetorial(leste(canionCentro)).normalizar();
        for (Sitio s : sitios) {
            s.altura = bruto(s.direcao);
        }
    }

    private void novaCratera(Vetor3 d, double raio) {
        for (Sitio s : sitios) {
            if (d.angulo(s.direcao) * RAIO < raio * 1.5 + s.plano * 1.6) {
                return;
            }
        }
        crateras.add(new Cratera(d, raio));
    }

    public static Vetor3 leste(Vetor3 direcao) {
        return new Vetor3(0, 1, 0).vetorial(direcao).normalizar();
    }

    public static Vetor3 norte(Vetor3 direcao) {
        return direcao.copia().vetorial(leste(direcao)).normalizar();
    }

    /** Direcao do ponto que fica a (metros a leste, metros ao norte) de outra direcao. */
    public static Vetor3 deslocar(Vetor3 direcao, double metrosLeste, double metrosNorte) {
        return direcao.copia().escalar(RAIO).somar(leste(direcao), metrosLeste).somar(norte(direcao), metrosNorte)
                .normalizar();
    }

    private double bruto(Vetor3 d) {
        double x = d.x * RAIO;
        double y = d.y * RAIO;
        double z = d.z * RAIO;
        double h = (Ruido.em(x / 1300, y / 1300, z / 1300) - 0.5) * 190;
        h += (Ruido.em(x / 460 + 9, y / 460, z / 460) - 0.5) * 70;
        double crista = 1 - Math.abs(Ruido.em(x / 380, y / 380 + 5, z / 380) * 2 - 1);
        double serra = Mat.rampa(0.5, 0.78, Ruido.em(x / 1400 + 7, y / 1400, z / 1400 + 2));
        h += crista * crista * crista * serra * 130;
        h += (Ruido.em(x / 150, y / 150, z / 150 + 4) - 0.5) * 19;
        h += (Ruido.em(x / 52 + 3, y / 52, z / 52) - 0.5) * 5;
        h += (Ruido.em(x / 17, y / 17 + 8, z / 17) - 0.5) * 1.3;
        for (Cratera c : crateras) {
            double k = d.ponto(c.direcao);
            if (k < c.limite) {
                continue;
            }
            double q = Math.sqrt(Math.max(0, 2 - 2 * k)) * RAIO / c.raio;
            if (q < 1) {
                h -= c.fundo * (1 - q * q);
            }
            h += Math.max(0, 1 - Math.abs(q - 1.05) * 2.4) * c.fundo * 0.42;
        }
        // Canion longo, no estilo de Valles Marineris.
        double perto = d.ponto(canionCentro);
        if (perto > 0.9) {
            double lado = Math.abs(d.ponto(canionNormal) * RAIO + (Ruido.em(x / 210, y / 210, z / 210) - 0.5) * 150);
            h -= 135 * Mat.rampa(150, 62, lado) * Mat.rampa(0.93, 0.975, perto);
        }
        // Olympus Mons: cone largo com a cratera no topo.
        double aoVulcao = d.ponto(vulcao);
        if (aoVulcao > 0.96) {
            double r = Math.sqrt(Math.max(0, 2 - 2 * aoVulcao)) * RAIO;
            if (r < 920) {
                h += 330 * Math.pow(1 - r / 920, 1.5) * (0.9 + Ruido.em(x / 120, y / 120, z / 120) * 0.2);
                h -= 62 * Mat.rampa(170, 70, r);
            }
        }
        return h;
    }

    /** Altura do terreno (metros acima do raio) em uma direcao. */
    public double altura(Vetor3 d) {
        double h = bruto(d);
        for (Sitio s : sitios) {
            double k = d.ponto(s.direcao);
            if (k < s.cosFora) {
                continue;
            }
            double distancia = Math.sqrt(Math.max(0, 2 - 2 * k)) * RAIO;
            h = Mat.misturar(h, s.altura, Mat.rampa(s.plano * 2.2, s.plano, distancia));
        }
        return h;
    }

    /** Altura do triangulo desenhado no nivel mais fino. */
    public double alturaDoChao(Vetor3 d) {
        int face = Cubo.face(d);
        double[] uv = Cubo.uv(face, d);
        int n = (1 << NIVEL_MAXIMO) * resolucao;
        return Cubo.interpolar((i, j) -> naGrade(face, i, j, n), (uv[0] + 1) / 2 * n, (uv[1] + 1) / 2 * n);
    }

    private double naGrade(int face, int i, int j, int n) {
        long chave = ((long) face << 48) | ((long) (i + 2) << 24) | (j + 2);
        Double guardada = guardadas.get(chave);
        if (guardada != null) {
            return guardada;
        }
        double h = altura(Cubo.direcao(face, (double) i / n * 2 - 1, (double) j / n * 2 - 1, temporario));
        if (guardadas.size() > 8000) {
            guardadas.clear();
        }
        guardadas.put(chave, h);
        return h;
    }

    /** Quantidade de divisoes de cada quadro do terreno desenhado. */
    public int resolucao() {
        return resolucao;
    }

    public void definirResolucao(int nova) {
        resolucao = nova;
        guardadas.clear();
    }

    public List<Sitio> sitios() {
        return sitios;
    }

    public Sitio sitio(String id) {
        for (Sitio s : sitios) {
            if (s.id.equals(id)) {
                return s;
            }
        }
        throw new IllegalArgumentException("sitio desconhecido: " + id);
    }

    public Vetor3 direcaoDaTempestade() {
        return tempestade;
    }
}
