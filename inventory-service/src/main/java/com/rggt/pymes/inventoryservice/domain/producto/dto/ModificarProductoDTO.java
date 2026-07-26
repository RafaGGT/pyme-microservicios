package com.rggt.pymes.inventoryservice.domain.producto.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ModificarProductoDTO(
        @Size(max = 150)
        String nombre,

        @Size(max = 500)
        String descripcion,

        @DecimalMin(value = "0.0", inclusive = true)
        BigDecimal precioCosto,

        @DecimalMin(value = "0.0", inclusive = true)
        BigDecimal precioVenta,

        @Min(0)
        Integer stockMinimo,

        @Size(max = 150)
        String proveedor,

        Long categoriaId
) {
}