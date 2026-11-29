package br.unifor.resgateorbital.domain.mundo;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Vetor3;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Todos os corpos, locais, obstaculos solidos e rochas soltas do jogo. */
public final class Mapa {
    /** Direcao do sol durante o dia. */
    public static final Vetor3 SOL_DE_DIA = new Vetor3(0.552, 0.451, 0.702).normalizar();

    /** Caixa solida em pe sobre o chao. */
    private static final class Caixa {
        private final Vetor3 base;
        private final Giro giro;
        private final Giro inverso;
        private final double meiaLargura;
        private final double meiaProfundidade;
        private final double alto;
        /** Forma tirada do modelo; sem ela, quem anda trata a construcao como um bloco macico. */
        private final Volume volume;
        /** A porta cujo estado liga e desliga este solido; nulo nos solidos fixos. */
        private Abrigo porta;

        /** A porta aberta deixa de ser obstaculo. */
        private boolean aberta() {
            return porta != null && porta.abertura() >= Abrigo.PASSAGEM;
        }

        private Caixa(Vetor3 base, Giro giro, double meiaLargura, double meiaProfundidade, double alto,
                Volume volume) {
            this.volume = volume;
            this.base = base;
            this.giro = giro;
            this.inverso = giro.inverso();
            this.meiaLargura = meiaLargura;
            this.meiaProfundidade = meiaProfundidade;
            this.alto = alto;
        }

        private double alcance() {
            return Math.hypot(meiaLargura, meiaProfundidade);
        }
    }

    /** Rocha grande no chao, ou rocha solta no espaco. */
    public static final class Rocha {
        public final Vetor3 posicao;
        public final double raio;
        public final double alto;

        public Rocha(Vetor3 posicao, double raio, double alto) {
            this.posicao = posicao;
            this.raio = raio;
            this.alto = alto;
        }
    }

    private final Relevo relevo = new Relevo();
    private final Marte marte = new Marte(relevo);
    private final Lua fobos;
    private final Lua deimos;
    private final Estacao estacao;
    private final Map<String, Local> locais = new LinkedHashMap<>();
    private final List<Caixa> caixas = new ArrayList<>();
    /** Rochas grandes perto do jogador; a camada de desenho atualiza a lista. */
    public final List<Rocha> pedrasGrandes = new ArrayList<>();

    public Mapa() {
        Vetor3 base = relevo.sitio("ares").direcao;
        Vetor3 centroFobos = Relevo.deslocar(base, 3600, 800).escalar(Relevo.RAIO + 3300);
        Vetor3 centroDeimos = Relevo.deslocar(base, -5200, 2400).escalar(Relevo.RAIO + 4700);
        fobos = new Lua("fobos", "Fobos", 1.0, centroFobos, 340, 11, ladoDaPista(centroFobos));
        deimos = new Lua("deimos", "Deimos", 0.7, centroDeimos, 230, 23, ladoDaPista(centroDeimos));
        estacao = new Estacao(Relevo.deslocar(base, -1900, -1500).escalar(Relevo.RAIO + 2300));

        for (Relevo.Sitio s : relevo.sitios()) {
            Vetor3 origem = s.direcao.copia().escalar(Relevo.RAIO + s.altura());
            adicionar(new Local(s.id, s.nome, marte, origem, Relevo.norte(s.direcao)));
        }
        for (Lua lua : new Lua[] {fobos, deimos}) {
            Vetor3 origem = lua.centro().copia().somar(lua.direcaoDaPista(), lua.raio());
            adicionar(new Local(lua.id(), lua.nome(), lua, origem, Relevo.norte(lua.direcaoDaPista())));
        }
        Vetor3 cimaDaEstacao = estacao.centro().copia().normalizar();
        adicionar(new Local("estacao", estacao.nome(), estacao, estacao.centro(), Relevo.norte(cimaDaEstacao)));

        // Pistas: posicao em relacao ao local e giro (0 = bico para o norte). A rampa fica atras.
        local("ares").definirPista(0, 56, 0);
        local("cristais").definirPista(0, -34, Math.PI);
        local("hellas").definirPista(-20, -24, 2.36);
        local("olimpo").definirPista(0, -12, Math.PI);
        local("marineris").definirPista(0, 0, -Math.PI / 2);
        local("polo").definirPista(0, -34, Math.PI);
        local("fobos").definirPista(0, 0, Math.PI);
        local("deimos").definirPista(0, 0, Math.PI);
        local("estacao").definirPista(0, -26, Math.PI);

        montarAbrigo("ares", 16, -22);
        montarAbrigo("hellas", -12, 38);
        montarAbrigo("marineris", 12, 24);
        montarAbrigo("polo", -20, -2);
        montarAbrigo("olimpo", 30, -30);
    }

