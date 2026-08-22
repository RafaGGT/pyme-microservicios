package com.rggt.pymes.authservice.controller;

import com.rggt.pymes.authservice.domain.user.Usuario;
import com.rggt.pymes.authservice.domain.user.dto.DetallesUsuarioDTO;
import com.rggt.pymes.authservice.domain.user.dto.ModificarCuentaDTO;
import com.rggt.pymes.authservice.domain.user.dto.ModificarUsuarioDTO;
import com.rggt.pymes.authservice.domain.user.dto.RegisterDTO;
import com.rggt.pymes.authservice.domain.user.repository.UsuarioRepository;
import com.rggt.pymes.authservice.domain.user.validation.create.ValidarCrearUsuario;
import com.rggt.pymes.authservice.domain.user.validation.update.ValidarActualizarUsuario;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    List<ValidarCrearUsuario> crearValidador;
    @Autowired
    List<ValidarActualizarUsuario> actualizarValidador;


    @Transactional
    @PostMapping("/registro")
    public ResponseEntity<DetallesUsuarioDTO> registrar(@RequestBody @Valid RegisterDTO datos, UriComponentsBuilder uriComponentsBuilder) {
        crearValidador.forEach(v -> v.validate(datos));

        var contrasenaCodificada = passwordEncoder.encode(datos.password());
        var usuario = new Usuario(datos, contrasenaCodificada);
        usuarioRepository.save(usuario);

        var uri = uriComponentsBuilder.path("/api/usuarios/{username}")
                .buildAndExpand(usuario.getUsername())
                .toUri();
        return ResponseEntity.created(uri).body(new DetallesUsuarioDTO(usuario));
    }

    @GetMapping("/{username}")
    public ResponseEntity<DetallesUsuarioDTO> obtenerPorUsername(@PathVariable String username) {
        var usuario = (Usuario) usuarioRepository.findByUsername(username);
        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(new DetallesUsuarioDTO(usuario));
    }

    @PutMapping("/{username}")
    @Transactional
    public ResponseEntity<DetallesUsuarioDTO> actualizarUsuario(
            @RequestBody @Valid ModificarUsuarioDTO actualizarUsuarioDTO,
            @PathVariable String username) {
        actualizarValidador.forEach(va -> va.validate(actualizarUsuarioDTO));

        var usuarioEncontrado = usuarioRepository.findByUsername(username);

        if (usuarioEncontrado == null) {
            return ResponseEntity.notFound().build();
        }

        var usuario = (Usuario) usuarioEncontrado;

        usuario.actualizarUsuario(actualizarUsuarioDTO);

        return ResponseEntity.ok(new DetallesUsuarioDTO(usuario));
    }

    @PatchMapping("/{username}/cuenta")
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DetallesUsuarioDTO> administrarCuenta(
            @RequestBody @Valid ModificarCuentaDTO datos,
            @PathVariable String username,
            Authentication authentication) {

        if (username.equals(authentication.getName())) {
            throw new ValidationException("Un admin no puede modificar su propia cuenta desde este endpoint.");
        }

        var usuarioEncontrado = usuarioRepository.findByUsername(username);
        if (usuarioEncontrado == null) {
            return ResponseEntity.notFound().build();
        }

        var usuario = (Usuario) usuarioEncontrado;
        usuario.actualizarCuenta(datos);

        return ResponseEntity.ok(new DetallesUsuarioDTO(usuario));
    }
}