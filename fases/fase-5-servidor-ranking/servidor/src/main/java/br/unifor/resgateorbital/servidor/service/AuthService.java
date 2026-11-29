package br.unifor.resgateorbital.servidor.service;

import br.unifor.resgateorbital.servidor.dominio.Usuario;
import br.unifor.resgateorbital.servidor.dto.LoginRequest;
import br.unifor.resgateorbital.servidor.dto.LoginResponse;
import br.unifor.resgateorbital.servidor.dto.RegistroRequest;
import br.unifor.resgateorbital.servidor.dto.RegistroResponse;
import br.unifor.resgateorbital.servidor.erro.ErroApiException;
import br.unifor.resgateorbital.servidor.repository.UsuarioRepository;
import br.unifor.resgateorbital.servidor.seguranca.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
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

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByUsuario(request.usuario())
                .orElseThrow(() -> new ErroApiException(
                        HttpStatus.UNAUTHORIZED,
                        "NAO_AUTENTICADO",
                        "Usuário ou senha inválidos"
                ));
        if (!passwordEncoder.matches(request.senha(), usuario.getSenhaHash())) {
            throw new ErroApiException(
                    HttpStatus.UNAUTHORIZED,
                    "NAO_AUTENTICADO",
                    "Usuário ou senha inválidos"
            );
        }
        String token = jwtService.gerarToken(usuario.getUsuario());
        return new LoginResponse(token, jwtService.expiracaoSegundos());
    }
}
