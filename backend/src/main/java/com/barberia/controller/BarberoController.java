package com.barberia.controller;

import com.barberia.dto.barbero.BarberoRequest;
import com.barberia.dto.barbero.BarberoResponse;
import com.barberia.dto.calificacion.CalificacionResponse;
import com.barberia.dto.cita.CitaResponse;
import com.barberia.dto.common.ApiResponse;
import com.barberia.model.entity.Barbero;
import com.barberia.security.userdetails.CustomUserDetails;
import com.barberia.service.BarberoService;
import com.barberia.service.CalificacionService;
import com.barberia.service.CitaService;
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
@RequestMapping("/api/v1/barberos")
@RequiredArgsConstructor
@Tag(name = "Barberos", description = "Endpoints de catálogo y gestión del equipo de barberos")
public class BarberoController {

    private final BarberoService barberoService;
    private final CitaService citaService;
    private final CalificacionService calificacionService;

    @GetMapping
    @Operation(summary = "Obtener lista pública de barberos activos con sus promedios (Público)")
    public ResponseEntity<ApiResponse<List<BarberoResponse>>> getAllActive() {
        List<BarberoResponse> barberos = barberoService.getAllActiveBarberos();
        return ResponseEntity.ok(ApiResponse.ok(barberos));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener información detallada de un barbero por ID (Público)")
    public ResponseEntity<ApiResponse<BarberoResponse>> getById(@PathVariable Long id) {
        BarberoResponse barbero = barberoService.getBarberoById(id);
        return ResponseEntity.ok(ApiResponse.ok(barbero));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Registrar un perfil de barbero a partir de un usuario existente (Requiere ADMIN)")
    public ResponseEntity<ApiResponse<BarberoResponse>> create(
            @Valid @RequestBody BarberoRequest request) {
        BarberoResponse response = barberoService.createBarbero(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Perfil de barbero creado exitosamente", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Actualizar datos de especialidad o perfil del barbero (Requiere ADMIN)")
    public ResponseEntity<ApiResponse<BarberoResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody BarberoRequest request) {
        BarberoResponse response = barberoService.updateBarbero(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Barbero actualizado exitosamente", response));
    }

    @GetMapping("/mis-citas")
    @PreAuthorize("hasRole('BARBERO')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Consultar citas del barbero autenticado para una fecha específica (Requiere BARBERO)")
    public ResponseEntity<ApiResponse<List<CitaResponse>>> getMisCitas(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {

        LocalDate targetDate = (fecha != null) ? fecha : LocalDate.now();
        Barbero barbero = barberoService.getEntityByUserId(userDetails.getId());
        List<CitaResponse> citas = citaService.getCitasBarberoPorFecha(barbero.getId(), targetDate);
        return ResponseEntity.ok(ApiResponse.ok(citas));
    }

    @GetMapping("/mis-calificaciones")
    @PreAuthorize("hasRole('BARBERO')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Consultar calificaciones y comentarios recibidos por el barbero autenticado (Requiere BARBERO)")
    public ResponseEntity<ApiResponse<List<CalificacionResponse>>> getMisCalificaciones(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Barbero barbero = barberoService.getEntityByUserId(userDetails.getId());
        List<CalificacionResponse> calificaciones = calificacionService.getCalificacionesByBarbero(barbero.getId());
        return ResponseEntity.ok(ApiResponse.ok(calificaciones));
    }
}
