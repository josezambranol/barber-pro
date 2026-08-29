package com.barberia.dto.auth;

import com.barberia.model.enums.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChangeRoleRequest {

    @NotNull(message = "El nuevo rol es obligatorio")
    private Role rol;
}
