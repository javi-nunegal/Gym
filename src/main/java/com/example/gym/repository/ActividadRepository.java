package com.example.gym.repository;

import com.example.gym.entity.Actividad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ActividadRepository extends JpaRepository<Actividad, Long> {

    Optional<Actividad> findByNombreIgnoreCase(String nombre);
}
