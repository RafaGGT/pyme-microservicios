package com.rggt.pymes.salesservice.domain.venta.dto;

import com.rggt.pymes.salesservice.domain.venta.EstadoVenta;
import jakarta.validation.constraints.NotNull;

public record CambiarEstadoVentaDTO(
        @NotNull(message = "Debes indicar el nuevo estado")
        EstadoVenta estado
) {
}