    private static Vetor3 ladoDaPista(Vetor3 centro) {
        // Lado iluminado e voltado para Marte.
        return SOL_DE_DIA.copia().escalar(0.9).somar(centro.copia().normalizar(), -0.35).somar(0, 0.35, 0).normalizar();
    }

    private void adicionar(Local local) {
        locais.put(local.id, local);
    }

    private final Map<String, Abrigo> abrigos = new LinkedHashMap<>();

    /** Cria o modulo a (leste, norte) metros do local, com a porta voltada para o centro dele. */
    private void montarAbrigo(String idDoLocal, double leste, double norte) {
        Local l = local(idDoLocal);
        Vetor3 base = l.ponto(leste, norte, 0);
        Giro giro = l.orientacao(base, Math.atan2(-leste, norte));
        Vetor3 cima = l.corpo.cima(base, new Vetor3());
        // O piso fica no ponto mais alto do terreno embaixo dele, para o chao nao aparecer por dentro.
        double sobe = 0;
        for (double x = -Abrigo.MEIA_LARGURA; x <= Abrigo.MEIA_LARGURA; x += 1) {
            for (double z = -Abrigo.MEIA_PROFUNDIDADE; z <= Abrigo.MEIA_PROFUNDIDADE; z += 1) {
                Vetor3 p = giro.girar(new Vetor3(x, 0, z)).somar(base);
                sobe = Math.max(sobe, -l.corpo.altura(p));
            }
        }
        base.somar(cima, sobe);
        Abrigo a = new Abrigo(idDoLocal, base, giro);
        abrigos.put(idDoLocal, a);
        double w = Abrigo.MEIA_LARGURA + Abrigo.PAREDE;
        double d = Abrigo.MEIA_PROFUNDIDADE + Abrigo.PAREDE;
        adicionarSolido(base, giro, w, d, Abrigo.ALTURA + Abrigo.PAREDE, Abrigo.formaDasParedes());
        adicionarSolido(base, giro, w, d, Abrigo.ALTO_DO_VAO, Abrigo.formaDaPorta());
        caixas.get(caixas.size() - 1).porta = a;
    }

    public java.util.Collection<Abrigo> abrigos() {
        return abrigos.values();
    }

    /** O modulo daquele local, ou nulo onde nao ha. */
    public Abrigo abrigo(String idDoLocal) {
        return abrigos.get(idDoLocal);
    }

    /** O modulo em cujo interior o ponto esta, ou nulo. */
    public Abrigo abrigoEm(Vetor3 p) {
        for (Abrigo a : abrigos.values()) {
            if (a.dentro(p)) {
                return a;
            }
        }
        return null;
    }

    public void atualizarAbrigo(Abrigo a, double dt, Vetor3... quem) {
        a.atualizar(dt, quem);
    }

    /** Abre as portas para quem chega e fecha atras de quem sai. */
    public void atualizarAbrigos(double dt, Vetor3... quem) {
        for (Abrigo a : abrigos.values()) {
            a.atualizar(dt, quem);
        }
    }

    public Local local(String id) {
        Local l = locais.get(id);
        if (l == null) {
            throw new IllegalArgumentException("local desconhecido: " + id);
        }
        return l;
    }

    public Iterable<Local> locais() {
        return locais.values();
    }

    public Relevo relevo() {
        return relevo;
    }

    public Marte marte() {
        return marte;
    }

    public Lua fobos() {
        return fobos;
    }

    public Lua deimos() {
        return deimos;
    }

    public Estacao estacao() {
        return estacao;
    }

    public Corpo corpoDe(Vetor3 p) {
        if (estacao.contem(p)) {
            return estacao;
        }
        if (fobos.contem(p)) {
            return fobos;
        }
        return deimos.contem(p) ? deimos : marte;
    }

    public void adicionarSolido(Vetor3 base, Giro giro, double meiaLargura, double meiaProfundidade, double alto) {
        adicionarSolido(base, giro, meiaLargura, meiaProfundidade, alto, null);
    }

    /**
     * @param volume forma real, no espaco do objeto; a caixa continua valendo para o voo da nave
     */
    public void adicionarSolido(Vetor3 base, Giro giro, double meiaLargura, double meiaProfundidade, double alto,
            Volume volume) {
        caixas.add(new Caixa(base.copia(), giro.copia(), meiaLargura, meiaProfundidade, alto, volume));
    }

