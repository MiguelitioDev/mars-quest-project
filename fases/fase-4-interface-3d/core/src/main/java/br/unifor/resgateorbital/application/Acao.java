package br.unifor.resgateorbital.application;

public sealed interface Acao permits Acao.Mover, Acao.Girar, Acao.Correr, Acao.Pular,
        Acao.AlternarNave, Acao.DecolarOuPousar, Acao.Impulso, Acao.Ancorar,
        Acao.Resgatar, Acao.Atacar, Acao.Interagir {
    record Mover(float frente, float lateral) implements Acao {}
    record Girar(float graus) implements Acao {}
    record Correr(boolean ativo) implements Acao {}
    record Pular() implements Acao {}
    record AlternarNave() implements Acao {}
    record DecolarOuPousar() implements Acao {}
    record Impulso(float intensidade) implements Acao {}
    record Ancorar() implements Acao {}
    record Resgatar() implements Acao {}
    record Atacar() implements Acao {}
    record Interagir() implements Acao {}
}
