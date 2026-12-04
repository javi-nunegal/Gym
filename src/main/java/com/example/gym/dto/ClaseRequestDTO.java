package com.example.gym.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaseRequestDTO {

    @NotNull(message = "La actividad es obligatoria")
    private Long actividadId;

    @NotNull(message = "La sala es obligatoria")
    private Long salaId;

    @NotNull(message = "El instructor es obligatorio")
    private Long instructorId;

    @NotNull(message = "La fecha y hora de inicio son obligatorias")
    private LocalDateTime fechaInicio;

    @NotNull(message = "La capacidad es obligatoria")
    @Positive(message = "La capacidad debe ser superior a 0")
    private Integer capacidad;
}
