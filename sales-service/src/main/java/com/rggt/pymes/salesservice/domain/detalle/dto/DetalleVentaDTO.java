package com.rggt.pymes.salesservice.domain.detalle.dto;

import com.rggt.pymes.salesservice.domain.detalle.DetalleVenta;

import java.math.BigDecimal;

public record DetalleVentaDTO(
        Long id,
        Long productoId,
        int cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal
) {
    public DetalleVentaDTO(DetalleVenta detalle) {
        this(
                detalle.getId(),
                detalle.getProductoId(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.getSubtotal()
        );
    }
}