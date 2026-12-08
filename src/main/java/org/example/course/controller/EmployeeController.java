package org.example.course.controller;

import jakarta.validation.Valid;
import org.example.course.dto.EmployeeRequest;
import org.example.course.dto.EmployeeResponse;
import org.example.course.service.EmployeeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

// Controller MVC (pages Thymeleaf), distinct du controller REST : meme EmployeeService, mais pas la meme vue.
@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public String list(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        model.addAttribute("employees", employeeService.search(keyword));
        model.addAttribute("keyword", keyword);
        return "employees/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("employee", new EmployeeRequest());
        model.addAttribute("formAction", "/employees");
        return "employees/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("employee") EmployeeRequest employeeRequest, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("formAction", "/employees");
            return "employees/form";
        }
        employeeService.save(employeeRequest);
        // Post/Redirect/Get : apres l'enregistrement, on redirige vers la liste au lieu de rendre une vue directement.
        return "redirect:/employees";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        EmployeeResponse employee = employeeService.findById(id);
        model.addAttribute("employeeId", id);
        model.addAttribute("employee", new EmployeeRequest(employee.getFirstName(), employee.getLastName(), employee.getEmail()));
        model.addAttribute("formAction", "/employees/" + id);
        return "employees/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Integer id, @Valid @ModelAttribute("employee") EmployeeRequest employeeRequest,
                          BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("employeeId", id);
            model.addAttribute("formAction", "/employees/" + id);
            return "employees/form";
        }
        employeeService.update(id, employeeRequest);
        return "redirect:/employees";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id) {
        employeeService.deleteById(id);
        return "redirect:/employees";
    }
}
