package br.unifor.resgateorbital.application;

import br.unifor.resgateorbital.domain.Local;
import br.unifor.resgateorbital.domain.Melhoria;
import br.unifor.resgateorbital.application.OfertaDeMissao;
import br.unifor.resgateorbital.application.ProgressoDaCampanha;
import br.unifor.resgateorbital.application.ProgressoRepository;
import br.unifor.resgateorbital.application.ResultadoDaMissao;
import br.unifor.resgateorbital.application.StatusCampanha;
import br.unifor.resgateorbital.application.StatusPartida;
import br.unifor.resgateorbital.domain.TipoMissao;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class Campanha {
    private final ProgressoRepository repositorio;
    private ProgressoDaCampanha progresso;

    public Campanha(ProgressoRepository repositorio) {
        this.repositorio = Objects.requireNonNull(repositorio);
        progresso = repositorio.carregar();
        repositorio.salvar(progresso);
    }

    public ProgressoDaCampanha progresso() { return progresso; }

    public StatusCampanha status() {
        if (progresso.missoesFracassadas() >= 3) return StatusCampanha.DERROTA;
        if (progresso.locaisConcluidos().containsAll(EnumSet.allOf(Local.class))) return StatusCampanha.VITORIA;
        return StatusCampanha.EM_ANDAMENTO;
    }

    public List<OfertaDeMissao> ofertas() {
        List<Local> locais = new ArrayList<>();
        for (Local local : Local.values()) if (!progresso.locaisConcluidos().contains(local)) locais.add(local);
        if (locais.isEmpty()) return List.of();
        Local local = locais.get(0);
        List<OfertaDeMissao> ofertas = new ArrayList<>();
        TipoMissao[] tipos = TipoMissao.values();
        for (int i = 0; i < tipos.length; i++) {
            TipoMissao tipo = tipos[i];
            ofertas.add(new OfertaDeMissao(i + 1, tipo, local, creditosBase(tipo), "missao." + tipo.name().toLowerCase()));
        }
        return List.copyOf(ofertas);
    }

    public boolean comprar(Melhoria melhoria) {
        Objects.requireNonNull(melhoria);
        EnumMap<Melhoria, Integer> melhorias = new EnumMap<>(Melhoria.class);
        melhorias.putAll(progresso.melhorias());
        int nivel = melhorias.getOrDefault(melhoria, 0);
        int custo = melhoria.custo(nivel + 1);
        if (custo == Integer.MAX_VALUE || progresso.creditos() < custo) return false;
        melhorias.put(melhoria, nivel + 1);
        progresso = new ProgressoDaCampanha(progresso.creditos() - custo, melhorias,
                progresso.locaisConcluidos(), progresso.missoesFracassadas());
        repositorio.salvar(progresso);
        return true;
    }

    public void concluir(OfertaDeMissao oferta, ResultadoDaMissao resultado) {
        Objects.requireNonNull(oferta);
        Objects.requireNonNull(resultado);
        EnumSet<Local> locais = progresso.locaisConcluidos().isEmpty()
                ? EnumSet.noneOf(Local.class) : EnumSet.copyOf(progresso.locaisConcluidos());
        int creditos = progresso.creditos();
        int fracassadas = progresso.missoesFracassadas();
        if (resultado.status() == StatusPartida.VITORIA) {
            creditos += resultado.creditos();
            locais.add(oferta.local());
        } else fracassadas++;
        progresso = new ProgressoDaCampanha(creditos, progresso.melhorias(), locais, fracassadas);
        repositorio.salvar(progresso);
    }

    public void reiniciar() {
        progresso = new ProgressoDaCampanha(100, Map.of(), java.util.Set.of(), 0);
        repositorio.salvar(progresso);
    }

    private static int creditosBase(TipoMissao tipo) {
        return switch (tipo) { case TRANSPORTE -> 100; case RESGATE -> 150; case EVACUACAO -> 200; };
    }
}
