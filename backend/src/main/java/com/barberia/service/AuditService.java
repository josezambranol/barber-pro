package com.barberia.service;

import com.barberia.model.entity.AuditLog;
import com.barberia.model.enums.AuditEventType;
import com.barberia.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    /**
     * Registra un evento de seguridad en la base de datos y en los logs de la aplicación.
     * NUNCA incluye contraseñas ni tokens JWT en texto plano.
     */
    @Async
    public void logSecurityEvent(AuditEventType eventType, String principalEmail, String targetResource, String details, String ipAddress, String userAgent) {
        try {
            // Sanitización preventiva en logging: enmascarar posibles cadenas sensibles
            String safeDetails = maskSensitiveData(details);

            AuditLog logEntry = AuditLog.builder()
                    .eventType(eventType)
                    .principalEmail(principalEmail != null ? principalEmail.toLowerCase().trim() : "ANONYMOUS")
                    .targetResource(targetResource)
                    .details(safeDetails)
                    .ipAddress(ipAddress != null ? ipAddress : "UNKNOWN")
                    .userAgent(userAgent != null ? (userAgent.length() > 250 ? userAgent.substring(0, 250) : userAgent) : "UNKNOWN")
                    .build();

            auditLogRepository.save(logEntry);

            log.info("[SECURITY AUDIT] Event: {} | Principal: {} | Resource: {} | IP: {} | Details: {}",
                    eventType, principalEmail, targetResource, ipAddress, safeDetails);
        } catch (Exception e) {
            log.error("Error al persistir log de auditoría de seguridad: {}", e.getMessage());
        }
    }

    private String maskSensitiveData(String text) {
        if (text == null) return "";
        // Reemplazar patrones de password= o token= por [REDACTED]
        return text.replaceAll("(?i)(password|token|secret|pin)\\s*[:=]\\s*['\"]?[^'\"\\s,]+['\"]?", "$1=[REDACTED]");
    }
}
