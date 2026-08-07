package com.rggt.pymes.billingservice.infra.client.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VentaDTO(
        Long id,
        String usuario,
        LocalDateTime fecha,
        String estado,
        BigDecimal total,
        List<DetalleVentaDTO> items
) {
}