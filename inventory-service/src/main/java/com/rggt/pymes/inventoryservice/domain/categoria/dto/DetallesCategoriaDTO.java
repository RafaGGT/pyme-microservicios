package com.rggt.pymes.inventoryservice.domain.categoria.dto;

import com.rggt.pymes.inventoryservice.domain.categoria.Categoria;

public record DetallesCategoriaDTO(
        Long id,
        String nombre,
        String descripcion
) {
    public DetallesCategoriaDTO(Categoria categoria) {
        this(categoria.getId(), categoria.getNombre(), categoria.getDescripcion());
    }
}