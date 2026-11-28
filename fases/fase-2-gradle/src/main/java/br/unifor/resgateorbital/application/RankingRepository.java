package br.unifor.resgateorbital.application;
import br.unifor.resgateorbital.domain.*;
import java.util.List;
public interface RankingRepository { List<EntradaRanking> top(int limite); void registrar(EntradaRanking entrada); }
