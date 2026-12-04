package com.example.gym.controller;

import com.example.gym.dto.AccesoRegistroRequestDTO;
import com.example.gym.dto.UsuarioResponseDTO;
import com.example.gym.exception.BusinessRuleException;
import com.example.gym.service.AccesoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.function.Consumer;

@Controller
@RequestMapping("/accesos")
@RequiredArgsConstructor
public class AccesoController {

    private final AccesoService accesoService;

    @GetMapping
    public String index(@SessionAttribute("usuarioLogueado") UsuarioResponseDTO usuarioLogueado, Model model) {
        model.addAttribute("usuario", usuarioLogueado);
        model.addAttribute("aforo", accesoService.obtenerAforoActual().getAforoActual());
        model.addAttribute("historialUsuario", accesoService.listarHistorialPorUsuario(usuarioLogueado.getId()));
        return "accesos/index";
    }

    @PostMapping("/entrada")
    public String registrarEntrada(
            @SessionAttribute("usuarioLogueado") UsuarioResponseDTO usuarioLogueado,
            RedirectAttributes redirectAttributes) {
        return procesarAcceso(
                usuarioLogueado.getId(),
                accesoService::registrarEntrada,
                "Entrada registrada correctamente.",
                redirectAttributes);
    }

    @PostMapping("/salida")
    public String registrarSalida(
            @SessionAttribute("usuarioLogueado") UsuarioResponseDTO usuarioLogueado,
            RedirectAttributes redirectAttributes) {
        return procesarAcceso(
                usuarioLogueado.getId(),
                accesoService::registrarSalida,
                "Salida registrada correctamente.",
                redirectAttributes);
    }

    private String procesarAcceso(
            Long usuarioId,
            Consumer<AccesoRegistroRequestDTO> accion,
            String mensajeExito,
            RedirectAttributes redirectAttributes) {
        try {
            accion.accept(new AccesoRegistroRequestDTO(usuarioId));
            redirectAttributes.addFlashAttribute("exito", mensajeExito);
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/accesos";
    }
}
