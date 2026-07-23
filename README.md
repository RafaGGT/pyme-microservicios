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
| `inventory-service` | Planeado | — |
| `sales-service` | Planeado | — |
| `customer-service` | Planeado | — |
| `employee-service` | Planeado | — |
| `billing-service` | Planeado | — |

## Stack

- **Backend**: Java 17, Spring Boot 3.3, Spring Security, Spring Data JPA
- **Base de datos**: PostgreSQL, migraciones con Flyway
- **Autenticación**: JWT (access + refresh token), login con Google OAuth2
- **Infraestructura**: Docker, Docker Compose
- **Tests**: JUnit 5, MockMvc (tests de integración), Mockito

## Cómo levantar el proyecto

Requiere Docker Desktop corriendo.

```bash
git clone https://github.com/RafaGGT/pyme-microservicios.git
cd pyme-microservicios
docker-compose up --build
```

Esto levanta `db-auth` (PostgreSQL) y `auth-service`, conectados en la misma red de Docker. Flyway crea el esquema automáticamente al arrancar.

`auth-service` queda disponible en `http://localhost:8080`.

## auth-service

### Endpoints

| Método | Ruta | Descripción | Requiere JWT |
|---|---|---|---|
| POST | `/api/usuarios/registro` | Registra un nuevo usuario | No |
| POST | `/api/auth` | Login, devuelve access + refresh token | No |
| POST | `/api/auth/actualizar-token` | Renueva el access token con un refresh token | No (pero exige refresh token válido) |
| GET | `/api/usuarios/{username}` | Consulta datos de un usuario | Sí |
| PUT | `/api/usuarios/{username}` | Actualiza datos de un usuario (parcial) | Sí |
| GET | `/login/google` | Redirige al login de Google | No |
| GET | `/login/google/autorizado` | Callback de Google OAuth2 | No |

### Seguridad

- Passwords hasheadas con BCrypt.
- JWT con claim `type` (`access`/`refresh`) para evitar que un refresh token se use como access token o viceversa.
- Rate limiting con Bucket4j + Caffeine (5 intentos/min por IP en login y registro), sin fugas de memoria por buckets huérfanos.
- Usuarios deshabilitados pierden acceso inmediatamente, incluso con un token todavía no expirado.

### Variables de entorno

| Variable | Descripción | Default (dev) |
|---|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Conexión a PostgreSQL | ver `docker-compose.yml` |
| `JWT_SECRET` | Secreto para firmar los JWT | ⚠️ cambiar en producción |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | Credenciales OAuth2 de Google Cloud Console | `pendiente` (login con Google no funcional sin esto) |
| `FRONTEND_URL` | URL del frontend, usada en CORS y en el callback de Google | `http://localhost:5173` |

### Correr los tests

```bash
cd auth-service
./mvnw test
```

Requiere `db-auth` corriendo (los tests de integración usan la BD real, no un mock).

## Los 4 pilares de POO, en este proyecto

- **Herencia**: `Persona` (clase base) → `Usuario`.
- **Encapsulamiento**: campos privados, acceso solo vía getters/setters, password excluida del `toString()`.
- **Polimorfismo**: `Usuario implements UserDetails` (Spring Security opera sobre el contrato, no la clase concreta); `GlobalExceptionHandler` captura cualquier subclase de excepción de negocio con un solo método.
- **Abstracción**: interfaces de repositorio (`UsuarioRepository`), interfaces de validación (`ValidarCrearUsuario`, `ValidarActualizarUsuario`).