package com.rggt.pymes.authservice.infra.security;

import com.rggt.pymes.authservice.domain.user.repository.UsuarioRepository;
import com.rggt.pymes.authservice.infra.service.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class SecurityFilter extends OncePerRequestFilter {
    @Autowired
    private UsuarioRepository repository;

    @Autowired
    private TokenService tokenService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // Saltar rutas públicas y preflight OPTIONS

        String method = request.getMethod();
        String path = request.getRequestURI();
        if ("OPTIONS".equalsIgnoreCase(method)
                || path.startsWith("/api/auth")
                || path.equals("/api/usuarios/registro")
                || path.startsWith("/login/google")){
            filterChain.doFilter(request, response);
            return;
        }

        var tokenJWT = recuperarToken(request);

        if (tokenJWT == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        try {
            // Extrae el username del subject del token (ya validado en tokenService.getSubject)
            var subject = tokenService.getSubject(tokenJWT);

            // Busca al usuario en la BD para confirmar que sigue existiendo y obtener su estado actual
            var usuario = repository.findByUsername(subject);

            // Si el usuario no existe (fue borrado) o fue deshabilitado por un admin,
            // el token deja de ser válido aunque su firma y expiración sigan siendo correctas
            if (usuario == null || !usuario.isEnabled()) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            // Solo si pasó los chequeos anteriores se autentica la request en el contexto de Spring Security
            var authentication = new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (Exception e) {
            // Captura firma inválida, token expirado, issuer incorrecto, etc.
            System.out.println("TOKEN EXPIRADO O INVALIDO");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String recuperarToken(HttpServletRequest request) {
        var authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.replace("Bearer ", "");
        }
        return null;
    }
}