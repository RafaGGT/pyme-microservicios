package com.rggt.pymes.inventoryservice.domain.movimiento.dto;

import com.rggt.pymes.inventoryservice.domain.movimiento.MovimientoStock;

import java.time.LocalDateTime;

public record DetallesMovimientoDTO(
        Long id,
        Long productoId,
        String tipo,
        int cantidad,
        String usuario,
        LocalDateTime fecha
) {
    public DetallesMovimientoDTO(MovimientoStock movimiento) {
        this(
                movimiento.getId(),
                movimiento.getProducto().getId(),
                movimiento.getTipo().name(),
                movimiento.getCantidad(),
                movimiento.getUsuario(),
                movimiento.getFecha()
        );
    }
}