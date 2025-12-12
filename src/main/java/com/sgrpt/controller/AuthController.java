// src/main/java/com/sgrpt/controller/AuthController.java
package com.sgrpt.controller;

import com.sgrpt.dto.AuthResponse;
import com.sgrpt.dto.RegisterRequest;
import com.sgrpt.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth") // Mapeo de la ruta base, coincidiendo con SecurityConfig
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register") // Ruta completa: POST /api/v1/auth/register
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        
        try {
            AuthResponse response = authService.register(request);
            // Si tiene éxito, devolvemos 201 Created
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            // Manejar error si el email ya existe
            return new ResponseEntity<>(AuthResponse.builder().message(e.getMessage()).build(), HttpStatus.BAD_REQUEST);
        }
    }
}