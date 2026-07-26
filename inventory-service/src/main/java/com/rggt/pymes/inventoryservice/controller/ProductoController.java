package com.rggt.pymes.inventoryservice.controller;

import com.rggt.pymes.inventoryservice.domain.categoria.repository.CategoriaRepository;
import com.rggt.pymes.inventoryservice.domain.producto.Producto;
import com.rggt.pymes.inventoryservice.domain.producto.dto.DetallesProductoDTO;
import com.rggt.pymes.inventoryservice.domain.producto.dto.ModificarProductoDTO;
import com.rggt.pymes.inventoryservice.domain.producto.dto.RegistrarProductoDTO;
import com.rggt.pymes.inventoryservice.domain.producto.repository.ProductoRepository;
import com.rggt.pymes.inventoryservice.domain.producto.validation.create.ValidarCrearProducto;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    @Autowired
    private ProductoRepository productoRepository;
    @Autowired
    private CategoriaRepository categoriaRepository;
    @Autowired
    private List<ValidarCrearProducto> crearValidador;

    @GetMapping
    public ResponseEntity<List<DetallesProductoDTO>> listar() {
        var productos = productoRepository.findAllConCategoria()
                .stream()
                .map(DetallesProductoDTO::new)
                .toList();
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DetallesProductoDTO> obtener(@PathVariable Long id) {
        return productoRepository.findByIdConCategoria(id)
                .map(p -> ResponseEntity.ok(new DetallesProductoDTO(p)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'BODEGUERO')")
    public ResponseEntity<DetallesProductoDTO> crear(
            @RequestBody @Valid RegistrarProductoDTO datos,
            UriComponentsBuilder uriComponentsBuilder) {

        crearValidador.forEach(v -> v.validarCrearProducto(datos));

        if (productoRepository.existsBySku(datos.sku())) {
            throw new ValidationException("Ya existe un producto con ese SKU");
        }

        var categoria = categoriaRepository.findById(datos.categoriaId())
                .orElseThrow(() -> new ValidationException("La categoría indicada no existe"));

        var producto = new Producto(datos, categoria);
        productoRepository.save(producto);

        var uri = uriComponentsBuilder.path("/api/productos/{id}")
                .buildAndExpand(producto.getId())
                .toUri();
        return ResponseEntity.created(uri).body(new DetallesProductoDTO(producto));
    }

    @PutMapping("/{id}")
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'BODEGUERO')")
    public ResponseEntity<DetallesProductoDTO> actualizar(
            @PathVariable Long id,
            @RequestBody @Valid ModificarProductoDTO datos) {

        var producto = productoRepository.findById(id).orElse(null);
        if (producto == null) {
            return ResponseEntity.notFound().build();
        }

        if (datos.categoriaId() != null) {
            var categoria = categoriaRepository.findById(datos.categoriaId())
                    .orElseThrow(() -> new ValidationException("La categoría indicada no existe"));
            producto.setCategoria(categoria);
        }

        producto.actualizarDatos(datos);

        return ResponseEntity.ok(new DetallesProductoDTO(producto));
    }

    @DeleteMapping("/{id}")
    @Transactional
    @PreAuthorize("hasRole('ADMIN')") // dar de baja un producto es más sensible: solo ADMIN
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        var producto = productoRepository.findById(id).orElse(null);
        if (producto == null) {
            return ResponseEntity.notFound().build();
        }
        // Soft delete: nunca se borra físicamente un producto (rompería el
        // historial de movimientos de stock que ya existe sobre él)
        producto.setActivo(false);
        return ResponseEntity.noContent().build();
    }
}