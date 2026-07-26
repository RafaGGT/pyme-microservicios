CREATE TABLE categorias (
                            id BIGSERIAL PRIMARY KEY,
                            nombre VARCHAR(100) NOT NULL,
                            descripcion VARCHAR(255),
                            CONSTRAINT uk_categorias_nombre UNIQUE (nombre)
);

CREATE TABLE productos (
                           id BIGSERIAL PRIMARY KEY,
                           nombre VARCHAR(150) NOT NULL,
                           descripcion VARCHAR(500),
                           sku VARCHAR(50) NOT NULL,
                           precio_costo NUMERIC(12, 2) NOT NULL,
                           precio_venta NUMERIC(12, 2) NOT NULL,
                           stock_actual INTEGER NOT NULL DEFAULT 0,
                           stock_minimo INTEGER NOT NULL DEFAULT 0,
                           proveedor VARCHAR(150),
                           activo BOOLEAN NOT NULL DEFAULT TRUE,
                           categoria_id BIGINT NOT NULL,
                           CONSTRAINT uk_productos_sku UNIQUE (sku),
                           CONSTRAINT fk_productos_categoria FOREIGN KEY (categoria_id) REFERENCES categorias(id)
);

CREATE TABLE movimientos_stock (
                                   id BIGSERIAL PRIMARY KEY,
                                   producto_id BIGINT NOT NULL,
                                   tipo VARCHAR(20) NOT NULL,
                                   cantidad INTEGER NOT NULL,
                                   usuario VARCHAR(50) NOT NULL,
                                   fecha TIMESTAMP NOT NULL,
                                   CONSTRAINT fk_movimientos_producto FOREIGN KEY (producto_id) REFERENCES productos(id)
);