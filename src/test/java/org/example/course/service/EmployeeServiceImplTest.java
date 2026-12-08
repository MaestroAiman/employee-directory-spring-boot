package org.example.course.service;

import org.example.course.dto.EmployeeRequest;
import org.example.course.dto.EmployeeResponse;
import org.example.course.entity.Employee;
import org.example.course.exception.EmployeeNotFoundException;
import org.example.course.mapper.EmployeeMapper;
import org.example.course.repository.DepartmentRepository;
import org.example.course.repository.EmployeeRepository;
import org.example.course.repository.SkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Test unitaire pur : pas de contexte Spring, tous les repositories et le mapper sont mockes.
@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private SkillRepository skillRepository;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;
    private EmployeeResponse employeeResponse;

    @BeforeEach
    void setUp() {
        employee = new Employee("Jean", "Dupont", "jean.dupont@mail.com");
        employee.setId(1);
        employeeResponse = new EmployeeResponse(1, "Jean", "Dupont", "jean.dupont@mail.com");
    }

    @Test
    void findById_existant_retourneLaReponse() {
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(employeeMapper.toResponse(employee)).thenReturn(employeeResponse);

        EmployeeResponse result = employeeService.findById(1);

        assertThat(result).isEqualTo(employeeResponse);
    }

    @Test
    void findById_introuvable_lanceException() {
        when(employeeRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.findById(99))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    void save_creeEtRetourneLaReponse() {
        EmployeeRequest request = new EmployeeRequest("Jean", "Dupont", "jean.dupont@mail.com");
        when(employeeMapper.toEntity(request)).thenReturn(employee);
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(employeeMapper.toResponse(employee)).thenReturn(employeeResponse);

        EmployeeResponse result = employeeService.save(request);

        assertThat(result).isEqualTo(employeeResponse);
    }

    @Test
    void update_existant_modifieEtRetourneLaReponse() {
        EmployeeRequest request = new EmployeeRequest("Jean", "Durand", "jean.durand@mail.com");
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(employeeMapper.toResponse(employee)).thenReturn(employeeResponse);

        EmployeeResponse result = employeeService.update(1, request);

        verify(employeeMapper).updateEntity(employee, request);
        assertThat(result).isEqualTo(employeeResponse);
    }

    @Test
    void update_introuvable_lanceException() {
        EmployeeRequest request = new EmployeeRequest("Jean", "Durand", "jean.durand@mail.com");
        when(employeeRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.update(99, request))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    void deleteById_existant_supprime() {
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));

        employeeService.deleteById(1);

        verify(employeeRepository).delete(employee);
    }

    @Test
    void deleteById_introuvable_lanceException() {
        when(employeeRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.deleteById(99))
                .isInstanceOf(EmployeeNotFoundException.class);
    }
}
