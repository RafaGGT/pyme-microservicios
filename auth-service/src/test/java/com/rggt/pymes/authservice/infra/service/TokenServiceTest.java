package com.rggt.pymes.authservice.infra.service;

import com.rggt.pymes.authservice.domain.user.Role;
import com.rggt.pymes.authservice.domain.user.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TokenServiceTest {

    private TokenService tokenService;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService();
        // TokenService.secret normalmente lo inyecta Spring con @Value.
        // Como este es un unit test puro (sin levantar el contexto de Spring),
        // se lo seteamos manualmente para poder probar la clase aislada.
        ReflectionTestUtils.setField(tokenService, "secret", "secreto-de-prueba-para-tests");

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("rafa");
        usuario.setRole(Role.EMPLEADO);
    }

    @Test
    void generarToken_deberiaContenerElUsernameComoSubject() {
        var token = tokenService.generarToken(usuario);
        var subject = tokenService.getSubject(token);

        assertEquals("rafa", subject);
    }

    @Test
    void generarRefreshToken_deberiaContenerElIdComoSubject() {
        var refreshToken = tokenService.generarRefreshToken(usuario);
        var decoded = tokenService.verificarToken(refreshToken, "refresh");

        assertEquals("1", decoded.getSubject());
    }

    @Test
    void getSubject_conUnRefreshToken_deberiaFallar() {
        // getSubject() internamente exige type="access" -> un refresh token
        // no debe pasar la verificación, aunque esté bien firmado
        var refreshToken = tokenService.generarRefreshToken(usuario);

        assertThrows(RuntimeException.class, () -> tokenService.getSubject(refreshToken));
    }

    @Test
    void verificarToken_conTipoIncorrecto_deberiaFallar() {
        // Un access token no debe servir donde se espera un refresh token
        var accessToken = tokenService.generarToken(usuario);

        assertThrows(RuntimeException.class,
                () -> tokenService.verificarToken(accessToken, "refresh"));
    }

    @Test
    void verificarToken_conFirmaDistinta_deberiaFallar() {
        var token = tokenService.generarToken(usuario);

        // Simula a alguien intentando validar el token con OTRO secreto
        var otroTokenService = new TokenService();
        ReflectionTestUtils.setField(otroTokenService, "secret", "un-secreto-completamente-diferente");

        assertThrows(RuntimeException.class, () -> otroTokenService.getSubject(token));
    }
}