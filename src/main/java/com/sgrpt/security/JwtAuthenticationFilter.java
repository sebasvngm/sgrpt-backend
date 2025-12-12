// src/main/java/com/sgrpt/security/JwtAuthenticationFilter.java
package com.sgrpt.security;

// ... (Importaciones) ...

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException; // Aunque no es de Jakarta, se usa en el método doFilterInternal

// =======================================================
// 2. IMPORTACIONES DE SPRING SECURITY
// =======================================================
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter; // Para la clase base del filtro

// =======================================================
// 3. IMPORTACIONES DE SPRING Y LOMBOK (Utilidades)
// =======================================================
import org.springframework.stereotype.Component; // Para @Component
import org.springframework.util.StringUtils; // Para StringUtils.hasText()
import lombok.RequiredArgsConstructor; // Para @RequiredArgsConstructor (de Lombok)

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final UserDetailsServiceImpl userDetailsService;

    // 💡 SOLUCIÓN CLAVE: Este método evita que el filtro se ejecute en rutas públicas.
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        // Ignorar todas las rutas que comiencen con /api/v1/auth
        //return request.getServletPath().startsWith("/api/v1/auth");
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String token = getJwtFromRequest(request);

        if (StringUtils.hasText(token) && tokenProvider.validateToken(token)) {
            String username = tokenProvider.getUsernameFromJwt(token);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities()
            );

            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }

    // Método de utilidad para extraer el JWT del encabezado
    private String getJwtFromRequest(HttpServletRequest request) {
        // ... (Tu lógica para extraer "Bearer <token>") ...
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}