package org.example.course.exception;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

// basePackages limite cet advice aux controllers MVC (pages Thymeleaf) : l'API REST a son propre
// RestExceptionHandler, qui renvoie du JSON et non une page HTML.
@ControllerAdvice(basePackages = "org.example.course.controller")
public class WebExceptionHandler {

    @ExceptionHandler(EmployeeNotFoundException.class)
    public String handleNotFound(EmployeeNotFoundException ex, HttpServletResponse response, Model model) {
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        model.addAttribute("message", ex.getMessage());
        return "error/404";
    }
}
