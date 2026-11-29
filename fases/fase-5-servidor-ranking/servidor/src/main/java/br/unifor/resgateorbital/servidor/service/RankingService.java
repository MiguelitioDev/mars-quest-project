package br.unifor.resgateorbital.servidor.service;

import br.unifor.resgateorbital.servidor.dominio.Dificuldade;
import br.unifor.resgateorbital.servidor.dominio.Local;
import br.unifor.resgateorbital.servidor.dominio.Partida;
import br.unifor.resgateorbital.servidor.dominio.TipoMissao;
import br.unifor.resgateorbital.servidor.dto.EntradaDoRanking;
import br.unifor.resgateorbital.servidor.erro.ErroApiException;
import br.unifor.resgateorbital.servidor.repository.PartidaRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RankingService {

    private static final int LIMITE_PADRAO = 10;
    private static final int LIMITE_MAXIMO = 50;

    private final PartidaRepository partidaRepository;

    public RankingService(PartidaRepository partidaRepository) {
        this.partidaRepository = partidaRepository;
    }

    @Transactional(readOnly = true)
    public List<EntradaDoRanking> consultar(
            Integer limite,
            Dificuldade dificuldade,
            Local local,
            TipoMissao tipoMissao
    ) {
        if (limite != null && limite < 1) {
            throw new ErroApiException(HttpStatus.BAD_REQUEST, "VALIDACAO", "limite deve ser maior que zero");
        }
        int limiteEfetivo = limite == null ? LIMITE_PADRAO : Math.min(limite, LIMITE_MAXIMO);
        List<Partida> partidas = partidaRepository.buscarRanking(
                dificuldade,
                local,
                tipoMissao,
                PageRequest.of(0, limiteEfetivo)
        );
        List<EntradaDoRanking> resultado = new ArrayList<>(partidas.size());
        for (int i = 0; i < partidas.size(); i++) {
            Partida p = partidas.get(i);
            resultado.add(new EntradaDoRanking(
                    i + 1,
                    p.getUsuario().getUsuario(),
                    p.getPontuacao(),
                    p.getDificuldade(),
                    p.getLocal(),
                    p.getTipoMissao()
            ));
        }
        return resultado;
    }
}
