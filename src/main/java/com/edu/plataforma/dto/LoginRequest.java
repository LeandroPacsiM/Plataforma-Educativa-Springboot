package com.edu.plataforma.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Formato de email inv\u00e1lido")
    private String email;

    @NotBlank(message = "La contrase\u00f1a es obligatoria")
    private String password;
}
