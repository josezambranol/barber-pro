/**
 * Modulo de Seguridad y Arquitectura Frontend
 * Principios: OWASP Top 10 (XSS Prevention, Anti-Clickjacking, Input Sanitization, Anti-Tampering, Safe Storage)
 */

// 1. Prevención de Clickjacking (Frame-Busting)
if (window.top !== window.self) {
    try {
        window.top.location = window.self.location;
    } catch (e) {
        document.body.style.display = 'none';
    }
}

const Security = {
    /**
     * Sanitización estricta de HTML para mitigar XSS (Cross-Site Scripting)
     */
    escapeHtml(str) {
        if (!str && str !== 0) return '';
        const map = {
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            '"': '&quot;',
            "'": '&#x27;',
            "/": '&#x2F;',
            "`": '&grave;'
        };
        return String(str).replace(/[&<>"'`/]/g, (s) => map[s]);
    },

    /**
     * Sanitiza URLs para prevenir ataques 'javascript:' o 'data:'
     */
    sanitizeUrl(url) {
        if (!url) return '#';
        const clean = String(url).trim();
        if (/^(https?:\/\/|mailto:|tel:|\/|#)/i.test(clean)) {
            return clean;
        }
        return '#';
    },

    /**
     * Validación y sanitización estricta de números telefónicos (WhatsApp)
     */
    sanitizePhone(phone) {
        if (!phone) return '';
        // Solo permite números, espacios y prefijo '+'
        return String(phone).replace(/[^\d+\s-]/g, '').trim();
    },

    /**
     * Validación de nombre de cliente (previene inyección de código)
     */
    sanitizeName(name) {
        if (!name) return '';
        // Permite letras, tildes, espacios y caracteres comunes de nombres
        return String(name).replace(/[^\p{L}\s.'-]/gu, '').trim().substring(0, 80);
    },

    /**
     * Anti-Spam / Throttling para formularios de agendamiento
     */
    _lastSubmitTime: 0,
    canSubmit(cooldownMs = 3000) {
        const now = Date.now();
        if (now - this._lastSubmitTime < cooldownMs) {
            return false;
        }
        this._lastSubmitTime = now;
        return true;
    }
};

window.Security = Security;
