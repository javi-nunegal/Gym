package com.example.gym.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstructorResponseDTO {

    private Long id;
    private String nombre;
    private String telefono;
    private String especialidades;
    private boolean activo;
}
