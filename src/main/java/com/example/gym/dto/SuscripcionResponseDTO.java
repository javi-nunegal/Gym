package com.example.gym.dto;

import com.example.gym.entity.enums.EstadoSuscripcion;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SuscripcionResponseDTO {

    private Long id;
    private Long usuarioId;
    private String nombreUsuario;
    private Long planId;
    private String nombrePlan;
    private EstadoSuscripcion estado;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
}
