package com.example.gym.entity;

import com.example.gym.entity.enums.CicloPlan;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Audited
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "plan_suscripciones")
public class PlanSuscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CicloPlan ciclo;

    private boolean accesoSala;

    private boolean accesoClases;

    private LocalDateTime horaInicio; // null = sin restricción

    private LocalDateTime horaFin;    // null = sin restricción

    @Builder.Default
    private boolean activo = true;
}
