package com.example.gym.dto;

import com.example.gym.entity.enums.EstadoReserva;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservaResponseDTO {

    private Long id;
    private Long claseId;
    private String nombreActividad;
    private String nombreSala;
    private String nombreInstructor;
    private LocalDateTime fechaInicioClase;
    private LocalDateTime fechaFinClase;
    private Long usuarioId;
    private String nombreUsuario;
    private LocalDateTime fechaCreacion;
    private EstadoReserva estado;
}
