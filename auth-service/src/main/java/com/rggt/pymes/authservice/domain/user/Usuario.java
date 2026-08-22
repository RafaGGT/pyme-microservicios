package com.rggt.pymes.authservice.domain.user;

import com.rggt.pymes.authservice.domain.user.dto.ModificarCuentaDTO;
import com.rggt.pymes.authservice.domain.user.dto.ModificarUsuarioDTO;
import com.rggt.pymes.authservice.domain.user.dto.RegisterDTO;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = "password")
public class Usuario  extends Persona implements UserDetails{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private boolean habilitado = true;

    @Override
    public String descripcion() {
        return "Usuario: " + nombre + " " + apellido + " (" + role + ")";
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    public Usuario(RegisterDTO datos, String passwordCodificada) {
        this.nombre = datos.nombre();
        this.apellido = datos.apellido();
        this.email = datos.email();
        this.telefono = datos.telefono();
        this.direccion = datos.direccion();
        this.username = datos.username();
        this.password = passwordCodificada;
        this.role = Role.EMPLEADO;
    }

    public void actualizarUsuario(ModificarUsuarioDTO datos) {
        if (datos.nombre() != null) {
            this.nombre = capitalizado(datos.nombre());
        }
        if (datos.apellido() != null) {
            this.apellido = capitalizado(datos.apellido());
        }
        if (datos.email() != null) {
            this.email = datos.email();
        }
        if (datos.telefono() != null) {
            this.telefono = datos.telefono();
        }
        if (datos.direccion() != null) {
            this.direccion = datos.direccion();
        }
    }

    // Solo un ADMIN debería llegar a llamar esto (se restringe en el controller) --
    // por eso va separado de actualizarUsuario(), que es autoservicio del propio usuario.
    public void actualizarCuenta(ModificarCuentaDTO datos) {
        if (datos.role() != null) {
            this.role = datos.role();
        }
        if (datos.habilitado() != null) {
            this.habilitado = datos.habilitado();
        }
    }

    private String capitalizado(String string) {
        return string.substring(0,1).toUpperCase()+string.substring(1).toLowerCase();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return habilitado;
    }
}