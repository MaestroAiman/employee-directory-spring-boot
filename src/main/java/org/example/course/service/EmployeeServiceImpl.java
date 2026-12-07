package org.example.course.service;

import org.example.course.entity.Employee;
import org.example.course.exception.EmployeeNotFoundException;
import org.example.course.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
// readOnly=true au niveau classe : la plupart des methodes ne font que lire.
// Chaque methode d'ecriture repasse en lecture-ecriture avec sa propre annotation @Transactional.
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public List<Employee> findAll() {
        return employeeRepository.findAllByOrderByLastNameAscFirstNameAsc();
    }

    @Override
    public Employee findById(Integer id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    @Override
    @Transactional
    public Employee save(Employee employee) {
        employee.setId(null);
        return employeeRepository.save(employee);
    }

    @Override
    @Transactional
    public Employee update(Integer id, Employee employee) {
        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException(id);
        }
        employee.setId(id);
        return employeeRepository.save(employee);
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException(id);
        }
        employeeRepository.deleteById(id);
    }
}
