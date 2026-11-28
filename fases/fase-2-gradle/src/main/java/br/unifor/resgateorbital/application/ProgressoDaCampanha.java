package br.unifor.resgateorbital.application;
import br.unifor.resgateorbital.domain.*;
import java.util.Map;
import java.util.Set;
public record ProgressoDaCampanha(int creditos, Map<Melhoria,Integer> melhorias, Set<Local> locaisConcluidos,
                                  int missoesFracassadas) {
    public ProgressoDaCampanha {
        melhorias = Map.copyOf(melhorias);
        locaisConcluidos = Set.copyOf(locaisConcluidos);
    }
}
