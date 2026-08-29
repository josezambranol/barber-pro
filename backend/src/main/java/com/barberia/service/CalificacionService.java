package com.barberia.service;

import com.barberia.dto.calificacion.CalificacionResponse;
import com.barberia.dto.calificacion.CalificacionTokenRequest;
import com.barberia.exception.BadRequestException;
import com.barberia.exception.ResourceNotFoundException;
import com.barberia.model.entity.Calificacion;
import com.barberia.model.entity.Cita;
import com.barberia.model.enums.EstadoCita;
import com.barberia.repository.CalificacionRepository;
import com.barberia.repository.CitaRepository;
import com.barberia.security.validation.XssSanitizer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CalificacionService {

    private final CalificacionRepository calificacionRepository;
    private final CitaRepository citaRepository;
    private final XssSanitizer xssSanitizer;

    /**
     * Permite calificar un servicio completado a través del token único de la cita.
     * Garantiza que solo quien recibió la cita puede calificarla, sin exigir registro.
     */
    @Transactional
    public CalificacionResponse crearCalificacionConToken(String tokenGestion, CalificacionTokenRequest request) {
        Cita cita = citaRepository.findByTokenGestionWithDetails(tokenGestion)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada para el token proporcionado"));

        if (cita.getEstado() != EstadoCita.COMPLETADA) {
            throw new BadRequestException("Solo se pueden calificar citas que hayan sido marcadas como COMPLETADAS por el barbero");
        }

        if (calificacionRepository.existsByCitaId(cita.getId())) {
            throw new BadRequestException("Esta cita ya cuenta con una calificación registrada");
        }

        // Sanitización XSS obligatoria en los comentarios del usuario
        String sanitizedComment = xssSanitizer.sanitize(request.getComentario());

        Calificacion calificacion = Calificacion.builder()
                .cita(cita)
                .puntuacion(request.getPuntuacion())
                .comentario(sanitizedComment)
                .build();

        Calificacion saved = calificacionRepository.save(calificacion);
        log.info("Nueva calificación verificada registrada para el barbero: {} con {} estrellas",
                cita.getBarbero().getUser().getNombre(), request.getPuntuacion());

        return CalificacionResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<CalificacionResponse> getCalificacionesByBarbero(Long barberoId) {
        return calificacionRepository.findByBarberoIdOrderByFechaDesc(barberoId).stream()
                .map(CalificacionResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CalificacionResponse> getFeaturedReviews() {
        return calificacionRepository.findFeaturedReviews().stream()
                .map(CalificacionResponse::fromEntity)
                .toList();
    }
}
