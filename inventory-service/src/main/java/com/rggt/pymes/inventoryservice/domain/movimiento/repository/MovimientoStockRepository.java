package com.rggt.pymes.inventoryservice.domain.movimiento.repository;

import com.rggt.pymes.inventoryservice.domain.movimiento.MovimientoStock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimientoStockRepository extends JpaRepository<MovimientoStock, Long> {
    // Historial de movimientos de un producto específico, más reciente primero
    List<MovimientoStock> findByProductoIdOrderByFechaDesc(Long productoId);
}