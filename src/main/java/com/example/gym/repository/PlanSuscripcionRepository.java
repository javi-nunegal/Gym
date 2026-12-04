package com.example.gym.repository;

import com.example.gym.entity.PlanSuscripcion;
import com.example.gym.entity.enums.CicloPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlanSuscripcionRepository extends JpaRepository<PlanSuscripcion, Long> {

    // Listar todos los planes vigentes para contratación
    List<PlanSuscripcion> findByActivoTrue();

    // Filtrar planes activos por ciclo de facturación
    List<PlanSuscripcion> findByCicloAndActivoTrue(CicloPlan ciclo);

    // Buscar plan por nombre ignorando mayúsculas/minúsculas
    Optional<PlanSuscripcion> findByNombreIgnoreCase(String nombre);

    // Comprobar si ya existe un plan con ese nombre
    boolean existsByNombreIgnoreCase(String nombre);

    // Listar planes activos que incluyan acceso a clases grupales
    List<PlanSuscripcion> findByAccesoClasesTrueAndActivoTrue();
}
