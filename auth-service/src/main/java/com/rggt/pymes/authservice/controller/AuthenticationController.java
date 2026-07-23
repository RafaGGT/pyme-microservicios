package com.rggt.pymes.authservice.controller;

import com.rggt.pymes.authservice.domain.user.Usuario;
import com.rggt.pymes.authservice.domain.user.dto.LoginDTO;
import com.rggt.pymes.authservice.domain.user.repository.UsuarioRepository;
import com.rggt.pymes.authservice.infra.security.DatosJWTToken;
import com.rggt.pymes.authservice.infra.service.TokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private UsuarioRepository userRepository;

    @PostMapping
    public ResponseEntity<DatosJWTToken> autenticarUsuario(
            @RequestBody @Valid LoginDTO datosAutenticacionUsuario) {
        Authentication authToken = new UsernamePasswordAuthenticationToken(
                datosAutenticacionUsuario.username(),
                datosAutenticacionUsuario.password());
        var usuarioAutenticado = authenticationManager.authenticate(authToken);
        var usuario = (Usuario) usuarioAutenticado.getPrincipal();

        var accessToken = tokenService.generarToken(usuario);
        var refreshToken = tokenService.generarRefreshToken(usuario);

        return ResponseEntity.ok(new DatosJWTToken(accessToken, refreshToken));
    }

    @PostMapping("/actualizar-token")
    public ResponseEntity<DatosJWTToken> actualizarToken(@RequestBody String refreshToken) {
        // Falla si le pasan un access token en vez de un refresh token
        var decoded = tokenService.verificarToken(refreshToken, "refresh");
        var idUsuario = Long.valueOf(decoded.getSubject());

        var usuario = userRepository.findById(idUsuario).orElseThrow();

        if (!usuario.isEnabled()) {
            return ResponseEntity.status(403).build();
        }

        var nuevoAccessToken = tokenService.generarToken(usuario);
        var nuevoRefreshToken = tokenService.generarRefreshToken(usuario);

        return ResponseEntity.ok(new DatosJWTToken(nuevoAccessToken, nuevoRefreshToken));
    }
}