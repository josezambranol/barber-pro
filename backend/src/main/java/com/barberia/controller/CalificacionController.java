package com.barberia.controller;

import com.barberia.dto.calificacion.CalificacionResponse;
import com.barberia.dto.common.ApiResponse;
import com.barberia.service.CalificacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/calificaciones")
@RequiredArgsConstructor
@Tag(name = "Calificaciones", description = "Endpoints para consulta pública de reseñas y reputación")
public class CalificacionController {

    private final CalificacionService calificacionService;

    @GetMapping("/barbero/{barberoId}")
    @Operation(summary = "Consultar todas las calificaciones y comentarios de un barbero (Público)")
    public ResponseEntity<ApiResponse<List<CalificacionResponse>>> getByBarbero(@PathVariable Long barberoId) {
        List<CalificacionResponse> reviews = calificacionService.getCalificacionesByBarbero(barberoId);
        return ResponseEntity.ok(ApiResponse.ok(reviews));
    }

    @GetMapping("/destacadas")
    @Operation(summary = "Obtener calificaciones destacadas para la landing page (Público)")
    public ResponseEntity<ApiResponse<List<CalificacionResponse>>> getFeatured() {
        List<CalificacionResponse> reviews = calificacionService.getFeaturedReviews();
        return ResponseEntity.ok(ApiResponse.ok(reviews));
    }
}
