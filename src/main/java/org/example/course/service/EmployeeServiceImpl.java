package org.example.course.service;

import jakarta.transaction.Transactional;
import org.example.course.dao.EmployeeDAO;
import org.example.course.dao.EmployeeDAOImpl;
import org.example.course.entity.Employee;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;


@Service
public class EmployeeServiceImpl implements EmployeeService{

    private final EmployeeDAO employeeDAO;

    public EmployeeServiceImpl(EmployeeDAO employeeDAO) {
        this.employeeDAO = employeeDAO;
    }

    @Override
    public List<Employee> findAll() {
        return employeeDAO.findAll();
    }

    @Override
    public Optional<Employee> findById(Integer id) {
        return Optional.ofNullable(employeeDAO.findById(id));
    }

    @Override
    @Transactional
    public Employee save(Employee employee) {
        employee.setId(null);
        employeeDAO.save(employee);
        return employee;
    }

    @Override
    @Transactional
    public Optional<Employee> update(Integer id, Employee employee) {
        if (employeeDAO.findById(id) == null) {
            return Optional.empty();
        }
        employee.setId(id);
        return Optional.of(employeeDAO.update(employee));
    }

    @Override
    @Transactional
    public boolean deleteById(Integer id) {
        return employeeDAO.deleteById(id);
    }
}
