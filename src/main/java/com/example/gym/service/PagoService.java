package com.example.gym.service;

import com.example.gym.dto.PagoRegistroRequestDTO;
import com.example.gym.dto.PagoResponseDTO;

import java.time.LocalDateTime;
import java.util.List;

public interface PagoService {

    PagoResponseDTO registrarPago(PagoRegistroRequestDTO pagoRegistroRequestDto);

    List<PagoResponseDTO> listarHistorialPorUsuario(Long usuarioId);

    List<PagoResponseDTO> listarPorSuscripcion(Long suscripcionId);

    List<PagoResponseDTO> listarPagosEntreFechas(LocalDateTime inicio, LocalDateTime fin);
}
