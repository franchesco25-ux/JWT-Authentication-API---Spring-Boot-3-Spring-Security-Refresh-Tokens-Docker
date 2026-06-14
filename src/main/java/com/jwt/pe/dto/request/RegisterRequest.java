package com.jwt.pe.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RegisterRequest(
        @NotBlank
        @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$", message = "El nombre no puede contener números ni caracteres especiales")
        String username,
        @NotBlank(message = "contraseña no debe de estar en blanco")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "la contraseña debe contener mayusculas y caracteres especiales")
        String password,
        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9._%+-]+@(gmail|hotmail)\\.com$", message = "Solo se permite Gmail o outlook")
        String email
) {
}
