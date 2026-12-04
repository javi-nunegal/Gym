package com.example.gym.service.impl;

import com.example.gym.dto.AccesoRegistroRequestDTO;
import com.example.gym.dto.AccesoResponseDTO;
import com.example.gym.dto.AforoResponseDTO;
import com.example.gym.entity.Acceso;
import com.example.gym.entity.PlanSuscripcion;
import com.example.gym.entity.SuscripcionUsuario;
import com.example.gym.entity.enums.EstadoSuscripcion;
import com.example.gym.exception.BusinessRuleException;
import com.example.gym.mapper.AccesoMapper;
import com.example.gym.repository.AccesoRepository;
import com.example.gym.repository.SuscripcionUsuarioRepository;
import com.example.gym.service.AccesoService;
import com.example.gym.service.PlanSuscripcionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccesoServiceImpl implements AccesoService {

    private final AccesoRepository accesoRepository;
    private final SuscripcionUsuarioRepository suscripcionRepository;
    private final PlanSuscripcionService planService;
    private final AccesoMapper accesoMapper;

    private static final ZoneId ZONE_ID = ZoneId.systemDefault();

    @Override
    @Transactional
    public AccesoResponseDTO registrarEntrada(AccesoRegistroRequestDTO accesoRegistroRequestDto) {
        Long usuarioId = accesoRegistroRequestDto.getUsuarioId();

        // 1. Validar que no tenga ya un acceso en curso
        if (accesoRepository.findFirstByUsuarioIdAndCheckOutIsNullOrderByCheckInDesc(usuarioId).isPresent()) {
            throw new BusinessRuleException("El socio ya cuenta con un acceso en curso sin registrar salida");
        }

        // 2. Validar que tenga una suscripción ACTIVA vigente (reutiliza el usuario asociado)
        SuscripcionUsuario suscripcion = suscripcionRepository.findFirstByUsuarioIdAndEstadoOrderByFechaFinDesc(usuarioId, EstadoSuscripcion.ACTIVA)
                .orElseThrow(() -> new BusinessRuleException("Acceso denegado: El socio no cuenta con una suscripción activa"));

        LocalDateTime ahora = LocalDateTime.now(ZONE_ID);

        // 3. Validar que la suscripción no haya vencido en fecha
        if (suscripcion.getFechaFin() != null && ahora.isAfter(suscripcion.getFechaFin())) {
            throw new BusinessRuleException("Acceso denegado: La suscripción venció el " + suscripcion.getFechaFin());
        }

        // 4. Validar la franja horaria del plan contratado
        PlanSuscripcion plan = suscripcion.getPlan();
        if (!planService.permiteAccesoEnHorario(plan.getId(), ahora)) {
            throw new BusinessRuleException("Acceso denegado: El plan '" + plan.getNombre() + "' no permite acceso en este horario");
        }

        // 5. Registrar nuevo acceso
        Acceso acceso = new Acceso();
        acceso.setUsuario(suscripcion.getUsuario());
        acceso.setCheckIn(ahora);

        Acceso guardado = accesoRepository.save(acceso);
        return accesoMapper.toResponseDTO(guardado);
    }

    @Override
    @Transactional
    public AccesoResponseDTO registrarSalida(AccesoRegistroRequestDTO accesoRegistroRequestDto) {
        Long usuarioId = accesoRegistroRequestDto.getUsuarioId();
        Acceso accesoEnCurso = accesoRepository.findFirstByUsuarioIdAndCheckOutIsNullOrderByCheckInDesc(usuarioId)
                .orElseThrow(() -> new BusinessRuleException("No se encontró ningún acceso activo sin salida para el socio"));

        accesoEnCurso.setCheckOut(LocalDateTime.now(ZONE_ID));
        Acceso guardado = accesoRepository.save(accesoEnCurso);
        return accesoMapper.toResponseDTO(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public AforoResponseDTO obtenerAforoActual() {
        long aforoActual = accesoRepository.countByCheckOutIsNull();
        return new AforoResponseDTO(aforoActual, LocalDateTime.now(ZONE_ID));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccesoResponseDTO> listarHistorialPorUsuario(Long usuarioId) {
        return accesoMapper.toResponseDTOList(accesoRepository.findByUsuarioIdOrderByCheckInDesc(usuarioId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccesoResponseDTO> listarAccesosEntreFechas(LocalDateTime inicio, LocalDateTime fin) {
        return accesoMapper.toResponseDTOList(accesoRepository.findByCheckInBetweenOrderByCheckInDesc(inicio, fin));
    }
}
