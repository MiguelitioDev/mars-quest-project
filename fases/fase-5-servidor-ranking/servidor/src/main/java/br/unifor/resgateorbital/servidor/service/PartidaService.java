package br.unifor.resgateorbital.servidor.service;

import br.unifor.resgateorbital.servidor.dominio.Partida;
import br.unifor.resgateorbital.servidor.dominio.Usuario;
import br.unifor.resgateorbital.servidor.dto.PartidaRequest;
import br.unifor.resgateorbital.servidor.dto.PartidaResponse;
import br.unifor.resgateorbital.servidor.dto.PartidaResumo;
import br.unifor.resgateorbital.servidor.erro.ErroApiException;
import br.unifor.resgateorbital.servidor.repository.PartidaRepository;
import br.unifor.resgateorbital.servidor.repository.UsuarioRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PartidaService {

    private final PartidaRepository partidaRepository;
    private final UsuarioRepository usuarioRepository;

    public PartidaService(PartidaRepository partidaRepository, UsuarioRepository usuarioRepository) {
        this.partidaRepository = partidaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public PartidaResponse registrar(String nomeUsuario, PartidaRequest request) {
        Usuario usuario = usuarioRepository.findByUsuario(nomeUsuario)
                .orElseThrow(() -> new ErroApiException(
                        HttpStatus.UNAUTHORIZED,
                        "NAO_AUTENTICADO",
                        "Usuário autenticado não encontrado"
                ));
        Partida partida = new Partida(
                usuario,
                request.dificuldade(),
                request.local(),
                request.tipoMissao(),
                request.pontuacao(),
                request.passageirosResgatados(),
                request.duracaoSegundos(),
                Instant.now()
        );
        Partida salva = partidaRepository.save(partida);
        return new PartidaResponse(salva.getId(), salva.getPontuacao(), salva.getRegistradaEm());
    }

    @Transactional(readOnly = true)
    public List<PartidaResumo> listarMinhas(String nomeUsuario) {
        return partidaRepository.findByUsuarioUsuarioOrderByRegistradaEmDescIdDesc(nomeUsuario)
                .stream()
                .map(p -> new PartidaResumo(
                        p.getId(),
                        p.getDificuldade(),
                        p.getLocal(),
                        p.getTipoMissao(),
                        p.getPontuacao(),
                        p.getPassageirosResgatados(),
                        p.getDuracaoSegundos(),
                        p.getRegistradaEm()
                ))
                .toList();
    }
}
