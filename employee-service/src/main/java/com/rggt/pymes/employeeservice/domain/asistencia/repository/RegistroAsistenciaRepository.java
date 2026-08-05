package com.rggt.pymes.employeeservice.domain.asistencia.repository;

import com.rggt.pymes.employeeservice.domain.asistencia.RegistroAsistencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RegistroAsistenciaRepository extends JpaRepository<RegistroAsistencia, Long> {
    List<RegistroAsistencia> findByEmpleadoIdOrderByFechaDesc(Long empleadoId);

    // Para encontrar el registro de "hoy" sin salida marcada, cuando el
    // empleado hace check-out -- evita que tenga que mandar el id del registro
    Optional<RegistroAsistencia> findByEmpleadoIdAndFechaAndHoraSalidaIsNull(Long empleadoId, LocalDate fecha);
}