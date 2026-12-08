package org.example.course.service;

import org.example.course.dto.EmployeeRequest;
import org.example.course.dto.EmployeeResponse;
import org.example.course.entity.Department;
import org.example.course.entity.Employee;
import org.example.course.entity.EmployeeProfile;
import org.example.course.entity.Skill;
import org.example.course.exception.EmployeeNotFoundException;
import org.example.course.mapper.EmployeeMapper;
import org.example.course.repository.DepartmentRepository;
import org.example.course.repository.EmployeeRepository;
import org.example.course.repository.SkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
// readOnly=true au niveau classe : la plupart des methodes ne font que lire.
// Chaque methode d'ecriture repasse en lecture-ecriture avec sa propre annotation @Transactional.
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final SkillRepository skillRepository;
    private final EmployeeMapper employeeMapper;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, DepartmentRepository departmentRepository,
                                SkillRepository skillRepository, EmployeeMapper employeeMapper) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.skillRepository = skillRepository;
        this.employeeMapper = employeeMapper;
    }

    @Override
    public List<EmployeeResponse> findAll() {
        // findAllWithAssociations() charge department/profile/skills par JOIN FETCH :
        // evite le probleme N+1 (voir README) que provoquerait un acces LAZY par employe.
        return employeeRepository.findAllWithAssociations().stream()
                .map(employeeMapper::toResponse)
                .toList();
    }

    @Override
    public List<EmployeeResponse> search(String keyword) {
        List<Employee> employees = (keyword == null || keyword.isBlank())
                ? employeeRepository.findAllWithAssociations()
                : employeeRepository.searchWithAssociations(keyword.trim());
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
        applyAssociations(employee, request);
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    public EmployeeResponse update(Integer id, EmployeeRequest request) {
        Employee employee = findEntityById(id);
        employeeMapper.updateEntity(employee, request);
        applyAssociations(employee, request);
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

    // Resout departement/competences/profil a partir des ids recus. Reste dans le Service (pas dans le
    // mapper) car cela suppose d'interroger les repositories.
    private void applyAssociations(Employee employee, EmployeeRequest request) {
        employee.setDepartment(resolveDepartment(request.getDepartmentId()));
        employee.setSkills(resolveSkills(request.getSkillIds()));
        applyProfile(employee, request);
    }

    private Department resolveDepartment(Integer departmentId) {
        if (departmentId == null) {
            return null;
        }
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException("Departement introuvable - " + departmentId));
    }

    private Set<Skill> resolveSkills(Set<Integer> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new HashSet<>();
        }
        return new HashSet<>(skillRepository.findAllById(skillIds));
    }

    // Le profil n'existe que si au moins un des deux champs est renseigne ; sinon, il est supprime
    // (orphanRemoval=true sur Employee.profile s'en charge au flush).
    private void applyProfile(Employee employee, EmployeeRequest request) {
        boolean hasProfileData = isNotBlank(request.getPhone()) || isNotBlank(request.getJobTitle());
        if (!hasProfileData) {
            employee.setProfile(null);
            return;
        }
        EmployeeProfile profile = employee.getProfile();
        if (profile == null) {
            profile = new EmployeeProfile();
            employee.setProfile(profile);
        }
        profile.setPhone(request.getPhone());
        profile.setJobTitle(request.getJobTitle());
    }

    private boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }
}
