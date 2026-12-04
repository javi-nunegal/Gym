package com.example.gym.repository;

import com.example.gym.entity.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {

    // Historial cronológico de pagos de un socio
    List<Pago> findByUsuarioIdOrderByFechaPagoDesc(Long usuarioId);

    // Pagos vinculados a una suscripción específica
    List<Pago> findBySuscripcionIdOrderByFechaPagoDesc(Long suscripcionId);

    // Informe de pagos/caja entre dos fechas
    List<Pago> findByFechaPagoBetweenOrderByFechaPagoDesc(LocalDateTime inicio, LocalDateTime fin);
}
