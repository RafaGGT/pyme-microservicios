package com.rggt.pymes.inventoryservice.controller;

import com.rggt.pymes.inventoryservice.domain.categoria.Categoria;
import com.rggt.pymes.inventoryservice.domain.categoria.dto.CategoriaDTO;
import com.rggt.pymes.inventoryservice.domain.categoria.dto.DetallesCategoriaDTO;
import com.rggt.pymes.inventoryservice.domain.categoria.repository.CategoriaRepository;
import com.rggt.pymes.inventoryservice.domain.producto.repository.ProductoRepository;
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
@RequestMapping("/api/categorias")
public class CategoriaController {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRepository productoRepository;
    // Encargado de construir URIs para el Location header de los responses 201 Created
    @GetMapping
    public ResponseEntity<List<DetallesCategoriaDTO>> listar() {
        // Obtiene todas las categorías desde la base de datos
        var categorias = categoriaRepository.findAll()
                // Convierte la lista en un Stream para procesarla
                .stream()
                // Transforma cada entidad Categoria en un DetallesCategoriaDTO
                .map(DetallesCategoriaDTO::new)
                // Convierte el Stream nuevamente en una lista
                .toList();

        // Devuelve un 200 OK con la lista de categorías
        return ResponseEntity.ok(categorias);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DetallesCategoriaDTO> obtener(@PathVariable Long id) {
        // Busca una categoría por su ID
        return categoriaRepository.findById(id)
                // Si existe, la convierte a DTO y devuelve 200 OK
                .map(c -> ResponseEntity.ok(new DetallesCategoriaDTO(c)))
                // Si no existe, devuelve 404 Not Found
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'BODEGUERO')")
    public ResponseEntity<DetallesCategoriaDTO> crear(
            @RequestBody @Valid CategoriaDTO datos,
            UriComponentsBuilder uriComponentsBuilder) {

        // Verifica si ya existe una categoría con el mismo nombre
        if (categoriaRepository.existsByNombre(datos.nombre())) {
            throw new ValidationException("Ya existe una categoría con ese nombre");
        }

        // Crea una nueva entidad Categoria
        var categoria = new Categoria();

        // Asigna el nombre recibido en el DTO
        categoria.setNombre(datos.nombre());

        // Asigna la descripción recibida en el DTO
        categoria.setDescripcion(datos.descripcion());

        // Guarda la nueva categoría en la base de datos
        categoriaRepository.save(categoria);

        // Construye la URI del nuevo recurso creado
        var uri = uriComponentsBuilder.path("/api/categorias/{id}")
                .buildAndExpand(categoria.getId())
                .toUri();

        // Devuelve 201 Created, la URI y el DTO de la categoría creada
        return ResponseEntity.created(uri).body(new DetallesCategoriaDTO(categoria));
    }

    @PutMapping("/{id}")
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'BODEGUERO')")
    public ResponseEntity<DetallesCategoriaDTO> actualizar(
            @PathVariable Long id,
            @RequestBody @Valid CategoriaDTO datos) {

        // Busca la categoría que se desea actualizar
        var categoria = categoriaRepository.findById(id).orElse(null);

        // Si no existe, devuelve 404 Not Found
        if (categoria == null) {
            return ResponseEntity.notFound().build();
        }

        // Actualiza el nombre de la categoría
        categoria.setNombre(datos.nombre());

        // Actualiza la descripción de la categoría
        categoria.setDescripcion(datos.descripcion());

        // Devuelve 200 OK con la categoría actualizada
        return ResponseEntity.ok(new DetallesCategoriaDTO(categoria));
    }

    @DeleteMapping("/{id}")
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'BODEGUERO')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        // Verifica si la categoría existe antes de eliminarla
        if (!categoriaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        // No permite borrar una categoría que todavía tiene productos asociados,
        // en vez de dejar que la BD tire una excepción de foreign key
        var tieneProductos = !productoRepository.findByCategoriaId(id).isEmpty();
        if (tieneProductos) {
            throw new ValidationException("No se puede eliminar la categoría: tiene productos asociados");
        }

        categoriaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}