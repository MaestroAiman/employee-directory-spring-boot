package org.example.course.mapper;

import org.example.course.dto.DepartmentResponse;
import org.example.course.dto.EmployeeRequest;
import org.example.course.dto.EmployeeResponse;
import org.example.course.dto.SkillResponse;
import org.example.course.entity.Department;
import org.example.course.entity.Employee;
import org.example.course.entity.Skill;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class EmployeeMapper {

    // Ne touche pas aux associations (department/profile/skills) : elles ont besoin de requetes
    // repository (resolution des ids recus), ce qui reste du ressort du Service, pas du mapper.
    public Employee toEntity(EmployeeRequest request) {
        return new Employee(request.getFirstName(), request.getLastName(), request.getEmail());
    }

    public void updateEntity(Employee employee, EmployeeRequest request) {
        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
    }

    // Appele dans la transaction du Service (open-in-view=false) : department/profile/skills sont LAZY,
    // les lire ici hors transaction leverait une LazyInitializationException.
    public EmployeeResponse toResponse(Employee employee) {
        EmployeeResponse response = new EmployeeResponse(employee.getId(), employee.getFirstName(),
                employee.getLastName(), employee.getEmail());

        Department department = employee.getDepartment();
        if (department != null) {
            response.setDepartment(new DepartmentResponse(department.getId(), department.getName()));
        }

        if (employee.getProfile() != null) {
            response.setPhone(employee.getProfile().getPhone());
            response.setJobTitle(employee.getProfile().getJobTitle());
        }

        Set<SkillResponse> skills = employee.getSkills().stream()
                .map(skill -> new SkillResponse(skill.getId(), skill.getName()))
                .collect(Collectors.toSet());
        response.setSkills(skills);

        return response;
    }
}
