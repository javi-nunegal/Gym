package com.example.gym.repository;

import com.example.gym.entity.Sala;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SalaRepository extends JpaRepository<Sala, Long> {

    Optional<Sala> findByNombreIgnoreCase(String nombre);
}
