package com.rggt.pymes.salesservice.controller;

import com.rggt.pymes.salesservice.domain.detalle.DetalleVenta;
import com.rggt.pymes.salesservice.domain.venta.EstadoVenta;
import com.rggt.pymes.salesservice.domain.venta.Venta;
import com.rggt.pymes.salesservice.domain.venta.dto.CambiarEstadoVentaDTO;
import com.rggt.pymes.salesservice.domain.venta.dto.DetallesVentaDTO;
import com.rggt.pymes.salesservice.domain.venta.dto.RegistrarVentaDTO;
import com.rggt.pymes.salesservice.domain.venta.repository.VentaRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import com.rggt.pymes.salesservice.infra.client.InventoryClient;
import java.util.List;

@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private InventoryClient inventoryClient;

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
            HttpServletRequest request,
            UriComponentsBuilder uriComponentsBuilder) {

        var token = extraerToken(request);
        var venta = new Venta(authentication.getName());

        // 1. Verificar cada producto contra inventory-service ANTES de descontar nada
        var itemsVerificados = datos.items().stream()
                .map(item -> {
                    var producto = inventoryClient.obtenerProducto(item.productoId(), token);
                    if (!producto.activo()) {
                        throw new ValidationException("El producto '" + producto.nombre() + "' no está disponible");
                    }
                    if (item.cantidad() > producto.stockActual()) {
                        throw new ValidationException("Stock insuficiente para '" + producto.nombre() + "'");
                    }
                    // El precio SIEMPRE sale de inventory-service, nunca del request
                    return new DetalleVenta(item.productoId(), item.cantidad(), producto.precioVenta());
                })
                .toList();

        // 2. Descontar stock real en inventory-service, uno por uno.
        // Si alguno falla, compensamos (revertimos) los que ya se descontaron.
        var itemsDescontados = new java.util.ArrayList<DetalleVenta>();
        try {
            for (var detalle : itemsVerificados) {
                inventoryClient.registrarSalida(detalle.getProductoId(), detalle.getCantidad(), token);
                itemsDescontados.add(detalle);
            }
        } catch (ValidationException e) {
            // Compensación: revertir lo que ya se alcanzó a descontar
            itemsDescontados.forEach(d -> inventoryClient.registrarEntrada(d.getProductoId(), d.getCantidad(), token));
            throw e;
        }

        // 3. Solo si TODO el stock se descontó bien, se guarda la venta localmente
        itemsVerificados.forEach(venta::agregarDetalle);
        ventaRepository.save(venta);

        var uri = uriComponentsBuilder.path("/api/ventas/{id}")
                .buildAndExpand(venta.getId())
                .toUri();
        return ResponseEntity.created(uri).body(new DetallesVentaDTO(venta));
    }

    private String extraerToken(HttpServletRequest request) {
        var header = request.getHeader("Authorization");
        return header.substring(7); // quita "Bearer "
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