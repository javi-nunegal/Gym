package com.example.gym.mapper;

import com.example.gym.dto.ActividadResponseDTO;
import com.example.gym.dto.ClaseResponseDTO;
import com.example.gym.dto.InstructorResponseDTO;
import com.example.gym.dto.SalaResponseDTO;
import com.example.gym.entity.Actividad;
import com.example.gym.entity.Clase;
import com.example.gym.entity.Instructor;
import com.example.gym.entity.Sala;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ClaseMapper {

    @Mapping(source = "actividad.id", target = "actividadId")
    @Mapping(source = "actividad.nombre", target = "nombreActividad")
    @Mapping(source = "actividad.descripcion", target = "descripcionActividad")
    @Mapping(source = "actividad.duracion", target = "duracionMinutos")
    @Mapping(source = "sala.id", target = "salaId")
    @Mapping(source = "sala.nombre", target = "nombreSala")
    @Mapping(source = "instructor.id", target = "instructorId")
    @Mapping(source = "instructor.nombre", target = "nombreInstructor")
    @Mapping(target = "plazasOcupadas", ignore = true)
    @Mapping(target = "enEspera", ignore = true)
    ClaseResponseDTO toResponseDTO(Clase entity);

    ActividadResponseDTO toActividadResponseDTO(Actividad entity);

    List<ActividadResponseDTO> toActividadResponseDTOList(List<Actividad> entities);

    SalaResponseDTO toSalaResponseDTO(Sala entity);

    List<SalaResponseDTO> toSalaResponseDTOList(List<Sala> entities);

    InstructorResponseDTO toInstructorResponseDTO(Instructor entity);

    List<InstructorResponseDTO> toInstructorResponseDTOList(List<Instructor> entities);
}
