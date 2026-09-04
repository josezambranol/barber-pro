## Context

El frontend cuenta con arquitectura técnica limpia y segura (OWASP Top 10, módulos JS desacoplados, sistema de tokens criptográficos). Sin embargo, el diseño visual transmitía una sensación fría, genérica o técnica ("modo oscuro de software"). Se requiere una elevación visual con diseño editorial cálido, paleta de colores de salón privado de alta gama y componentes de alta calidad.

## Goals / Non-Goals

**Goals:**
- Crear una paleta cromática sofisticada (Ónix Cálido `#0B0F19`, Azul Medianoche `#111827`, Oro Champaña `#D4AF37`, Oro Ámbar `#F59E0B` y Marfil `#F8FAFC`).
- Diseñar un Hero con jerarquía visual de impacto en los primeros 5 segundos de visita.
- Incorporar iluminación ambiental dorada sutil, micro-texturas y tarjetas con doble borde refinado.
- Reemplazar textos técnicos por hospitalidad y valor tangible para el cliente.
- Mantener compatibilidad 100% responsive, accesibilidad y velocidad de carga ultrarrápida (cero frameworks pesados).

**Non-Goals:**
- No alterar las APIs backend de Spring Boot ni el esquema de base de datos de PostgreSQL.
- No utilizar emojis ni elementos decorativos infantiles.

## Decisions

- **Decisión 1: Paleta Ónix y Oro Champaña:**
  - *Alternativa descartada:* Mantener negro absoluto `#070A10` (se sentía plano y artificial).
  - *Elección:* Fondo multicapa con `#090D16` y `#0E1424` con iluminación radial ámbar tenue al 8%, produciendo calidez de salón de lujo.
- **Decisión 2: Tarjetas con bordes con gradiente metálico y sombra difusa:**
  - *Alternativa descartada:* Bordes planos blancos `border-white/10` (parecían cajas de alambre).
  - *Elección:* Bordes sutiles `border: 1px solid rgba(212, 175, 55, 0.2)` con brillo interior y elevación suave.
- **Decisión 3: Botón Flotante Persistente Concierge WhatsApp:**
  - Facilita la conversión y atención inmediata en móvil y escritorio sin invadir la navegación.

## Risks / Trade-offs

- *Riesgo:* Sobrecargar el diseño con demasiados destellos.
  - *Mitigación:* Mantener degradados con opacidades controladas (8% - 15%) y líneas divisorias ultrafinas (0.5px - 1px).
