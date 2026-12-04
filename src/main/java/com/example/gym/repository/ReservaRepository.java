package com.example.gym.repository;

import com.example.gym.entity.Reserva;
import com.example.gym.entity.enums.EstadoReserva;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    Optional<Reserva> findByClaseIdAndUsuarioId(Long claseId, Long usuarioId);

    long countByClaseIdAndEstado(Long claseId, EstadoReserva estado);

    Optional<Reserva> findFirstByClaseIdAndEstadoOrderByFechaCreacionAsc(Long claseId, EstadoReserva estado);

    @EntityGraph(attributePaths = {"clase", "clase.actividad", "clase.sala", "clase.instructor", "usuario"})
    List<Reserva> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);
}
