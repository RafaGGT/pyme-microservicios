package com.rggt.pymes.employeeservice.domain.empleado.dto;

import com.rggt.pymes.employeeservice.domain.empleado.Empleado;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DetallesEmpleadoConSueldoDTO(
        Long id,
        String username,
        String nombre,
        String apellido,
        String cargo,
        String departamento,
        LocalDate fechaContratacion,
        BigDecimal sueldo,
        boolean activo
) {
    public DetallesEmpleadoConSueldoDTO(Empleado empleado) {
        this(
                empleado.getId(),
                empleado.getUsername(),
                empleado.getNombre(),
                empleado.getApellido(),
                empleado.getCargo(),
                empleado.getDepartamento(),
                empleado.getFechaContratacion(),
                empleado.getSueldo(),
                empleado.isActivo()
        );
    }
}