// src/main/java/com/sgrpt/dto/AuthResponse.java
package com.sgrpt.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponse {
    
    private String token;
    private String message;
}