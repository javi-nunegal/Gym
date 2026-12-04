package com.example.gym.service.impl;

import com.example.gym.dto.PlanRequestDTO;
import com.example.gym.dto.PlanResponseDTO;
import com.example.gym.entity.PlanSuscripcion;
import com.example.gym.entity.enums.CicloPlan;
import com.example.gym.exception.ResourceNotFoundException;
import com.example.gym.mapper.PlanSuscripcionMapper;
import com.example.gym.repository.PlanSuscripcionRepository;
import com.example.gym.service.PlanSuscripcionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanSuscripcionServiceImpl implements PlanSuscripcionService {

    private final PlanSuscripcionRepository planRepository;
    private final PlanSuscripcionMapper planMapper;

    @Override
    @Transactional(readOnly = true)
    public List<PlanResponseDTO> listarTodos() {
        return planMapper.toResponseDTOList(planRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanResponseDTO> listarActivos() {
        return planMapper.toResponseDTOList(planRepository.findByActivoTrue());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanResponseDTO> listarPorCiclo(CicloPlan ciclo) {
        return planMapper.toResponseDTOList(planRepository.findByCicloAndActivoTrue(ciclo));
    }

    @Override
    @Transactional(readOnly = true)
    public PlanResponseDTO obtenerPorId(Long id) {
        return planMapper.toResponseDTO(buscarPlanPorId(id));
    }

    @Override
    @Transactional
    public PlanResponseDTO crearPlan(PlanRequestDTO planRequestDto) {
        PlanSuscripcion plan = planMapper.toEntity(planRequestDto);
        PlanSuscripcion guardado = planRepository.save(plan);
        return planMapper.toResponseDTO(guardado);
    }

    @Override
    @Transactional
    public PlanResponseDTO actualizarPlan(Long id, PlanRequestDTO planRequestDto) {
        PlanSuscripcion planExistente = buscarPlanPorId(id);

        planExistente.setNombre(planRequestDto.getNombre());
        planExistente.setPrecio(planRequestDto.getPrecio());
        planExistente.setCiclo(planRequestDto.getCiclo());
        planExistente.setAccesoSala(planRequestDto.isAccesoSala());
        planExistente.setAccesoClases(planRequestDto.isAccesoClases());
        planExistente.setHoraInicio(planRequestDto.getHoraInicio());
        planExistente.setHoraFin(planRequestDto.getHoraFin());

        PlanSuscripcion actualizado = planRepository.save(planExistente);
        return planMapper.toResponseDTO(actualizado);
    }

    @Override
    @Transactional
    public void activarPlan(Long id) {
        PlanSuscripcion plan = buscarPlanPorId(id);
        plan.setActivo(true);
        planRepository.save(plan);
    }

    @Override
    @Transactional
    public void desactivarPlan(Long id) {
        PlanSuscripcion plan = buscarPlanPorId(id);
        plan.setActivo(false);
        planRepository.save(plan);
    }

    private PlanSuscripcion buscarPlanPorId(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plan de suscripción no encontrado con id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean permiteAccesoEnHorario(Long planId, LocalDateTime fechaHora) {
        PlanSuscripcion plan = buscarPlanPorId(planId);
        if (plan.getHoraInicio() == null || plan.getHoraFin() == null) {
            return true; // Sin restricción horaria (acceso total)
        }
        LocalTime horaActual = fechaHora.toLocalTime();
        LocalTime inicio = plan.getHoraInicio().toLocalTime();
        LocalTime fin = plan.getHoraFin().toLocalTime();

        return !horaActual.isBefore(inicio) && !horaActual.isAfter(fin);
    }
}
