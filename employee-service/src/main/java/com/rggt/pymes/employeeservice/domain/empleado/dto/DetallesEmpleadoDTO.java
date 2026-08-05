package com.rggt.pymes.employeeservice.domain.empleado.dto;

import com.rggt.pymes.employeeservice.domain.empleado.Empleado;

import java.time.LocalDate;

public record DetallesEmpleadoDTO(
        Long id,
        String username,
        String nombre,
        String apellido,
        String cargo,
        String departamento,
        LocalDate fechaContratacion,
        boolean activo
) {
    public DetallesEmpleadoDTO(Empleado empleado) {
        this(
                empleado.getId(),
                empleado.getUsername(),
                empleado.getNombre(),
                empleado.getApellido(),
                empleado.getCargo(),
                empleado.getDepartamento(),
                empleado.getFechaContratacion(),
                empleado.isActivo()
        );
    }
}