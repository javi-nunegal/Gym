package com.example.gym.controller;

import com.example.gym.dto.UsuarioResponseDTO;
import com.example.gym.service.PagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

@Controller
@RequestMapping("/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;

    @GetMapping
    public String index(@SessionAttribute("usuarioLogueado") UsuarioResponseDTO usuarioLogueado, Model model) {
        model.addAttribute("usuario", usuarioLogueado);
        model.addAttribute("historialPagos", pagoService.listarHistorialPorUsuario(usuarioLogueado.getId()));
        return "pagos/index";
    }
}
