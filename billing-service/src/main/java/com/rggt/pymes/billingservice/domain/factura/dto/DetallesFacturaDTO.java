package com.rggt.pymes.billingservice.domain.factura.dto;

import com.rggt.pymes.billingservice.domain.factura.Factura;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DetallesFacturaDTO(
        Long id,
        Long ventaId,
        String numeroFactura,
        BigDecimal subtotal,
        BigDecimal iva,
        BigDecimal total,
        String estado,
        String urlPdf,
        String usuario,
        LocalDateTime fechaEmision
) {
    public DetallesFacturaDTO(Factura factura) {
        this(
                factura.getId(),
                factura.getVentaId(),
                factura.getNumeroFactura(),
                factura.getSubtotal(),
                factura.getIva(),
                factura.getTotal(),
                factura.getEstado().name(),
                factura.getUrlPdf(),
                factura.getUsuario(),
                factura.getFechaEmision()
        );
    }
}