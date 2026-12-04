package com.example.gym.controller;

import com.example.gym.dto.UsuarioRegistroRequestDTO;
import com.example.gym.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", usuarioService.listarTodos());
        return "usuarios/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioAlta(Model model) {
        model.addAttribute("usuario", new UsuarioRegistroRequestDTO());
        return "usuarios/formulario";
    }

    @PostMapping("/guardar")
    public String guardarUsuario(
            @Valid @ModelAttribute("usuario") UsuarioRegistroRequestDTO usuarioRegistroRequestDto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "usuarios/formulario";
        }

        try {
            usuarioService.registrarUsuario(usuarioRegistroRequestDto);
            redirectAttributes.addFlashAttribute("exito", "Socio registrado correctamente.");
            return "redirect:/usuarios";
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("error", "Ya existe un socio registrado con ese DNI o email.");
            return "usuarios/formulario";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminarUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.eliminarUsuario(id);
            redirectAttributes.addFlashAttribute("exito", "Socio eliminado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("error", "No se puede eliminar el socio porque tiene suscripciones, pagos o accesos asociados.");
        }
        return "redirect:/usuarios";
    }
}
