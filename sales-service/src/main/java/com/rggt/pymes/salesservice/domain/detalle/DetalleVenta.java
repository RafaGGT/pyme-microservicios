package com.rggt.pymes.salesservice.domain.detalle;

import com.rggt.pymes.salesservice.domain.venta.Venta;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "detalles_venta")
@Getter
@Setter
@NoArgsConstructor
public class DetalleVenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venta_id", nullable = false)
    private Venta venta;

    // Solo el id, NO una entidad Producto -- inventory-service tiene su
    // propia base de datos, no se puede hacer JOIN entre microservicios.
    // Si se necesita nombre/precio actual del producto, hay que pedirlo
    // por HTTP a inventory-service, no traerlo con una FK.
    @Column(nullable = false)
    private Long productoId;

    @Column(nullable = false)
    private int cantidad;

    // Precio "congelado" al momento de la venta -- si el precio del
    // producto cambia después en inventory-service, esta venta no
    // debe verse afectada retroactivamente.
    @Column(nullable = false)
    private BigDecimal precioUnitario;

    @Column(nullable = false)
    private BigDecimal subtotal;

    public DetalleVenta(Long productoId, int cantidad, BigDecimal precioUnitario) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.subtotal = precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
}