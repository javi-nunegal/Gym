package com.example.gym.repository;

import com.example.gym.entity.Acceso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccesoRepository extends JpaRepository<Acceso, Long> {

    // Historial cronológico de accesos de un socio
    List<Acceso> findByUsuarioIdOrderByCheckInDesc(Long usuarioId);

    // Comprobar si el usuario está actualmente dentro
    Optional<Acceso> findFirstByUsuarioIdAndCheckOutIsNullOrderByCheckInDesc(Long usuarioId);

    // Aforo actual en tiempo real dentro del gimnasio
    long countByCheckOutIsNull();

    // Registro de accesos entre dos fechas o franja horaria
    List<Acceso> findByCheckInBetweenOrderByCheckInDesc(LocalDateTime inicio, LocalDateTime fin);
}
