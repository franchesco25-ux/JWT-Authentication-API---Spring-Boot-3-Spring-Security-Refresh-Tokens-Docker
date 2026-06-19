package com.jwt.pe.service;

import com.jwt.pe.exceptions.RefreshTokenExpiredException;
import com.jwt.pe.model.RefreshToken;
import com.jwt.pe.model.User;
import com.jwt.pe.repository.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RefreshTokenServiceTest {

    @Mock
    RefreshTokenRepository refreshTokenRepository;

    @Mock
    CustomUserDetailsService customUserDetailsService;

    @InjectMocks
    RefreshTokenService refreshTokenService;

    String token = UUID.randomUUID().toString();

    RefreshToken refreshToken;
    static User user;

    @BeforeAll
    static void initAll(){
        user = User.builder()
                .username("franchesco")
                .password("leonperico123/")
                .email("fernando245@hotmail.com")
                .build();
    }

    @BeforeEach
    void init(){
        refreshToken = RefreshToken.builder()
                .token(token)
                .user(user)
                .dateExpired(Instant.now().plusMillis(10000))
                .build();
    }


    @Test
    void register(){
        when(customUserDetailsService.loadUserByUsername(user.getUsername())).thenReturn(user);
        refreshTokenService.generateRefreshToken(user.getUsername());
        verify(refreshTokenRepository, times(1)).save(Mockito.any(RefreshToken.class));
    }

    @Test
    void testfindByToken(){
        when(refreshTokenRepository.findByToken(refreshToken.getToken())).thenReturn(Optional.of(refreshToken));
        Optional<RefreshToken> findToken = refreshTokenService.findByToken(refreshToken.getToken());
        assertThat(findToken.get()).extracting("token").isEqualTo(refreshToken.getToken());
    }

    @Test
    void testVerifyExpiration(){
        RefreshToken refresh = refreshTokenService.verifyExpiration(refreshToken);
        assertThat(refresh.getDateExpired()).isAfter(Instant.now());
    }

    @Test
    void testVerifyExpirationThrowsException(){
        refreshToken.setDateExpired(Instant.now());
        RefreshTokenExpiredException refreshTokenExpiredException = assertThrows(RefreshTokenExpiredException.class, () -> refreshTokenService.verifyExpiration(refreshToken));
        verify(refreshTokenRepository, times(1)).delete(refreshToken);
        assertEquals("token expirado", refreshTokenExpiredException.getMessage());
    }

    /*
    @Test
    void testExtractTokenFromUser(){
        refreshToken.setToken("8c0b05e3-2d06-4cd6-8173-abf694e34202");
        when(refreshTokenRepository.findByUser_Username(String.valueOf(refreshToken.getUser()))).thenReturn(Optional.of(refreshToken));
        String token = refreshTokenService.extractTokenFromUser(String.valueOf(refreshToken.getUser()));
        assertThat(token).contains("8c0b05e3-2d06-4cd6-8173-abf694e34202");
    }
    */

}
