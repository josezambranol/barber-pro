package com.barberia.controller;

import com.barberia.dto.audit.AuditLogResponse;
import com.barberia.dto.auth.ChangeRoleRequest;
import com.barberia.dto.cita.CitaResponse;
import com.barberia.dto.common.ApiResponse;
import com.barberia.exception.BadRequestException;
import com.barberia.exception.ResourceNotFoundException;
import com.barberia.model.entity.AuditLog;
import com.barberia.model.entity.User;
import com.barberia.model.enums.AuditEventType;
import com.barberia.model.enums.Role;
import com.barberia.repository.AuditLogRepository;
import com.barberia.repository.CitaRepository;
import com.barberia.repository.UserRepository;
import com.barberia.security.userdetails.CustomUserDetails;
import com.barberia.service.AuditService;
import com.barberia.service.CitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "Bearer Authentication")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Administración", description = "Endpoints de administración, auditoría de seguridad y control RBAC")
public class AdminController {

    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final CitaService citaService;
    private final CitaRepository citaRepository;
    private final AuditService auditService;

    @GetMapping("/usuarios")
    @Operation(summary = "Listar todos los usuarios del sistema (Requiere ADMIN)")
    public ResponseEntity<ApiResponse<List<User>>> listUsers() {
        List<User> users = userRepository.findAll();
        // Ocultar hash de contraseñas en la respuesta
        users.forEach(u -> u.setPasswordHash("[PROTECTED]"));
        return ResponseEntity.ok(ApiResponse.ok(users));
    }

    @PutMapping("/usuarios/{id}/rol")
    @Operation(summary = "Cambiar el rol de un usuario (Registra evento de auditoría ROLE_CHANGED)")
    public ResponseEntity<ApiResponse<User>> changeUserRole(
            @PathVariable Long id,
            @Valid @RequestBody ChangeRoleRequest request,
            @AuthenticationPrincipal CustomUserDetails adminDetails,
            HttpServletRequest httpRequest) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));

        if (user.getId().equals(adminDetails.getId())) {
            throw new BadRequestException("No puede modificar su propio rol de administrador");
        }

        Role oldRole = user.getRol();
        user.setRol(request.getRol());
        User updated = userRepository.save(user);

        // AUDITORÍA DE SEGURIDAD OBLIGATORIA: Registrar cambio de rol
        auditService.logSecurityEvent(
                AuditEventType.ROLE_CHANGED,
                adminDetails.getEmail(),
                "USUARIOS/ID:" + id,
                String.format("El administrador [%s] modificó el rol del usuario [%s] de [%s] a [%s]",
                        adminDetails.getEmail(), user.getEmail(), oldRole, request.getRol()),
                httpRequest.getRemoteAddr(),
                httpRequest.getHeader("User-Agent")
        );

        updated.setPasswordHash("[PROTECTED]");
        return ResponseEntity.ok(ApiResponse.ok("Rol de usuario actualizado exitosamente", updated));
    }

    @PutMapping("/usuarios/{id}/estado")
    @Operation(summary = "Activar o desactivar cuenta de usuario (Requiere ADMIN)")
    public ResponseEntity<ApiResponse<User>> toggleUserStatus(
            @PathVariable Long id,
            @RequestParam boolean activo,
            @AuthenticationPrincipal CustomUserDetails adminDetails,
            HttpServletRequest httpRequest) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));

        if (user.getId().equals(adminDetails.getId())) {
            throw new BadRequestException("No puede desactivar su propia cuenta de administrador");
        }

        user.setActivo(activo);
        User updated = userRepository.save(user);

        auditService.logSecurityEvent(
                AuditEventType.DATA_MODIFIED,
                adminDetails.getEmail(),
                "USUARIOS/ID:" + id,
                String.format("Estado de cuenta para [%s] cambiado a [%s]", user.getEmail(), activo ? "ACTIVO" : "INACTIVO"),
                httpRequest.getRemoteAddr(),
                httpRequest.getHeader("User-Agent")
        );

        updated.setPasswordHash("[PROTECTED]");
        return ResponseEntity.ok(ApiResponse.ok("Estado de usuario modificado", updated));
    }

    @GetMapping("/citas")
    @Operation(summary = "Consultar todas las citas del sistema paginadas (Requiere ADMIN)")
    public ResponseEntity<ApiResponse<Page<CitaResponse>>> getAllCitas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("fecha").descending().and(Sort.by("hora").descending()));
        Page<CitaResponse> citas = citaService.getAllCitasAdmin(pageable);
        return ResponseEntity.ok(ApiResponse.ok(citas));
    }

    @GetMapping("/auditoria")
    @Operation(summary = "Consultar los registros de auditoría de seguridad (Logins fallidos, cambios de rol, cancelaciones)")
    public ResponseEntity<ApiResponse<Page<AuditLogResponse>>> getAuditLogs(
            @RequestParam(required = false) AuditEventType eventType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        Page<AuditLog> auditLogs;

        if (eventType != null) {
            List<AuditLog> filtered = auditLogRepository.findByEventTypeOrderByTimestampDesc(eventType);
            return ResponseEntity.ok(ApiResponse.ok(
                    new org.springframework.data.domain.PageImpl<>(
                            filtered.stream().map(AuditLogResponse::fromEntity).toList(),
                            pageable,
                            filtered.size()
                    )
            ));
        } else {
            auditLogs = auditLogRepository.findAllByOrderByTimestampDesc(pageable);
            return ResponseEntity.ok(ApiResponse.ok(auditLogs.map(AuditLogResponse::fromEntity)));
        }
    }

    @GetMapping("/metricas")
    @Operation(summary = "Obtener resumen de métricas y estadísticas del negocio (Requiere ADMIN)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalUsuarios", userRepository.count());
        metrics.put("totalCitas", citaRepository.count());
        metrics.put("totalAuditorias", auditLogRepository.count());
        return ResponseEntity.ok(ApiResponse.ok("Métricas obtenidas", metrics));
    }
}
