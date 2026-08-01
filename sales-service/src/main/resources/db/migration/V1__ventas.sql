CREATE TABLE ventas (
                        id BIGSERIAL PRIMARY KEY,
                        fecha TIMESTAMP NOT NULL,
                        total NUMERIC(12, 2) NOT NULL DEFAULT 0,
                        estado VARCHAR(20) NOT NULL,
                        usuario VARCHAR(50) NOT NULL
);

CREATE TABLE detalles_venta (
                                id BIGSERIAL PRIMARY KEY,
                                venta_id BIGINT NOT NULL,
                                producto_id BIGINT NOT NULL,
                                cantidad INTEGER NOT NULL,
                                precio_unitario NUMERIC(12, 2) NOT NULL,
                                subtotal NUMERIC(12, 2) NOT NULL,
                                CONSTRAINT fk_detalles_venta FOREIGN KEY (venta_id) REFERENCES ventas(id)
);