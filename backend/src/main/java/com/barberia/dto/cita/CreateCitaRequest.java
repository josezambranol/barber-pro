package com.barberia.dto.cita;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class CreateCitaRequest {

    @NotNull(message = "El ID del barbero es obligatorio")
    private Long barberoId;

    @NotNull(message = "El ID del servicio es obligatorio")
    private Long servicioId;

    @NotNull(message = "La fecha de la cita es obligatoria")
    @FutureOrPresent(message = "La fecha de la cita debe ser hoy o una fecha futura")
    private LocalDate fecha;

    @NotNull(message = "La hora de la cita es obligatoria")
    private LocalTime hora;

    @Size(max = 500, message = "Las notas no pueden exceder 500 caracteres")
    private String notasCliente;
}
