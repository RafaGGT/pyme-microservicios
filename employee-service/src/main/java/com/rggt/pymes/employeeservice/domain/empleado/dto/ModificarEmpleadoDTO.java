package com.rggt.pymes.employeeservice.domain.empleado.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ModificarEmpleadoDTO(
        @Size(max = 100)
        String cargo,

        @Size(max = 100)
        String departamento,

        @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal sueldo
) {
}