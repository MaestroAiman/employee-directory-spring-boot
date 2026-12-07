package org.example.course.mapper;

import org.example.course.dto.EmployeeRequest;
import org.example.course.dto.EmployeeResponse;
import org.example.course.entity.Employee;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    public EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(employee.getId(), employee.getFirstName(), employee.getLastName(), employee.getEmail());
    }

    public Employee toEntity(EmployeeRequest request) {
        return new Employee(request.getFirstName(), request.getLastName(), request.getEmail());
    }

    // Met a jour une entite deja chargee et suivie par la transaction : le dirty checking d'Hibernate
    // enregistrera les changements tout seul, pas besoin d'appeler repository.save().
    public void updateEntity(Employee employee, EmployeeRequest request) {
        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
    }
}
