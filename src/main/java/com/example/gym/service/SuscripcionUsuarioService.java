package com.example.gym.service;

import com.example.gym.dto.ContratarPlanRequestDTO;
import com.example.gym.dto.SuscripcionResponseDTO;

import java.util.List;
import java.util.Optional;

public interface SuscripcionUsuarioService {

    SuscripcionResponseDTO contratarPlan(ContratarPlanRequestDTO contratarPlanRequestDto);

    SuscripcionResponseDTO cancelarSuscripcion(Long suscripcionId);

    SuscripcionResponseDTO renovarSuscripcion(Long suscripcionId);

    Optional<SuscripcionResponseDTO> obtenerSuscripcionActiva(Long usuarioId);

    List<SuscripcionResponseDTO> listarHistorialPorUsuario(Long usuarioId);

    boolean tieneSuscripcionActiva(Long usuarioId);

    int procesarCaducidades();
}
