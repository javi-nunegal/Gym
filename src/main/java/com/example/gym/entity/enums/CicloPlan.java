package com.example.gym.entity.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CicloPlan {
    MENSUAL(1),
    TRIMESTRAL(3),
    ANUAL(12);

    private final int meses;
}
