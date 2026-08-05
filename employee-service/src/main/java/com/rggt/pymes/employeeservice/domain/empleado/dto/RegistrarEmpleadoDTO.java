package com.rggt.pymes.employeeservice.domain.empleado.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RegistrarEmpleadoDTO(
        @NotBlank @Size(max = 50)
        String username,

        @NotBlank @Size(max = 100)
        String nombre,

        @NotBlank @Size(max = 100)
        String apellido,

        @NotBlank @Size(max = 100)
        String cargo,

        @NotBlank @Size(max = 100)
        String departamento,

        @NotNull
        LocalDate fechaContratacion,

        @NotNull @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal sueldo
) {
}