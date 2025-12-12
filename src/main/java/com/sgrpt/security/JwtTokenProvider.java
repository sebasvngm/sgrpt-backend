// src/main/java/com/sgrpt/security/JwtTokenProvider.java
package com.sgrpt.security;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
// 💡 QUITAMOS java.security.Key (porque SecretKey lo implementa)
import java.util.Date;
import java.nio.charset.StandardCharsets;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey; // Mantén este import

@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    // 💡 CAMBIO CLAVE 1: El método ahora devuelve SecretKey, no Key.
    private SecretKey getSigningKey() {
        // Keys.hmacShaKeyFor() devuelve un SecretKey, por lo que esto es correcto.
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    // Genera el token JWT (Sin cambios aquí)
    public String generateToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);
        
        // La llamada a getSigningKey() ahora pasa SecretKey directamente
        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey()) 
                .compact();
    }

    // Obtiene el username (email) a partir del token (Sin cambios en la lógica interna)
    public String getUsernameFromJwt(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey()) // verifyWith ahora acepta SecretKey directamente
                .build()
                .parseSignedClaims(token) 
                .getPayload();
        return claims.getSubject();
    }

    // Valida el token (Sin cambios en la lógica interna)
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                .verifyWith(getSigningKey()) // verifyWith ahora acepta SecretKey directamente
                .build()
                .parseSignedClaims(token);
            return true;
        } catch (Exception ex) {
            // Manejar excepciones de token inválido, expirado, etc.
            return false;
        }
    }
}