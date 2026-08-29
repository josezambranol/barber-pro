-- ========================================================
-- FLYWAY MIGRATION V2: Datos Semilla Iniciales
-- Contraseña para personal administrativo y barberos: Admin123!
-- ========================================================

-- 1. Usuarios Internos (Admin y Barberos únicamente)
INSERT INTO usuarios (id, nombre, email, password_hash, telefono, rol, activo, created_at, updated_at)
VALUES 
(1, 'Administrador General', 'admin@barberia.com', '$2a$10$wTfkQJqJ.VvGk5N4W7o9he0lG2YhM1I6Ocb4n7l3qTzOQ2q2e1Y1S', '+573001112233', 'ADMIN', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Carlos Mendoza', 'carlos.barbero@barberia.com', '$2a$10$wTfkQJqJ.VvGk5N4W7o9he0lG2YhM1I6Ocb4n7l3qTzOQ2q2e1Y1S', '+573002223344', 'BARBERO', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Mateo Gómez', 'mateo.barbero@barberia.com', '$2a$10$wTfkQJqJ.VvGk5N4W7o9he0lG2YhM1I6Ocb4n7l3qTzOQ2q2e1Y1S', '+573003334455', 'BARBERO', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

SELECT setval('usuarios_id_seq', (SELECT MAX(id) FROM usuarios));

-- 2. Perfiles de Barbero
INSERT INTO barberos (id, usuario_id, especialidad, biografia, foto_url, activo, created_at)
VALUES
(1, 2, 'Fade Clásico, Degradados y Perfilado de Barba', 'Más de 8 años de experiencia en barbería tradicional y estilos contemporáneos.', 'https://images.unsplash.com/photo-1503951914875-452162b0f3f1?auto=format&fit=crop&w=600&q=80', TRUE, CURRENT_TIMESTAMP),
(2, 3, 'Diseño de Barba, Afeitado a Navaja y Texturizado', 'Especialista en cuidado capilar masculino y perfilado con toalla caliente.', 'https://images.unsplash.com/photo-1622286342621-4bd786c2447c?auto=format&fit=crop&w=600&q=80', TRUE, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

SELECT setval('barberos_id_seq', (SELECT MAX(id) FROM barberos));

-- 3. Catálogo de Servicios
INSERT INTO servicios (id, nombre, descripcion, precio, duracion_min, imagen_url, activo, created_at)
VALUES
(1, 'Corte Clásico & Fade', 'Corte de cabello personalizado con técnica de tijera o máquina, lavado y acabado con cera premium.', 25000.00, 30, 'https://images.unsplash.com/photo-1599351431202-1e0f0137899a?auto=format&fit=crop&w=600&q=80', TRUE, CURRENT_TIMESTAMP),
(2, 'Perfilado y Cuidado de Barba', 'Alineación precisa a navaja, tratamiento hidratante y aplicación de aceites esenciales con toalla caliente.', 18000.00, 25, 'https://images.unsplash.com/photo-1517832606299-7ae9b720a186?auto=format&fit=crop&w=600&q=80', TRUE, CURRENT_TIMESTAMP),
(3, 'Combo Ejecutivo (Corte + Barba + Spa)', 'Experiencia completa: corte premium, perfilado de barba, mascarilla facial negra purificante y bebida de cortesía.', 40000.00, 50, 'https://images.unsplash.com/photo-1503951914875-452162b0f3f1?auto=format&fit=crop&w=600&q=80', TRUE, CURRENT_TIMESTAMP),
(4, 'Colorimetría / Platinado Urbano', 'Decoloración profesional y matizado con productos libres de amoniaco para máxima protección del cuero cabelludo.', 65000.00, 90, 'https://images.unsplash.com/photo-1534447677768-be436bb09401?auto=format&fit=crop&w=600&q=80', TRUE, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

SELECT setval('servicios_id_seq', (SELECT MAX(id) FROM servicios));

-- 4. Disponibilidades de ejemplo
INSERT INTO disponibilidades (barbero_id, fecha, hora_inicio, hora_fin, estado)
VALUES
(1, CURRENT_DATE, '09:00:00', '10:00:00', 'DISPONIBLE'),
(1, CURRENT_DATE, '10:00:00', '11:00:00', 'DISPONIBLE'),
(1, CURRENT_DATE, '11:00:00', '12:00:00', 'DISPONIBLE'),
(1, CURRENT_DATE, '14:00:00', '15:00:00', 'DISPONIBLE'),
(1, CURRENT_DATE, '15:00:00', '16:00:00', 'DISPONIBLE'),
(2, CURRENT_DATE, '09:00:00', '10:00:00', 'DISPONIBLE'),
(2, CURRENT_DATE, '10:00:00', '11:00:00', 'DISPONIBLE'),
(2, CURRENT_DATE, '14:00:00', '15:00:00', 'DISPONIBLE'),
(2, CURRENT_DATE, '16:00:00', '17:00:00', 'DISPONIBLE')
ON CONFLICT DO NOTHING;

-- 5. Cita inicial de ejemplo completada con reseña
INSERT INTO citas (id, token_gestion, nombre_cliente, email_cliente, telefono_cliente, barbero_id, servicio_id, fecha, hora, estado, notas_cliente, created_at, updated_at)
VALUES
(1, 'a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'Julián Castro', 'julian@correo.com', '+573109988776', 1, 1, CURRENT_DATE - INTERVAL '1 day', '10:00:00', 'COMPLETADA', 'Degradado medio', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

SELECT setval('citas_id_seq', (SELECT MAX(id) FROM citas));

INSERT INTO calificaciones (cita_id, puntuacion, comentario, fecha)
VALUES
(1, 5, 'Excelente corte y atención. Puntualidad impecable de Carlos.', CURRENT_TIMESTAMP)
ON CONFLICT (cita_id) DO NOTHING;
