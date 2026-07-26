package com.rggt.pymes.inventoryservice.domain.movimiento;

import com.rggt.pymes.inventoryservice.domain.producto.Producto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "movimientos_stock")
@Getter
@Setter
@NoArgsConstructor
public class MovimientoStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Unidireccional, mismo criterio que Producto -> Categoria:
    // un movimiento necesita saber de qué producto es, pero Producto
    // no necesita cargar su historial completo de movimientos solo
    // por existir.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoMovimiento tipo;

    @Column(nullable = false)
    private int cantidad;

    // Username sacado del JWT (tokenService.getSubject(...)), NO una
    // foreign key hacia la tabla usuarios de auth-service -- son bases
    // de datos distintas, no se puede hacer JOIN entre microservicios.
    @Column(nullable = false)
    private String usuario;

    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();
}