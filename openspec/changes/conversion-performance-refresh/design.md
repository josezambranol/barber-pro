## Context

La landing es HTML estático y comparte módulos JavaScript con un backend Spring Boot. Tailwind Play CDN interpreta las clases al cargar, mientras que fotografías y tipografías externas agregan disponibilidad de terceros. El aspecto actual enfatiza señales decorativas de lujo por encima de legibilidad, confianza y acción.

## Goals / Non-Goals

**Goals:**
- Reducir trabajo de JavaScript y solicitudes externas durante el primer render.
- Comunicar servicio, precio, confianza y reserva sin esfuerzo.
- Mantener todas las integraciones actuales y la navegación por anclas.
- Funcionar de 360 px a escritorio amplio con foco visible y movimiento opcional.

**Non-Goals:**
- No modificar contratos del backend, esquema de datos ni reglas de autenticación.
- No convertir el frontend a React, Vue u otro framework.
- No inventar nuevas métricas, premios o testimonios.

## Decisions

- **CSS local sin framework:** Sustituir las utilidades y el compilador en navegador por `landing.css`, una hoja específica construida con componentes semánticos y propiedades estándar.
- **Capa visual aislada:** La landing carga únicamente `landing.css`; los paneles privados conservan su hoja compartida para no alterar contratos ni apariencia fuera del alcance.
- **Tipografía del sistema:** Usar Baskerville/Georgia para titulares y Segoe UI/Arial para interfaz. Se evita bloqueo de texto y descarga de múltiples fuentes.
- **Tres imágenes locales:** Usar una imagen crítica en Hero con `fetchpriority="high"` y dos imágenes diferidas para equipo y sede, todas con dimensiones intrínsecas.
- **Menos efectos continuos:** Eliminar fondo fijo, rotación infinita y pulsos no informativos. Animar solo entrada y estados interactivos con transformaciones y opacidad.
- **Contratos DOM estables:** Conservar IDs de formularios, slots, modal y autenticación; mover comportamiento propio de la página a `landing.js`.

## Risks / Trade-offs

- La hoja específica introduce un segundo sistema de estilos que debe mantenerse alineado con los componentes públicos.
  - Mitigación: limitar `landing.css` a la página pública y usar nombres de componente, no utilidades ad hoc.
- Las fuentes del sistema varían ligeramente entre plataformas.
  - Mitigación: usar pilas amplias, tamaños fluidos y límites de línea resistentes.
- Los activos locales aumentan el repositorio.
  - Mitigación: JPEG optimizado, carga diferida y ausencia de duplicados.
