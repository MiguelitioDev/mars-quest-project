package br.unifor.resgateorbital.servidor.controller;

import br.unifor.resgateorbital.servidor.dominio.Dificuldade;
import br.unifor.resgateorbital.servidor.dominio.Local;
import br.unifor.resgateorbital.servidor.dominio.TipoMissao;
import br.unifor.resgateorbital.servidor.dto.EntradaDoRanking;
import br.unifor.resgateorbital.servidor.service.RankingService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ranking")
public class RankingController {

    private final RankingService rankingService;

    public RankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @GetMapping
    public List<EntradaDoRanking> consultar(
            @RequestParam(required = false) Integer limite,
            @RequestParam(required = false) Dificuldade dificuldade,
            @RequestParam(required = false) Local local,
            @RequestParam(required = false) TipoMissao tipoMissao
    ) {
        return rankingService.consultar(limite, dificuldade, local, tipoMissao);
    }
}
