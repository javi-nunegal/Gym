package com.example.gym.controller;

import com.example.gym.dto.ContratarPlanRequestDTO;
import com.example.gym.dto.UsuarioResponseDTO;
import com.example.gym.service.PlanSuscripcionService;
import com.example.gym.service.SuscripcionUsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/suscripciones")
@RequiredArgsConstructor
public class SuscripcionController {

    private final SuscripcionUsuarioService suscripcionService;
    private final PlanSuscripcionService planService;

    @GetMapping
    public String index(@SessionAttribute("usuarioLogueado") UsuarioResponseDTO usuarioLogueado, Model model) {
        var suscripcionActiva = suscripcionService.obtenerSuscripcionActiva(usuarioLogueado.getId()).orElse(null);

        model.addAttribute("usuario", usuarioLogueado);
        model.addAttribute("suscripcionActiva", suscripcionActiva);
        model.addAttribute("planes", planService.listarActivos());
        model.addAttribute("contrato", new ContratarPlanRequestDTO(usuarioLogueado.getId(), null));
        return "suscripciones/index";
    }

    @PostMapping("/contratar")
    public String contratarPlan(
            @Valid @ModelAttribute("contrato") ContratarPlanRequestDTO contratarPlanRequestDto,
            BindingResult bindingResult,
            @SessionAttribute("usuarioLogueado") UsuarioResponseDTO usuarioLogueado,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("usuario", usuarioLogueado);
            model.addAttribute("suscripcionActiva", suscripcionService.obtenerSuscripcionActiva(usuarioLogueado.getId()).orElse(null));
            model.addAttribute("planes", planService.listarActivos());
            return "suscripciones/index";
        }

        suscripcionService.contratarPlan(contratarPlanRequestDto);
        return "redirect:/suscripciones";
    }

    @PostMapping("/{id}/cancelar")
    public String cancelarSuscripcion(@PathVariable Long id) {
        suscripcionService.cancelarSuscripcion(id);
        return "redirect:/suscripciones";
    }

    @PostMapping("/{id}/renovar")
    public String renovarSuscripcion(@PathVariable Long id) {
        suscripcionService.renovarSuscripcion(id);
        return "redirect:/suscripciones";
    }
}
