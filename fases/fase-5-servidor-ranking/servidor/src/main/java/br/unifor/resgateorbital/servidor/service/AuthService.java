package br.unifor.resgateorbital.servidor.service;

import br.unifor.resgateorbital.servidor.dominio.Usuario;
import br.unifor.resgateorbital.servidor.dto.RegistroRequest;
import br.unifor.resgateorbital.servidor.dto.RegistroResponse;
import br.unifor.resgateorbital.servidor.erro.ErroApiException;
import br.unifor.resgateorbital.servidor.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegistroResponse registrar(RegistroRequest request) {
        if (usuarioRepository.existsByUsuario(request.usuario())) {
            throw new ErroApiException(HttpStatus.CONFLICT, "CONFLITO", "Usuário já existe");
        }
        String senhaHash = passwordEncoder.encode(request.senha());
        Usuario salvo = usuarioRepository.save(new Usuario(request.usuario(), senhaHash));
        return new RegistroResponse(salvo.getId(), salvo.getUsuario());
    }
}
