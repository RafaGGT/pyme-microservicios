package com.rggt.pymes.inventoryservice.domain.categoria.repository;

import com.rggt.pymes.inventoryservice.domain.categoria.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    boolean existsByNombre(String nombre);
}