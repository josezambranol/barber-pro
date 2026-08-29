-- ========================================================
-- FLYWAY MIGRATION V1: Creación de Tablas Principales
-- Barbería Segura - PostgreSQL
-- Modelo optimizado: Clientes sin registro (acceso por Token de Gestión de Cita)
-- ========================================================

-- 1. Tabla de Usuarios Internos (Solo Barberos y Administradores)
CREATE TABLE IF NOT EXISTS usuarios (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    telefono VARCHAR(20),
    rol VARCHAR(20) NOT NULL CHECK (rol IN ('BARBERO', 'ADMIN')),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_usuarios_email ON usuarios(email);
CREATE INDEX idx_usuarios_rol ON usuarios(rol);

-- 2. Tabla de Barberos (Detalles específicos vinculados a Usuario)
CREATE TABLE IF NOT EXISTS barberos (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL UNIQUE REFERENCES usuarios(id) ON DELETE CASCADE,
    especialidad VARCHAR(150) NOT NULL,
    biografia TEXT,
    foto_url VARCHAR(500),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_barberos_usuario_id ON barberos(usuario_id);

-- 3. Tabla de Servicios
CREATE TABLE IF NOT EXISTS servicios (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    precio NUMERIC(10, 2) NOT NULL CHECK (precio >= 0),
    duracion_min INT NOT NULL CHECK (duracion_min > 0),
    imagen_url VARCHAR(500),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_servicios_activo ON servicios(activo);

-- 4. Tabla de Disponibilidad de Barberos
CREATE TABLE IF NOT EXISTS disponibilidades (
    id BIGSERIAL PRIMARY KEY,
    barbero_id BIGINT NOT NULL REFERENCES barberos(id) ON DELETE CASCADE,
    fecha DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'DISPONIBLE' CHECK (estado IN ('DISPONIBLE', 'BLOQUEADO', 'OCUPADO')),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_horas_disponibilidad CHECK (hora_fin > hora_inicio)
);

CREATE INDEX idx_disponibilidad_barbero_fecha ON disponibilidades(barbero_id, fecha);

-- 5. Tabla de Citas (Con Token Único e Inadivinable para Gestión del Cliente)
CREATE TABLE IF NOT EXISTS citas (
    id BIGSERIAL PRIMARY KEY,
    token_gestion VARCHAR(64) NOT NULL UNIQUE,
    nombre_cliente VARCHAR(100) NOT NULL,
    email_cliente VARCHAR(150),
    telefono_cliente VARCHAR(20) NOT NULL,
    barbero_id BIGINT NOT NULL REFERENCES barberos(id) ON DELETE RESTRICT,
    servicio_id BIGINT NOT NULL REFERENCES servicios(id) ON DELETE RESTRICT,
    fecha DATE NOT NULL,
    hora TIME NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE', 'CONFIRMADA', 'COMPLETADA', 'CANCELADA')),
    notas_cliente VARCHAR(500),
    motivo_cancelacion VARCHAR(500),
    cancelado_por VARCHAR(50),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_citas_token_gestion ON citas(token_gestion);
CREATE INDEX idx_citas_barbero_id ON citas(barbero_id);
CREATE INDEX idx_citas_fecha ON citas(fecha);
CREATE INDEX idx_citas_estado ON citas(estado);
CREATE INDEX idx_citas_telefono_cliente ON citas(telefono_cliente);

-- 6. Tabla de Calificaciones y Reseñas (Verificadas mediante Cita)
CREATE TABLE IF NOT EXISTS calificaciones (
    id BIGSERIAL PRIMARY KEY,
    cita_id BIGINT NOT NULL UNIQUE REFERENCES citas(id) ON DELETE CASCADE,
    puntuacion INT NOT NULL CHECK (puntuacion >= 1 AND puntuacion <= 5),
    comentario TEXT,
    fecha TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_calificaciones_cita_id ON calificaciones(cita_id);

-- 7. Tabla de Refresh Tokens (Solo para Staff y Admin)
CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    token VARCHAR(255) NOT NULL UNIQUE,
    expiry_date TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_refresh_tokens_token ON refresh_tokens(token);
CREATE INDEX idx_refresh_tokens_usuario ON refresh_tokens(usuario_id);

-- 8. Tabla de Auditoría de Seguridad (Security Audit Logs)
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGSERIAL PRIMARY KEY,
    event_type VARCHAR(50) NOT NULL CHECK (event_type IN ('LOGIN_FAILED', 'LOGIN_SUCCESS', 'ROLE_CHANGED', 'APPOINTMENT_CANCELLED', 'UNAUTHORIZED_ACCESS', 'DATA_MODIFIED')),
    principal_email VARCHAR(150),
    target_resource VARCHAR(255),
    details TEXT,
    ip_address VARCHAR(50),
    user_agent VARCHAR(255),
    timestamp TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_logs_event_type ON audit_logs(event_type);
CREATE INDEX idx_audit_logs_timestamp ON audit_logs(timestamp);
CREATE INDEX idx_audit_logs_principal ON audit_logs(principal_email);
