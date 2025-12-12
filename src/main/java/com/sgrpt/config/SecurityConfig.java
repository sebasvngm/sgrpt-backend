// src/main/java/com/sgrpt/config/SecurityConfig.java
package com.sgrpt.config;

// =======================================================
// 1. IMPORTACIONES DE SPRING CORE Y CONTEXTO
// =======================================================
import org.springframework.context.annotation.Bean; // Para @Bean
import org.springframework.context.annotation.Configuration; // Para @Configuration

// =======================================================
// 2. IMPORTACIONES DE SPRING SECURITY
// =======================================================
import org.springframework.security.authentication.AuthenticationManager; // Para AuthenticationManager
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration; // Para AuthenticationConfiguration
import org.springframework.security.config.annotation.web.builders.HttpSecurity; // Para HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity; // Para @EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy; // Para SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // Para BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder; // Para PasswordEncoder
import org.springframework.security.web.SecurityFilterChain; // Para SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter; // Para UsernamePasswordAuthenticationFilter

// =======================================================
// 3. IMPORTACIONES DE LOMBOK Y COMPONENTES LOCALES
// =======================================================
import com.sgrpt.security.JwtAuthenticationFilter; // Tu filtro personalizado
import lombok.RequiredArgsConstructor; // Para @RequiredArgsConstructor (de Lombok)

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    
    // 1. Define el encriptador de contraseñas
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 2. Define el gestor de autenticación
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // 3. Define la cadena de filtros de seguridad
    @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. Deshabilitar CSRF (esenciales para APIs REST)
            .csrf(csrf -> csrf.disable())

            // 2. Configurar Autorización de peticiones
            .authorizeHttpRequests(auth -> auth
                // 💡 CLAVE: Permitir acceso a todas las rutas bajo /api/v1/auth/
                .requestMatchers("/api/v1/auth/**").permitAll() 
                // 💡 CLAVE: Todas las demás rutas requieren autenticación
                .anyRequest().authenticated()
            )

            // 3. Configurar la gestión de sesiones
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // 4. Añadir el filtro JWT antes del filtro de autenticación por usuario/contraseña
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}