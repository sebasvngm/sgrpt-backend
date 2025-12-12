// src/main/java/com/sgrpt/dto/RegisterRequest.java
package com.sgrpt.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RegisterRequest {
    
    @NotBlank(message = "El email es obligatorio.")
    @Email(message = "Formato de email inválido.")
    private String email;
    
    @NotBlank(message = "La contraseña es obligatoria.")
    private String password;
    
    @NotBlank(message = "El nombre es obligatorio.")
    private String name;
    
    // NOTA: Para este ejemplo simple, usamos 'name', pero solo guardamos email y password en User.
}