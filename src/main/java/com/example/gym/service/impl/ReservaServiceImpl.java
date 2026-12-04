package com.example.gym.service.impl;

import com.example.gym.dto.ReservaResponseDTO;
import com.example.gym.entity.Clase;
import com.example.gym.entity.PlanSuscripcion;
import com.example.gym.entity.Reserva;
import com.example.gym.entity.SuscripcionUsuario;
import com.example.gym.entity.enums.EstadoReserva;
import com.example.gym.entity.enums.EstadoSuscripcion;
import com.example.gym.exception.BusinessRuleException;
import com.example.gym.exception.ResourceNotFoundException;
import com.example.gym.mapper.ReservaMapper;
import com.example.gym.repository.ClaseRepository;
import com.example.gym.repository.ReservaRepository;
import com.example.gym.repository.SuscripcionUsuarioRepository;
import com.example.gym.service.PlanSuscripcionService;
import com.example.gym.service.ReservaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReservaServiceImpl implements ReservaService {

    private final ReservaRepository reservaRepository;
    private final ClaseRepository claseRepository;
    private final SuscripcionUsuarioRepository suscripcionRepository;
    private final PlanSuscripcionService planService;
    private final ReservaMapper reservaMapper;

    private static final ZoneId ZONE_ID = ZoneId.systemDefault();

    @Override
    @Transactional
    public ReservaResponseDTO reservarClase(Long claseId, Long usuarioId) {
        Clase clase = claseRepository.findById(claseId)
                .orElseThrow(() -> new ResourceNotFoundException("Clase no encontrada con id: " + claseId));

        LocalDateTime ahora = LocalDateTime.now(ZONE_ID);
        if (!clase.getFechaInicio().isAfter(ahora)) {
            throw new BusinessRuleException("No se puede reservar una clase que ya ha comenzado o finalizado");
        }

        // 1. Validar suscripción ACTIVA, vigente, con acceso a clases y dentro de franja horaria
        SuscripcionUsuario suscripcion = suscripcionRepository
                .findFirstByUsuarioIdAndEstadoOrderByFechaFinDesc(usuarioId, EstadoSuscripcion.ACTIVA)
                .orElseThrow(() -> new BusinessRuleException("Necesitas una suscripción activa para reservar clases dirigidas"));

        if (suscripcion.getFechaFin() != null && ahora.isAfter(suscripcion.getFechaFin())) {
            throw new BusinessRuleException("Tu suscripción ha caducado; renuévala para reservar clases");
        }

        PlanSuscripcion plan = suscripcion.getPlan();
        if (!plan.isAccesoClases()) {
            throw new BusinessRuleException("Tu plan actual ('" + plan.getNombre() + "') no incluye acceso a clases dirigidas");
        }

        if (!planService.permiteAccesoEnHorario(plan.getId(), clase.getFechaInicio())) {
            throw new BusinessRuleException("Tu plan '" + plan.getNombre() + "' no permite asistir a clases en ese horario");
        }

        // 2. Comprobar si ya existe reserva previa (reutilizando fila si estuvo cancelada)
        Optional<Reserva> existenteOpt = reservaRepository.findByClaseIdAndUsuarioId(claseId, usuarioId);
        if (existenteOpt.isPresent() && existenteOpt.get().getEstado() != EstadoReserva.CANCELADA) {
            throw new BusinessRuleException("Ya tienes una reserva activa o en lista de espera para esta clase");
        }

        // 3. Asignar CONFIRMADA si hay plaza o ESPERA si la clase está completa
        long confirmadas = reservaRepository.countByClaseIdAndEstado(claseId, EstadoReserva.CONFIRMADA);
        EstadoReserva estadoAsignado = confirmadas < clase.getCapacidad()
                ? EstadoReserva.CONFIRMADA
                : EstadoReserva.ESPERA;

        Reserva reserva = existenteOpt.orElseGet(Reserva::new);
        reserva.setClase(clase);
        reserva.setUsuario(suscripcion.getUsuario());
        reserva.setFechaCreacion(ahora);
        reserva.setEstado(estadoAsignado);

        Reserva guardada = reservaRepository.save(reserva);
        return reservaMapper.toResponseDTO(guardada);
    }

    @Override
    @Transactional
    public ReservaResponseDTO cancelarReserva(Long reservaId, Long usuarioId) {
        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada con id: " + reservaId));

        if (!reserva.getUsuario().getId().equals(usuarioId)) {
            throw new BusinessRuleException("No tienes permiso para cancelar esta reserva");
        }

        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new BusinessRuleException("La reserva ya se encuentra cancelada");
        }

        boolean liberabaPlaza = reserva.getEstado() == EstadoReserva.CONFIRMADA;
        reserva.setEstado(EstadoReserva.CANCELADA);
        Reserva cancelada = reservaRepository.save(reserva);

        // Si se liberó una plaza confirmada, promocionar al primero de la lista de espera (FIFO)
        if (liberabaPlaza) {
            reservaRepository.findFirstByClaseIdAndEstadoOrderByFechaCreacionAsc(
                    reserva.getClase().getId(), EstadoReserva.ESPERA
            ).ifPresent(siguiente -> {
                siguiente.setEstado(EstadoReserva.CONFIRMADA);
                reservaRepository.save(siguiente);
            });
        }

        return reservaMapper.toResponseDTO(cancelada);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservaResponseDTO> listarReservasPorUsuario(Long usuarioId) {
        return reservaMapper.toResponseDTOList(reservaRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId));
    }
}
