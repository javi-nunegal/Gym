package com.example.gym.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagoRegistroRequestDTO {

    @NotNull(message = "El ID de usuario es obligatorio")
    private Long usuarioId;

    private Long suscripcionId;

    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser superior a 0")
    private BigDecimal cantidad;

    @NotBlank(message = "El concepto del pago es obligatorio")
    private String concepto;
}
