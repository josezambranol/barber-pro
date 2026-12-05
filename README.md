# 💈 Barber-Pro — Plataforma Web de Barbería con Arquitectura Segura

[![Barber-Pro CI](https://github.com/josezambranol/barber-pro/actions/workflows/ci.yml/badge.svg)](https://github.com/josezambranol/barber-pro/actions/workflows/ci.yml)
![Java 17](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.3-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring Security 6](https://img.shields.io/badge/Spring%20Security-6-6DB33F?style=flat-square&logo=springsecurity&logoColor=white)
![PostgreSQL 16](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![License: MIT](https://img.shields.io/badge/License-MIT-0b2d6b?style=flat-square)

**Barber-Pro** es una plataforma web para agendamiento y gestión de barbería desarrollada con **Java + Spring Boot 3**, **Spring Security 6**, **PostgreSQL**, **Flyway**, **Cloudinary** y frontend responsive. Diseñada bajo principios de seguridad **OWASP Top 10**.

<p align="center">
  <img src="./docs/images/barber-pro-preview.png" width="100%" alt="Vista previa de la interfaz web de Barber-Pro" />
</p>

---

## 🎯 Enfoque y Modelo de Acceso

1. **Clientes (Sin necesidad de cuenta / Sin login)**:
   - Los clientes exploran la landing, consultan disponibilidad en vivo y reservan con solo su **Nombre** y **Teléfono / WhatsApp**.
   - El sistema genera un **Token Único e Inadivinable** (`UUID v4` criptográfico) por cada cita.
   - Con este token, el cliente recibe un enlace único para **consultar el estado**, **cancelar la cita** o **calificar con 1-5 estrellas** una vez completada (verificando que quien califica realmente fue atendido).
2. **Panel Interno (Solo Barberos y Administradores)**:
   - Autenticación robusta con **Spring Security + JWT** (Access Token de 15 min + Refresh Token rotativo persistido en base de datos).
   - Control de acceso basado en roles (**RBAC** con `@PreAuthorize`).
   - Gestión de agendas, confirmación/cierre de turnos, CRUD de servicios/barberos y **Auditoría de Seguridad en Vivo**.

### Decisiones Técnicas y Trade-offs
- **Modelo de acceso dual (`UUID v4` público + `JWT` rotativo interno):** Evita obligar al cliente final a registrarse con contraseña para agendar un turno (reduciendo abandono), mientras protege el panel operativo con tokens de vida corta (`15 min`) y revocación inmediata en PostgreSQL.
- **Defensa en profundidad en archivos (`Magic Bytes` + MIME) y texto (`Jsoup Safelist`):** No se confía en cabeceras `Content-Type` del navegador al subir imágenes a Cloudinary ni en validación frontend para comentarios públicos.
- **Rate Limiting embebido (`Bucket4j`) sobre Redis externo:** Al tratarse de un despliegue monolítico contenerizado, el control de ráfagas por IP en memoria protege login y reservas sin añadir latencia de red ni costos operativos extra.

---

## 🛡️ Matriz de Seguridad Implementada

| Requisito de Seguridad | Mecanismo Implementado | Ubicación en el Código |
| :--- | :--- | :--- |
| **Token Único por Cita** | Token no adivinable (UUID v4) para ver detalle, cancelar y calificar sin exigir cuenta de usuario. | [`CitaService.java`](./backend/src/main/java/com/barberia/service/CitaService.java)<br>[`cita.html`](./frontend/cita.html) |
| **Autenticación Interna** | JWT firmado con HMAC-SHA256 (clave de entorno) para Administradores y Barberos. | [`JwtTokenProvider.java`](./backend/src/main/java/com/barberia/security/jwt/JwtTokenProvider.java)<br>[`AuthService.java`](./backend/src/main/java/com/barberia/service/AuthService.java) |
| **Control de Acceso (RBAC)** | Anotaciones `@PreAuthorize` en endpoints (`BARBERO`, `ADMIN`). | [`SecurityConfig.java`](./backend/src/main/java/com/barberia/config/SecurityConfig.java)<br>[`AdminController.java`](./backend/src/main/java/com/barberia/controller/AdminController.java) |
| **Protección de Contraseñas** | BCrypt con factor de costo 12 y política de complejidad de caracteres. | [`SecurityConfig.java`](./backend/src/main/java/com/barberia/config/SecurityConfig.java) |
| **Rate Limiting** | **Bucket4j**: 5 req/min en login (anti-brute force) y 10 req/hora en reservas públicas (anti-spam). | [`RateLimitingFilter.java`](./backend/src/main/java/com/barberia/security/ratelimit/RateLimitingFilter.java) |
| **Prevención de XSS** | Sanitización con **Jsoup / Safelist** en comentarios de calificaciones. | [`XssSanitizer.java`](./backend/src/main/java/com/barberia/security/validation/XssSanitizer.java) |
| **Protección Inyección SQL** | Spring Data JPA / Hibernate con consultas JPQL parametrizadas. | [`CitaRepository.java`](./backend/src/main/java/com/barberia/repository/CitaRepository.java) |
| **Validación de Archivos** | Inspección de tamaño (max 5MB), MIME y **Magic Bytes binarios** (`FF D8 FF`, `89 50 4E 47`, `RIFF..WEBP`) antes de subir a Cloudinary. | [`FileSecurityValidator.java`](./backend/src/main/java/com/barberia/security/validation/FileSecurityValidator.java) |
| **Auditoría de Seguridad** | Captura asíncrona de **logins fallidos** (Admin/Barbero), **cambios de roles** y **cancelaciones de citas**. Cero contraseñas o tokens en texto plano. | [`AuditService.java`](./backend/src/main/java/com/barberia/service/AuditService.java)<br>[`AuditLog.java`](./backend/src/main/java/com/barberia/model/entity/AuditLog.java) |
| **Cabeceras HTTP Seguras** | HSTS (1 año), `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `CSP` y `Referrer-Policy`. | [`SecurityConfig.java`](./backend/src/main/java/com/barberia/config/SecurityConfig.java) |
| **Gestión de Secretos** | Variables de entorno en `.env` (excluido en `.gitignore`). | [`.gitignore`](./.gitignore)<br>[`.env.example`](./backend/.env.example) |

---

## 🏗️ Estructura del Repositorio

```
barber-pro/
├── backend/
│   ├── pom.xml                               # Dependencias Maven (Spring Boot 3, Security, JWT, Flyway, Cloudinary)
│   ├── .env.example                          # Plantilla de variables de entorno
│   └── src/
│       └── main/
│           ├── java/com/barberia/
│           │   ├── BarberiaApplication.java
│           │   ├── config/                   # SecurityConfig, OpenApiConfig, CloudinaryConfig
│           │   ├── controller/               # CitaController, AuthController, BarberoController, AdminController, etc.
│           │   ├── dto/                      # DTOs de reserva pública, token management y bean validation
│           │   ├── exception/                # GlobalExceptionHandler con respuestas JSON estructuradas
│           │   ├── model/entity/             # Entidades JPA (User, Barbero, Servicio, Cita, Calificacion, AuditLog)
│           │   ├── repository/               # Repositorios JPA con consultas parametrizadas
│           │   ├── security/                 # JwtTokenProvider, RateLimitingFilter, FileSecurityValidator, XssSanitizer
│           │   └── service/                  # CitaService, AuthService, AuditService, CloudinaryImageService
│           └── resources/
│               ├── application.yml           # Configuración base
│               ├── application-prod.yml      # Perfil de producción
│               └── db/migration/
│                   ├── V1__create_tables.sql # Migración Flyway: Esquema de base de datos
│                   └── V2__seed_data.sql     # Migración Flyway: Personal administrativo y barberos iniciales
├── frontend/
│   ├── index.html                            # Landing page con catálogo y wizard de reserva directa
│   ├── cita.html                             # Página de gestión por Token Único (ver, cancelar y calificar)
│   ├── login.html                            # Portal de acceso exclusivo para Personal (Staff)
│   ├── barbero.html                          # Panel de barbero (agenda diaria, confirmar/completar turnos)
│   ├── admin.html                            # Panel admin (métricas, auditoría de seguridad en vivo, roles)
│   ├── css/styles.css                        # Estilos dark/gold de lujo
│   └── js/                                   # api.js, auth.js, booking.js, dashboard.js
├── docker-compose.yml                        # Contenedor PostgreSQL 16
├── .gitignore                                # Protección de secretos y artefactos
└── README.md
```

---

## 🚀 Guía de Despliegue y Ejecución Local

### 1. Iniciar Base de Datos con Docker
```bash
docker compose up -d
```
Esto creará el contenedor con PostgreSQL 16 en el puerto `5432` con la base de datos `barberia_db`.

### 2. Configurar Variables de Entorno
```bash
cd backend
cp .env.example .env
```

### 3. Compilar y Ejecutar el Backend
```bash
mvn spring-boot:run
```
*Flyway aplicará automáticamente las migraciones `V1` y `V2`.*

### 4. Documentación Interactiva de Endpoints (Swagger / OpenAPI)
Abre tu navegador en:
👉 **[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**

### 5. Abrir la Aplicación Web
Sirve la carpeta `frontend/` mediante cualquier servidor estático (ej. Live Server de VS Code en puerto `5500` o `python -m http.server 5500 -d frontend`).

---

## 👥 Cuentas de Acceso Interno (Contraseña: `Admin123!`)

| Rol | Correo Electrónico | Funciones |
| :--- | :--- | :--- |
| **ADMIN** | `admin@barberia.com` | Gestión de servicios, barberos, cambio de roles de usuarios, métricas y visor de **Auditoría de Seguridad**. |
| **BARBERO** | `carlos.barbero@barberia.com` | Agenda diaria/semanal, confirmación y finalización de citas, consulta de reseñas recibidas. |
| **BARBERO** | `mateo.barbero@barberia.com` | Especialista en perfilado y diseño de barba. |
| **CLIENTE** | *Sin cuenta* | Reserva directa con nombre y teléfono. Gestión por **Token Único** enviado por WhatsApp/correo. |
