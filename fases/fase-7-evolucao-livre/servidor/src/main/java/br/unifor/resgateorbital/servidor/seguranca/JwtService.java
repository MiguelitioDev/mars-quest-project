package br.unifor.resgateorbital.servidor.seguranca;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private static final int TAMANHO_MINIMO_BYTES = 32;

    private final SecretKey chave;
    private final long expiracaoSegundos;
    private final Clock clock;

    @Autowired
    public JwtService(
            @Value("${app.jwt.segredo}") String segredo,
            @Value("${app.jwt.expiracao-segundos:3600}") long expiracaoSegundos
    ) {
        this(segredo, expiracaoSegundos, Clock.systemUTC());
    }

    public JwtService(String segredo, long expiracaoSegundos, Clock clock) {
        if (segredo == null || segredo.isBlank()) {
            throw new IllegalStateException("Variável de ambiente MISSAOMARTE_JWT_SEGREDO não definida");
        }
        byte[] bytes = segredo.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < TAMANHO_MINIMO_BYTES) {
            throw new IllegalStateException(
                    "Variável de ambiente MISSAOMARTE_JWT_SEGREDO deve ter pelo menos 32 bytes"
            );
        }
        if (expiracaoSegundos <= 0) {
            throw new IllegalArgumentException("Expiração do token deve ser positiva");
        }
        this.chave = Keys.hmacShaKeyFor(bytes);
        this.expiracaoSegundos = expiracaoSegundos;
        this.clock = clock;
    }

    public String gerarToken(String usuario) {
        Instant agora = clock.instant();
        Instant expiraEm = agora.plusSeconds(expiracaoSegundos);
        return Jwts.builder()
                .subject(usuario)
                .issuedAt(Date.from(agora))
                .expiration(Date.from(expiraEm))
                .signWith(chave, Jwts.SIG.HS256)
                .compact();
    }

    public Optional<String> extrairUsuario(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(chave)
                    .clock(() -> Date.from(clock.instant()))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            String subject = claims.getSubject();
            if (subject == null || subject.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(subject);
        } catch (JwtException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    public long expiracaoSegundos() {
        return expiracaoSegundos;
    }
}
