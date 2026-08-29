package com.barberia.dto.cita;

import com.barberia.model.enums.EstadoCita;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateEstadoCitaRequest {

    @NotNull(message = "El nuevo estado de la cita es obligatorio")
    private EstadoCita estado;

    private String motivoCancelacion;
}
