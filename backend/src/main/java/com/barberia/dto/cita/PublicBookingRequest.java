package com.barberia.dto.cita;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class PublicBookingRequest {

    @NotBlank(message = "El nombre del cliente es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String nombreCliente;

    @Pattern(
            regexp = "^([a-zA-Z0-9_\\-\\.]+)@([a-zA-Z0-9_\\-\\.]+)\\.([a-zA-Z]{2,5})$|^$",
            message = "El formato de correo electrónico es inválido"
    )
    private String emailCliente;

    @NotBlank(message = "El número de teléfono o WhatsApp es obligatorio")
    @Pattern(
            regexp = "^\\+?[0-9]{7,15}$",
            message = "El formato de teléfono es inválido. Debe contener entre 7 y 15 dígitos."
    )
    private String telefonoCliente;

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
