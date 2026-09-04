# ADR 0001: Experiencia editorial progresiva para la landing

- Estado: Reemplazado por ADR 0002
- Fecha: 2026-09-04
- Decisores: Equipo de Barbería Elites
- OpenSpec relacionado: `luxury-editorial-redesign`

## Contexto

La landing ya contaba con una paleta oscura y componentes dorados, pero la sección Historia repetía una cuadrícula de tarjetas equivalentes. Esta estructura comunicaba beneficios aislados, no una identidad de marca, y reducía la jerarquía visual del recorrido. Además, los elementos con revelado estaban ocultos por defecto y dependían de `IntersectionObserver`, lo que podía dejar contenido invisible si JavaScript o esa API no estaban disponibles.

El proyecto utiliza HTML estático, Tailwind mediante CDN y una hoja CSS compartida por las páginas públicas y privadas. Una migración de framework o una reescritura completa ampliaría innecesariamente el riesgo de incompatibilidad con los flujos actuales de autenticación, reservas y paneles.

## Decisión

Se adopta una mejora incremental y compatible:

1. Historia utiliza una composición editorial asimétrica construida con HTML semántico y CSS propio: titular, introducción, figura, manifiesto, ritual y principios.
2. La fotografía protagonista se aloja en `frontend/assets/images/atelier-ritual.jpg`, con ancho y alto declarados, carga diferida y decodificación asíncrona.
3. El revelado se implementa como mejora progresiva. El contenido es visible por defecto; solo se prepara para animación cuando JavaScript está activo. Sin `IntersectionObserver` o con movimiento reducido, se muestra de inmediato.
4. Se mantiene el stack actual y no se agregan dependencias de ejecución, build steps ni contratos nuevos con el backend.
5. Se retiran los estilos de las tarjetas sustituidas y el script `performance.js`, que no era referenciado por ninguna página.

## Consecuencias

### Positivas

- La sección tiene una jerarquía reconocible y una narrativa propia sin duplicar el patrón de tarjetas.
- La imagen deja de depender de disponibilidad o cambios en un proveedor externo.
- El enlace directo `#historia` conserva contenido visible en entornos limitados.
- Los flujos de reserva, autenticación y consumo de API permanecen intactos.
- No se incorpora código muerto ni una dependencia adicional.

### Negativas

- El repositorio incorpora un activo binario optimizado de aproximadamente 132 KB.
- Esta primera iteración conservaba temporalmente Tailwind CDN; ADR 0002 elimina esa dependencia y reemplaza la composición parcial por un recorrido integral.

## Alternativas consideradas

- Mantener las cuatro tarjetas: descartado porque no resolvía la falta de relato ni jerarquía.
- Reescribir la landing en React/Vue: descartado por aumentar complejidad, peso y superficie de incompatibilidad sin aportar valor al flujo actual.
- Usar una nueva imagen remota: descartado para evitar otra dependencia externa y posibles cambios del recurso.
- Eliminar todas las animaciones: descartado; la mejora progresiva conserva el refinamiento visual sin sacrificar acceso al contenido.

## Validación

- OpenSpec debe validar sin errores.
- El HTML debe conservar IDs y contratos usados por `booking.js`, `auth.js` y `turnos-tracker.js`.
- La sección debe revisarse a 1440 px y 390 px de ancho.
- No deben existir usos de `.pillar-card` ni importaciones de `performance.js` en el frontend tras el cambio.
