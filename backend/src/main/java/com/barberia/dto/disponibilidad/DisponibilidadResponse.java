package com.barberia.dto.disponibilidad;

import com.barberia.model.entity.Disponibilidad;
import com.barberia.model.enums.EstadoDisponibilidad;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DisponibilidadResponse {

    private Long id;
    private Long barberoId;
    private String barberoNombre;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private EstadoDisponibilidad estado;

    public static DisponibilidadResponse fromEntity(Disponibilidad d) {
        return DisponibilidadResponse.builder()
                .id(d.getId())
                .barberoId(d.getBarbero() != null ? d.getBarbero().getId() : null)
                .barberoNombre(d.getBarbero() != null && d.getBarbero().getUser() != null
                        ? d.getBarbero().getUser().getNombre() : "")
                .fecha(d.getFecha())
                .horaInicio(d.getHoraInicio())
                .horaFin(d.getHoraFin())
                .estado(d.getEstado())
                .build();
    }
}
