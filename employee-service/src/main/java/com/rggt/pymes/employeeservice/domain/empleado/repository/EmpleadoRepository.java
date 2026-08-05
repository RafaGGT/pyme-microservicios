package com.rggt.pymes.employeeservice.domain.empleado.repository;

import com.rggt.pymes.employeeservice.domain.empleado.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {
    Optional<Empleado> findByUsername(String username);
    boolean existsByUsername(String username);
}