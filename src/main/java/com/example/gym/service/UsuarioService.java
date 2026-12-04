package com.example.gym.service;

import com.example.gym.dto.UsuarioActualizarRequestDTO;
import com.example.gym.dto.UsuarioRegistroRequestDTO;
import com.example.gym.dto.UsuarioResponseDTO;

import java.util.List;

public interface UsuarioService {

    UsuarioResponseDTO registrarUsuario(UsuarioRegistroRequestDTO usuarioRegistroRequestDto);

    UsuarioResponseDTO obtenerPorId(Long id);

    UsuarioResponseDTO obtenerPorEmail(String email);

    UsuarioResponseDTO obtenerPorDni(String dni);

    boolean verificarCredenciales(String dni, String password);

    List<UsuarioResponseDTO> listarTodos();

    List<UsuarioResponseDTO> buscarPorNombre(String nombre);

    UsuarioResponseDTO actualizarDatosContacto(Long id, UsuarioActualizarRequestDTO usuarioActualizarRequestDto);

    void eliminarUsuario(Long id);
}
