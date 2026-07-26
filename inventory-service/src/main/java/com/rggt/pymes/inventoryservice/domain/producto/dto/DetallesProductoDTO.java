package com.rggt.pymes.inventoryservice.domain.producto.dto;

import com.rggt.pymes.inventoryservice.domain.producto.Producto;

import java.math.BigDecimal;

public record DetallesProductoDTO(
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
    public DetallesProductoDTO(Producto producto) {
        this(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getSku(),
                producto.getPrecioCosto(),
                producto.getPrecioVenta(),
                producto.getStockActual(),
                producto.getStockMinimo(),
                producto.getProveedor(),
                producto.isActivo(),
                producto.getCategoria().getId(),
                producto.getCategoria().getNombre()
        );
    }
}