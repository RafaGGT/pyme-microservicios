CREATE TABLE facturas (
                          id BIGSERIAL PRIMARY KEY,
                          venta_id BIGINT NOT NULL,
                          numero_factura VARCHAR(20) NOT NULL,
                          cliente_documento VARCHAR(20),
                          subtotal NUMERIC(12, 2) NOT NULL,
                          iva NUMERIC(12, 2) NOT NULL,
                          total NUMERIC(12, 2) NOT NULL,
                          estado VARCHAR(20) NOT NULL,
                          url_pdf VARCHAR(500),
                          usuario VARCHAR(50) NOT NULL,
                          fecha_emision TIMESTAMP NOT NULL,
                          CONSTRAINT uk_facturas_venta UNIQUE (venta_id),
                          CONSTRAINT uk_facturas_numero UNIQUE (numero_factura)
);