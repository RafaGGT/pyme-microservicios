package com.rggt.pymes.salesservice.domain.detalle.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ItemVentaDTO(
        @NotNull(message = "Debes indicar el producto")
        Long productoId,

        @NotNull @Min(1)
        Integer cantidad,

        @NotNull @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal precioUnitario
) {
}