package com.jwt.pe.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jwt.pe.configuration.SecConfig;
import com.jwt.pe.dto.AuthResponse;
import com.jwt.pe.dto.request.LoginRequest;
import com.jwt.pe.dto.request.RefreshTokenRequest;
import com.jwt.pe.dto.request.RegisterRequest;
import com.jwt.pe.entry.RestAccessDeniedHandler;
import com.jwt.pe.entry.RestAuthenticationEntryPoint;
import com.jwt.pe.filter.JwtFilter;
import com.jwt.pe.service.AuthService;
import com.jwt.pe.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthenticationController.class)
@Import(SecConfig.class)
public class AuthenticationControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    private JwtFilter jwtFilter;

    @MockitoBean
    private AuthService authService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private RestAccessDeniedHandler accessDeniedHandler;

    @MockitoBean
    private RestAuthenticationEntryPoint authenticationEntryPoint;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @BeforeEach
    void setUp() throws Exception {
        Mockito.doAnswer(invocation -> {
            ServletRequest request = invocation.getArgument(0);
            ServletResponse response = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(request, response);
            return null;
        }).when(jwtFilter).doFilter(Mockito.any(), Mockito.any(), Mockito.any());
    }


    @Test
    @WithMockUser
    void testCreateUser() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest("user", "A123*", "fernando@gmail.com");

        AuthResponse authResponse = AuthResponse.builder()
                .token(UUID.randomUUID().toString())
                .refreshToken(UUID.randomUUID().toString())
                .build();

        Mockito.when(authService.register(ArgumentMatchers.any(RegisterRequest.class))).thenReturn(authResponse);

        mockMvc.perform(post("/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(authResponse.getToken()))
                .andExpect(jsonPath("$.refreshToken").value(authResponse.getRefreshToken()));
    }

    @Test
    @WithMockUser
    void testLogin() throws Exception {
        LoginRequest loginRequest = new LoginRequest("user", "A123*");

        AuthResponse authResponse = AuthResponse.builder()
                .token(UUID.randomUUID().toString())
                .refreshToken(UUID.randomUUID().toString())
                .build();

        Mockito.when(authService.login(ArgumentMatchers.any(LoginRequest.class))).thenReturn(authResponse);

        mockMvc.perform(post("/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(authResponse.getToken()))
                .andExpect(jsonPath("$.refreshToken").value(authResponse.getRefreshToken()));
    }

    @Test
    @WithMockUser
    void testRefreshToken() throws Exception {
        String token = UUID.randomUUID().toString();
        String refreshToken = UUID.randomUUID().toString();
        RefreshTokenRequest refreshTokenRequest = new RefreshTokenRequest(token);

        AuthResponse authResponse = AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .build();

        Mockito.when(authService.refreshToken(Mockito.any(RefreshTokenRequest.class))).thenReturn(authResponse);

        mockMvc.perform(post("/auth/refresh")
                        .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(refreshTokenRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(authResponse.getToken()))
                .andExpect(jsonPath("$.refreshToken").value(authResponse.getRefreshToken()));
    }
}