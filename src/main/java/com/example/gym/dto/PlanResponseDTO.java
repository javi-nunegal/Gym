package com.example.gym.dto;

import com.example.gym.entity.enums.CicloPlan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlanResponseDTO {

    private Long id;
    private String nombre;
    private BigDecimal precio;
    private CicloPlan ciclo;
    private boolean accesoSala;
    private boolean accesoClases;
    private LocalDateTime horaInicio;
    private LocalDateTime horaFin;
    private boolean activo;
}
