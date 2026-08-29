package com.barberia.controller;

import com.barberia.dto.common.ApiResponse;
import com.barberia.dto.disponibilidad.DisponibilidadRequest;
import com.barberia.dto.disponibilidad.DisponibilidadResponse;
import com.barberia.model.enums.Role;
import com.barberia.security.userdetails.CustomUserDetails;
import com.barberia.service.DisponibilidadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/disponibilidad")
@RequiredArgsConstructor
@Tag(name = "Disponibilidad", description = "Endpoints para consulta pública de horarios y gestión de turnos")
public class DisponibilidadController {

    private final DisponibilidadService disponibilidadService;

    @GetMapping("/publica")
    @Operation(summary = "Consultar turnos disponibles de un barbero para una fecha específica (Público)")
    public ResponseEntity<ApiResponse<List<DisponibilidadResponse>>> getAvailableSlotsPublic(
            @RequestParam Long barberoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        List<DisponibilidadResponse> slots = disponibilidadService.getAvailableSlotsPublic(barberoId, fecha);
        return ResponseEntity.ok(ApiResponse.ok(slots));
    }

    @GetMapping("/barbero/{barberoId}")
    @PreAuthorize("hasAnyRole('BARBERO', 'ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Consultar todo el cronograma de un barbero en una fecha (Requiere BARBERO o ADMIN)")
    public ResponseEntity<ApiResponse<List<DisponibilidadResponse>>> getBarberoSchedule(
            @PathVariable Long barberoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        List<DisponibilidadResponse> schedule = disponibilidadService.getDisponibilidadByBarberoAndFecha(barberoId, fecha);
        return ResponseEntity.ok(ApiResponse.ok(schedule));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('BARBERO', 'ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Crear nueva franja de disponibilidad de atención (Requiere BARBERO o ADMIN)")
    public ResponseEntity<ApiResponse<DisponibilidadResponse>> createSlot(
            @Valid @RequestBody DisponibilidadRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        boolean isAdmin = userDetails.getRol() == Role.ADMIN;
        DisponibilidadResponse response = disponibilidadService.createDisponibilidad(
                request.getBarberoId(), request, userDetails.getId(), isAdmin);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Horario agregado exitosamente", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('BARBERO', 'ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Eliminar una franja horaria (Requiere BARBERO o ADMIN)")
    public ResponseEntity<ApiResponse<Void>> deleteSlot(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        boolean isAdmin = userDetails.getRol() == Role.ADMIN;
        disponibilidadService.deleteDisponibilidad(id, userDetails.getId(), isAdmin);
        return ResponseEntity.ok(ApiResponse.ok("Horario eliminado exitosamente", null));
    }
}
