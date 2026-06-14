package com.jwt.pe.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LoginRequest(
        @NotBlank
        String username,
        @NotBlank(message = "contraseña no debe de estar en blanco")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$")
        String password
) {
}
