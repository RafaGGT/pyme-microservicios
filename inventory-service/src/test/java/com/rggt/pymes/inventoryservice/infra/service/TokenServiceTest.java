package com.rggt.pymes.inventoryservice.infra.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TokenServiceTest {

    private TokenService tokenService;
    private static final String SECRET = "secreto-de-test-para-que-arranque";

    @BeforeEach
    void setUp() {
        tokenService = new TokenService();
        ReflectionTestUtils.setField(tokenService, "secret", SECRET);
    }

    // Simula un token como lo firmaría auth-service, sin depender de esa clase
    private String construirToken(String username, String role, String type, String issuer) {
        var algoritmo = Algorithm.HMAC256(SECRET);
        return JWT.create()
                .withIssuer(issuer)
                .withSubject(username)
                .withClaim("type", type)
                .withClaim("role", role)
                .withExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES))
                .sign(algoritmo);
    }

    @Test
    void verificarToken_conTokenValido_deberiaExtraerSubjectYRole() {
        var token = construirToken("rafa", "ADMIN", "access", "Api Bodega");

        var decoded = tokenService.verificarToken(token);

        assertEquals("rafa", decoded.getSubject());
        assertEquals("ADMIN", decoded.getClaim("role").asString());
    }

    @Test
    void getSubject_conTokenValido_deberiaDevolverElUsername() {
        var token = construirToken("rafa", "EMPLEADO", "access", "Api Bodega");

        assertEquals("rafa", tokenService.getSubject(token));
    }

    @Test
    void getRole_conTokenValido_deberiaDevolverElRol() {
        var token = construirToken("rafa", "BODEGUERO", "access", "Api Bodega");

        assertEquals("BODEGUERO", tokenService.getRole(token));
    }

    @Test
    void verificarToken_conRefreshToken_deberiaFallar() {
        // inventory-service solo acepta access tokens, nunca refresh
        var refreshToken = construirToken("rafa", "ADMIN", "refresh", "Api Bodega");

        assertThrows(RuntimeException.class, () -> tokenService.verificarToken(refreshToken));
    }

    @Test
    void verificarToken_conIssuerDistinto_deberiaFallar() {
        // Simula un token que NO viene de auth-service (issuer distinto)
        var token = construirToken("rafa", "ADMIN", "access", "Otro Emisor");

        assertThrows(RuntimeException.class, () -> tokenService.verificarToken(token));
    }

    @Test
    void verificarToken_conFirmaDistinta_deberiaFallar() {
        var token = construirToken("rafa", "ADMIN", "access", "Api Bodega");

        var otroTokenService = new TokenService();
        ReflectionTestUtils.setField(otroTokenService, "secret", "un-secreto-completamente-diferente");

        assertThrows(RuntimeException.class, () -> otroTokenService.getSubject(token));
    }
}