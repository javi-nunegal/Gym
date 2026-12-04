package com.example.gym.dto;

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
public class PagoResponseDTO {

    private Long id;
    private Long usuarioId;
    private String nombreUsuario;
    private Long suscripcionId;
    private BigDecimal cantidad;
    private String concepto;
    private LocalDateTime fechaPago;
}
