CREATE TABLE clientes (
                          id BIGSERIAL PRIMARY KEY,
                          tipo_cliente VARCHAR(20) NOT NULL,
                          nombre VARCHAR(100),
                          apellido VARCHAR(100),
                          razon_social VARCHAR(150),
                          documento_identidad VARCHAR(20) NOT NULL,
                          email VARCHAR(150) NOT NULL,
                          telefono VARCHAR(20) NOT NULL,
                          direccion VARCHAR(255),
                          notas VARCHAR(500),
                          activo BOOLEAN NOT NULL DEFAULT TRUE,
                          fecha_registro TIMESTAMP NOT NULL,
                          CONSTRAINT uk_clientes_documento UNIQUE (documento_identidad),
                          CONSTRAINT uk_clientes_email UNIQUE (email)
);