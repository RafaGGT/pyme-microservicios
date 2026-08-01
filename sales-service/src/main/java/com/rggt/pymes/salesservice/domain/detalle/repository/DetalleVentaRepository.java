package com.rggt.pymes.salesservice.domain.detalle.repository;

import com.rggt.pymes.salesservice.domain.detalle.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {

    List<DetalleVenta> findByVentaId(Long ventaId);

    // Útil para reportes tipo "cuánto se vendió de este producto" sin
    // tener que llamar a inventory-service para saber qué se movió acá.
    List<DetalleVenta> findByProductoId(Long productoId);
}