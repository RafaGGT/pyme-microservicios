package com.rggt.pymes.billingservice.domain.factura.repository;

import com.rggt.pymes.billingservice.domain.factura.Factura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FacturaRepository extends JpaRepository<Factura, Long> {
    Optional<Factura> findByVentaId(Long ventaId);
    boolean existsByVentaId(Long ventaId);
}