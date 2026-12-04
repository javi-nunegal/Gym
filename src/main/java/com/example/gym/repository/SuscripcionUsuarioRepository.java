package com.example.gym.repository;

import com.example.gym.entity.SuscripcionUsuario;
import com.example.gym.entity.enums.EstadoSuscripcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SuscripcionUsuarioRepository extends JpaRepository<SuscripcionUsuario, Long> {

    // Historial completo de suscripciones de un usuario
    List<SuscripcionUsuario> findByUsuarioIdOrderByFechaInicioDesc(Long usuarioId);

    // Suscripciones de un usuario filtradas por estado
    List<SuscripcionUsuario> findByUsuarioIdAndEstado(Long usuarioId, EstadoSuscripcion estado);

    // Obtener la suscripción activa más reciente del usuario
    Optional<SuscripcionUsuario> findFirstByUsuarioIdAndEstadoOrderByFechaFinDesc(Long usuarioId, EstadoSuscripcion estado);

    // Verificar rápidamente si el socio tiene una suscripción activa
    boolean existsByUsuarioIdAndEstado(Long usuarioId, EstadoSuscripcion estado);

    // Buscar suscripciones activas cuya fecha de fin ya haya pasado
    List<SuscripcionUsuario> findByEstadoAndFechaFinBefore(EstadoSuscripcion estado, LocalDateTime fecha);
}
