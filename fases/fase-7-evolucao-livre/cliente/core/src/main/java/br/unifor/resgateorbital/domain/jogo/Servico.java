package br.unifor.resgateorbital.domain.jogo;

/** Terminais das bases, com o tempo de espera entre um uso e outro. */
public enum Servico {
    OFICINA("Abrir a oficina", 0),
    ANTENA("Escanear a área", 45),
    OXIGENIO("Trocar o cilindro de oxigênio", 20),
    ENERGIA("Carregar o traje", 20);

    public final String rotulo;
    public final double espera;

    Servico(String rotulo, double espera) {
        this.rotulo = rotulo;
        this.espera = espera;
    }

    /** Aplica o que o terminal faz com os recursos; oficina e antena agem fora deles. */
    public void usar(Recursos recursos) {
        if (this == OXIGENIO) {
            recursos.encherOxigenio();
        } else if (this == ENERGIA) {
            recursos.recarregar();
        }
    }
}
