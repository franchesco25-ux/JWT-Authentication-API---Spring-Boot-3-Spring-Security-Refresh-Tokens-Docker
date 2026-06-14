package com.jwt.pe.service;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.security.SignatureException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.logging.Logger;

import io.jsonwebtoken.io.Decoders;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String SECRET_TOKEN;
    @Value("${jwt.expiration}")
    private Long TIME_EXPIRATION;

    public String getToken(UserDetails userDetails){
        return generateToken(new HashMap<>(), userDetails);
    }

    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails){
        return Jwts.builder()
                .signWith(getSigningKey())
                .setSubject(userDetails.getUsername())
                .setClaims(extraClaims)
                .setExpiration(new Date(System.currentTimeMillis() + TIME_EXPIRATION))
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .compact();
    }


    public boolean isValidateToken(String token, UserDetails userDetails) {
        final String user = extractUsernameFromToken(token);
        return (user.equals(userDetails.getUsername()) && !isExpiredToken(token));
    }

    public String extractUsernameFromToken(String token) {
        return extractAllClaims(token, Claims::getSubject);
    }

    public boolean isExpiredToken(String token){
        return extractExpiration(token).before(new Date());
    }

    public Date extractExpiration(String token){
        return extractAllClaims(token, Claims::getExpiration);
    }

    public <T> T extractAllClaims(String token, Function<Claims, T > claimsResolver){
        try {
            final Claims claims = getClaim(token);
            return claimsResolver.apply(claims);
        } catch (MalformedJwtException e){
            System.out.println("Token mal formado " + e.getMessage());
        } catch (ExpiredJwtException e){
            System.out.println("token expirado " + e.getMessage());
        } catch (UnsupportedJwtException e){
            System.out.println("token JWT no soportado " + e.getMessage());
        }
        return null;
    }

    private Claims getClaim(String token){
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    public Key getSigningKey(){
        byte [] keyByte = Decoders.BASE64.decode(SECRET_TOKEN);
        return Keys.hmacShaKeyFor(keyByte);
    }
}
