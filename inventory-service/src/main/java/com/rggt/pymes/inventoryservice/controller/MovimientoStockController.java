package com.rggt.pymes.inventoryservice.controller;

import com.rggt.pymes.inventoryservice.domain.movimiento.MovimientoStock;
import com.rggt.pymes.inventoryservice.domain.movimiento.TipoMovimiento;
import com.rggt.pymes.inventoryservice.domain.movimiento.dto.RegistrarMovimientoDTO;
import com.rggt.pymes.inventoryservice.domain.movimiento.repository.MovimientoStockRepository;
import com.rggt.pymes.inventoryservice.domain.producto.Producto;
import com.rggt.pymes.inventoryservice.domain.producto.repository.ProductoRepository;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movimientos-stock")
public class MovimientoStockController {

    @Autowired
    private MovimientoStockRepository movimientoStockRepository;
    @Autowired
    private ProductoRepository productoRepository;

    @GetMapping("/producto/{productoId}")
    public ResponseEntity<List<MovimientoStock>> historialDeProducto(@PathVariable Long productoId) {
        return ResponseEntity.ok(
                movimientoStockRepository.findByProductoIdOrderByFechaDesc(productoId)
        );
    }

    @PostMapping
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'BODEGUERO', 'VENDEDOR')")
    public ResponseEntity<MovimientoStock> registrar(
            @RequestBody @Valid RegistrarMovimientoDTO datos,
            Authentication authentication) { // Spring inyecta acá lo que dejó SecurityFilter en el SecurityContext

        var producto = productoRepository.findById(datos.productoId())
                .orElseThrow(() -> new ValidationException("El producto indicado no existe"));

        // Una SALIDA nunca puede dejar el stock en negativo
        if (datos.tipo() == TipoMovimiento.SALIDA && datos.cantidad() > producto.getStockActual()) {
            throw new ValidationException("Stock insuficiente para esta salida");
        }

        var movimiento = new MovimientoStock();
        movimiento.setProducto(producto);
        movimiento.setTipo(datos.tipo());
        movimiento.setCantidad(datos.cantidad());
        // El username sale del JWT ya validado, NUNCA del body del request
        movimiento.setUsuario(authentication.getName());

        movimientoStockRepository.save(movimiento);

        // Actualiza el stock cacheado del producto según el tipo de movimiento
        if (datos.tipo() == TipoMovimiento.ENTRADA) {
            producto.setStockActual(producto.getStockActual() + datos.cantidad());
        } else {
            producto.setStockActual(producto.getStockActual() - datos.cantidad());
        }

        return ResponseEntity.ok(movimiento);
    }
}