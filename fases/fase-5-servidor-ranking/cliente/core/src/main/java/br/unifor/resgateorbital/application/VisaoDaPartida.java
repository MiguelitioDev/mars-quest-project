package br.unifor.resgateorbital.application;
import br.unifor.resgateorbital.domain.*;
import java.util.List;
import java.util.Set;
public record VisaoDaPartida(Local local, Dificuldade dificuldade, long semente, TipoMissao tipoMissao,
                             EtapaDaMissao etapa, JogadorVisao jogador, NaveVisao nave,
                             List<PassageiroVisao> passageiros, List<AlienVisao> aliens, List<ObjetoVisao> objetos,
                             Set<Imprevisto> imprevistos, boolean noite, boolean mapaRevelado,
                             int pontuacao, float tempoDecorrido, StatusPartida status) {
    public VisaoDaPartida {
        passageiros = List.copyOf(passageiros); aliens = List.copyOf(aliens);
        objetos = List.copyOf(objetos); imprevistos = Set.copyOf(imprevistos);
    }
}
