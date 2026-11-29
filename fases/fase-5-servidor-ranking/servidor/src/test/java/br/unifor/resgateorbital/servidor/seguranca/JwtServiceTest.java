package br.unifor.resgateorbital.servidor.seguranca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SEGREDO_FICTICIO = "segredo-ficticio-para-testes-unitarios-32bytes";
    private static final String OUTRO_SEGREDO_FICTICIO = "outro-segredo-ficticio-para-testes-32bytes-xyz";
    private static final Instant INSTANTE_BASE = Instant.parse("2026-12-01T10:00:00Z");

    @Test
    void deveGerarEValidarTokenQuandoSegredoForValido() {
        Clock relogio = Clock.fixed(INSTANTE_BASE, ZoneOffset.UTC);
        JwtService jwtService = new JwtService(SEGREDO_FICTICIO, 3600, relogio);

        String token = jwtService.gerarToken("astronauta_1");
        Optional<String> usuario = jwtService.extrairUsuario(token);

        assertTrue(usuario.isPresent());
        assertEquals("astronauta_1", usuario.get());
        assertEquals(3600, jwtService.expiracaoSegundos());
    }

    @Test
    void deveRejeitarTokenQuandoExpirado() {
        Clock relogioEmissao = Clock.fixed(INSTANTE_BASE, ZoneOffset.UTC);
        Clock relogioDepois = Clock.fixed(INSTANTE_BASE.plusSeconds(3601), ZoneOffset.UTC);
        JwtService emissor = new JwtService(SEGREDO_FICTICIO, 3600, relogioEmissao);
        JwtService validador = new JwtService(SEGREDO_FICTICIO, 3600, relogioDepois);

        String token = emissor.gerarToken("piloto_marte");

        assertTrue(validador.extrairUsuario(token).isEmpty());
    }

    @Test
    void deveRejeitarTokenQuandoAssinadoComOutroSegredo() {
        Clock relogio = Clock.fixed(INSTANTE_BASE, ZoneOffset.UTC);
        JwtService emissor = new JwtService(SEGREDO_FICTICIO, 3600, relogio);
        JwtService outroValidador = new JwtService(OUTRO_SEGREDO_FICTICIO, 3600, relogio);

        String token = emissor.gerarToken("piloto_marte");

        assertTrue(outroValidador.extrairUsuario(token).isEmpty());
    }

    @Test
    void deveRejeitarTokenQuandoMalformado() {
        Clock relogio = Clock.fixed(INSTANTE_BASE, ZoneOffset.UTC);
        JwtService jwtService = new JwtService(SEGREDO_FICTICIO, 3600, relogio);

        assertTrue(jwtService.extrairUsuario("token.invalido.aqui").isEmpty());
        assertTrue(jwtService.extrairUsuario("").isEmpty());
        assertTrue(jwtService.extrairUsuario(null).isEmpty());
    }

    @Test
    void deveFalharQuandoSegredoAusenteOuCurto() {
        Clock relogio = Clock.fixed(INSTANTE_BASE, ZoneOffset.UTC);

        assertThrows(IllegalStateException.class, () -> new JwtService("", 3600, relogio));
        assertThrows(IllegalStateException.class, () -> new JwtService("curto", 3600, relogio));
    }
}
