package com.example.gym.dto;

import com.example.gym.entity.enums.CicloPlan;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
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
public class PlanRequestDTO {

    @NotBlank(message = "El nombre del plan es obligatorio")
    @Size(max = 100, message = "El nombre del plan no puede superar los 100 caracteres")
    private String nombre;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser superior a 0")
    private BigDecimal precio;

    @NotNull(message = "El ciclo de facturación es obligatorio")
    private CicloPlan ciclo;

    private boolean accesoSala;

    private boolean accesoClases;

    private LocalDateTime horaInicio;

    private LocalDateTime horaFin;

    @Builder.Default
    private boolean activo = true;
}
