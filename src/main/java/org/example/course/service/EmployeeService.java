package org.example.course.service;

import org.example.course.entity.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeService {

    List<Employee> findAll();

    Optional<Employee> findById(Integer id);

    Employee save(Employee employee);

    Optional<Employee> update(Integer id, Employee employee);

    boolean deleteById(Integer id);
}
