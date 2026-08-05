package com.rggt.pymes.employeeservice.controller;

import com.rggt.pymes.employeeservice.domain.asistencia.RegistroAsistencia;
import com.rggt.pymes.employeeservice.domain.asistencia.dto.DetallesAsistenciaDTO;
import com.rggt.pymes.employeeservice.domain.asistencia.repository.RegistroAsistenciaRepository;
import com.rggt.pymes.employeeservice.domain.empleado.repository.EmpleadoRepository;
import jakarta.validation.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/asistencia")
public class AsistenciaController {

    @Autowired
    private RegistroAsistenciaRepository asistenciaRepository;
    @Autowired
    private EmpleadoRepository empleadoRepository;

    // El empleado marca SU PROPIA entrada -- el username sale del JWT,
    // nunca de un parámetro, para que nadie marque asistencia a nombre de otro.
    @PostMapping("/entrada")
    @Transactional
    public ResponseEntity<DetallesAsistenciaDTO> marcarEntrada(Authentication authentication) {
        var empleado = empleadoRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ValidationException("No existe un registro de empleado para este usuario"));

        var yaMarco = asistenciaRepository.findByEmpleadoIdAndFechaAndHoraSalidaIsNull(empleado.getId(), LocalDate.now());
        if (yaMarco.isPresent()) {
            throw new ValidationException("Ya marcaste tu entrada hoy y no has marcado salida");
        }

        var registro = new RegistroAsistencia();
        registro.setEmpleado(empleado);
        registro.setFecha(LocalDate.now());
        registro.setHoraEntrada(LocalTime.now());
        asistenciaRepository.save(registro);

        return ResponseEntity.ok(new DetallesAsistenciaDTO(registro));
    }

    @PostMapping("/salida")
    @Transactional
    public ResponseEntity<DetallesAsistenciaDTO> marcarSalida(Authentication authentication) {
        var empleado = empleadoRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ValidationException("No existe un registro de empleado para este usuario"));

        var registro = asistenciaRepository.findByEmpleadoIdAndFechaAndHoraSalidaIsNull(empleado.getId(), LocalDate.now())
                .orElseThrow(() -> new ValidationException("No tienes una entrada marcada hoy sin salida registrada"));

        registro.setHoraSalida(LocalTime.now());
        return ResponseEntity.ok(new DetallesAsistenciaDTO(registro));
    }

    // Historial: solo ADMIN o el propio empleado
    @GetMapping("/{empleadoId}")
    public ResponseEntity<List<DetallesAsistenciaDTO>> historial(
            @PathVariable Long empleadoId,
            Authentication authentication) {

        var empleado = empleadoRepository.findById(empleadoId).orElse(null);
        if (empleado == null) {
            return ResponseEntity.notFound().build();
        }

        var esAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!esAdmin && !empleado.getUsername().equals(authentication.getName())) {
            return ResponseEntity.status(403).build();
        }

        var historial = asistenciaRepository.findByEmpleadoIdOrderByFechaDesc(empleadoId)
                .stream()
                .map(DetallesAsistenciaDTO::new)
                .toList();
        return ResponseEntity.ok(historial);
    }
}