package com.example.gym.entity;


import com.example.gym.entity.enums.EstadoSuscripcion;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.hibernate.envers.Audited;

import java.time.LocalDateTime;
@Data
@Entity
@Audited
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "suscripcion_usuario")
public class SuscripcionUsuario {

    @Id
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private PlanSuscripcion plan;

    @Enumerated(EnumType.STRING)
    private EstadoSuscripcion estado;

    private LocalDateTime fechaInicio;

    private LocalDateTime fechaFin;
}
