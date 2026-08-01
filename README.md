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
| `customer-service` | Planeado | — |
| `employee-service` | Planeado | — |
| `billing-service` | Planeado | — |

## Stack

- **Backend**: Java 17, Spring Boot 3.3, Spring Security, Spring Data JPA
- **Base de datos**: PostgreSQL (una por servicio), migraciones con Flyway
- **Autenticación**: JWT (access + refresh token) emitido por `auth-service`, validado localmente por cada microservicio, con claim de rol para autorización sin llamadas entre servicios. Login con Google OAuth2.
- **Infraestructura**: Docker, Docker Compose
- **Tests**: JUnit 5, MockMvc (tests de integración), Mockito

## Cómo levantar el proyecto

Requiere Docker Desktop corriendo.

```bash
git clone https://github.com/RafaGGT/pyme-microservicios.git
cd pyme-microservicios
docker-compose up --build
```

Esto levanta las 3 bases de datos y los 3 microservicios (`auth-service`, `inventory-service`, `sales-service`), todos conectados en la misma red de Docker. Flyway crea el esquema de cada uno automáticamente al arrancar.

- `auth-service` queda disponible en `http://localhost:8080`
- `inventory-service` queda disponible en `http://localhost:8081`
- `sales-service` queda disponible en `http://localhost:8082`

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
| POST | `/api/movimientos-stock` | Registrar entrada/salida de stock | `ADMIN`, `BODEGUERO` |

### Variables de entorno

| Variable | Descripción | Default (dev) |
|---|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Conexión a PostgreSQL | ver `docker-compose.yml` |
| `JWT_SECRET` | Mismo secreto que `auth-service`, para validar los tokens que emite | ⚠️ sin default, obligatorio |

## sales-service

Gestiona ventas y sus detalles (líneas de producto). No emite tokens: valida los JWT firmados por `auth-service` usando el mismo `JWT_SECRET`. El precio de cada línea queda "congelado" al momento de la venta, y el total se recalcula automáticamente a partir de los detalles — nunca lo envía el cliente directamente.

### Endpoints

| Método | Ruta | Descripción | Rol requerido |
|---|---|---|---|
| GET | `/api/ventas` | Listar todas las ventas | Cualquiera autenticado |
| GET | `/api/ventas/mis-ventas` | Ventas del usuario autenticado | Cualquiera autenticado |
| GET | `/api/ventas/{id}` | Obtener una venta con sus detalles | Cualquiera autenticado |
| POST | `/api/ventas` | Registrar una venta nueva | `ADMIN`, `VENDEDOR` |
| PATCH | `/api/ventas/{id}/estado` | Cambiar el estado (`PENDIENTE`/`COMPLETADA`/`ANULADA`) | `ADMIN`, `VENDEDOR` |

Una venta `ANULADA` no puede volver a cambiar de estado.

### Variables de entorno

| Variable | Descripción | Default (dev) |
|---|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Conexión a PostgreSQL | ver `docker-compose.yml` |
| `JWT_SECRET` | Mismo secreto que `auth-service`, para validar los tokens que emite | ⚠️ sin default, obligatorio |
| `INVENTORY_SERVICE_URL` | URL interna de `inventory-service` (pendiente de uso — ver nota abajo) | `http://inventory-service:8081` |

> **Nota**: por ahora, el precio de cada línea de venta lo envía el cliente en el request, sin verificarlo contra el precio real en `inventory-service`. Es un punto pendiente de mejora.

## Correr los tests

```bash
cd auth-service   # o inventory-service, o sales-service
./mvnw test
```

Cada servicio requiere su propia base de datos corriendo (`db-auth`, `db-inventory` o `db-sales`) — los tests de integración usan Postgres real, no un mock.

## Los 4 pilares de POO, en este proyecto

- **Herencia**: `Persona` (clase base) → `Usuario`, en `auth-service`.
- **Encapsulamiento**: campos privados, acceso solo vía getters/setters, password excluida del `toString()`.
- **Polimorfismo**: `Usuario implements UserDetails` (Spring Security opera sobre el contrato, no la clase concreta); `GlobalExceptionHandler` captura cualquier subclase de excepción de
