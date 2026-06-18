package com.edu.plataforma.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChangePasswordRequest {
    @NotBlank(message = "La contrase\u00f1a actual es obligatoria")
    private String oldPassword;

    @NotBlank(message = "La nueva contrase\u00f1a es obligatoria")
    @Size(min = 6, message = "La nueva contrase\u00f1a debe tener al menos 6 caracteres")
    private String newPassword;
}
