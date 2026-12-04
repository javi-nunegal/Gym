package com.example.gym.repository;

import com.example.gym.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Búsqueda por email para login y autenticación
    Optional<Usuario> findByEmail(String email);

    // Búsqueda por DNI/documento
    Optional<Usuario> findByDni(String dni);

    // Comprobación de existencia para validación de altas
    boolean existsByEmail(String email);

    // Comprobación de existencia para evitar duplicados de DNI
    boolean existsByDni(String dni);

    // Búsqueda por nombre o coincidencia parcial ignorando mayúsculas
    List<Usuario> findByNombreContainingIgnoreCase(String nombre);
}
