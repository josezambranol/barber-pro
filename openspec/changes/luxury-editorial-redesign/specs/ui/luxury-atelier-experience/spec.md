## Purpose

Proporcionar una interfaz visual de alta gama, cálida y editorial que transmita la atmósfera de un atelier privado de barbería masculina, facilitando la conversión inmediata y la reserva en 30 segundos.

## ADDED Requirements

### Requirement: Paleta de color y atmósfera cálida de lujo
El sistema visual SHALL presentar una gama cromática basada en Ónix Imperial Cálido, medianoche profundo, reflejos en Oro Champaña pulido y tipografía en Marfil de alto contraste, eliminando fondos planos o estilos tecnológicos fríos.

#### Scenario: Carga de la página principal
- **WHEN** un usuario accede a la landing page
- **THEN** la interfaz muestra una iluminación ambiental cálida, acentos dorados pulidos y contraste óptimo sin elementos visuales discordantes

### Requirement: Hero de impacto inmediato en 5 segundos
El encabezado principal SHALL comunicar de forma inmediata la propuesta de valor del estudio, las garantías de servicio y los accesos rápidos a reserva y asistencia personalizada en menos de 5 segundos de lectura.

#### Scenario: Visualización del primer pliegue
- **WHEN** el usuario aterriza en el Hero
- **THEN** observa claramente el título de distinción, el distintivo de experiencia, la barra multicanal (Reserva Online, WhatsApp VIP, Teléfono) y las métricas de satisfacción real

### Requirement: Copywriting centrado en hospitalidad y privacidad
La interfaz SHALL utilizar lenguaje de alta cortesía y hospitalidad masculina (Atelier, Ritual de Toalla al Vapor, Visagismo, Reserva sin Registro), absteniéndose de utilizar terminología técnica o de ciberseguridad en textos de marketing orientados al cliente.

#### Scenario: Lectura de la propuesta de valor
- **WHEN** el cliente navega por las secciones del estudio
- **THEN** comprende las comodidades del servicio (café de especialidad, puntualidad, asesoría facial) y la facilidad de gestión sin necesidad de crear contraseñas

### Requirement: Historia con narrativa editorial jerarquizada
La sección Historia SHALL evitar una cuadrícula uniforme de beneficios y presentar una narrativa de marca jerarquizada mediante titular, pieza visual protagonista, manifiesto, ritual de atención y principios del atelier.

#### Scenario: Acceso directo a la sección Historia
- **WHEN** un visitante abre `index.html#historia`
- **THEN** identifica el origen del atelier, su filosofía, las tres etapas del servicio y sus principios sin depender del contexto del Hero

### Requirement: Activos visuales estables y sin dependencia adicional
La pieza visual principal de Historia SHALL estar alojada localmente, declarar dimensiones intrínsecas y utilizar carga diferida sin introducir frameworks o librerías nuevas.

#### Scenario: Carga de la imagen editorial
- **WHEN** el navegador procesa la sección por debajo del primer pliegue
- **THEN** reserva el espacio de la imagen antes de descargarla y la obtiene desde los activos versionados del frontend

### Requirement: Contenido disponible mediante mejora progresiva
El contenido animado SHALL permanecer accesible cuando JavaScript esté deshabilitado, `IntersectionObserver` no exista o el usuario prefiera movimiento reducido.

#### Scenario: Navegador sin soporte de observación
- **WHEN** `IntersectionObserver` no está disponible
- **THEN** todos los elementos marcados para revelado se muestran inmediatamente

#### Scenario: Preferencia de movimiento reducido
- **WHEN** el sistema reporta `prefers-reduced-motion: reduce`
- **THEN** la interfaz elimina desplazamientos y animaciones no esenciales sin ocultar contenido
