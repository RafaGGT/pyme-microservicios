package com.rggt.pymes.inventoryservice.domain.producto.validation.create;

import com.rggt.pymes.inventoryservice.domain.producto.dto.RegistrarProductoDTO;
import com.rggt.pymes.inventoryservice.domain.producto.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ProductoDuplicado implements ValidarCrearProducto {
    @Autowired
    private ProductoRepository productoRepository;

    @Override
    public void validarCrearProducto(RegistrarProductoDTO producto) {
        var productoDuplicado = productoRepository.findByNombre(producto.nombre());

        if (productoDuplicado.isPresent()) {
            throw new IllegalArgumentException("Ya existe un producto con ese nombre");
        }
    }
}