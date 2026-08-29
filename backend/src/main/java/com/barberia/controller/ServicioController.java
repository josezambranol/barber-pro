package com.barberia.controller;

import com.barberia.dto.common.ApiResponse;
import com.barberia.dto.servicio.ServicioRequest;
import com.barberia.dto.servicio.ServicioResponse;
import com.barberia.service.ServicioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/servicios")
@RequiredArgsConstructor
@Tag(name = "Servicios", description = "Endpoints de catálogo y gestión de servicios de barbería")
public class ServicioController {

    private final ServicioService servicioService;

    @GetMapping
    @Operation(summary = "Obtener lista de servicios activos (Público)")
    public ResponseEntity<ApiResponse<List<ServicioResponse>>> getAllActive() {
        List<ServicioResponse> servicios = servicioService.getAllActiveServicios();
        return ResponseEntity.ok(ApiResponse.ok(servicios));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener detalle de un servicio por ID (Público)")
    public ResponseEntity<ApiResponse<ServicioResponse>> getById(@PathVariable Long id) {
        ServicioResponse servicio = servicioService.getServicioById(id);
        return ResponseEntity.ok(ApiResponse.ok(servicio));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Crear nuevo servicio de barbería (Requiere ADMIN)")
    public ResponseEntity<ApiResponse<ServicioResponse>> create(
            @Valid @RequestBody ServicioRequest request) {
        ServicioResponse response = servicioService.createServicio(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Servicio creado exitosamente", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Actualizar datos de un servicio (Requiere ADMIN)")
    public ResponseEntity<ApiResponse<ServicioResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ServicioRequest request) {
        ServicioResponse response = servicioService.updateServicio(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Servicio actualizado exitosamente", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Desactivar un servicio (Requiere ADMIN)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        servicioService.deleteServicio(id);
        return ResponseEntity.ok(ApiResponse.ok("Servicio desactivado exitosamente", null));
    }
}
