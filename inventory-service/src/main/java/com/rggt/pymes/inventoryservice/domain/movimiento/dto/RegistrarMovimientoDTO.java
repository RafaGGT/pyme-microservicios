package com.rggt.pymes.inventoryservice.domain.movimiento.dto;

import com.rggt.pymes.inventoryservice.domain.movimiento.TipoMovimiento;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RegistrarMovimientoDTO(
        @NotNull
        Long productoId,

        @NotNull
        TipoMovimiento tipo,

        @NotNull @Min(1)
        Integer cantidad
) {
}