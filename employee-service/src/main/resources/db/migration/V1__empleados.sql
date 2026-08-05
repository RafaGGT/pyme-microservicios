CREATE TABLE empleados (
                           id BIGSERIAL PRIMARY KEY,
                           username VARCHAR(50) NOT NULL,
                           nombre VARCHAR(100) NOT NULL,
                           apellido VARCHAR(100) NOT NULL,
                           cargo VARCHAR(100) NOT NULL,
                           departamento VARCHAR(100) NOT NULL,
                           fecha_contratacion DATE NOT NULL,
                           sueldo NUMERIC(12, 2) NOT NULL,
                           activo BOOLEAN NOT NULL DEFAULT TRUE,
                           CONSTRAINT uk_empleados_username UNIQUE (username)
);

CREATE TABLE registros_asistencia (
                                      id BIGSERIAL PRIMARY KEY,
                                      empleado_id BIGINT NOT NULL,
                                      fecha DATE NOT NULL,
                                      hora_entrada TIME NOT NULL,
                                      hora_salida TIME,
                                      CONSTRAINT fk_asistencia_empleado FOREIGN KEY (empleado_id) REFERENCES empleados(id)
);