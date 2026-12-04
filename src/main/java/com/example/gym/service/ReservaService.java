package com.example.gym.service;

import com.example.gym.dto.ReservaResponseDTO;

import java.util.List;

public interface ReservaService {

    ReservaResponseDTO reservarClase(Long claseId, Long usuarioId);

    ReservaResponseDTO cancelarReserva(Long reservaId, Long usuarioId);

    List<ReservaResponseDTO> listarReservasPorUsuario(Long usuarioId);
}
