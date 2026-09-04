## Purpose

Ofrecer una landing profesional, rápida y orientada a la reserva que permita comprender propuesta, servicios, equipo y disponibilidad con mínimo esfuerzo.

## ADDED Requirements

### Requirement: Primer pliegue orientado a decisión
La landing SHALL mostrar en el primer pliegue una propuesta concreta, rango de experiencia, acción principal de reserva, contacto alternativo y señales verificables del servicio sin saturación visual.

#### Scenario: Llegada desde móvil
- **WHEN** un cliente abre la página en un viewport de 360 a 430 px
- **THEN** ve el nombre, beneficio principal, CTA de reserva y fotografía sin desplazamiento horizontal

### Requirement: Servicios comparables
La carta SHALL presentar nombre, descripción breve, duración, precio y acción de selección con jerarquía consistente.

#### Scenario: Elección de servicio
- **WHEN** el cliente compara tratamientos
- **THEN** puede distinguir precio y duración antes de abrir el formulario

### Requirement: Rendimiento sin compilación en runtime
La landing SHALL servir CSS estático local y SHALL NOT cargar Tailwind Play CDN ni hojas de tipografía remotas.

#### Scenario: Carga inicial
- **WHEN** el navegador procesa el documento
- **THEN** no ejecuta un compilador CSS ni espera fuentes de terceros para mostrar texto

### Requirement: Imágenes locales con prioridad correcta
La landing SHALL usar activos visuales locales con dimensiones intrínsecas; solo la imagen del Hero tendrá prioridad alta y las imágenes inferiores se cargarán de forma diferida.

#### Scenario: Render del primer pliegue
- **WHEN** se inicia la carga
- **THEN** el Hero reserva su espacio y las imágenes de equipo y sede no compiten por ancho de banda

### Requirement: Compatibilidad funcional
La renovación SHALL preservar los contratos DOM consumidos por `booking.js`, `turnos-tracker.js`, `auth.js` y `api.js`.

#### Scenario: Reserva pública
- **WHEN** el usuario elige servicio, barbero, fecha y horario
- **THEN** el payload y el modal de confirmación funcionan con los mismos IDs y endpoints existentes

### Requirement: Movimiento y foco accesibles
La interfaz SHALL mostrar foco visible y respetar `prefers-reduced-motion`, manteniendo todo el contenido visible sin JavaScript.

#### Scenario: Movimiento reducido o JavaScript ausente
- **WHEN** el usuario solicita menos movimiento o el script de revelado no se ejecuta
- **THEN** no hay animaciones continuas y ninguna sección queda oculta
