package com.example.gym.mapper;

import com.example.gym.dto.ReservaResponseDTO;
import com.example.gym.entity.Reserva;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReservaMapper {

    @Mapping(source = "clase.id", target = "claseId")
    @Mapping(source = "clase.actividad.nombre", target = "nombreActividad")
    @Mapping(source = "clase.sala.nombre", target = "nombreSala")
    @Mapping(source = "clase.instructor.nombre", target = "nombreInstructor")
    @Mapping(source = "clase.fechaInicio", target = "fechaInicioClase")
    @Mapping(source = "clase.fechaFin", target = "fechaFinClase")
    @Mapping(source = "usuario.id", target = "usuarioId")
    @Mapping(source = "usuario.nombre", target = "nombreUsuario")
    ReservaResponseDTO toResponseDTO(Reserva entity);

    List<ReservaResponseDTO> toResponseDTOList(List<Reserva> entities);
}
