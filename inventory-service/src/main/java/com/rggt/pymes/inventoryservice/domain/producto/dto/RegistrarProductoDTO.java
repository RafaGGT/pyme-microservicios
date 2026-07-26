package com.rggt.pymes.inventoryservice.domain.producto.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record RegistrarProductoDTO(
        @NotBlank @Size(max = 150)
        String nombre,

        @Size(max = 500)
        String descripcion,

        @NotBlank @Size(max = 50)
        String sku,

        @NotNull @DecimalMin(value = "0.0", inclusive = true)
        BigDecimal precioCosto,

        @NotNull @DecimalMin(value = "0.0", inclusive = true)
        BigDecimal precioVenta,

        @NotNull @Min(0)
        Integer stockMinimo,

        @Size(max = 150)
        String proveedor,

        @NotNull(message = "Debes indicar la categoría del producto")
        Long categoriaId
) {
}