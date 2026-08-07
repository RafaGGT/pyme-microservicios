package com.rggt.pymes.billingservice.domain.factura;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "facturas")
@Getter
@Setter
@NoArgsConstructor
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Referencia a la venta en sales-service -- NO es FK real (bases de
    // datos distintas), pero sí es UNIQUE: una venta se factura una sola vez.
    @Column(nullable = false, unique = true)
    private Long ventaId;

    @Column(nullable = false, unique = true)
    private String numeroFactura;

    private String clienteDocumento;

    @Column(nullable = false)
    private BigDecimal subtotal;

    @Column(nullable = false)
    private BigDecimal iva;

    @Column(nullable = false)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoFactura estado;

    // URL del PDF en el bucket -- null hasta que se sube exitosamente
    private String urlPdf;

    @Column(nullable = false)
    private String usuario;

    @Column(nullable = false)
    private LocalDateTime fechaEmision = LocalDateTime.now();
}