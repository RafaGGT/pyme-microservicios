package com.rggt.pymes.billingservice.infra.client.dto;

import java.math.BigDecimal;

public record DetalleVentaDTO(
        Long productoId,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal
) {
}