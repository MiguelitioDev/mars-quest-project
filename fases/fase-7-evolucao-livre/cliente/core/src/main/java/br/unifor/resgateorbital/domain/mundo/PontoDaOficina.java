package br.unifor.resgateorbital.domain.mundo;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Vetor3;

/** Onde fica o terminal da oficina de cada local: na beira da pista de pouso. */
public final class PontoDaOficina {
    /** A pista tem 16 m de raio; o terminal fica logo depois da borda. */
    public static final double DISTANCIA_DA_PISTA = 18.5;
    private static final double[] ANGULOS = {90, -90, 130, -130, 55, -55, 180, 0};

    private PontoDaOficina() {
    }

    /** O primeiro ponto livre de construcoes em volta da pista. */
    public static Vetor3 em(Mapa mapa, Local local) {
        Local.Pista pista = local.pista();
        Giro giro = Giro.emPe(pista.cima, pista.frente);
        Vetor3 primeiro = null;
        for (double graus : ANGULOS) {
            double a = Math.toRadians(graus);
            Vetor3 ponto = giro.girar(new Vetor3(Math.sin(a) * DISTANCIA_DA_PISTA, 0,
                    -Math.cos(a) * DISTANCIA_DA_PISTA)).somar(pista.posicao);
            local.corpo.colocar(ponto, 0);
            if (primeiro == null) {
                primeiro = ponto;
            }
            if (!mapa.dentroDeSolido(ponto.copia().somar(local.cima, 1), 1.2)) {
                return ponto;
            }
        }
        return primeiro;
    }
}
