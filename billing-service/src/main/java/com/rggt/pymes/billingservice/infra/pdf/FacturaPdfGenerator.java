package com.rggt.pymes.billingservice.infra.pdf;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import com.rggt.pymes.billingservice.domain.factura.Factura;
import com.rggt.pymes.billingservice.infra.client.dto.VentaDTO;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Component
public class FacturaPdfGenerator {

    public byte[] generar(Factura factura, VentaDTO venta) throws IOException {
        var salida = new ByteArrayOutputStream();

        try (var writer = new PdfWriter(salida);
             var pdf = new PdfDocument(writer);
             var documento = new Document(pdf)) {

            documento.add(new Paragraph("Factura " + factura.getNumeroFactura())
                    .setBold().setFontSize(18));
            documento.add(new Paragraph("Fecha emisión: " + factura.getFechaEmision()));
            documento.add(new Paragraph("Emitida por: " + factura.getUsuario()));
            documento.add(new Paragraph(" "));

            var tabla = new Table(UnitValue.createPercentArray(new float[]{4, 1, 2, 2}))
                    .useAllAvailableWidth();
            tabla.addHeaderCell("Producto ID");
            tabla.addHeaderCell("Cantidad");
            tabla.addHeaderCell("Precio unitario");
            tabla.addHeaderCell("Subtotal");

            for (var item : venta.items()) {
                tabla.addCell(String.valueOf(item.productoId()));
                tabla.addCell(String.valueOf(item.cantidad()));
                tabla.addCell("$" + item.precioUnitario());
                tabla.addCell("$" + item.subtotal());
            }
            documento.add(tabla);

            documento.add(new Paragraph(" "));
            documento.add(new Paragraph("Subtotal: $" + factura.getSubtotal()));
            documento.add(new Paragraph("IVA (19%): $" + factura.getIva()));
            documento.add(new Paragraph("Total: $" + factura.getTotal()).setBold().setFontSize(14));
        }

        return salida.toByteArray();
    }
}