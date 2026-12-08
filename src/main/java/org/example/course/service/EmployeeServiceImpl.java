package org.example.course.service;

import org.example.course.dto.EmployeeRequest;
import org.example.course.dto.EmployeeResponse;
import org.example.course.entity.Employee;
import org.example.course.exception.EmployeeNotFoundException;
import org.example.course.mapper.EmployeeMapper;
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
    private final EmployeeMapper employeeMapper;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, EmployeeMapper employeeMapper) {
        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
    }

    @Override
    public List<EmployeeResponse> findAll() {
        return employeeRepository.findAllByOrderByLastNameAscFirstNameAsc().stream()
                .map(employeeMapper::toResponse)
                .toList();
    }

    @Override
    public List<EmployeeResponse> search(String keyword) {
        List<Employee> employees = (keyword == null || keyword.isBlank())
                ? employeeRepository.findAllByOrderByLastNameAscFirstNameAsc()
                : employeeRepository.searchByKeyword(keyword.trim());
        return employees.stream().map(employeeMapper::toResponse).toList();
    }

    @Override
    public EmployeeResponse findById(Integer id) {
        return employeeMapper.toResponse(findEntityById(id));
    }

    @Override
    @Transactional
    public EmployeeResponse save(EmployeeRequest request) {
        Employee employee = employeeMapper.toEntity(request);
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    public EmployeeResponse update(Integer id, EmployeeRequest request) {
        Employee employee = findEntityById(id);
        employeeMapper.updateEntity(employee, request);
        // Pas d'appel a save() : l'entite est suivie par la transaction, le dirty checking suffit.
        return employeeMapper.toResponse(employee);
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        employeeRepository.delete(findEntityById(id));
    }

    private Employee findEntityById(Integer id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }
}
