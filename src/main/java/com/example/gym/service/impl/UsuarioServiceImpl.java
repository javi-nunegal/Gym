package com.example.gym.service.impl;

import com.example.gym.dto.UsuarioActualizarRequestDTO;
import com.example.gym.dto.UsuarioRegistroRequestDTO;
import com.example.gym.dto.UsuarioResponseDTO;
import com.example.gym.entity.Usuario;
import com.example.gym.exception.ResourceNotFoundException;
import com.example.gym.mapper.UsuarioMapper;
import com.example.gym.repository.UsuarioRepository;
import com.example.gym.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UsuarioResponseDTO registrarUsuario(UsuarioRegistroRequestDTO usuarioRegistroRequestDto) {
        Usuario usuario = usuarioMapper.toEntity(usuarioRegistroRequestDto);
        if (usuario.getEmail() != null && usuario.getEmail().isBlank()) {
            usuario.setEmail(null);
        }
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        return usuarioMapper.toResponseDTO(usuarioGuardado);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponseDTO obtenerPorId(Long id) {
        return usuarioMapper.toResponseDTO(buscarUsuarioPorId(id));
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponseDTO obtenerPorEmail(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con email: " + email));
        return usuarioMapper.toResponseDTO(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponseDTO obtenerPorDni(String dni) {
        Usuario usuario = usuarioRepository.findByDni(dni)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con DNI: " + dni));
        return usuarioMapper.toResponseDTO(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean verificarCredenciales(String dni, String password) {
        Usuario usuario = usuarioRepository.findByDni(dni)
                .orElseThrow(() -> new ResourceNotFoundException("No existe ningún socio registrado con ese DNI"));
        return usuario.getPassword() != null && passwordEncoder.matches(password, usuario.getPassword());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioMapper.toResponseDTOList(usuarioRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> buscarPorNombre(String nombre) {
        return usuarioMapper.toResponseDTOList(usuarioRepository.findByNombreContainingIgnoreCase(nombre));
    }

    @Override
    @Transactional
    public UsuarioResponseDTO actualizarDatosContacto(Long id, UsuarioActualizarRequestDTO usuarioActualizarRequestDto) {
        Usuario usuario = buscarUsuarioPorId(id);

        String email = usuarioActualizarRequestDto.getEmail();
        String emailNormalizado = (email != null && !email.isBlank()) ? email.trim() : null;
        usuario.setEmail(emailNormalizado);
        usuario.setTelefono(usuarioActualizarRequestDto.getTelefono());
        usuario.setPais(usuarioActualizarRequestDto.getPais());

        Usuario usuarioActualizado = usuarioRepository.save(usuario);
        return usuarioMapper.toResponseDTO(usuarioActualizado);
    }

    private Usuario buscarUsuarioPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
    }

    @Override
    @Transactional
    public void eliminarUsuario(Long id) {
        usuarioRepository.deleteById(id);
    }
}
