package com.example.gym.service.impl;

import com.example.gym.dto.ContratarPlanRequestDTO;
import com.example.gym.dto.PagoRegistroRequestDTO;
import com.example.gym.dto.SuscripcionResponseDTO;
import com.example.gym.entity.PlanSuscripcion;
import com.example.gym.entity.SuscripcionUsuario;
import com.example.gym.entity.Usuario;
import com.example.gym.entity.enums.EstadoSuscripcion;
import com.example.gym.exception.BusinessRuleException;
import com.example.gym.exception.ResourceNotFoundException;
import com.example.gym.mapper.SuscripcionUsuarioMapper;
import com.example.gym.repository.PlanSuscripcionRepository;
import com.example.gym.repository.SuscripcionUsuarioRepository;
import com.example.gym.repository.UsuarioRepository;
import com.example.gym.service.PagoService;
import com.example.gym.service.SuscripcionUsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SuscripcionUsuarioServiceImpl implements SuscripcionUsuarioService {

    private final SuscripcionUsuarioRepository suscripcionRepository;
    private final UsuarioRepository usuarioRepository;
    private final PlanSuscripcionRepository planRepository;
    private final SuscripcionUsuarioMapper suscripcionMapper;
    private final PagoService pagoService;

    private static final ZoneId ZONE_ID = ZoneId.systemDefault();

    @Override
    @Transactional
    public SuscripcionResponseDTO contratarPlan(ContratarPlanRequestDTO contratarPlanRequestDto) {
        Long usuarioId = contratarPlanRequestDto.getUsuarioId();
        Long planId = contratarPlanRequestDto.getPlanId();

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + usuarioId));

        PlanSuscripcion plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Plan no encontrado con id: " + planId));

        if (!plan.isActivo()) {
            throw new BusinessRuleException("El plan seleccionado está descatalogado o inactivo");
        }

        // Si ya tiene una suscripción activa, no permitir duplicar
        if (suscripcionRepository.existsByUsuarioIdAndEstado(usuarioId, EstadoSuscripcion.ACTIVA)) {
            throw new BusinessRuleException("El socio ya cuenta con una suscripción ACTIVA. Cancele o renueve la existente.");
        }

        LocalDateTime fechaInicio = LocalDateTime.now(ZONE_ID);
        int mesesDuracion = plan.getCiclo().getMeses();
        LocalDateTime fechaFin = fechaInicio.plusMonths(mesesDuracion);

        SuscripcionUsuario nuevaSuscripcion = new SuscripcionUsuario();
        nuevaSuscripcion.setUsuario(usuario);
        nuevaSuscripcion.setPlan(plan);
        nuevaSuscripcion.setEstado(EstadoSuscripcion.ACTIVA);
        nuevaSuscripcion.setFechaInicio(fechaInicio);
        nuevaSuscripcion.setFechaFin(fechaFin);

        SuscripcionUsuario guardada = suscripcionRepository.save(nuevaSuscripcion);
        registrarPagoSuscripcion(guardada, "Contratación de plan: " + plan.getNombre());
        return suscripcionMapper.toResponseDTO(guardada);
    }

    @Override
    @Transactional
    public SuscripcionResponseDTO cancelarSuscripcion(Long suscripcionId) {
        SuscripcionUsuario suscripcion = suscripcionRepository.findById(suscripcionId)
                .orElseThrow(() -> new ResourceNotFoundException("Suscripción no encontrada con id: " + suscripcionId));

        if (suscripcion.getEstado() == EstadoSuscripcion.CANCELADA) {
            throw new BusinessRuleException("La suscripción ya se encuentra cancelada");
        }

        suscripcion.setEstado(EstadoSuscripcion.CANCELADA);
        SuscripcionUsuario guardada = suscripcionRepository.save(suscripcion);
        return suscripcionMapper.toResponseDTO(guardada);
    }

    @Override
    @Transactional
    public SuscripcionResponseDTO renovarSuscripcion(Long suscripcionId) {
        SuscripcionUsuario suscripcion = suscripcionRepository.findById(suscripcionId)
                .orElseThrow(() -> new ResourceNotFoundException("Suscripción no encontrada con id: " + suscripcionId));

        int meses = suscripcion.getPlan().getCiclo().getMeses();
        LocalDateTime fechaBase = (suscripcion.getFechaFin() != null && suscripcion.getFechaFin().isAfter(LocalDateTime.now(ZONE_ID)))
                ? suscripcion.getFechaFin()
                : LocalDateTime.now(ZONE_ID);

        suscripcion.setFechaFin(fechaBase.plusMonths(meses));
        suscripcion.setEstado(EstadoSuscripcion.ACTIVA);

        SuscripcionUsuario guardada = suscripcionRepository.save(suscripcion);
        registrarPagoSuscripcion(guardada, "Renovación de plan: " + guardada.getPlan().getNombre());
        return suscripcionMapper.toResponseDTO(guardada);
    }

    private void registrarPagoSuscripcion(SuscripcionUsuario suscripcion, String concepto) {
        pagoService.registrarPago(PagoRegistroRequestDTO.builder()
                .usuarioId(suscripcion.getUsuario().getId())
                .suscripcionId(suscripcion.getId())
                .cantidad(suscripcion.getPlan().getPrecio())
                .concepto(concepto)
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SuscripcionResponseDTO> obtenerSuscripcionActiva(Long usuarioId) {
        return suscripcionRepository.findFirstByUsuarioIdAndEstadoOrderByFechaFinDesc(usuarioId, EstadoSuscripcion.ACTIVA)
                .map(suscripcionMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SuscripcionResponseDTO> listarHistorialPorUsuario(Long usuarioId) {
        return suscripcionMapper.toResponseDTOList(suscripcionRepository.findByUsuarioIdOrderByFechaInicioDesc(usuarioId));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean tieneSuscripcionActiva(Long usuarioId) {
        return suscripcionRepository.existsByUsuarioIdAndEstado(usuarioId, EstadoSuscripcion.ACTIVA);
    }

    @Override
    @Transactional
    public int procesarCaducidades() {
        List<SuscripcionUsuario> vencidas = suscripcionRepository
                .findByEstadoAndFechaFinBefore(EstadoSuscripcion.ACTIVA, LocalDateTime.now(ZONE_ID));

        for (SuscripcionUsuario suscripcion : vencidas) {
            suscripcion.setEstado(EstadoSuscripcion.CADUCADA);
        }
        suscripcionRepository.saveAll(vencidas);
        return vencidas.size();
    }
}
