package com.rggt.pymes.authservice.domain.user.repository;

import com.rggt.pymes.authservice.domain.user.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    UserDetails findByUsername(String username);
    Usuario findByEmail(String email);
    boolean existsByTelefono(String telefono);
}