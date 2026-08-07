package com.rggt.pymes.billingservice.domain.factura.dto;

import jakarta.validation.constraints.NotNull;

public record GenerarFacturaDTO(
        @NotNull
        Long ventaId
) {
}