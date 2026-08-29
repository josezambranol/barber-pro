package com.barberia.controller;

import com.barberia.dto.calificacion.CalificacionResponse;
import com.barberia.dto.calificacion.CalificacionTokenRequest;
import com.barberia.dto.cita.*;
import com.barberia.dto.common.ApiResponse;
import com.barberia.security.userdetails.CustomUserDetails;
import com.barberia.service.CalificacionService;
import com.barberia.service.CitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/citas")
@RequiredArgsConstructor
@Tag(name = "Citas", description = "Endpoints para agendamiento público sin cuenta, gestión por token único y panel interno")
public class CitaController {

    private final CitaService citaService;
    private final CalificacionService calificacionService;

    // ========================================================
    // 1. ENDPOINTS PÚBLICOS DEL CLIENTE (SIN NECESIDAD DE LOGIN)
    // ========================================================

    @PostMapping("/publica")
    @Operation(summary = "Reservar cita sin necesidad de registro ni contraseña (Público - Protegido contra Spam)")
    public ResponseEntity<ApiResponse<CitaResponse>> createPublicCita(
            @Valid @RequestBody PublicBookingRequest request,
            HttpServletRequest httpRequest) {
        CitaResponse response = citaService.createPublicCita(request, httpRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Cita reservada exitosamente", response));
    }

    @GetMapping("/gestionar/{token}")
    @Operation(summary = "Consultar el detalle y estado de una cita mediante su Token Único (Público)")
    public ResponseEntity<ApiResponse<CitaResponse>> getCitaByToken(@PathVariable String token) {
        CitaResponse response = citaService.getCitaByToken(token);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PutMapping("/gestionar/{token}/cancelar")
    @Operation(summary = "Cancelar una cita usando su Token Único (Registra evento de auditoría de seguridad)")
    public ResponseEntity<ApiResponse<CitaResponse>> cancelarCitaByToken(
            @PathVariable String token,
            @Valid @RequestBody CancelarCitaTokenRequest request,
            HttpServletRequest httpRequest) {
        CitaResponse response = citaService.cancelarCitaByToken(token, request, httpRequest);
        return ResponseEntity.ok(ApiResponse.ok("Cita cancelada correctamente", response));
    }

    @PostMapping("/gestionar/{token}/calificar")
    @Operation(summary = "Calificar una cita completada usando su Token Único (Sanitizado contra XSS)")
    public ResponseEntity<ApiResponse<CalificacionResponse>> calificarCitaByToken(
            @PathVariable String token,
            @Valid @RequestBody CalificacionTokenRequest request) {
        CalificacionResponse response = calificacionService.crearCalificacionConToken(token, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("¡Gracias por calificar el servicio!", response));
    }

    // ========================================================
    // 2. ENDPOINTS INTERNOS DE STAFF (BARBERO Y ADMIN)
    // ========================================================

    @PutMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('BARBERO', 'ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Actualizar estado de una cita (CONFIRMAR, COMPLETAR, CANCELAR) (Requiere BARBERO o ADMIN)")
    public ResponseEntity<ApiResponse<CitaResponse>> updateEstado(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEstadoCitaRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            HttpServletRequest httpRequest) {
        CitaResponse response = citaService.updateEstadoCita(id, request, userDetails.getId(), userDetails.getRol(), httpRequest);
        return ResponseEntity.ok(ApiResponse.ok("Estado de la cita actualizado", response));
    }
}
