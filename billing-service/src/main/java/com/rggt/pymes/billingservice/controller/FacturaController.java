package com.rggt.pymes.billingservice.controller;

import com.rggt.pymes.billingservice.domain.factura.EstadoFactura;
import com.rggt.pymes.billingservice.domain.factura.Factura;
import com.rggt.pymes.billingservice.domain.factura.dto.DetallesFacturaDTO;
import com.rggt.pymes.billingservice.domain.factura.dto.GenerarFacturaDTO;
import com.rggt.pymes.billingservice.domain.factura.repository.FacturaRepository;
import com.rggt.pymes.billingservice.infra.client.SalesClient;
import com.rggt.pymes.billingservice.infra.pdf.FacturaPdfGenerator;
import com.rggt.pymes.billingservice.infra.storage.BucketStorageService;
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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@RestController
@RequestMapping("/api/facturas")
public class FacturaController {

    private static final BigDecimal TASA_IVA = new BigDecimal("0.19");

    @Autowired
    private FacturaRepository facturaRepository;
    @Autowired
    private SalesClient salesClient;
    @Autowired
    private FacturaPdfGenerator pdfGenerator;
    @Autowired
    private BucketStorageService bucketStorageService;

    @GetMapping("/{id}")
    public ResponseEntity<DetallesFacturaDTO> obtener(@PathVariable Long id) {
        return facturaRepository.findById(id)
                .map(f -> ResponseEntity.ok(new DetallesFacturaDTO(f)))
                .orElse(ResponseEntity.notFound().build());
    }

    // Permite al frontend saber si una venta ya tiene factura asociada
    // (por ejemplo, para mostrar "Ver factura" en vez de "Generar factura"
    // al volver a cargar el detalle de una venta).
    @GetMapping("/venta/{ventaId}")
    public ResponseEntity<DetallesFacturaDTO> obtenerPorVenta(@PathVariable Long ventaId) {
        return facturaRepository.findByVentaId(ventaId)
                .map(f -> ResponseEntity.ok(new DetallesFacturaDTO(f)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public ResponseEntity<DetallesFacturaDTO> generar(
            @RequestBody @Valid GenerarFacturaDTO datos,
            Authentication authentication,
            HttpServletRequest request,
            UriComponentsBuilder uriComponentsBuilder) {

        if (facturaRepository.existsByVentaId(datos.ventaId())) {
            throw new ValidationException("Esta venta ya tiene una factura generada");
        }

        var token = extraerToken(request);

        // 1. Trae la venta real desde sales-service -- nunca se confía
        // en totales que mande el cliente directamente.
        var venta = salesClient.obtenerVenta(datos.ventaId(), token);

        if (!"COMPLETADA".equals(venta.estado())) {
            throw new ValidationException("Solo se pueden facturar ventas COMPLETADA");
        }

        // 2. Calcula IVA a partir del total real de la venta
        var subtotal = venta.total();
        var iva = subtotal.multiply(TASA_IVA).setScale(0, RoundingMode.HALF_UP);
        var total = subtotal.add(iva);

        var factura = new Factura();
        factura.setVentaId(venta.id());
        factura.setNumeroFactura("F-" + System.currentTimeMillis());
        factura.setSubtotal(subtotal);
        factura.setIva(iva);
        factura.setTotal(total);
        factura.setEstado(EstadoFactura.EMITIDA);
        factura.setUsuario(authentication.getName());

        // 3. Genera el PDF y lo sube al bucket ANTES de guardar la factura --
        // si algo falla acá, la factura nunca queda registrada a medias.
        byte[] pdfBytes;
        try {
            pdfBytes = pdfGenerator.generar(factura, venta);
        } catch (java.io.IOException e) {
            throw new RuntimeException("Error al generar el PDF de la factura", e);
        }
        var key = "facturas/" + factura.getNumeroFactura() + "-" + UUID.randomUUID() + ".pdf";
        bucketStorageService.subirPdf(key, pdfBytes);
        factura.setUrlPdf(key);

        facturaRepository.save(factura);

        var uri = uriComponentsBuilder.path("/api/facturas/{id}")
                .buildAndExpand(factura.getId())
                .toUri();
        return ResponseEntity.created(uri).body(new DetallesFacturaDTO(factura));
    }

    private String extraerToken(HttpServletRequest request) {
        var header = request.getHeader("Authorization");
        return header.substring(7);
    }
}