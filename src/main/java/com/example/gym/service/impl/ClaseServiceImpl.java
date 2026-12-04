package com.example.gym.service.impl;

import com.example.gym.dto.ActividadResponseDTO;
import com.example.gym.dto.ClaseRequestDTO;
import com.example.gym.dto.ClaseResponseDTO;
import com.example.gym.dto.InstructorResponseDTO;
import com.example.gym.dto.SalaResponseDTO;
import com.example.gym.entity.Actividad;
import com.example.gym.entity.Clase;
import com.example.gym.entity.Instructor;
import com.example.gym.entity.Sala;
import com.example.gym.entity.enums.EstadoReserva;
import com.example.gym.exception.BusinessRuleException;
import com.example.gym.exception.ResourceNotFoundException;
import com.example.gym.mapper.ClaseMapper;
import com.example.gym.repository.ActividadRepository;
import com.example.gym.repository.ClaseRepository;
import com.example.gym.repository.InstructorRepository;
import com.example.gym.repository.ReservaRepository;
import com.example.gym.repository.SalaRepository;
import com.example.gym.service.ClaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClaseServiceImpl implements ClaseService {

    private final ClaseRepository claseRepository;
    private final ActividadRepository actividadRepository;
    private final SalaRepository salaRepository;
    private final InstructorRepository instructorRepository;
    private final ReservaRepository reservaRepository;
    private final ClaseMapper claseMapper;

    private static final ZoneId ZONE_ID = ZoneId.systemDefault();

    @Override
    @Transactional(readOnly = true)
    public List<ClaseResponseDTO> listarProximas() {
        return claseRepository.findByFechaInicioAfterOrderByFechaInicioAsc(LocalDateTime.now(ZONE_ID))
                .stream()
                .map(this::mapearConOcupacion)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaseResponseDTO> listarTodas() {
        return claseRepository.findAllByOrderByFechaInicioAsc()
                .stream()
                .map(this::mapearConOcupacion)
                .toList();
    }

    @Override
    @Transactional
    public ClaseResponseDTO crearClase(ClaseRequestDTO claseRequestDto) {
        Actividad actividad = actividadRepository.findById(claseRequestDto.getActividadId())
                .orElseThrow(() -> new ResourceNotFoundException("Actividad no encontrada con id: " + claseRequestDto.getActividadId()));

        Sala sala = salaRepository.findById(claseRequestDto.getSalaId())
                .orElseThrow(() -> new ResourceNotFoundException("Sala no encontrada con id: " + claseRequestDto.getSalaId()));

        Instructor instructor = instructorRepository.findById(claseRequestDto.getInstructorId())
                .orElseThrow(() -> new ResourceNotFoundException("Instructor no encontrado con id: " + claseRequestDto.getInstructorId()));

        if (!instructor.isActivo()) {
            throw new BusinessRuleException("El instructor seleccionado no está activo");
        }

        if (claseRequestDto.getCapacidad() > sala.getCapacidadTotal()) {
            throw new BusinessRuleException("La capacidad de la clase (" + claseRequestDto.getCapacidad()
                    + ") supera el aforo máximo de la sala '" + sala.getNombre() + "' (" + sala.getCapacidadTotal() + ")");
        }

        LocalDateTime fechaInicio = claseRequestDto.getFechaInicio();
        LocalDateTime fechaFin = fechaInicio.plusMinutes(actividad.getDuracion());

        Clase clase = Clase.builder()
                .actividad(actividad)
                .sala(sala)
                .instructor(instructor)
                .fechaInicio(fechaInicio)
                .fechaFin(fechaFin)
                .capacidad(claseRequestDto.getCapacidad())
                .build();

        Clase guardada = claseRepository.save(clase);
        return mapearConOcupacion(guardada);
    }

    @Override
    @Transactional
    public void eliminarClase(Long id) {
        if (!claseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Clase no encontrada con id: " + id);
        }
        claseRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActividadResponseDTO> listarActividades() {
        return claseMapper.toActividadResponseDTOList(actividadRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SalaResponseDTO> listarSalas() {
        return claseMapper.toSalaResponseDTOList(salaRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorResponseDTO> listarInstructoresActivos() {
        return claseMapper.toInstructorResponseDTOList(instructorRepository.findByActivoTrue());
    }

    private ClaseResponseDTO mapearConOcupacion(Clase clase) {
        ClaseResponseDTO dto = claseMapper.toResponseDTO(clase);
        dto.setPlazasOcupadas(reservaRepository.countByClaseIdAndEstado(clase.getId(), EstadoReserva.CONFIRMADA));
        dto.setEnEspera(reservaRepository.countByClaseIdAndEstado(clase.getId(), EstadoReserva.ESPERA));
        return dto;
    }
}
