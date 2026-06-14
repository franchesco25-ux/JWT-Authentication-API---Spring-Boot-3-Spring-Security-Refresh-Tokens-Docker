package com.jwt.pe.dto.request;

import jakarta.validation.constraints.NotBlank;


public record RefreshTokenRequest(
        @NotBlank(message = "el campo no puede estar en blanco")
        String token) {
}
