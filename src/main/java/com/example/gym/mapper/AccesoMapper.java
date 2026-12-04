package com.example.gym.mapper;

import com.example.gym.dto.AccesoResponseDTO;
import com.example.gym.entity.Acceso;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AccesoMapper {

    @Mapping(source = "usuario.id", target = "usuarioId")
    @Mapping(source = "usuario.nombre", target = "nombreUsuario")
    AccesoResponseDTO toResponseDTO(Acceso entity);

    List<AccesoResponseDTO> toResponseDTOList(List<Acceso> entities);
}
