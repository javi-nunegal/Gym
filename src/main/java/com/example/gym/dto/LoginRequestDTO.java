package com.example.gym.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginRequestDTO {

    @NotBlank(message = "El DNI es obligatorio para iniciar sesión")
    private String dni;

    @NotBlank(message = "La contraseña es obligatoria")
    private String password;
}
