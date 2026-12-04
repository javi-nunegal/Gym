package com.example.gym.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaseResponseDTO {

    private Long id;
    private Long actividadId;
    private String nombreActividad;
    private String descripcionActividad;
    private Integer duracionMinutos;
    private Long salaId;
    private String nombreSala;
    private Long instructorId;
    private String nombreInstructor;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private Integer capacidad;
    private long plazasOcupadas;
    private long enEspera;

    public long getPlazasDisponibles() {
        return Math.max(0L, (capacidad != null ? capacidad : 0L) - plazasOcupadas);
    }
}
