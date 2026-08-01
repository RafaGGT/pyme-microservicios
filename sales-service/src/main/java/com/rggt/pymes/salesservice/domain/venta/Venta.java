package com.rggt.pymes.salesservice.domain.venta;

import com.rggt.pymes.salesservice.domain.detalle.DetalleVenta;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ventas")
@Getter
@Setter
@NoArgsConstructor
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    // Se recalcula cada vez que se agrega/quita un detalle -- nunca la
    // manda el cliente directamente, para que no pueda desincronizarse
    // de la suma real de los detalles.
    @Column(nullable = false)
    private BigDecimal total = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoVenta estado = EstadoVenta.PENDIENTE;

    // Username sacado del JWT (tokenService.getSubject(...)), NO una
    // foreign key hacia la tabla usuarios de auth-service -- son bases
    // de datos distintas, no se puede hacer JOIN entre microservicios.
    @Column(nullable = false)
    private String usuario;

    // Dueña de la relación: una venta controla el ciclo de vida completo
    // de sus detalles (si se borra la venta, se borran sus detalles).
    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleVenta> detalles = new ArrayList<>();

    public Venta(String usuario) {
        this.usuario = usuario;
        this.estado = EstadoVenta.PENDIENTE;
        this.total = BigDecimal.ZERO;
    }

    // Mantiene ambos lados de la relación sincronizados y recalcula el
    // total -- así el total nunca queda desfasado de la suma real.
    public void agregarDetalle(DetalleVenta detalle) {
        detalles.add(detalle);
        detalle.setVenta(this);
        recalcularTotal();
    }

    public void quitarDetalle(DetalleVenta detalle) {
        detalles.remove(detalle);
        detalle.setVenta(null);
        recalcularTotal();
    }

    private void recalcularTotal() {
        this.total = detalles.stream()
                .map(DetalleVenta::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}