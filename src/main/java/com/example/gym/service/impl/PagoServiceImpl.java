package com.example.gym.service.impl;

import com.example.gym.dto.PagoRegistroRequestDTO;
import com.example.gym.dto.PagoResponseDTO;
import com.example.gym.entity.Pago;
import com.example.gym.entity.SuscripcionUsuario;
import com.example.gym.entity.Usuario;
import com.example.gym.exception.ResourceNotFoundException;
import com.example.gym.mapper.PagoMapper;
import com.example.gym.repository.PagoRepository;
import com.example.gym.repository.SuscripcionUsuarioRepository;
import com.example.gym.repository.UsuarioRepository;
import com.example.gym.service.PagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PagoServiceImpl implements PagoService {

    private final PagoRepository pagoRepository;
    private final UsuarioRepository usuarioRepository;
    private final SuscripcionUsuarioRepository suscripcionRepository;
    private final PagoMapper pagoMapper;

    private static final ZoneId ZONE_ID = ZoneId.systemDefault();

    @Override
    @Transactional
    public PagoResponseDTO registrarPago(PagoRegistroRequestDTO pagoRegistroRequestDto) {
        Long usuarioId = pagoRegistroRequestDto.getUsuarioId();
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + usuarioId));

        SuscripcionUsuario suscripcion = null;
        if (pagoRegistroRequestDto.getSuscripcionId() != null) {
            Long suscripcionId = pagoRegistroRequestDto.getSuscripcionId();
            suscripcion = suscripcionRepository.findById(suscripcionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Suscripción no encontrada con id: " + suscripcionId));
        }

        Pago pago = pagoMapper.toEntity(pagoRegistroRequestDto);
        pago.setUsuario(usuario);
        pago.setSuscripcion(suscripcion);
        pago.setFechaPago(LocalDateTime.now(ZONE_ID));

        Pago guardado = pagoRepository.save(pago);
        return pagoMapper.toResponseDTO(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoResponseDTO> listarHistorialPorUsuario(Long usuarioId) {
        return pagoMapper.toResponseDTOList(pagoRepository.findByUsuarioIdOrderByFechaPagoDesc(usuarioId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoResponseDTO> listarPorSuscripcion(Long suscripcionId) {
        return pagoMapper.toResponseDTOList(pagoRepository.findBySuscripcionIdOrderByFechaPagoDesc(suscripcionId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoResponseDTO> listarPagosEntreFechas(LocalDateTime inicio, LocalDateTime fin) {
        return pagoMapper.toResponseDTOList(pagoRepository.findByFechaPagoBetweenOrderByFechaPagoDesc(inicio, fin));
    }
}
