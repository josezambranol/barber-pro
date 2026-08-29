package com.barberia.security.validation;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Component;

@Component
public class XssSanitizer {

    /**
     * Sanitiza cadenas de texto eliminando etiquetas HTML y scripts para prevenir ataques XSS.
     *
     * @param input Texto recibido de clientes
     * @return Texto limpio y seguro
     */
    public String sanitize(String input) {
        if (input == null) {
            return null;
        }
        // Safelist.none() elimina absolutamente cualquier etiqueta HTML o script sospechoso
        return Jsoup.clean(input, Safelist.none()).trim();
    }
}
