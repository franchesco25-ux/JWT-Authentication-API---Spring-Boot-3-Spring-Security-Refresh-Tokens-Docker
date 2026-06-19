package com.jwt.pe.dto;

import lombok.*;

@Builder
@Data
@Getter

@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    String token;
    String refreshToken;
}
