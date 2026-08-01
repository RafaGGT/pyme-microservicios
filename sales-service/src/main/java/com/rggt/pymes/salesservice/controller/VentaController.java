package com.rggt.pymes.salesservice.controller;

import com.rggt.pymes.salesservice.domain.detalle.DetalleVenta;
import com.rggt.pymes.salesservice.domain.venta.EstadoVenta;
import com.rggt.pymes.salesservice.domain.venta.Venta;
import com.rggt.pymes.salesservice.domain.venta.dto.CambiarEstadoVentaDTO;
import com.rggt.pymes.salesservice.domain.venta.dto.DetallesVentaDTO;
import com.rggt.pymes.salesservice.domain.venta.dto.RegistrarVentaDTO;
import com.rggt.pymes.salesservice.domain.venta.repository.VentaRepository;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    @Autowired
    private VentaRepository ventaRepository;

    @GetMapping
    public ResponseEntity<List<DetallesVentaDTO>> listar() {
        var ventas = ventaRepository.findAll()
                .stream()
                .map(DetallesVentaDTO::new)
                .toList();
        return ResponseEntity.ok(ventas);
    }

    @GetMapping("/mis-ventas")
    public ResponseEntity<List<DetallesVentaDTO>> misVentas(Authentication authentication) {
        var ventas = ventaRepository.findByUsuarioOrderByFechaDesc(authentication.getName())
                .stream()
                .map(DetallesVentaDTO::new)
                .toList();
        return ResponseEntity.ok(ventas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DetallesVentaDTO> obtener(@PathVariable Long id) {
        return ventaRepository.findByIdConDetalles(id)
                .map(v -> ResponseEntity.ok(new DetallesVentaDTO(v)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public ResponseEntity<DetallesVentaDTO> crear(
            @RequestBody @Valid RegistrarVentaDTO datos,
            Authentication authentication,
            UriComponentsBuilder uriComponentsBuilder) {

        var venta = new Venta(authentication.getName());

        datos.items().forEach(item -> {
            var detalle = new DetalleVenta(item.productoId(), item.cantidad(), item.precioUnitario());
            venta.agregarDetalle(detalle);
        });

        ventaRepository.save(venta);

        var uri = uriComponentsBuilder.path("/api/ventas/{id}")
                .buildAndExpand(venta.getId())
                .toUri();
        return ResponseEntity.created(uri).body(new DetallesVentaDTO(venta));
    }

    @PatchMapping("/{id}/estado")
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public ResponseEntity<DetallesVentaDTO> cambiarEstado(
            @PathVariable Long id,
            @RequestBody @Valid CambiarEstadoVentaDTO datos) {

        var venta = ventaRepository.findById(id).orElse(null);
        if (venta == null) {
            return ResponseEntity.notFound().build();
        }

        if (venta.getEstado() == EstadoVenta.ANULADA) {
            throw new ValidationException("No se puede modificar una venta anulada");
        }

        venta.setEstado(datos.estado());

        return ResponseEntity.ok(new DetallesVentaDTO(venta));
    }
}