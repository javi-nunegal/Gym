package com.example.gym.service;

import com.example.gym.dto.AccesoRegistroRequestDTO;
import com.example.gym.dto.AccesoResponseDTO;
import com.example.gym.dto.AforoResponseDTO;

import java.time.LocalDateTime;
import java.util.List;

public interface AccesoService {

    AccesoResponseDTO registrarEntrada(AccesoRegistroRequestDTO accesoRegistroRequestDto);

    AccesoResponseDTO registrarSalida(AccesoRegistroRequestDTO accesoRegistroRequestDto);

    AforoResponseDTO obtenerAforoActual();

    List<AccesoResponseDTO> listarHistorialPorUsuario(Long usuarioId);

    List<AccesoResponseDTO> listarAccesosEntreFechas(LocalDateTime inicio, LocalDateTime fin);
}
