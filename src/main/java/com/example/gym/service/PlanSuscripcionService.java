package com.example.gym.service;

import com.example.gym.dto.PlanRequestDTO;
import com.example.gym.dto.PlanResponseDTO;
import com.example.gym.entity.enums.CicloPlan;

import java.time.LocalDateTime;
import java.util.List;

public interface PlanSuscripcionService {

    List<PlanResponseDTO> listarTodos();

    List<PlanResponseDTO> listarActivos();

    List<PlanResponseDTO> listarPorCiclo(CicloPlan ciclo);

    PlanResponseDTO obtenerPorId(Long id);

    PlanResponseDTO crearPlan(PlanRequestDTO planRequestDto);

    PlanResponseDTO actualizarPlan(Long id, PlanRequestDTO planRequestDto);

    void activarPlan(Long id);

    void desactivarPlan(Long id);

    boolean permiteAccesoEnHorario(Long planId, LocalDateTime fechaHora);
}
