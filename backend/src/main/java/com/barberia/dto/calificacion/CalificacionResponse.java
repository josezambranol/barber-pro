package com.barberia.dto.calificacion;

import com.barberia.model.entity.Calificacion;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalificacionResponse {

    private Long id;
    private Long citaId;
    private String clienteNombre;
    private Long barberoId;
    private String barberoNombre;
    private Integer puntuacion;
    private String comentario;
    private ZonedDateTime fecha;

    public static CalificacionResponse fromEntity(Calificacion c) {
        return CalificacionResponse.builder()
                .id(c.getId())
                .citaId(c.getCita() != null ? c.getCita().getId() : null)
                .clienteNombre(c.getCita() != null ? c.getCita().getNombreCliente() : "Cliente")
                .barberoId(c.getCita() != null && c.getCita().getBarbero() != null ? c.getCita().getBarbero().getId() : null)
                .barberoNombre(c.getCita() != null && c.getCita().getBarbero() != null && c.getCita().getBarbero().getUser() != null
                        ? c.getCita().getBarbero().getUser().getNombre() : "Barbero")
                .puntuacion(c.getPuntuacion())
                .comentario(c.getComentario())
                .fecha(c.getFecha())
                .build();
    }
}
