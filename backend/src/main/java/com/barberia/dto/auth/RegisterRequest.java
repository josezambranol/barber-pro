package com.barberia.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String nombre;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato de correo electrónico es inválido")
    @Size(max = 150, message = "El email no puede exceder 150 caracteres")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Pattern(
            regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!._\\-*]).{8,64}$",
            message = "La contraseña debe tener entre 8 y 64 caracteres, e incluir al menos una letra mayúscula, una minúscula, un número y un carácter especial"
    )
    private String password;

    @Pattern(
            regexp = "^(\\+?[0-9]{7,15})?$",
            message = "El formato de teléfono es inválido"
    )
    private String telefono;
}
