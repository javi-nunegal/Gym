package com.example.gym.repository;

import com.example.gym.entity.Instructor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InstructorRepository extends JpaRepository<Instructor, Long> {

    List<Instructor> findByActivoTrue();

    Optional<Instructor> findByNombreIgnoreCase(String nombre);
}
