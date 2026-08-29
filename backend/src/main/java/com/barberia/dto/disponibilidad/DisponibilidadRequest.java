package com.barberia.dto.disponibilidad;

import com.barberia.model.enums.EstadoDisponibilidad;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class DisponibilidadRequest {

    @NotNull(message = "El ID del barbero es obligatorio")
    private Long barberoId;

    @NotNull(message = "La fecha es obligatoria")
    @FutureOrPresent(message = "La fecha debe ser hoy o una fecha futura")
    private LocalDate fecha;

    @NotNull(message = "La hora de inicio es obligatoria")
    private LocalTime horaInicio;

    @NotNull(message = "La hora de fin es obligatoria")
    private LocalTime horaFin;

    private EstadoDisponibilidad estado = EstadoDisponibilidad.DISPONIBLE;
}
