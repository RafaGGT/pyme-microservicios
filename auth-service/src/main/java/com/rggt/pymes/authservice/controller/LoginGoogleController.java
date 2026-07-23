package com.rggt.pymes.authservice.controller;

import com.rggt.pymes.authservice.domain.user.Role;
import com.rggt.pymes.authservice.domain.user.Usuario;
import com.rggt.pymes.authservice.domain.user.repository.UsuarioRepository;
import com.rggt.pymes.authservice.infra.service.LoginGoogleService;
import com.rggt.pymes.authservice.infra.service.TokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/login/google")
public class LoginGoogleController {

    private final LoginGoogleService loginGoogleService;
    private final UsuarioRepository usuarioRepository;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.frontend.url}")
    private String frontendBaseUrl;

    public LoginGoogleController(
            LoginGoogleService loginGoogleService,
            UsuarioRepository usuarioRepository,
            TokenService tokenService,
            PasswordEncoder passwordEncoder) {
        this.loginGoogleService = loginGoogleService;
        this.usuarioRepository = usuarioRepository;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public ResponseEntity<Void> redireccionarGoogle() {
        var headers = new HttpHeaders();
        headers.setLocation(URI.create(this.loginGoogleService.generarUrl()));
        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }

    @GetMapping("/autorizado")
    public ResponseEntity<Void> autenticarUsuarioOAuth(@RequestParam String code) {
        // Ahora traemos email + nombre + apellido en un solo llamado a Google
        var datosGoogle = this.loginGoogleService.obtenerDatosGoogle(code);
        var usuarioDetails = this.usuarioRepository.findByEmail(datosGoogle.email());

        Usuario usuario;
        if (usuarioDetails == null) {
            usuario = new Usuario();
            usuario.setUsername(datosGoogle.email().split("@")[0]);
            usuario.setEmail(datosGoogle.email());
            usuario.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));

            // Antes faltaban estos 4 campos NOT NULL -> el save() tronaba
            usuario.setNombre(datosGoogle.nombre() != null ? datosGoogle.nombre() : "Pendiente");
            usuario.setApellido(datosGoogle.apellido() != null ? datosGoogle.apellido() : "Pendiente");
            usuario.setRole(Role.EMPLEADO);
            // telefono es UNIQUE y NOT NULL: como Google no lo entrega, usamos un
            // placeholder único que el usuario deberá completar después desde su perfil
            usuario.setTelefono("google-" + UUID.randomUUID());

            usuarioRepository.save(usuario);
        } else {
            usuario = (Usuario) usuarioDetails;
        }

        var accessToken = tokenService.generarToken(usuario);
        var refreshToken = tokenService.generarRefreshToken(usuario);
        var username = usuario.getUsername();

        var frontendUrl = frontendBaseUrl + "/oauth/callback" +
                "?token=" + accessToken +
                "&refreshToken=" + refreshToken +
                "&username=" + username;

        var headers = new HttpHeaders();
        headers.setLocation(URI.create(frontendUrl));
        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }
}