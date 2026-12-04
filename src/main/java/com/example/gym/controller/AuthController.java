package com.example.gym.controller;

import com.example.gym.dto.LoginRequestDTO;
import com.example.gym.dto.UsuarioResponseDTO;
import com.example.gym.exception.ResourceNotFoundException;
import com.example.gym.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioService usuarioService;

    @GetMapping("/")
    public String inicio() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String mostrarLogin(Model model) {
        model.addAttribute("loginRequestDto", new LoginRequestDTO());
        return "login";
    }

    @PostMapping("/login")
    public String procesarLogin(
            @Valid @ModelAttribute("loginRequestDto") LoginRequestDTO loginRequestDto,
            BindingResult bindingResult,
            HttpSession session,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "login";
        }

        try {
            boolean valida = usuarioService.verificarCredenciales(loginRequestDto.getDni(), loginRequestDto.getPassword());
            if (valida) {
                UsuarioResponseDTO usuarioResponseDto = usuarioService.obtenerPorDni(loginRequestDto.getDni());
                session.setAttribute("usuarioLogueado", usuarioResponseDto);
                return "redirect:/suscripciones";
            } else {
                model.addAttribute("error", "Contraseña incorrecta");
                return "login";
            }
        } catch (ResourceNotFoundException ex) {
            model.addAttribute("error", "No existe ningún socio registrado con ese DNI");
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
