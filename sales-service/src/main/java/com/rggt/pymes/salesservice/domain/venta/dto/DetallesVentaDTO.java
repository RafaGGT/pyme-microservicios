package com.rggt.pymes.salesservice.domain.venta.dto;

import com.rggt.pymes.salesservice.domain.detalle.dto.DetalleVentaDTO;
import com.rggt.pymes.salesservice.domain.venta.EstadoVenta;
import com.rggt.pymes.salesservice.domain.venta.Venta;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record DetallesVentaDTO(
        Long id,
        LocalDateTime fecha,
        BigDecimal total,
        EstadoVenta estado,
        String usuario,
        List<DetalleVentaDTO> items
) {
    public DetallesVentaDTO(Venta venta) {
        this(
                venta.getId(),
                venta.getFecha(),
                venta.getTotal(),
                venta.getEstado(),
                venta.getUsuario(),
                venta.getDetalles().stream().map(DetalleVentaDTO::new).toList()
        );
    }
}