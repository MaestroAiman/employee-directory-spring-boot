package org.example.course.controller;

import jakarta.validation.Valid;
import org.example.course.dto.EmployeeRequest;
import org.example.course.service.EmployeeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

// Controller MVC (pages Thymeleaf), distinct du controller REST : meme EmployeeService, mais pas la meme vue.
@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("employees", employeeService.findAll());
        return "employees/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("employee", new EmployeeRequest());
        return "employees/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("employee") EmployeeRequest employeeRequest, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "employees/form";
        }
        employeeService.save(employeeRequest);
        // Post/Redirect/Get : apres l'enregistrement, on redirige vers la liste au lieu de rendre une vue directement.
        return "redirect:/employees";
    }
}
