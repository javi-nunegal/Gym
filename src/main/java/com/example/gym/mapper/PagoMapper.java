package com.example.gym.mapper;

import com.example.gym.dto.PagoRegistroRequestDTO;
import com.example.gym.dto.PagoResponseDTO;
import com.example.gym.entity.Pago;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PagoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "usuario", ignore = true)
    @Mapping(target = "suscripcion", ignore = true)
    @Mapping(target = "fechaPago", ignore = true)
    Pago toEntity(PagoRegistroRequestDTO pagoRegistroRequestDto);

    @Mapping(source = "usuario.id", target = "usuarioId")
    @Mapping(source = "usuario.nombre", target = "nombreUsuario")
    @Mapping(source = "suscripcion.id", target = "suscripcionId")
    PagoResponseDTO toResponseDTO(Pago entity);

    List<PagoResponseDTO> toResponseDTOList(List<Pago> entities);
}
