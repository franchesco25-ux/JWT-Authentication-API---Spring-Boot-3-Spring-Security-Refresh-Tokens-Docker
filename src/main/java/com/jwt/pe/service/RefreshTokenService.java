package com.jwt.pe.service;

import com.jwt.pe.exceptions.RefreshTokenExpiredException;
import com.jwt.pe.model.RefreshToken;
import com.jwt.pe.model.User;
import com.jwt.pe.repository.RefreshTokenRepository;
import com.jwt.pe.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final CustomUserDetailsService customUserDetailsService;
    private final RefreshTokenRepository refreshTokenRepository;

    public String extractToken(String username){
        String token = UUID.randomUUID().toString();
        long expiredDate = 600000;
        User user = (User) customUserDetailsService.loadUserByUsername(username);
        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(token)
                .dateExpired(Instant.now().plusMillis(expiredDate))
                .build();
        refreshTokenRepository.save(refreshToken);
        return token;
    }

    public Optional<RefreshToken> findByToken(String token){
        return refreshTokenRepository.findByToken(token);
    }

    public RefreshToken verifyExpiration(RefreshToken token){
        if(token.getDateExpired().compareTo(Instant.now())<=0){
            refreshTokenRepository.delete(token);
            throw new RefreshTokenExpiredException("token expirado");
        }
        return token;
    }

    public String extractTokenFromUser(String username){
        RefreshToken refreshToken = findTokenFromUser(username);
        verifyExpiration(refreshToken);
        return refreshToken.getToken();
    }

    private RefreshToken findTokenFromUser(String username){
        return refreshTokenRepository.findByUser_Username(username).orElseThrow(()-> new UsernameNotFoundException("usuario no encontrado"));
    }
}
