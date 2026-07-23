CREATE TABLE usuarios (
                          id BIGSERIAL PRIMARY KEY,
                          nombre VARCHAR(100) NOT NULL,
                          apellido VARCHAR(100) NOT NULL,
                          email VARCHAR(150) NOT NULL,
                          telefono VARCHAR(20) NOT NULL,
                          direccion VARCHAR(255),
                          username VARCHAR(50) NOT NULL,
                          password VARCHAR(255) NOT NULL,
                          role VARCHAR(20) NOT NULL,
                          habilitado BOOLEAN NOT NULL DEFAULT TRUE,
                          CONSTRAINT uk_usuarios_email UNIQUE (email),
                          CONSTRAINT uk_usuarios_telefono UNIQUE (telefono),
                          CONSTRAINT uk_usuarios_username UNIQUE (username)
);