package br.unifor.resgateorbital.application;

import br.unifor.resgateorbital.domain.*;

public sealed interface EventoJogo permits EventoJogo.EtapaMudou, EventoJogo.EstadoMudou,
        EventoJogo.NaveDecolou, EventoJogo.NavePousou, EventoJogo.NaveAncorada,
        EventoJogo.NaveNaoAncorada, EventoJogo.NaveDanificada, EventoJogo.SemCombustivel,
        EventoJogo.CombustivelColetado, EventoJogo.DadosColetados, EventoJogo.PassageiroResgatado,
        EventoJogo.PassageiroPerdido, EventoJogo.JogadorDanificado, EventoJogo.JogadorCambaleou,
        EventoJogo.AlienDerrotado, EventoJogo.ImprevistoIniciado, EventoJogo.ImprevistoEncerrado,
        EventoJogo.Anoiteceu, EventoJogo.Amanheceu, EventoJogo.Fala,
        EventoJogo.MissaoConcluida, EventoJogo.MissaoFalhou {
    record EtapaMudou(EtapaDaMissao etapa) implements EventoJogo {}
    record EstadoMudou(EstadoJogador de, EstadoJogador para) implements EventoJogo {}
    record NaveDecolou() implements EventoJogo {}
    record NavePousou(int dano) implements EventoJogo {}
    record NaveAncorada() implements EventoJogo {}
    record NaveNaoAncorada() implements EventoJogo {}
    record NaveDanificada(int dano, int casco) implements EventoJogo {}
    record SemCombustivel() implements EventoJogo {}
    record CombustivelColetado(float quantidade) implements EventoJogo {}
    record DadosColetados(int roverId) implements EventoJogo {}
    record PassageiroResgatado(int id, TipoPassageiro tipo) implements EventoJogo {}
    record PassageiroPerdido(int id) implements EventoJogo {}
    record JogadorDanificado(int dano, int vidaRestante) implements EventoJogo {}
    record JogadorCambaleou() implements EventoJogo {}
    record AlienDerrotado(int id) implements EventoJogo {}
    record ImprevistoIniciado(Imprevisto imprevisto) implements EventoJogo {}
    record ImprevistoEncerrado(Imprevisto imprevisto) implements EventoJogo {}
    record Anoiteceu() implements EventoJogo {}
    record Amanheceu() implements EventoJogo {}
    record Fala(String personagem, String chave) implements EventoJogo {}
    record MissaoConcluida(int pontuacao, int creditos) implements EventoJogo {}
    record MissaoFalhou(String motivo) implements EventoJogo {}
}
