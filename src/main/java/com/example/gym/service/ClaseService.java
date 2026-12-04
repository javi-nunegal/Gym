package com.example.gym.service;

import com.example.gym.dto.ActividadResponseDTO;
import com.example.gym.dto.ClaseRequestDTO;
import com.example.gym.dto.ClaseResponseDTO;
import com.example.gym.dto.InstructorResponseDTO;
import com.example.gym.dto.SalaResponseDTO;

import java.util.List;

public interface ClaseService {

    List<ClaseResponseDTO> listarProximas();

    List<ClaseResponseDTO> listarTodas();

    ClaseResponseDTO crearClase(ClaseRequestDTO claseRequestDto);

    void eliminarClase(Long id);

    List<ActividadResponseDTO> listarActividades();

    List<SalaResponseDTO> listarSalas();

    List<InstructorResponseDTO> listarInstructoresActivos();
}
