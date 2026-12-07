package org.example.course.service;

import org.example.course.entity.Employee;

import java.util.List;

public interface EmployeeService {

    List<Employee> findAll();

    Employee findById(Integer id);

    Employee save(Employee employee);

    Employee update(Integer id, Employee employee);

    void deleteById(Integer id);
}
