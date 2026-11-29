package br.unifor.resgateorbital.servidor.controller;

import br.unifor.resgateorbital.servidor.dto.PartidaRequest;
import br.unifor.resgateorbital.servidor.dto.PartidaResponse;
import br.unifor.resgateorbital.servidor.dto.PartidaResumo;
import br.unifor.resgateorbital.servidor.service.PartidaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/partidas")
public class PartidaController {

    private final PartidaService partidaService;

    public PartidaController(PartidaService partidaService) {
        this.partidaService = partidaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PartidaResponse registrar(@Valid @RequestBody PartidaRequest request, Authentication authentication) {
        return partidaService.registrar(authentication.getName(), request);
    }

    @GetMapping("/minhas")
    public List<PartidaResumo> minhas(Authentication authentication) {
        return partidaService.listarMinhas(authentication.getName());
    }
}
