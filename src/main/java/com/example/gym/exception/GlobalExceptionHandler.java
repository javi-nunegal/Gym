package com.example.gym.exception;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ServletRequestBindingException.class)
    public String handleMissingSessionAttribute() {
        return "redirect:/login";
    }

    @ExceptionHandler({ResourceNotFoundException.class, NoResourceFoundException.class})
    public String handleNotFound(Exception ex, HttpServletResponse response, Model model) {
        String mensaje = ex instanceof ResourceNotFoundException
                ? ex.getMessage()
                : "La página o recurso solicitado no existe.";
        return renderError(HttpStatus.NOT_FOUND, "Recurso no encontrado", mensaje, response, model);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public String handleBusinessRule(BusinessRuleException ex, HttpServletResponse response, Model model) {
        return renderError(HttpStatus.BAD_REQUEST, "Operación no permitida", ex.getMessage(), response, model);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDataIntegrityViolation(HttpServletResponse response, Model model) {
        return renderError(
                HttpStatus.CONFLICT,
                "Conflicto de datos",
                "Ya existe un registro con esos datos únicos (DNI, email o nombre duplicado) o tiene registros asociados.",
                response,
                model);
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneralException(Exception ex, HttpServletResponse response, Model model) {
        String mensaje = ex.getMessage() != null ? ex.getMessage() : "Ocurrió un error inesperado.";
        return renderError(HttpStatus.INTERNAL_SERVER_ERROR, "Error inesperado", mensaje, response, model);
    }

    private String renderError(
            HttpStatus status,
            String titulo,
            String mensaje,
            HttpServletResponse response,
            Model model) {
        response.setStatus(status.value());
        model.addAttribute("status", status.value());
        model.addAttribute("titulo", titulo);
        model.addAttribute("mensaje", mensaje);
        return "error";
    }
}
