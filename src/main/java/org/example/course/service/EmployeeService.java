package org.example.course.service;

import org.example.course.dto.EmployeeRequest;
import org.example.course.dto.EmployeeResponse;

import java.util.List;

public interface EmployeeService {

    List<EmployeeResponse> findAll();

    // keyword null ou vide : tous les employes. Sinon, recherche "contient" sur prenom/nom (section 7).
    List<EmployeeResponse> search(String keyword);

    EmployeeResponse findById(Integer id);

    EmployeeResponse save(EmployeeRequest request);

    EmployeeResponse update(Integer id, EmployeeRequest request);

    void deleteById(Integer id);
}
