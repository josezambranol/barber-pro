package com.barberia.dto.cita;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CancelarCitaTokenRequest {

    @NotBlank(message = "El motivo de la cancelación es obligatorio")
    @Size(min = 3, max = 500, message = "El motivo debe tener entre 3 y 500 caracteres")
    private String motivo;
}
