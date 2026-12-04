package com.example.gym.mapper;

import com.example.gym.dto.SuscripcionResponseDTO;
import com.example.gym.entity.SuscripcionUsuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SuscripcionUsuarioMapper {

    @Mapping(source = "usuario.id", target = "usuarioId")
    @Mapping(source = "usuario.nombre", target = "nombreUsuario")
    @Mapping(source = "plan.id", target = "planId")
    @Mapping(source = "plan.nombre", target = "nombrePlan")
    SuscripcionResponseDTO toResponseDTO(SuscripcionUsuario entity);

    List<SuscripcionResponseDTO> toResponseDTOList(List<SuscripcionUsuario> entities);
}
