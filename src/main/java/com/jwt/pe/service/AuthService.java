package com.jwt.pe.service;

import com.jwt.pe.dto.AuthResponse;
import com.jwt.pe.dto.request.LoginRequest;
import com.jwt.pe.dto.request.RefreshTokenRequest;
import com.jwt.pe.dto.request.RegisterRequest;
import com.jwt.pe.model.RefreshToken;
import com.jwt.pe.model.User;
import com.jwt.pe.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final CustomUserDetailsService customUserDetailsService;

    private final UserRepository userRepository;

    private final JwtService jwtService;

    private final RefreshTokenService refreshTokenService;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest registerRequest) {
        User user = User.builder()
                .email(registerRequest.email())
                .password(passwordEncoder.encode(registerRequest.password()))
                .username(registerRequest.username())
                .build();

        userRepository.save(user);
        return AuthResponse.builder()
                .token(jwtService.getToken(user))
                .refreshToken(refreshTokenService.extractToken(user.getUsername()))
                .build();
    }

    public AuthResponse login(LoginRequest loginRequest) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.username(), loginRequest.password()));
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(loginRequest.username());
        String token = jwtService.getToken(userDetails);
        return AuthResponse.builder()
                .token(token)
                .refreshToken(refreshTokenService.extractTokenFromUser(userDetails.getUsername()))
                .build();
    }

    public AuthResponse refreshToken(RefreshTokenRequest refreshTokenRequest){
        return refreshTokenService.findByToken(refreshTokenRequest.token())
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user->{
                    String authToken = jwtService.getToken(user);
                    return AuthResponse.builder()
                            .token(authToken)
                            .refreshToken(refreshTokenRequest.token())
                            .build();
                }).orElseThrow();
    }
}
