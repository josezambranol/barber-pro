# ADR 0002: CSS local y recorrido de conversión para la landing

- Estado: Aceptado
- Fecha: 2026-09-04
- Decisores: Equipo de Barbería Elites
- OpenSpec relacionado: `conversion-performance-refresh`
- Reemplaza: ADR 0001 para la implementación visual vigente de la landing

## Contexto

La primera mejora de Historia elevó una sección aislada, pero la página continuaba cargando Tailwind Play CDN, tipografías de Google y fotografías remotas. Esa combinación añadía trabajo de JavaScript, dependencias de red y un lenguaje oscuro ornamental que no ayudaba suficientemente al cliente a comparar servicios, conocer el equipo y reservar.

La landing comparte funciones de API, autenticación y reservas con páginas privadas. La mejora debía reducir el coste de carga sin cambiar IDs, endpoints, payloads ni reglas del backend, y sin introducir un framework o un proceso de build que el proyecto no necesita.

## Decisión

1. La página pública carga una única hoja `frontend/css/landing.css`, escrita con CSS estándar y nombres de componentes. Se elimina Tailwind Play CDN del recorrido público.
2. Se usan pilas tipográficas del sistema. No se descargan fuentes durante el render inicial.
3. Hero, equipo e interior usan imágenes locales optimizadas, con dimensiones intrínsecas. Solo el Hero se precarga; las imágenes posteriores usan carga diferida.
4. El contenido sigue la secuencia de decisión del cliente: propuesta, servicios y precios, método, equipo, disponibilidad, reserva, sede y preguntas frecuentes.
5. Las interacciones propias de la landing viven en `landing.js`; los módulos compartidos mantienen los contratos DOM y de API existentes.
6. La disponibilidad se presenta como selector de fecha que conduce a la consulta real. No se simulan cupos ocupados ni actividad en vivo.
7. Si el backend no está disponible, la reserva informa el error. No se fabrica una confirmación exitosa.
8. El movimiento es discreto, respeta `prefers-reduced-motion` y utiliza propiedades de composición. `content-visibility` se usa solo como mejora progresiva.

## Consecuencias

### Positivas

- El primer render no depende de compiladores CSS, fuentes ni imágenes de terceros.
- La interfaz explica precio, duración, profesional y siguiente acción en un orden comprensible.
- Las afirmaciones mostradas provienen del catálogo disponible o de información operativa explícita.
- El sistema público queda aislado de los paneles privados, reduciendo el riesgo de regresiones visuales.
- La ausencia de un build step mantiene el despliegue estático actual.

### Negativas

- Existe una hoja específica adicional que debe mantenerse junto con el marcado de la landing.
- Las fuentes del sistema pueden variar ligeramente entre plataformas.
- Tres fotografías optimizadas aumentan el tamaño del repositorio, aunque dos quedan fuera de la ruta crítica mediante carga diferida.

## Alternativas consideradas

- Generar un bundle de Tailwind: descartado porque conservaba una herramienta y configuración innecesarias para una sola página estática.
- Migrar todo el frontend a un framework: descartado por peso, complejidad y riesgo sobre contratos ya funcionales.
- Mantener activos remotos: descartado por latencia, variabilidad y dependencia de terceros.
- Mostrar disponibilidad simulada cuando falla la API: descartado porque puede inducir una decisión basada en información falsa.

## Validación

- OpenSpec valida todos los cambios activos.
- Los módulos JavaScript pasan comprobación sintáctica.
- La landing no referencia Tailwind CDN, Google Fonts ni imágenes remotas.
- Los IDs consumidos por reservas, turnos, autenticación y modal son únicos y se conservan.
- La experiencia se inspecciona en escritorio y móvil, con y sin respuesta del backend.
