package com.rggt.pymes.salesservice.infra.client.dto;

import java.math.BigDecimal;

public record ProductoInventarioDTO(
        Long id,
        String nombre,
        String descripcion,
        String sku,
        BigDecimal precioCosto,
        BigDecimal precioVenta,
        int stockActual,
        int stockMinimo,
        String proveedor,
        boolean activo,
        Long categoriaId,
        String categoriaNombre
) {
}