package com.example.gym.controller;

import com.example.gym.dto.ClaseRequestDTO;
import com.example.gym.dto.ReservaResponseDTO;
import com.example.gym.dto.UsuarioResponseDTO;
import com.example.gym.entity.enums.EstadoReserva;
import com.example.gym.exception.BusinessRuleException;
import com.example.gym.service.ClaseService;
import com.example.gym.service.ReservaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/clases")
@RequiredArgsConstructor
public class ClaseController {

    private final ClaseService claseService;
    private final ReservaService reservaService;

    @GetMapping
    public String index(@SessionAttribute("usuarioLogueado") UsuarioResponseDTO usuarioLogueado, Model model) {
        List<ReservaResponseDTO> misReservas = reservaService.listarReservasPorUsuario(usuarioLogueado.getId());
        Map<Long, ReservaResponseDTO> reservasActivasPorClase = misReservas.stream()
                .filter(r -> r.getEstado() != EstadoReserva.CANCELADA)
                .collect(Collectors.toMap(ReservaResponseDTO::getClaseId, Function.identity(), (a, b) -> a));

        model.addAttribute("usuario", usuarioLogueado);
        model.addAttribute("clases", claseService.listarProximas());
        model.addAttribute("misReservas", misReservas);
        model.addAttribute("reservasActivasPorClase", reservasActivasPorClase);
        return "clases/index";
    }

    @PostMapping("/{id}/reservar")
    public String reservarClase(
            @PathVariable Long id,
            @SessionAttribute("usuarioLogueado") UsuarioResponseDTO usuarioLogueado,
            RedirectAttributes redirectAttributes) {
        try {
            ReservaResponseDTO reserva = reservaService.reservarClase(id, usuarioLogueado.getId());
            String mensaje = reserva.getEstado() == EstadoReserva.CONFIRMADA
                    ? "Plaza confirmada para " + reserva.getNombreActividad() + "."
                    : "Clase completa: has entrado en la lista de espera para " + reserva.getNombreActividad() + ".";
            redirectAttributes.addFlashAttribute("exito", mensaje);
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/clases";
    }

    @PostMapping("/reservas/{reservaId}/cancelar")
    public String cancelarReserva(
            @PathVariable Long reservaId,
            @SessionAttribute("usuarioLogueado") UsuarioResponseDTO usuarioLogueado,
            RedirectAttributes redirectAttributes) {
        try {
            reservaService.cancelarReserva(reservaId, usuarioLogueado.getId());
            redirectAttributes.addFlashAttribute("exito", "Reserva cancelada correctamente.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/clases";
    }

    @GetMapping("/gestion")
    public String listarClases(Model model) {
        model.addAttribute("clases", claseService.listarTodas());
        return "clases/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormulario(Model model) {
        model.addAttribute("clase", new ClaseRequestDTO());
        cargarCatalogosFormulario(model);
        return "clases/formulario";
    }

    @PostMapping("/guardar")
    public String guardarClase(
            @Valid @ModelAttribute("clase") ClaseRequestDTO claseRequestDto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            cargarCatalogosFormulario(model);
            return "clases/formulario";
        }

        try {
            claseService.crearClase(claseRequestDto);
            redirectAttributes.addFlashAttribute("exito", "Clase programada correctamente.");
            return "redirect:/clases/gestion";
        } catch (BusinessRuleException ex) {
            model.addAttribute("error", ex.getMessage());
            cargarCatalogosFormulario(model);
            return "clases/formulario";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminarClase(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            claseService.eliminarClase(id);
            redirectAttributes.addFlashAttribute("exito", "Clase eliminada correctamente.");
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("error", "No se puede eliminar la clase porque tiene reservas asociadas.");
        }
        return "redirect:/clases/gestion";
    }

    private void cargarCatalogosFormulario(Model model) {
        model.addAttribute("actividades", claseService.listarActividades());
        model.addAttribute("salas", claseService.listarSalas());
        model.addAttribute("instructores", claseService.listarInstructoresActivos());
    }
}
