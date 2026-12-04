package com.example.gym.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActividadResponseDTO {

    private Long id;
    private String nombre;
    private String descripcion;
    private Integer duracion;
}
