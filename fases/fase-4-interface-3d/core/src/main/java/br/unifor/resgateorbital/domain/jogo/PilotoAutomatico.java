package br.unifor.resgateorbital.domain.jogo;

import br.unifor.resgateorbital.domain.geo.Giro;
import br.unifor.resgateorbital.domain.geo.Mat;
import br.unifor.resgateorbital.domain.geo.Vetor3;
import br.unifor.resgateorbital.domain.mundo.Corpo;
import br.unifor.resgateorbital.domain.mundo.Local;
import br.unifor.resgateorbital.domain.mundo.Mapa;
import br.unifor.resgateorbital.domain.mundo.Relevo;

/** Leva a nave ate a pista de um local, ou de volta para a orbita, desviando das rochas. */
public final class PilotoAutomatico {
    private final Mapa mapa;
    private final Nave nave;

    public PilotoAutomatico(Mapa mapa, Nave nave) {
        this.mapa = mapa;
        this.nave = nave;
    }

    /**
     * Ajusta o rumo e devolve os comandos deste quadro.
     *
     * @param destino id do local, ou nulo para subir ate a orbita
     * @return comandos, ou nulo quando o piloto terminou o trabalho
     */
    public Nave.Comando guiar(double dt, String destino) {
        Vetor3 pos = nave.posicao;
        Corpo corpo = mapa.corpoDe(pos);
        Vetor3 cima = corpo.cima(pos, new Vetor3());
        Vetor3 frente = nave.giro.frente();
        Nave.Comando c = new Nave.Comando();
        Vetor3 direcao;
        double potencia = 0.8;
        if (destino == null) {
            direcao = frente.copia().noPlano(cima).normalizar().escalar(0.6).somar(cima, 0.8).normalizar();
            c.turbo = true;
            boolean longe = corpo == mapa.marte() ? nave.altitudeSobreMarte() > 2100 : corpo.altura(pos) > 170;
            if (longe) {
                return null;
            }
        } else {
            Local local = mapa.local(destino);
            Local.Pista pista = local.pista();
            if (local.corpo == mapa.marte()) {
                if (corpo != mapa.marte()) {
                    direcao = cima.copia().normalizar();
                    c.turbo = true;
                } else {
                    Vetor3 aqui = pos.copia().normalizar();
                    Vetor3 la = pista.posicao.copia().normalizar();
                    double distancia = aqui.angulo(la) * Relevo.RAIO;
                    double alt = pos.tamanho() - pista.posicao.tamanho();
                    double quer = Mat.limitar(distancia * 0.5, 75, 2600);
                    double subida = Mat.limitar(Math.atan2(quer - alt, Math.max(140, distancia * 0.45)), -0.9, 0.55);
                    Vetor3 rumo = la.copia().subtrair(aqui).noPlano(aqui);
                    if (rumo.tamanho2() < 1e-8) {
                        rumo = frente.copia().noPlano(aqui);
                    }
                    direcao = rumo.normalizar().escalar(Math.cos(subida)).somar(aqui, Math.sin(subida));
                    c.turbo = distancia > 900 || alt > 900;
                    potencia = Mat.limitar(distancia / 450, 0.22, 0.9);
                    if (distancia < 140 && alt < 190) {
                        nave.pousar(nave.destinoDePouso());
                        return null;
                    }
                }
            } else {
                Vetor3 chegada = pista.posicao.copia().somar(pista.cima, 70);
                double distancia = pos.distancia(chegada);
                direcao = chegada.copia().subtrair(pos).normalizar();
                // Ainda baixo em Marte: primeiro ganha altura.
                if (corpo == mapa.marte() && nave.altitudeSobreMarte() < 1100) {
                    direcao.escalar(0.35).somar(cima, 0.9).normalizar();
                }
                contornarMarte(pos, direcao, distancia);
                c.turbo = distancia > 500;
                potencia = Mat.limitar(distancia / 350, 0.2, 0.9);
                if (distancia < 90) {
                    nave.pousar(nave.destinoDePouso());
                    return null;
                }
            }
        }
        desviar(pos, direcao, cima, destino);
        Vetor3 referencia = Math.abs(direcao.ponto(cima)) > 0.96 ? nave.giro.cima() : cima;
        nave.giro.aproximar(Giro.olhar(pos, pos.copia().somar(direcao), referencia), Mat.suave(2.4, dt));
        nave.definirVelocidade(nave.velocidade(), potencia);
        return c;
    }

    /** Nao atravessa o planeta para chegar ao outro lado. */
    private static void contornarMarte(Vetor3 pos, Vetor3 direcao, double distancia) {
        double t = Mat.limitar(-pos.ponto(direcao), 0, distancia);
        Vetor3 maisPerto = pos.copia().somar(direcao, t);
        double folga = Relevo.RAIO + 900;
        if (t > 50 && maisPerto.tamanho() < folga) {
            direcao.somar(pos.copia().normalizar(), (folga - maisPerto.tamanho()) / 700).normalizar();
        }
    }

    private void desviar(Vetor3 pos, Vetor3 direcao, Vetor3 cima, String destino) {
        for (Mapa.Rocha rocha : nave.rochas) {
            Vetor3 para = rocha.posicao.copia().subtrair(pos);
            double ate = para.ponto(direcao);
            if (ate < 0 || ate > 260 + rocha.raio) {
                continue;
            }
            Vetor3 fora = para.somar(direcao, -ate);
            if (fora.tamanho() < rocha.raio + 24) {
                if (fora.tamanho2() < 1) {
                    fora.set(cima);
                }
                direcao.somar(fora.normalizar(), -0.9 * (1 - ate / (320 + rocha.raio))).normalizar();
            }
        }
    }
}
