# PyME Microservicios

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-ready-2496ED?logo=docker&logoColor=white)
![License](https://img.shields.io/badge/license-MIT-lightgrey)

Sistema de gestión para PyMEs construido con arquitectura de microservicios en Spring Boot, como proyecto de práctica y portafolio.

## Servicios

| Servicio | Estado | Puerto |
|---|---|---|
| `auth-service` | ✅ Listo | 8080 |
| `inventory-service` | ✅ Listo | 8081 |
| `sales-service` | ✅ Listo | 8082 |
| `customer-service` | ✅ Listo | 8083 |
| `employee-service` | ✅ Listo | 8084 |
| `billing-service` | ✅ Listo | 8085 |

## Stack

- **Backend**: Java 17, Spring Boot 3.3, Spring Security, Spring Data JPA
- **Base de datos**: PostgreSQL (una por servicio), migraciones con Flyway
- **Autenticación**: JWT (access + refresh token) emitido por `auth-service`, validado localmente por cada microservicio, con claim de rol para autorización sin llamadas entre servicios. Login con Google OAuth2.
- **Comunicación entre servicios**: `sales-service` llama a `inventory-service`, y `billing-service` llama a `sales-service`, ambos vía `WebClient`, reenviando el JWT del usuario original.
- **Almacenamiento de objetos**: MinIO (compatible con la API de S3), para los PDFs de facturas.
- **Infraestructura**: Docker, Docker Compose
- **Tests**: JUnit 5, MockMvc (tests de integración), Mockito

## Cómo levantar el proyecto

Requiere Docker Desktop corriendo.

```bash
git clone https://github.com/RafaGGT/pyme-microservicios.git
cd pyme-microservicios
docker-compose up --build
```

Esto levanta las 6 bases de datos, MinIO, y los 6 microservicios (`auth-service`, `inventory-service`, `sales-service`, `customer-service`, `employee-service`, `billing-service`), todos conectados en la misma red de Docker. Flyway crea el esquema de cada uno automáticamente al arrancar.

- `auth-service` queda disponible en `http://localhost:8080`
- `inventory-service` queda disponible en `http://localhost:8081`
- `sales-service` queda disponible en `http://localhost:8082`
- `customer-service` queda disponible en `http://localhost:8083`
- `employee-service` queda disponible en `http://localhost:8084`
- `billing-service` queda disponible en `http://localhost:8085`
- Consola de MinIO (ver los PDFs subidos): `http://localhost:9001` (usuario/clave: `minioadmin`/`minioadmin`)

## auth-service

### Endpoints

| Método | Ruta | Descripción | Requiere JWT |
|---|---|---|---|
| POST | `/api/usuarios/registro` | Registra un nuevo usuario | No |
| POST | `/api/auth` | Login, devuelve access + refresh token | No |
| POST | `/api/auth/actualizar-token` | Renueva el access token con un refresh token válido (enviado en el body, no como header) | No |
| GET | `/api/usuarios/{username}` | Consulta datos de un usuario | Sí |
| PUT | `/api/usuarios/{username}` | Actualiza datos de un usuario (parcial) | Sí |
| GET | `/login/google` | Redirige al login de Google | No |
| GET | `/login/google/autorizado` | Callback de Google OAuth2 | No |

### Seguridad

- Passwords hasheadas con BCrypt.
- JWT con claims `type` (`access`/`refresh`) y `role`, para que otros microservicios validen autenticación y autorización sin llamar de vuelta a `auth-service`.
- Rate limiting con Bucket4j + Caffeine (5 intentos/15min por IP en login y registro), sin fugas de memoria por buckets huérfanos.
- Usuarios deshabilitados pierden acceso inmediatamente en `auth-service`, incluso con un token todavía no expirado.
- Validación de duplicados (username, email, teléfono) antes de tocar la base de datos.
- El secreto JWT se valida al arrancar (mínimo 32 caracteres) — el servicio no levanta con un secreto débil.
- `AuthorizationDeniedException` manejada explícitamente para devolver 403 en vez de 500 cuando un rol no tiene permiso.

### Variables de entorno

| Variable | Descripción | Default (dev) |
|---|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Conexión a PostgreSQL | ver `docker-compose.yml` |
| `JWT_SECRET` | Secreto para firmar/verificar los JWT (debe coincidir en todos los microservicios, mínimo 32 caracteres) | ⚠️ sin default, obligatorio |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | Credenciales OAuth2 de Google Cloud Console | `pendiente` (login con Google no funcional sin esto) |
| `FRONTEND_URL` | URL del frontend, usada en CORS y en el callback de Google | `http://localhost:5173` |

## inventory-service

Gestiona categorías, productos y movimientos de stock (entradas/salidas con historial). No emite tokens: valida los JWT firmados por `auth-service` usando el mismo `JWT_SECRET`, y aplica control de acceso por rol en cada endpoint.

### Endpoints

| Método | Ruta | Descripción | Rol requerido |
|---|---|---|---|
| GET | `/api/categorias` | Listar categorías | Cualquiera autenticado |
| GET | `/api/categorias/{id}` | Obtener una categoría | Cualquiera autenticado |
| POST | `/api/categorias` | Crear categoría | `ADMIN`, `BODEGUERO` |
| PUT | `/api/categorias/{id}` | Actualizar categoría | `ADMIN`, `BODEGUERO` |
| DELETE | `/api/categorias/{id}` | Eliminar categoría (rechaza si tiene productos) | `ADMIN`, `BODEGUERO` |
| GET | `/api/productos` | Listar productos | Cualquiera autenticado |
| GET | `/api/productos/{id}` | Obtener un producto | Cualquiera autenticado |
| POST | `/api/productos` | Crear producto | `ADMIN`, `BODEGUERO` |
| PUT | `/api/productos/{id}` | Actualizar producto (parcial) | `ADMIN`, `BODEGUERO` |
| DELETE | `/api/productos/{id}` | Desactivar producto (soft delete) | `ADMIN` |
| GET | `/api/movimientos-stock/producto/{productoId}` | Historial de stock de un producto | Cualquiera autenticado |
| POST | `/api/movimientos-stock` | Registrar entrada/salida de stock | `ADMIN`, `BODEGUERO`, `VENDEDOR` |

`VENDEDOR` puede registrar movimientos porque `sales-service` descuenta el stock automáticamente a su nombre al completar una venta.

### Variables de entorno

| Variable | Descripción | Default (dev) |
|---|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Conexión a PostgreSQL | ver `docker-compose.yml` |
| `JWT_SECRET` | Mismo secreto que `auth-service`, para validar los tokens que emite | ⚠️ sin default, obligatorio |

## sales-service

Gestiona ventas y sus detalles (líneas de producto). No emite tokens: valida los JWT firmados por `auth-service` usando el mismo `JWT_SECRET`.

Al crear una venta, `sales-service` llama a `inventory-service` para: verificar que cada producto exista y esté activo, tomar su **precio real** (nunca el que envía el cliente), confirmar stock suficiente, y descontar el stock automáticamente. Si un item falla a mitad de una venta con varios productos, se revierte (compensa) el stock ya descontado de los items anteriores antes de rechazar la venta completa.

> Esta compensación es manual, no una transacción distribuida real — es una simplificación razonable para el alcance de este proyecto. La forma "correcta" en sistemas de producción sería el patrón Saga con mensajería asíncrona.

### Endpoints

| Método | Ruta | Descripción | Rol requerido |
|---|---|---|---|
| GET | `/api/ventas` | Listar todas las ventas | Cualquiera autenticado |
| GET | `/api/ventas/mis-ventas` | Ventas del usuario autenticado | Cualquiera autenticado |
| GET | `/api/ventas/{id}` | Obtener una venta con sus detalles | Cualquiera autenticado |
| POST | `/api/ventas` | Registrar una venta nueva (verifica y descuenta stock real) | `ADMIN`, `VENDEDOR` |
| PATCH | `/api/ventas/{id}/estado` | Cambiar el estado (`PENDIENTE`/`COMPLETADA`/`ANULADA`) | `ADMIN`, `VENDEDOR` |

Una venta `ANULADA` no puede volver a cambiar de estado.

### Variables de entorno

| Variable | Descripción | Default (dev) |
|---|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Conexión a PostgreSQL | ver `docker-compose.yml` |
| `JWT_SECRET` | Mismo secreto que `auth-service`, para validar los tokens que emite | ⚠️ sin default, obligatorio |
| `INVENTORY_SERVICE_URL` | URL interna de `inventory-service`, usada para verificar precio/stock y descontar inventario | `http://inventory-service:8081` |

## customer-service

Gestiona clientes de la PyME, tanto personas naturales como empresas. Usa herencia real de JPA (`SINGLE_TABLE`): `Cliente` es una clase abstracta, con `ClientePersona` y `ClienteEmpresa` como subclases concretas, cada una con sus propios campos y su propia implementación de `nombreParaMostrar()`.

### Endpoints

| Método | Ruta | Descripción | Rol requerido |
|---|---|---|---|
| GET | `/api/clientes` | Listar clientes activos | Cualquiera autenticado |
| GET | `/api/clientes/{id}` | Obtener un cliente | Cualquiera autenticado |
| POST | `/api/clientes/persona` | Registrar cliente persona natural | `ADMIN`, `VENDEDOR` |
| POST | `/api/clientes/empresa` | Registrar cliente empresa | `ADMIN`, `VENDEDOR` |
| DELETE | `/api/clientes/{id}` | Desactivar cliente (soft delete) | `ADMIN` |

### Variables de entorno

| Variable | Descripción | Default (dev) |
|---|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Conexión a PostgreSQL | ver `docker-compose.yml` |
| `JWT_SECRET` | Mismo secreto que `auth-service`, para validar los tokens que emite | ⚠️ sin default, obligatorio |

## employee-service

Gestiona empleados y su asistencia (entrada/salida). Un empleado acá está vinculado al `username` de un `Usuario` de `auth-service` (por texto, no una foreign key real entre bases de datos) — es la misma persona, con datos adicionales de RRHH.

El sueldo es un dato sensible: solo lo puede ver un `ADMIN`, o el propio empleado consultando su propio registro. Cualquier otro rol autenticado ve los datos del empleado sin el campo `sueldo`.

### Endpoints

| Método | Ruta | Descripción | Rol requerido |
|---|---|---|---|
| GET | `/api/empleados` | Listar empleados (sin sueldo) | Cualquiera autenticado |
| GET | `/api/empleados/{id}` | Obtener un empleado (con sueldo si es ADMIN o el propio empleado) | Cualquiera autenticado |
| GET | `/api/empleados/me` | Datos propios del empleado autenticado (con sueldo) | Cualquiera autenticado |
| POST | `/api/empleados` | Registrar un empleado | `ADMIN` |
| PUT | `/api/empleados/{id}` | Actualizar cargo/departamento/sueldo | `ADMIN` |
| DELETE | `/api/empleados/{id}` | Desactivar empleado (soft delete) | `ADMIN` |
| POST | `/api/asistencia/entrada` | Marcar entrada (del propio usuario autenticado) | Cualquiera autenticado |
| POST | `/api/asistencia/salida` | Marcar salida (del propio usuario autenticado) | Cualquiera autenticado |
| GET | `/api/asistencia/{empleadoId}` | Historial de asistencia de un empleado | `ADMIN` o el propio empleado |

### Variables de entorno

| Variable | Descripción | Default (dev) |
|---|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Conexión a PostgreSQL | ver `docker-compose.yml` |
| `JWT_SECRET` | Mismo secreto que `auth-service`, para validar los tokens que emite | ⚠️ sin default, obligatorio |

## billing-service

Genera facturas a partir de ventas ya `COMPLETADA` en `sales-service`. No emite tokens: valida los JWT firmados por `auth-service`.

Al generar una factura, `billing-service` llama a `sales-service` para traer los datos **reales** de la venta (nunca confía en totales que mande el cliente), calcula el IVA (19%), genera un PDF con iText, y lo sube a un bucket (MinIO en desarrollo, S3-compatible) usando el SDK oficial de AWS. Cada venta solo puede facturarse una vez (`venta_id` es `UNIQUE` en la base de datos).

> El número de factura se genera con un timestamp, no una numeración correlativa autorizada — es una simplificación válida para este proyecto de aprendizaje, pero no cumpliría normativa fiscal real de ningún país.

### Endpoints

| Método | Ruta | Descripción | Rol requerido |
|---|---|---|---|
| GET | `/api/facturas/{id}` | Obtener una factura | Cualquiera autenticado |
| POST | `/api/facturas` | Generar una factura a partir de una venta completada | `ADMIN`, `VENDEDOR` |

### Variables de entorno

| Variable | Descripción | Default (dev) |
|---|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Conexión a PostgreSQL | ver `docker-compose.yml` |
| `JWT_SECRET` | Mismo secreto que `auth-service`, para validar los tokens que emite | ⚠️ sin default, obligatorio |
| `SALES_SERVICE_URL` | URL interna de `sales-service`, para traer los datos reales de la venta a facturar | `http://sales-service:8082` |
| `STORAGE_ENDPOINT` | URL del bucket S3-compatible (MinIO en desarrollo) | `http://minio:9000` |
| `STORAGE_ACCESS_KEY`, `STORAGE_SECRET_KEY` | Credenciales del bucket | `minioadmin` / `minioadmin` (⚠️ cambiar en producción) |
| `STORAGE_BUCKET_NAME` | Nombre del bucket donde se guardan los PDFs | `facturas` |

## Correr los tests

```bash
cd auth-service   # o inventory-service, sales-service, customer-service, employee-service, billing-service
./mvnw test
```

Cada servicio requiere su propia base de datos corriendo (`db-auth`, `db-inventory`, `db-sales`, `db-customer`, `db-employee` o `db-billing`) — los tests de integración usan Postgres real, no un mock. Los tests de `sales-service` mockean `InventoryClient`, y los de `billing-service` mockean `SalesClient` con Mockito, para no depender de que el otro servicio esté corriendo. Los tests de `billing-service` sí necesitan MinIO real corriendo (`docker-compose up minio -d`), ya que verifican la subida real del PDF al bucket.

## Los 4 pilares de POO, en este proyecto

- **Herencia**: `Persona` → `Usuario` (auth-service); `Cliente` (abstracta) → `ClientePersona`/`ClienteEmpresa` (customer-service, con `@Inheritance(strategy = SINGLE_TABLE)`).
- **Encapsulamiento**: campos privados, acceso solo vía getters/setters, password excluida del `toString()`; sueldo de `Empleado` expuesto solo mediante un DTO separado (`DetallesEmpleadoConSueldoDTO`), nunca en la respuesta por defecto.
- **Polimorfismo**: `Usuario implements UserDetails`; `GlobalExceptionHandler` captura cualquier subclase de excepción de negocio con un solo método, en los 6 servicios; `Cliente.nombreParaMostrar()` y `Cliente.tipo()` se comportan distinto según la subclase concreta, sin ningún `instanceof` en el código que los usa.
- **Abstracción**: interfaces de repositorio (`UsuarioRepository`, `ProductoRepository`, `VentaRepository`, `ClienteRepository`, `EmpleadoRepository`, `FacturaRepository`), interfaces de validación (`ValidarCrearUsuario`, `ValidarCrearProducto`, `ValidarCrearClientePersona`, `ValidarCrearClienteEmpresa`, `ValidarCrearEmpleado`); `BucketStorageService` abstrae el proveedor de almacenamiento (MinIO hoy, S3 real sin cambiar código de negocio).
- **Composición**: `Venta` es dueña del ciclo de vida completo de sus `DetalleVenta` (`cascade = CascadeType.ALL, orphanRemoval = true`) — a diferencia de `Producto`/`Categoria` en `inventory-service`, donde la relación es unidireccional a propósito, para evitar cargas innecesarias y bucles de serialización.
