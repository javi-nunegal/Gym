package com.example.gym.mapper;

import com.example.gym.dto.UsuarioRegistroRequestDTO;
import com.example.gym.dto.UsuarioResponseDTO;
import com.example.gym.entity.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    @Mapping(target = "id", ignore = true)
    Usuario toEntity(UsuarioRegistroRequestDTO usuarioRegistroRequestDto);

    UsuarioResponseDTO toResponseDTO(Usuario entity);

    List<UsuarioResponseDTO> toResponseDTOList(List<Usuario> entities);
}
