## Why

La landing conserva una estética oscura genérica, emplea texto pequeño y repite tarjetas sin una jerarquía clara de decisión. Para un cliente, el recorrido no responde con suficiente rapidez qué servicio elegir, cuánto cuesta, quién lo atenderá y cómo reservar. En rendimiento, Tailwind se compila en el navegador, las fuentes se solicitan externamente y cuatro fotografías dependen de Unsplash.

## What Changes

- Reorganizar la landing alrededor del recorrido real: propuesta de valor, servicios y precios, método de trabajo, equipo, disponibilidad, reserva y ubicación.
- Adoptar una dirección visual editorial contemporánea con marfil cálido, tinta, coñac y verde profundo; reducir mayúsculas, brillos, bordes y texto diminuto.
- Sustituir fotografías remotas por tres activos locales coherentes y optimizados.
- Reemplazar Tailwind Play CDN por una hoja CSS local y versionada, sin compilación ni dependencias de estilo en el navegador.
- Eliminar la importación remota de tipografías y utilizar una pila de fuentes del sistema.
- Preservar los IDs y funciones consumidos por reservas, autenticación, turnos y gestión de citas.
- Simplificar animaciones, desenfoques y fondos costosos; mantener mejora progresiva y movimiento reducido.

## Capabilities

### New Capabilities

- `ui/conversion-focused-landing`: Recorrido visual profesional orientado a elección y reserva, con carga estática y activos locales.

### Modified Capabilities

- `ui/luxury-atelier-experience`: Evoluciona de lujo ornamental oscuro a hospitalidad editorial contemporánea y legible.

## Impact

- `frontend/index.html`: Nueva jerarquía, copywriting y composición completa.
- `frontend/css/landing.css`: Sistema visual específico de la landing.
- `frontend/js/landing.js`, `booking.js`, `turnos-tracker.js`, `api.js`: Interacciones sin clases o manejadores inline innecesarios.
- `frontend/assets/images`: Hero, equipo e interior locales.
- `docs/adr/0002-css-local-y-recorrido-de-conversion.md`: Registro de decisiones y compromisos.
