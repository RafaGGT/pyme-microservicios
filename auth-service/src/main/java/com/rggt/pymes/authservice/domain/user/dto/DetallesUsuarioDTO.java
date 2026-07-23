package com.rggt.pymes.authservice.domain.user.dto;

import com.rggt.pymes.authservice.domain.user.Role;
import com.rggt.pymes.authservice.domain.user.Usuario;

public record DetallesUsuarioDTO(
        Long id,
        String nombre,
        String apellido,
        String email,
        String telefono,
        String direccion,
        String username,
        Role role,
        boolean habilitado
) {
    public DetallesUsuarioDTO(Usuario usuario) {
        this(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getEmail(),
                usuario.getTelefono(),
                usuario.getDireccion(),
                usuario.getUsername(),
                usuario.getRole(),
                usuario.isEnabled()
        );
    }
}
