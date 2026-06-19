package com.jwt.pe.service;

import com.jwt.pe.exceptions.RefreshTokenExpiredException;
import com.jwt.pe.model.RefreshToken;
import com.jwt.pe.model.User;
import com.jwt.pe.repository.RefreshTokenRepository;
import com.jwt.pe.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;

    private final CustomUserDetailsService customUserDetailsService;

    public String generateRefreshToken(String username){
        User user = (User) customUserDetailsService.loadUserByUsername(username);
        Optional<RefreshToken> byUser = findByUser(user);
        if (byUser.isPresent()) {
            RefreshToken existingToken = byUser.get();
            if (verifyExpiration(existingToken) != null) {
                return existingToken.getToken();
            }
        }
        String token = UUID.randomUUID().toString();
        long expiredDate = 600000;
        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(token)
                .dateExpired(Instant.now().plusMillis(expiredDate))
                .build();
        refreshTokenRepository.save(refreshToken);
        return token;
    }

    private Optional<RefreshToken> findByUser(User user){
        return refreshTokenRepository.findByUser(user);
    }

    public Optional<RefreshToken> findByToken(String token){
        return refreshTokenRepository.findByToken(token);
    }

    public RefreshToken verifyExpiration(RefreshToken token){
        if(token.getDateExpired().compareTo(Instant.now())<0){
            refreshTokenRepository.deleteByToken(token.getToken());
            throw new RefreshTokenExpiredException("token expirado");
        }
        return token;
    }
}
