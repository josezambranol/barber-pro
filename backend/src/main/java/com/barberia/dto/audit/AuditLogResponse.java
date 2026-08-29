package com.barberia.dto.audit;

import com.barberia.model.entity.AuditLog;
import com.barberia.model.enums.AuditEventType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogResponse {

    private Long id;
    private AuditEventType eventType;
    private String principalEmail;
    private String targetResource;
    private String details;
    private String ipAddress;
    private String userAgent;
    private ZonedDateTime timestamp;

    public static AuditLogResponse fromEntity(AuditLog log) {
        return AuditLogResponse.builder()
                .id(log.getId())
                .eventType(log.getEventType())
                .principalEmail(log.getPrincipalEmail())
                .targetResource(log.getTargetResource())
                .details(log.getDetails())
                .ipAddress(log.getIpAddress())
                .userAgent(log.getUserAgent())
                .timestamp(log.getTimestamp())
                .build();
    }
}
