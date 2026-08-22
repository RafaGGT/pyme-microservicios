package com.rggt.pymes.salesservice.domain.detalle.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemVentaDTO(
        @NotNull(message = "Debes indicar el producto")
        Long productoId,

        @NotNull @Min(1)
        Integer cantidad
) {
}