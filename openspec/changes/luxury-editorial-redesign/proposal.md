## Why

El diseño frontend actual presenta un aspecto excesivamente plano, frío y tecnológico (fondo negro plano `#070A10`, lenguaje técnico orientado a desarrolladores como "criptográfico/OWASP/PostgreSQL", y tarjetas con bordes rígidos), lo cual no transmite la calidez, estatus y experiencia sensorial de un auténtico atelier de barbería masculina de alta gama (estilo Gentlemen's Club londinense / bespoke grooming lounge).

Esta propuesta busca transformar radicalmente la identidad visual hacia un lujo cálido, sofisticado y centrado en el cliente, sustituyendo tecnicismos por hospitalidad premium, enriqueciendo la paleta de colores con tonalidades Ónix Cálido, Oro Champaña y Marfil, y optimizando la tasa de conversión en los primeros 5 segundos de visita.

## What Changes

- **Paleta de Color y Atmósfera Visual:** Migración de negro frío plano a una combinación de Ónix Imperial Cálido (`#0B0F19`), Azul Medianoche Profundo (`#111827`, `#1A2238`), acentos en Oro Champaña y Bronce Pulido (`#D4AF37`, `#F3E8CB`, `#C5A059`) e iluminación ambiental cálida (gradientes radiales ámbar y destellos dorados).
- **Copywriting Editorial y Experiencial:** Reemplazo de jerga técnica ("Criptográfico", "OWASP Top 10", "Sin password") por mensajes de hospitalidad de club ("Atelier Privado", "Reserva Inmediata sin Registro", "Confirmación al Instante a tu WhatsApp", "Ritual de Visagismo & Toalla Caliente").
- **Hero de Alto Impacto (5-Second Impression):** Nuevo encabezado con composición enriquecida, tarjeta de disponibilidad inmediata, sello de prestigio ("Desde 2018") y acceso directo a reserva en un clic.
- **Tarjetas y Componentes de Lujo:** Bordes con degradado metálico sutil, micro-relieves, tipografía Cinzel y Plus Jakarta Sans de alto contraste, e insignias de calificación verificada.
- **Acciones Concierge:** Botón flotante persistente de WhatsApp Concierge y barra de reserva instantánea optimizada para móvil y escritorio.
- **Relato Editorial del Atelier:** La sección Historia deja la cuadrícula uniforme de beneficios y adopta una composición asimétrica con fotografía propia local, manifiesto de marca, ritual de tres etapas y principios del estudio.
- **Compatibilidad por Mejora Progresiva:** El contenido permanece visible sin JavaScript, contempla `prefers-reduced-motion` y ofrece fallback cuando `IntersectionObserver` no está disponible.
- **Higiene de Código:** Se eliminan estilos sustituidos y el monitor de rendimiento huérfano que no era consumido por ninguna página.

## Capabilities

### New Capabilities
- `ui/luxury-atelier-experience`: Sistema visual y experiencial del atelier de lujo con paleta cálida, micro-interacciones, copywriting de hospitalidad y conversión instantánea.

### Modified Capabilities
<!-- No modified requirement capabilities -->

## Impact
- `frontend/index.html`: Estructura visual, Hero, secciones editoriales, testimonios y componentes.
- `frontend/css/styles.css`: Definición de variables de color de lujo, efectos de iluminación ámbar, tarjetas multicapa y tipografía.
- `frontend/cita.html`, `frontend/login.html`: Alineación visual con la nueva paleta de alta gama.
- `frontend/assets/images/atelier-ritual.jpg`: Fotografía editorial local y optimizada de la sección Historia.
- `frontend/assets/brand-mark.svg`: Favicon local alineado con el emblema existente.
- `docs/adr/0001-experiencia-editorial-progresiva.md`: Registro de la decisión arquitectónica.
