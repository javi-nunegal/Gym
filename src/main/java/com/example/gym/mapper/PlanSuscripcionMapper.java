package com.example.gym.mapper;

import com.example.gym.dto.PlanRequestDTO;
import com.example.gym.dto.PlanResponseDTO;
import com.example.gym.entity.PlanSuscripcion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PlanSuscripcionMapper {

    @Mapping(target = "id", ignore = true)
    PlanSuscripcion toEntity(PlanRequestDTO planRequestDto);

    PlanResponseDTO toResponseDTO(PlanSuscripcion entity);

    List<PlanResponseDTO> toResponseDTOList(List<PlanSuscripcion> entities);
}
