package com.rggt.pymes.employeeservice.controller;

import com.rggt.pymes.employeeservice.domain.empleado.Empleado;
import com.rggt.pymes.employeeservice.domain.empleado.dto.DetallesEmpleadoConSueldoDTO;
import com.rggt.pymes.employeeservice.domain.empleado.dto.DetallesEmpleadoDTO;
import com.rggt.pymes.employeeservice.domain.empleado.dto.ModificarEmpleadoDTO;
import com.rggt.pymes.employeeservice.domain.empleado.dto.RegistrarEmpleadoDTO;
import com.rggt.pymes.employeeservice.domain.empleado.repository.EmpleadoRepository;
import com.rggt.pymes.employeeservice.domain.empleado.validation.ValidarCrearEmpleado;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/empleados")
public class EmpleadoController {

    @Autowired
    private EmpleadoRepository empleadoRepository;
    @Autowired
    private List<ValidarCrearEmpleado> crearValidador;

    // Lista SIN sueldo -- cualquier autenticado puede ver quién trabaja
    // en la empresa, pero no cuánto gana cada uno.
    @GetMapping
    public ResponseEntity<List<DetallesEmpleadoDTO>> listar() {
        var empleados = empleadoRepository.findAll()
                .stream()
                .map(DetallesEmpleadoDTO::new)
                .toList();
        return ResponseEntity.ok(empleados);
    }

    // Devuelve CON sueldo si quien pregunta es ADMIN o es el propio empleado;
    // si no, devuelve la versión sin sueldo. Por eso el tipo de retorno es
    // Object -- puede ser cualquiera de los dos DTOs según el caso.
    @GetMapping("/{id}")
    public ResponseEntity<Object> obtener(@PathVariable Long id, Authentication authentication) {
        var empleado = empleadoRepository.findById(id).orElse(null);
        if (empleado == null) {
            return ResponseEntity.notFound().build();
        }

        if (puedeVerSueldo(empleado, authentication)) {
            return ResponseEntity.ok(new DetallesEmpleadoConSueldoDTO(empleado));
        }
        return ResponseEntity.ok(new DetallesEmpleadoDTO(empleado));
    }

    // Atajo para que un empleado consulte sus propios datos (con sueldo)
    // sin necesitar saber su propio id.
    @GetMapping("/me")
    public ResponseEntity<DetallesEmpleadoConSueldoDTO> misDatos(Authentication authentication) {
        var empleado = empleadoRepository.findByUsername(authentication.getName()).orElse(null);
        if (empleado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(new DetallesEmpleadoConSueldoDTO(empleado));
    }

    @PostMapping
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DetallesEmpleadoConSueldoDTO> registrar(
            @RequestBody @Valid RegistrarEmpleadoDTO datos,
            UriComponentsBuilder uriComponentsBuilder) {

        crearValidador.forEach(v -> v.validate(datos));

        var empleado = new Empleado(datos);
        empleadoRepository.save(empleado);

        var uri = uriComponentsBuilder.path("/api/empleados/{id}")
                .buildAndExpand(empleado.getId())
                .toUri();
        return ResponseEntity.created(uri).body(new DetallesEmpleadoConSueldoDTO(empleado));
    }

    @PutMapping("/{id}")
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DetallesEmpleadoConSueldoDTO> actualizar(
            @PathVariable Long id,
            @RequestBody @Valid ModificarEmpleadoDTO datos) {

        var empleado = empleadoRepository.findById(id).orElse(null);
        if (empleado == null) {
            return ResponseEntity.notFound().build();
        }

        empleado.actualizarDatos(datos);
        return ResponseEntity.ok(new DetallesEmpleadoConSueldoDTO(empleado));
    }

    @DeleteMapping("/{id}")
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        var empleado = empleadoRepository.findById(id).orElse(null);
        if (empleado == null) {
            return ResponseEntity.notFound().build();
        }
        empleado.setActivo(false);
        return ResponseEntity.noContent().build();
    }

    private boolean puedeVerSueldo(Empleado empleado, Authentication authentication) {
        var esAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        var esElMismo = empleado.getUsername().equals(authentication.getName());
        return esAdmin || esElMismo;
    }
}