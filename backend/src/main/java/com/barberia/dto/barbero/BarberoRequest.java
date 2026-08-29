package com.barberia.dto.barbero;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BarberoRequest {

    @NotNull(message = "El ID de usuario asociado es obligatorio")
    private Long usuarioId;

    @NotBlank(message = "La especialidad es obligatoria")
    @Size(min = 3, max = 150, message = "La especialidad debe tener entre 3 y 150 caracteres")
    private String especialidad;

    @Size(max = 1000, message = "La biografía no puede exceder los 1000 caracteres")
    private String biografia;

    private String fotoUrl;
}
