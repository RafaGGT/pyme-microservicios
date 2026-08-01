package com.rggt.pymes.salesservice.domain.venta.repository;

import com.rggt.pymes.salesservice.domain.venta.EstadoVenta;
import com.rggt.pymes.salesservice.domain.venta.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    List<Venta> findByUsuarioOrderByFechaDesc(String usuario);

    List<Venta> findByEstadoOrderByFechaDesc(EstadoVenta estado);

    // detalles es LAZY -- para traer una venta lista para mostrar (con
    // sus líneas) sin caer en N+1, se pide con JOIN FETCH explícito.
    @Query("SELECT v FROM Venta v JOIN FETCH v.detalles WHERE v.id = :id")
    Optional<Venta> findByIdConDetalles(@Param("id") Long id);
}