package com.example.gym.controller;

import com.example.gym.dto.PlanRequestDTO;
import com.example.gym.dto.PlanResponseDTO;
import com.example.gym.entity.enums.CicloPlan;
import com.example.gym.service.PlanSuscripcionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/planes")
@RequiredArgsConstructor
public class PlanSuscripcionController {

    private final PlanSuscripcionService planService;

    @GetMapping
    public String listarPlanes(Model model) {
        model.addAttribute("planes", planService.listarTodos());
        return "planes/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormulario(Model model) {
        model.addAttribute("plan", new PlanRequestDTO());
        model.addAttribute("ciclos", CicloPlan.values());
        return "planes/formulario";
    }

    @PostMapping("/guardar")
    public String guardarPlan(
            @Valid @ModelAttribute("plan") PlanRequestDTO planRequestDto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("ciclos", CicloPlan.values());
            return "planes/formulario";
        }

        planService.crearPlan(planRequestDto);
        redirectAttributes.addFlashAttribute("exito", "Plan creado correctamente.");
        return "redirect:/planes";
    }

    @GetMapping("/{id}/editar")
    public String mostrarFormularioEdicion(@PathVariable Long id, Model model) {
        PlanResponseDTO planExistente = planService.obtenerPorId(id);
        PlanRequestDTO form = PlanRequestDTO.builder()
                .nombre(planExistente.getNombre())
                .precio(planExistente.getPrecio())
                .ciclo(planExistente.getCiclo())
                .accesoSala(planExistente.isAccesoSala())
                .accesoClases(planExistente.isAccesoClases())
                .horaInicio(planExistente.getHoraInicio())
                .horaFin(planExistente.getHoraFin())
                .activo(planExistente.isActivo())
                .build();

        model.addAttribute("plan", form);
        model.addAttribute("planId", id);
        model.addAttribute("ciclos", CicloPlan.values());
        return "planes/formulario";
    }

    @PostMapping("/{id}/actualizar")
    public String actualizarPlan(
            @PathVariable Long id,
            @Valid @ModelAttribute("plan") PlanRequestDTO planRequestDto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("planId", id);
            model.addAttribute("ciclos", CicloPlan.values());
            return "planes/formulario";
        }

        planService.actualizarPlan(id, planRequestDto);
        redirectAttributes.addFlashAttribute("exito", "Plan actualizado correctamente.");
        return "redirect:/planes";
    }

    @PostMapping("/{id}/desactivar")
    public String desactivarPlan(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        planService.desactivarPlan(id);
        redirectAttributes.addFlashAttribute("exito", "Plan desactivado correctamente.");
        return "redirect:/planes";
    }

    @PostMapping("/{id}/activar")
    public String activarPlan(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        planService.activarPlan(id);
        redirectAttributes.addFlashAttribute("exito", "Plan activado correctamente.");
        return "redirect:/planes";
    }
}
