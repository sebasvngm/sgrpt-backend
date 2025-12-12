// src/main/java/com/sgrpt/service/AuthService.java
package com.sgrpt.service;

import com.sgrpt.dto.AuthResponse;
import com.sgrpt.dto.RegisterRequest;
import com.sgrpt.model.Role;
import com.sgrpt.model.User;
import com.sgrpt.repository.UserRepository;
import com.sgrpt.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthResponse register(RegisterRequest request) {
        // 1. Verificar si el email ya existe (para evitar duplicados)
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("El email ya está registrado.");
        }
        
        // 2. Crear el objeto User con la contraseña hasheada
        User user = User.builder()
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword())) // 💡 CLAVE: Hashear la contraseña
            .role(Role.USER) // Asignar un rol por defecto
            .build();
            
        // 3. Guardar en la base de datos
        userRepository.save(user);

        // 4. Generar el token JWT para el nuevo usuario
        String jwt = jwtTokenProvider.generateToken(user.getEmail()); 
        
        // 5. Devolver la respuesta
        return AuthResponse.builder()
                .token(jwt)
                .message("Registro de usuario exitoso.")
                .build();
    }
    
    // NOTA: Aquí iría el método 'login' o 'authenticate'
}