    /** Altura, acima do chao, do teto visto no ultimo {@link #colidir}; infinito quando nao ha teto. */
    public double teto() {
        return teto;
    }

    private double teto = Double.POSITIVE_INFINITY;

    private final Vetor3 relativo = new Vetor3();

    /**
     * Empurra para fora quem encostar numa construcao ou rocha grande.
     *
     * @return altura, acima do chao, do telhado sob os pes; zero quando nao ha telhado.
     */
    public double colidir(Vetor3 p, double raio, Corpo corpo) {
        double telhado = 0;
        teto = Double.POSITIVE_INFINITY;
        for (Caixa c : caixas) {
            double alcance = c.alcance() + raio + 14;
            if (p.distancia2(c.base) > alcance * alcance || c.aberta()) {
                continue;
            }
            c.inverso.girar(relativo.set(p).subtrair(c.base));
            if (c.volume != null) {
                if (relativo.y > c.alto + 6 || relativo.y < -6) {
                    continue;
                }
                Vetor3 local = relativo.copia();
                Volume.Contato k = c.volume.apoiar(local, raio);
                if (k.empurrou) {
                    p.set(c.giro.girar(local.copia()).somar(c.base));
                }
                double altura = corpo.altura(p);
                if (!Double.isNaN(k.piso)) {
                    telhado = Math.max(telhado, altura + (k.piso - local.y));
                }
                teto = Math.min(teto, altura + (k.teto - local.y));
                continue;
            }
            double dx = c.meiaLargura + raio - Math.abs(relativo.x);
            double dz = c.meiaProfundidade + raio - Math.abs(relativo.z);
            if (dx <= 0 || dz <= 0 || relativo.y > c.alto + 6 || relativo.y < -6) {
                continue;
            }
            if (relativo.y >= c.alto - 0.45) {
                telhado = Math.max(telhado, corpo.altura(p) + (c.alto - relativo.y));
                continue;
            }
            // Sai pelo lado mais proximo.
            Vetor3 empurrao = dx < dz ? new Vetor3(Math.signum(relativo.x == 0 ? 1 : relativo.x) * dx, 0, 0)
                    : new Vetor3(0, 0, Math.signum(relativo.z == 0 ? 1 : relativo.z) * dz);
            p.somar(c.giro.girar(empurrao));
        }
        if (corpo == marte) {
            for (Rocha r : pedrasGrandes) {
                Vetor3 afastar = p.copia().subtrair(r.posicao);
                double limite = r.raio + raio + 3;
                if (afastar.tamanho2() > limite * limite) {
                    continue;
                }
                Vetor3 cima = marte.cima(p, new Vetor3());
                if (afastar.ponto(cima) > r.alto) {
                    continue;
                }
                afastar.noPlano(cima);
                double d = afastar.tamanho();
                if (d < r.raio + raio && d > 1e-4) {
                    p.somar(afastar, (r.raio + raio - d) / d);
                }
            }
        }
        return telhado;
    }

    /** O ponto esta dentro de alguma construcao? */
    public boolean dentroDeSolido(Vetor3 p, double folga) {
        for (Caixa c : caixas) {
            double alcance = c.alcance() + 12;
            if (p.distancia2(c.base) > alcance * alcance || c.aberta()) {
                continue;
            }
            c.inverso.girar(relativo.set(p).subtrair(c.base));
            if (c.volume != null) {
                if (c.volume.ocupa(relativo.x, relativo.z, folga, relativo.y - folga, relativo.y + folga)) {
                    return true;
                }
                continue;
            }
            if (Math.abs(relativo.x) < c.meiaLargura + folga && Math.abs(relativo.z) < c.meiaProfundidade + folga
                    && relativo.y > -1 && relativo.y < c.alto + folga) {
                return true;
            }
        }
        return false;
    }

    /** Altura da construcao mais alta logo abaixo (para a nave passar por cima). */
    public double telhadoPerto(Vetor3 p, double folga) {
        double h = 0;
        for (Caixa c : caixas) {
            double alcance = c.alcance() + folga + 40;
            if (p.distancia2(c.base) > alcance * alcance) {
                continue;
            }
            c.inverso.girar(relativo.set(p).subtrair(c.base));
            if (Math.abs(relativo.x) < c.meiaLargura + folga && Math.abs(relativo.z) < c.meiaProfundidade + folga) {
                h = Math.max(h, c.alto);
            }
        }
        return h;
    }

    public boolean haConstrucaoPerto(Vetor3 p, double raio) {
        for (Caixa c : caixas) {
            if (p.distancia(c.base) < c.alcance() + raio) {
                return true;
            }
        }
        return false;
    }
}
