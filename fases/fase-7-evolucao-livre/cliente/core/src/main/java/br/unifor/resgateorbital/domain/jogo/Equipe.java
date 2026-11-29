package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Vetor3;

import java.util.ArrayList;
import java.util.List;

/** Quem esta sendo resgatado: espera, segue o jogador e embarca. Ninguem fica preso nem para tras. */
public final class Equipe {
    private static final double ALCANCE_DO_CHAMADO = 6;
    private static final double LONGE_DEMAIS = 45;

    private final Caminhada caminhada;
    private final List<Tripulante> membros = new ArrayList<>();

    public Equipe(Caminhada caminhada) {
        this.caminhada = caminhada;
    }

    public List<Tripulante> membros() {
        return membros;
    }

    public void adicionar(Tripulante t) {
        membros.add(t);
    }

    public void limpar() {
        membros.clear();
    }

    public Tripulante buscar(String id) {
        for (Tripulante t : membros) {
            if (t.id.equals(id)) {
                return t;
            }
        }
        return null;
    }

    /** Atualiza quem esta do lado de fora e devolve quem acabou de ser encontrado. */
    public List<Tripulante> atualizar(double dt, Andarilho jogador, boolean jogadorFora) {
        List<Tripulante> encontrados = new ArrayList<>();
        int fila = 0;
        for (Tripulante t : membros) {
            if (t.estado == Tripulante.Estado.EMBARCADO || t.estado == Tripulante.Estado.SUBINDO) {
                continue;
            }
            double distancia = t.posicao.distancia(jogador.posicao);
            if (t.estado == Tripulante.Estado.ESPERANDO && jogadorFora && distancia < ALCANCE_DO_CHAMADO) {
                t.estado = Tripulante.Estado.SEGUINDO;
                encontrados.add(t);
            }
            Vetor3 desejo = new Vetor3();
            if (t.estado == Tripulante.Estado.SEGUINDO && jogadorFora) {
                fila++;
                // Quem fica para tras ou preso num obstaculo reaparece perto do jogador.
                t.preso = distancia > 9 && t.rapidez < 0.8 ? t.preso + dt : 0;
                if ((distancia > LONGE_DEMAIS || t.preso > 3) && jogador.noChao) {
                    t.posicao.set(jogador.posicao).somar(jogador.rumo, -2.4 - fila * 0.6);
                    t.velocidade.set(0, 0, 0);
                    t.subida = 0;
                    t.preso = 0;
                }
                desejo.set(jogador.posicao).subtrair(t.posicao).noPlano(t.cima);
                double d = desejo.tamanho();
                double folga = 2.2 + fila * 1.3;
                desejo.comTamanho(d > folga ? Math.min(t.ferido ? 3.4 : 9, (d - folga) * 2) : 0);
            }
            if (distancia > 600) {
                continue;
            }
            caminhada.mover(t, dt, desejo, false);
            afastar(t, jogador);
            for (Tripulante outro : membros) {
                if (outro != t && outro.estado != Tripulante.Estado.EMBARCADO) {
                    afastar(t, outro);
                }
            }
        }
        return encontrados;
    }

    private static void afastar(Andarilho a, Andarilho b) {
        Vetor3 d = a.posicao.copia().subtrair(b.posicao).noPlano(a.cima);
        double t = d.tamanho();
        if (t < 0.85 && t > 1e-4) {
            a.posicao.somar(d, (0.85 - t) / t);
        }
    }

    /** Quem esta seguindo comeca a subir a rampa; devolve a fila, na ordem em que vai subir. */
    public List<Tripulante> comecarASubir() {
        List<Tripulante> fila = new ArrayList<>();
        for (Tripulante t : membros) {
            if (t.estado == Tripulante.Estado.SEGUINDO) {
                t.estado = Tripulante.Estado.SUBINDO;
                t.parar();
                fila.add(t);
            }
        }
        return fila;
    }

    /** Todos os que estao seguindo sobem juntos. */
    public List<Tripulante> embarcar() {
        List<Tripulante> subiram = new ArrayList<>();
        for (Tripulante t : membros) {
            if (t.estado == Tripulante.Estado.SEGUINDO || t.estado == Tripulante.Estado.SUBINDO) {
                t.estado = Tripulante.Estado.EMBARCADO;
                t.parar();
                subiram.add(t);
            }
        }
        return subiram;
    }
}
